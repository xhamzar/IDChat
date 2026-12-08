# IDChat — Aplikasi Chat Android Modern (Dark Hijau)

**IDChat** adalah aplikasi perpesanan mobile native Android berbahasa Indonesia yang dibangun dengan **Kotlin**, **Jetpack Compose**, **Material Design 3**, dan **Firebase (Authentication + Cloud Firestore)**. Aplikasi ini dirancang dengan tema **Dark Hijau** yang bersih dan responsif, mendukung obrolan real-time antar pengguna sekaligus mode kontak demo siap coba.

---

## Tentang Aplikasi

IDChat menghadirkan pengalaman aplikasi chat modern lengkap mulai dari daftar percakapan, ruang obrolan interaktif, pesan suara, berbagi foto, status/story 24 jam, grup chat, hingga manajemen profil dan keamanan data berbasis Cloud Firestore Security Rules.

### Tema & Identitas Visual
- **Bahasa Antarmuka:** Bahasa Indonesia
- **Palet Dark Hijau (Material 3):**
  - Background utama: `#0B141A`
  - Surface / Header / Bottom Sheet: `#111B21` & `#202C33`
  - Aksen utama: `#00A884` & `#25D366`
  - Bubble pesan terkirim: `#005C4B`
  - Bubble pesan diterima: `#202C33`
  - Teks utama & sekunder: `#E9EDEF` & `#8696A0`
  - Centang dibaca: `#53BDEB`
- **Tipografi:** Inter (bundled lokal) + Material 3 Typography
- **Mode Tema:** Mendukung **Dark Hijau** (default) dan **Light Hijau** melalui menu Pengaturan

---

## Fitur Utama

### 1. Autentikasi Pengguna
- **Masuk dengan Google** menggunakan Jetpack `CredentialManager` (`GetSignInWithGoogleOption` & auto sign-in).
- **Login Nomor HP (OTP)** menggunakan `PhoneAuthProvider` (memerlukan aktivasi provider Phone di Firebase Console).
- Profil pengguna (nama, bio, nomor HP, foto) langsung tersinkronisasi ke Firestore.

### 2. Daftar Chat & Kontak Real-Time
- Header **Messages** dengan ikon pencarian, menu Pengaturan, dan avatar profil.
- Bar **Status / Story 24 Jam** di atas daftar chat (buat Story teks atau foto, dan tap untuk menonton).
- Pencarian kontak berdasarkan nama dan filter **Arsip Chat**.
- Menampilkan foto profil bulat, indikator **online** / **terakhir dilihat**, preview pesan terakhir, jam, dan badge jumlah pesan belum dibaca.
- Dilengkapi **5 kontak demo Indonesia** (Raka Pratama, Sinta Maharani, Budi Santoso, Dewi Lestari, Andi Wijaya) dengan balasan kontekstual otomatis + animasi *sedang mengetik...* untuk simulasi instan.

### 3. Ruang Percakapan Interaktif
- Bubble pesan dengan sudut membulat (maksimal 75% lebar layar), pembatas tanggal (**Hari ini** / **Kemarin**), serta ikon centang status:
  - Centang satu abu: terkirim (`terkirim`)
  - Centang dua abu: diterima (`diterima`)
  - Centang dua biru: dibaca (`dibaca`)
- **Lampiran Media & Dokumen:** Galeri (Photo Picker tanpa izin penyimpanan berlebih), Kamera, Dokumen, Audio, dan Lokasi.
- **Voice Note:** Rekam suara langsung lewat mikrofon (`MediaRecorder`), putar ulang (`MediaPlayer`), lengkap dengan animasi waveform dan timer berjalan.
- **Aksi Tekan Lama (Long Press):** Balas pesan (*quoted reply*), Teruskan ke obrolan lain, Salin teks, Hapus pesan (*soft delete*), dan Reaksi Emoji (`👍 ❤️ 😂 😮 😢 🙏`).
- **Pencarian di Dalam Chat** dan **Empty State** dengan ilustrasi bubble chat saat obrolan masih kosong.

### 4. Grup, Profil Kontak, Galeri Media, Panggilan & Notifikasi
- **Grup Chat:** Buat grup baru, pilih anggota, dan tampilkan nama pengirim di setiap bubble grup.
- **Info Kontak / Grup:** Foto besar, nomor/jumlah anggota, tombol cepat Chat / Telepon / Video, Galeri Media, Arsipkan Chat, dan Blokir Kontak.
- **Galeri Media:** Tab **Foto** (grid dengan pratinjau layar penuh) dan tab **Voice Note** per percakapan.
- **Simulasi Panggilan Suara & Video:** Layar panggilan dengan timer berjalan, tombol Mute, Speaker, dan Kamera.
- **Pengaturan & Notifikasi:** Ubah nama, bio, nomor HP, foto profil, toggle notifikasi background (`NotificationCompat` + `POST_NOTIFICATIONS`), ubah tema Dark/Light, dan Keluar Akun.

---

## Teknologi & Arsitektur

- **Bahasa:** Kotlin
- **UI Framework:** Jetpack Compose + Material Design 3
- **Arsitektur:** MVVM (`ViewModel` + `StateFlow` + `collectAsStateWithLifecycle`)
- **Backend & Auth:** Firebase Authentication, Jetpack Credential Manager, Cloud Firestore (real-time snapshots)
- **Media:** Android Photo Picker (`PickVisualMedia`), `TakePicturePreview`, `MediaRecorder`, `MediaPlayer`, Coil Compose
- **Testing:** JUnit 4 + Kotlin Coroutines Test (`ChatViewModelTest`) dan Firebase Emulator Suite + `node --test` (`firestore.test.js`)

---

## Struktur Proyek

```text
.
├── app/
│   ├── build.gradle.kts                 # Konfigurasi modul app & dependensi Firebase/Compose
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml      # Izin INTERNET, RECORD_AUDIO, POST_NOTIFICATIONS
│       │   ├── java/com/example/
│       │   │   ├── MainActivity.kt      # Entry point, auth gating, AnimatedContent routing
│       │   │   ├── auth/AuthManager.kt  # Google Sign-In & Phone OTP helper
│       │   │   ├── data/                # FirebaseChatRepository, SampleChatRepository, ErrorHandler
│       │   │   ├── media/MediaUtils.kt  # Kompresi foto & VoiceAudioController
│       │   │   ├── model/               # ChatModels.kt & FirestoreModels.kt
│       │   │   ├── notifications/       # ChatNotificationHelper.kt
│       │   │   ├── ui/
│       │   │   │   ├── components/      # IDChatTopBar, Avatar, DeliveryStatusIcon, dll.
│       │   │   │   ├── screens/         # AuthScreen, ChatListScreen, ConversationScreen, ExtraScreens
│       │   │   │   └── theme/           # Color.kt, Theme.kt, Type.kt
│       │   │   └── viewmodel/           # ChatViewModel.kt
│       │   └── res/                     # Drawables, font Inter, strings.xml, launcher icons
│       └── test/java/com/example/
│           └── ChatViewModelTest.kt     # Unit test ViewModel & alur chat
├── firebase-blueprint.json              # Blueprint struktur koleksi Firestore
├── firestore.rules                      # Aturan keamanan zero-trust per anggota chat
├── firestore.test.js                    # Automated test security rules dengan Emulator
├── firebase.json                        # Konfigurasi Firestore Emulator lokal
├── gradle/libs.versions.toml            # Version catalog dependensi
└── settings.gradle.kts
```

---

## Tutorial Setup & Menjalankan Aplikasi

### Prasyarat
- **Android Studio** (Meerkat / Narwhal atau lebih baru) dengan **JDK 17+**
- **Android SDK** (minSdk `24`, targetSdk `36`)
- Akun **Firebase** (opsional jika ingin menjalankan chat multi-user real-time di project Firebase milik sendiri)
- **Node.js 18+** & **Firebase CLI** (opsional, hanya untuk menguji `firestore.rules` secara lokal)

### Langkah 1 — Clone Repository
```bash
git clone https://github.com/<username-github-anda>/idchat-android.git
cd idchat-android
```

### Langkah 2 — Konfigurasi Firebase (Untuk Project Milik Sendiri)
1. Buka [Firebase Console](https://console.firebase.google.com/) lalu buat project baru (atau gunakan project yang sudah ada).
2. Daftarkan aplikasi Android dengan `applicationId`:
   - Lihat nilai `applicationId` di `app/build.gradle.kts` (`com.aistudio.idchat.vkrqmn`, atau ubah sesuai kebutuhan Anda).
   - Tambahkan **SHA-1** dan **SHA-256** debug keystore Anda agar Google Sign-In & Phone Auth berfungsi.
3. Unduh file **`google-services.json`** dan letakkan di folder `app/google-services.json`.
4. Aktifkan layanan di Firebase Console:
   - **Authentication → Sign-in method:**
     - Aktifkan **Google**
     - Aktifkan **Phone** (jika ingin menggunakan fitur Login OTP Nomor HP)
   - **Firestore Database:**
     - Buat database Firestore (sesuaikan nama/ID database pada `app/src/main/res/values/firebase_applet_config.xml` di string `firestore_database_id`, atau gunakan `(default)` bila menyesuaikan kode `FirebaseFirestore.getInstance(...)`).
5. Deploy aturan keamanan dari file `firestore.rules` ke Firebase project Anda:
   ```bash
   firebase deploy --only firestore:rules
   ```

> **Catatan tentang Keystore:** Jangan mengunggah keystore pribadi/release ke GitHub. File `debug.keystore` sudah diabaikan di `.gitignore`.

### Langkah 3 — Build & Jalankan di Android Studio / Terminal
1. Buka folder proyek di **Android Studio**, tunggu proses **Gradle Sync** selesai.
2. Sambungkan perangkat Android (USB Debugging aktif) atau jalankan **Android Emulator**.
3. Klik **Run** (`Shift + F10`), atau jalankan via terminal:
   ```bash
   ./gradlew :app:assembleDebug
   ```

---

## Menjalankan Pengujian (Testing)

### 1. Unit Test Kotlin (ViewModel & Logika Chat)
```bash
./gradlew :app:testDebugUnitTest --tests com.example.ChatViewModelTest
```

### 2. Pengujian Aturan Keamanan Firestore (`firestore.rules`)
Pastikan Firebase Emulator berjalan di `127.0.0.1:8085`, lalu jalankan:
```bash
firebase emulators:start --only firestore
```
Di terminal terpisah:
```bash
FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
```

---

## Cara Push ke GitHub Pertama Kali

```bash
git init
git add .
git commit -m "Initial commit: IDChat Android app with Jetpack Compose & Firebase"
git branch -M main
git remote add origin https://github.com/<username-github-anda>/idchat-android.git
git push -u origin main
```

---

## Catatan Pengembang & Pengembangan Lanjutan

- **Penyimpanan Media Skala Besar:** Saat ini foto terkompresi dan voice note berdurasi pendek disimpan sebagai data URI aman di dokumen pesan agar langsung bekerja tanpa konfigurasi bucket tambahan. Untuk file media berukuran besar, hubungkan upload ke **Firebase Storage**.
- **Push Notification Saat App Tertutup Total:** Notifikasi lokal sudah aktif ketika aplikasi berada di background. Untuk push notification penuh saat proses aplikasi ditutup total, tambahkan **Firebase Cloud Messaging (FCM)** beserta Cloud Function trigger pada koleksi `messages`.
