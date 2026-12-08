const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";
const CHARLIE_UID = "charlie_uid_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated requests are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("public_profiles").limit(10).get());
  await assertFails(unauth.collection("chats").where("anggota", "array-contains", ALICE_UID).get());
  await assertFails(unauth.collection("messages").where("anggota", "array-contains", ALICE_UID).get());
  await assertFails(unauth.collection("stories").where("audienceUids", "array-contains", ALICE_UID).get());
});

test("Users private profile: owner read/write succeeds, cross-user denied, ghost field rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      nama: "Alice Putri",
      bio: "Halo IDChat",
      statusOnline: true,
      notifAktif: true,
      temaGelap: true,
      blockedUids: [],
      archivedChatIds: [],
      terakhirDilihat: now,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user read & write rejected
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ nama: "Hacked" }));

  // Owner partial update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      temaGelap: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Ghost field & immutable createdAt rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Public profiles: bounded list succeeds, unlimited list fails, cross-user write fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("public_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      nama: "Alice Putri",
      bio: "Online di IDChat",
      statusOnline: true,
      terakhirDilihat: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(bobDb.collection("public_profiles").limit(30).get());
  await assertFails(bobDb.collection("public_profiles").get());
  await assertFails(bobDb.collection("public_profiles").doc(ALICE_UID).update({ nama: "Spoof" }));
});

test("Chats & Messages: only chat members can read, send, mark read, react, and soft delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const chatId = "chat_alice_bob";

  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).set({
      anggota: [ALICE_UID, BOB_UID],
      tipeChat: "direct",
      adminIds: [ALICE_UID, BOB_UID],
      pesanTerakhir: "",
      jenisPesanTerakhir: "",
      pengirimTerakhir: "",
      typingUids: [],
      waktuPesanTerakhir: now,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Member query succeeds; non-member read fails
  await assertSucceeds(bobDb.collection("chats").where("anggota", "array-contains", BOB_UID).get());
  await assertFails(charlieDb.collection("chats").doc(chatId).get());

  // Message create by Alice succeeds
  const msgId = "msg_1";
  await assertSucceeds(
    aliceDb.collection("messages").doc(msgId).set({
      chatId,
      anggota: [ALICE_UID, BOB_UID],
      pengirim: ALICE_UID,
      namaPengirim: "Alice Putri",
      teks: "Halo Bob!",
      jenis: "teks",
      statusKirim: "terkirim",
      dihapus: false,
      waktu: new Date(Date.now() - 1000),
    })
  );

  // Spoofed sender rejected
  await assertFails(
    charlieDb.collection("messages").doc("msg_spoof").set({
      chatId,
      anggota: [ALICE_UID, BOB_UID, CHARLIE_UID],
      pengirim: ALICE_UID,
      namaPengirim: "Alice",
      teks: "Spoof",
      jenis: "teks",
      statusKirim: "terkirim",
      dihapus: false,
      waktu: new Date(Date.now() - 1000),
    })
  );

  // Bob marks message as dibaca & adds emoji reaction
  await assertSucceeds(
    bobDb.collection("messages").doc(msgId).update({
      statusKirim: "dibaca",
    })
  );
  await assertSucceeds(
    bobDb.collection("messages").doc(msgId).update({
      reaksi: { [BOB_UID]: "👍" },
    })
  );

  // Charlie cannot read messages or mark read
  await assertFails(charlieDb.collection("messages").doc(msgId).get());
  await assertFails(
    charlieDb.collection("messages").doc(msgId).update({ statusKirim: "dibaca" })
  );

  // Alice can soft-delete her own message; Bob cannot soft-delete Alice's message
  await assertFails(
    bobDb.collection("messages").doc(msgId).update({
      dihapus: true,
      teks: "Pesan telah dihapus",
    })
  );
  await assertSucceeds(
    aliceDb.collection("messages").doc(msgId).update({
      dihapus: true,
      teks: "Pesan telah dihapus",
    })
  );
});

test("Stories: scoped to audienceUids and only author can delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const expires = new Date(Date.now() + 86400000);

  await assertSucceeds(
    aliceDb.collection("stories").doc("story_1").set({
      uid: ALICE_UID,
      nama: "Alice Putri",
      audienceUids: [ALICE_UID, BOB_UID],
      jenis: "teks",
      teks: "Semangat pagi!",
      warnaLatar: -16734076,
      createdAt: now,
      expiresAt: expires,
    })
  );

  await assertSucceeds(bobDb.collection("stories").where("audienceUids", "array-contains", BOB_UID).get());
  await assertFails(charlieDb.collection("stories").doc("story_1").get());
  await assertFails(bobDb.collection("stories").doc("story_1").delete());
  await assertSucceeds(aliceDb.collection("stories").doc("story_1").delete());
});
