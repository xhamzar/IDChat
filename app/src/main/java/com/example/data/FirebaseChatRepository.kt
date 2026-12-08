package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ChatDoc
import com.example.model.MessageDoc
import com.example.model.PublicProfile
import com.example.model.StoryDoc
import com.example.model.UserPrivate
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import java.util.Date
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class FirebaseChatRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Pengguna harus login terlebih dahulu.")
    }

    suspend fun ensureUserProfiles(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userRef = db.collection("users").document(uid)
        val publicRef = db.collection("public_profiles").document(uid)
        return try {
            val existingUser = userRef.get().await()
            val displayName = user.displayName?.takeIf { it.isNotBlank() }
                ?: user.phoneNumber?.takeIf { it.isNotBlank() }
                ?: "Pengguna IDChat"
            val photoUrl = user.photoUrl?.toString().orEmpty()
            val phone = user.phoneNumber.orEmpty()

            if (!existingUser.exists()) {
                val privatePayload = mapOf(
                    "userId" to uid,
                    "nama" to displayName.take(80),
                    "fotoUrl" to photoUrl.take(180000),
                    "nomorHp" to phone.take(30),
                    "bio" to "Tersedia di IDChat",
                    "statusOnline" to true,
                    "notifAktif" to true,
                    "temaGelap" to true,
                    "blockedUids" to emptyList<String>(),
                    "archivedChatIds" to emptyList<String>(),
                    "terakhirDilihat" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                userRef.set(privatePayload).await()
            } else {
                userRef.update(
                    mapOf(
                        "statusOnline" to true,
                        "terakhirDilihat" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val existingPublic = publicRef.get().await()
            if (!existingPublic.exists()) {
                val publicPayload = mapOf(
                    "userId" to uid,
                    "nama" to displayName.take(80),
                    "fotoUrl" to photoUrl.take(180000),
                    "nomorHp" to phone.take(30),
                    "bio" to "Tersedia di IDChat",
                    "statusOnline" to true,
                    "terakhirDilihat" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                publicRef.set(publicPayload).await()
            } else {
                publicRef.update(
                    mapOf(
                        "statusOnline" to true,
                        "terakhirDilihat" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun setOnlineStatus(uid: String, online: Boolean): Result<Unit> {
        if (auth.currentUser?.uid != uid) return Result.success(Unit)
        return try {
            val updates = mapOf(
                "statusOnline" to online,
                "terakhirDilihat" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updates).await()
            db.collection("public_profiles").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    fun observeMyProfile(uid: String): Flow<UserPrivate?> =
        db.collection("users").document(uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObject(UserPrivate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                unwrapAndHandleStreamError(error, OperationType.GET, "users/$uid", uid)
            }

    fun observePublicProfiles(uid: String): Flow<List<PublicProfile>> =
        db.collection("public_profiles")
            .limit(30)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { it.userId != uid }
            }
            .catch { error ->
                unwrapAndHandleStreamError(error, OperationType.LIST, "public_profiles", uid)
            }

    fun observeMyChats(uid: String): Flow<List<ChatDoc>> =
        db.collection("chats")
            .whereArrayContains("anggota", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(ChatDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedByDescending { it.waktuPesanTerakhir ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                unwrapAndHandleStreamError(error, OperationType.LIST, "chats", uid)
            }

    fun observeMessages(chatId: String, uid: String): Flow<List<MessageDoc>> =
        db.collection("messages")
            .whereEqualTo("chatId", chatId)
            .whereArrayContains("anggota", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(MessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .sortedBy { it.waktu ?: Timestamp(Date()) }
            }
            .catch { error ->
                unwrapAndHandleStreamError(error, OperationType.LIST, "messages", uid)
            }

    fun observeStories(uid: String): Flow<List<StoryDoc>> =
        db.collection("stories")
            .whereArrayContains("audienceUids", uid)
            .snapshots()
            .map { snapshot ->
                val now = Timestamp.now()
                snapshot.toObjects(StoryDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    .filter { story ->
                        val exp = story.expiresAt
                        exp == null || exp.seconds > now.seconds
                    }
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                unwrapAndHandleStreamError(error, OperationType.LIST, "stories", uid)
            }

    suspend fun getOrCreateDirectChat(otherUid: String): Result<String> {
        return try {
            val uid = requireUserId()
            require(otherUid.isNotBlank() && otherUid != uid) { "Kontak tujuan tidak valid." }
            val sorted = listOf(uid, otherUid).sorted()
            val chatId = "direct_${sorted[0]}_${sorted[1]}"
            val chatRef = db.collection("chats").document(chatId)
            val existing = chatRef.get().await()
            if (!existing.exists()) {
                val payload = mapOf(
                    "anggota" to sorted,
                    "tipeChat" to "direct",
                    "adminIds" to sorted,
                    "pesanTerakhir" to "",
                    "jenisPesanTerakhir" to "",
                    "pengirimTerakhir" to "",
                    "typingUids" to emptyList<String>(),
                    "waktuPesanTerakhir" to FieldValue.serverTimestamp(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                chatRef.set(payload).await()
            }
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "chats")
            Result.failure(e)
        }
    }

    suspend fun createGroupChat(
        groupName: String,
        memberUids: List<String>,
        groupPhotoDataUri: String = ""
    ): Result<String> {
        return try {
            val uid = requireUserId()
            val cleanName = groupName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Nama grup wajib diisi." }
            val members = (listOf(uid) + memberUids).distinct().take(50)
            require(members.size >= 2) { "Pilih minimal 1 anggota lain." }

            val chatRef = db.collection("chats").document()
            val payload = mapOf(
                "anggota" to members,
                "tipeChat" to "group",
                "namaGrup" to cleanName,
                "fotoGrup" to groupPhotoDataUri.take(180000),
                "adminIds" to listOf(uid),
                "pesanTerakhir" to "Grup \"$cleanName\" dibuat",
                "jenisPesanTerakhir" to "teks",
                "pengirimTerakhir" to uid,
                "typingUids" to emptyList<String>(),
                "waktuPesanTerakhir" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            chatRef.set(payload).await()
            Result.success(chatRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "chats")
            Result.failure(e)
        }
    }

    suspend fun addGroupMembers(chatId: String, currentMembers: List<String>, newMemberUids: List<String>): Result<Unit> {
        return try {
            requireUserId()
            val updated = (currentMembers + newMemberUids).distinct().take(50)
            db.collection("chats").document(chatId)
                .update(
                    mapOf(
                        "anggota" to updated,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chatId: String,
        members: List<String>,
        senderName: String,
        jenis: String,
        teks: String,
        mediaData: String? = null,
        durasiDetik: Int? = null,
        attachmentTitle: String? = null,
        attachmentSubtitle: String? = null,
        replyToId: String? = null,
        replyPreview: String? = null
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(chatId.isNotBlank()) { "Chat ID tidak valid." }
            val msgRef = db.collection("messages").document()

            val payload = mapOf(
                "chatId" to chatId,
                "anggota" to members,
                "pengirim" to uid,
                "namaPengirim" to senderName.ifBlank { "Pengguna" }.take(80),
                "teks" to teks.take(2000),
                "jenis" to jenis,
                "mediaData" to mediaData?.take(260000),
                "durasiDetik" to durasiDetik?.coerceIn(0, 600),
                "attachmentTitle" to attachmentTitle?.take(140),
                "attachmentSubtitle" to attachmentSubtitle?.take(140),
                "statusKirim" to "terkirim",
                "replyToId" to replyToId?.take(128),
                "replyPreview" to replyPreview?.take(200),
                "dihapus" to false,
                "waktu" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>

            msgRef.set(payload).await()

            val preview = when (jenis) {
                "foto" -> if (teks.isNotBlank()) teks else "Foto"
                "voice" -> "Pesan suara"
                "dokumen" -> attachmentTitle ?: "Dokumen"
                "lokasi" -> attachmentTitle ?: "Lokasi"
                else -> teks
            }.take(500)

            db.collection("chats").document(chatId).update(
                mapOf(
                    "pesanTerakhir" to preview,
                    "jenisPesanTerakhir" to jenis,
                    "pengirimTerakhir" to uid,
                    "waktuPesanTerakhir" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "messages")
            Result.failure(e)
        }
    }

    suspend fun markMessagesStatus(messageIds: List<String>, targetStatus: String): Result<Unit> {
        if (messageIds.isEmpty()) return Result.success(Unit)
        return try {
            requireUserId()
            val batch = db.batch()
            messageIds.take(40).forEach { id ->
                val ref = db.collection("messages").document(id)
                batch.update(ref, "statusKirim", targetStatus)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "messages")
            Result.failure(e)
        }
    }

    suspend fun setTyping(chatId: String, currentTyping: List<String>, isTyping: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            val next = if (isTyping) {
                (currentTyping + uid).distinct().take(20)
            } else {
                currentTyping.filterNot { it == uid }
            }
            if (next == currentTyping) return Result.success(Unit)
            db.collection("chats").document(chatId).update(
                mapOf(
                    "typingUids" to next,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun toggleReaction(messageId: String, currentReaksi: Map<String, String>, emoji: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val mutable = currentReaksi.toMutableMap()
            if (mutable[uid] == emoji) {
                mutable.remove(uid)
            } else {
                mutable[uid] = emoji
            }
            db.collection("messages").document(messageId)
                .update("reaksi", mutable.toMap())
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun softDeleteMessage(messageId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("messages").document(messageId)
                .update(
                    mapOf(
                        "dihapus" to true,
                        "teks" to "Pesan ini telah dihapus",
                        "mediaData" to ""
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "messages/$messageId")
            Result.failure(e)
        }
    }

    suspend fun updateMyProfile(
        nama: String,
        bio: String,
        nomorHp: String,
        fotoUrl: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        return try {
            val cleanName = nama.trim().ifBlank { "Pengguna IDChat" }.take(80)
            val updates = mapOf(
                "nama" to cleanName,
                "bio" to bio.trim().take(160),
                "nomorHp" to nomorHp.trim().take(30),
                "fotoUrl" to fotoUrl.take(180000),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid).update(updates).await()
            db.collection("public_profiles").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(notifAktif: Boolean, temaGelap: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "notifAktif" to notifAktif,
                    "temaGelap" to temaGelap,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateBlockedUids(blockedUids: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "blockedUids" to blockedUids.distinct().take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun updateArchivedChatIds(archivedChatIds: List<String>): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Belum login"))
        return try {
            db.collection("users").document(uid).update(
                mapOf(
                    "archivedChatIds" to archivedChatIds.distinct().take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun postStory(
        nama: String,
        fotoProfil: String,
        contactUids: List<String>,
        jenis: String,
        teks: String,
        mediaData: String? = null,
        warnaLatar: Long = 0xFF005C4B
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val audience = (listOf(uid) + contactUids).distinct().take(50)
            val nowMs = System.currentTimeMillis()
            val expiresAt = Timestamp(Date(nowMs + 24L * 60L * 60L * 1000L))
            val storyRef = db.collection("stories").document()

            val payload = mapOf(
                "uid" to uid,
                "nama" to nama.ifBlank { "Pengguna" }.take(80),
                "fotoProfil" to fotoProfil.take(180000),
                "audienceUids" to audience,
                "jenis" to jenis,
                "teks" to teks.take(300),
                "mediaData" to mediaData?.take(220000),
                "warnaLatar" to warnaLatar,
                "createdAt" to FieldValue.serverTimestamp(),
                "expiresAt" to expiresAt
            ).filterValues { it != null } as Map<String, Any>

            storyRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "stories")
            Result.failure(e)
        }
    }

    private fun unwrapAndHandleStreamError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        if (auth.currentUser?.uid == uid) {
            handleFirestoreError(firestoreError ?: error, operationType, path)
        }
        throw error
    }
}
