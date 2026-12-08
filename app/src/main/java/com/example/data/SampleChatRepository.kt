package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.Contact
import com.example.model.DeliveryStatus
import com.example.model.MessageSender
import com.example.model.MessageType
import com.example.model.StoryItem

object SampleChatRepository {

    fun initialThreads(): List<ChatThread> {
        val raka = Contact(
            id = "raka",
            name = "Raka Pratama",
            phoneNumber = "+62 812-8490-3312",
            bio = "Selalu siap ngopi & eksplor tempat baru",
            isOnline = true,
            lastSeenText = "online",
            avatarColorStart = Color(0xFF00A884),
            avatarColorEnd = Color(0xFF005C4B),
            initials = "RP",
            isDemo = true
        )

        val sinta = Contact(
            id = "sinta",
            name = "Sinta Maharani",
            phoneNumber = "+62 813-2245-9801",
            bio = "UI/UX & pencinta kuliner Nusantara",
            isOnline = true,
            lastSeenText = "online",
            avatarColorStart = Color(0xFF25D366),
            avatarColorEnd = Color(0xFF005C4B),
            initials = "SM",
            isDemo = true
        )

        val budi = Contact(
            id = "budi",
            name = "Budi Santoso",
            phoneNumber = "+62 856-7712-4090",
            bio = "Kerja cerdas, hidup santai",
            isOnline = false,
            lastSeenText = "terakhir dilihat hari ini pukul 09.15",
            avatarColorStart = Color(0xFF00A884),
            avatarColorEnd = Color(0xFF111B21),
            initials = "BS",
            isDemo = true
        )

        val dewi = Contact(
            id = "dewi",
            name = "Dewi Lestari",
            phoneNumber = "+62 811-9043-6521",
            bio = "Buku, kopi tubruk, dan senja",
            isOnline = false,
            lastSeenText = "terakhir dilihat hari ini pukul 08.40",
            avatarColorStart = Color(0xFF005C4B),
            avatarColorEnd = Color(0xFF202C33),
            initials = "DL",
            isDemo = true
        )

        val andi = Contact(
            id = "andi",
            name = "Andi Wijaya",
            phoneNumber = "+62 878-3319-1128",
            bio = "Futsal tiap Kamis malam",
            isOnline = false,
            lastSeenText = "terakhir dilihat kemarin pukul 22.10",
            avatarColorStart = Color(0xFF00A884),
            avatarColorEnd = Color(0xFF202C33),
            initials = "AW",
            isDemo = true
        )

        return listOf(
            ChatThread(
                chatId = "demo_raka",
                contact = raka,
                unreadCount = 2,
                sortEpochMs = 5000L,
                isDemo = true,
                messages = listOf(
                    ChatMessage(
                        id = "r0",
                        contactId = "raka",
                        sender = MessageSender.THEM,
                        senderName = "Raka Pratama",
                        text = "Rencana berangkat ke Malang jadi akhir pekan ini kan?",
                        timestamp = "20.15",
                        dateGroup = "Kemarin"
                    ),
                    ChatMessage(
                        id = "r1",
                        contactId = "raka",
                        sender = MessageSender.ME,
                        text = "Jadi dong! Aku udah siapin kamera sama jaket tebal.",
                        timestamp = "09.12",
                        dateGroup = "Hari ini",
                        deliveryStatus = DeliveryStatus.DIBACA
                    ),
                    ChatMessage(
                        id = "r3",
                        contactId = "raka",
                        sender = MessageSender.THEM,
                        senderName = "Raka Pratama",
                        type = MessageType.PHOTO,
                        text = "Sunrise di Penanjakan Bromo kemarin pagi, pemandangannya bagus banget!",
                        timestamp = "09.18",
                        dateGroup = "Hari ini",
                        imageRes = R.drawable.img_chat_bromo_1796727375221
                    ),
                    ChatMessage(
                        id = "r4",
                        contactId = "raka",
                        sender = MessageSender.ME,
                        text = "Wah keren parah! Cahayanya pas banget dapet golden hour.",
                        timestamp = "09.20",
                        dateGroup = "Hari ini",
                        deliveryStatus = DeliveryStatus.DIBACA
                    ),
                    ChatMessage(
                        id = "r5",
                        contactId = "raka",
                        sender = MessageSender.THEM,
                        senderName = "Raka Pratama",
                        type = MessageType.VOICE_NOTE,
                        text = "Pesan suara",
                        timestamp = "09.41",
                        dateGroup = "Hari ini",
                        voiceDurationSec = 42
                    )
                )
            ),
            ChatThread(
                chatId = "demo_sinta",
                contact = sinta,
                unreadCount = 1,
                sortEpochMs = 4000L,
                isDemo = true,
                messages = listOf(
                    ChatMessage(
                        id = "s1",
                        contactId = "sinta",
                        sender = MessageSender.THEM,
                        senderName = "Sinta Maharani",
                        text = "Desain revisi halaman utama udah aku rapihin ya, nanti dicek.",
                        timestamp = "19.40",
                        dateGroup = "Kemarin"
                    ),
                    ChatMessage(
                        id = "s2",
                        contactId = "sinta",
                        sender = MessageSender.ME,
                        text = "Siap Sinta, makasih banyak! Abis ini kita makan siang bareng yuk?",
                        timestamp = "08.55",
                        dateGroup = "Hari ini",
                        deliveryStatus = DeliveryStatus.DIBACA
                    ),
                    ChatMessage(
                        id = "s3",
                        contactId = "sinta",
                        sender = MessageSender.THEM,
                        senderName = "Sinta Maharani",
                        type = MessageType.PHOTO,
                        text = "Nasi goreng kampung + sate ayam di kedai deket kantor, porsinya mantap!",
                        timestamp = "09.10",
                        dateGroup = "Hari ini",
                        imageRes = R.drawable.img_chat_kuliner_1796727376695
                    ),
                    ChatMessage(
                        id = "s4",
                        contactId = "sinta",
                        sender = MessageSender.THEM,
                        senderName = "Sinta Maharani",
                        type = MessageType.VOICE_NOTE,
                        text = "Pesan suara",
                        timestamp = "09.30",
                        dateGroup = "Hari ini",
                        voiceDurationSec = 42
                    )
                )
            ),
            ChatThread(
                chatId = "demo_budi",
                contact = budi,
                unreadCount = 0,
                sortEpochMs = 3000L,
                isDemo = true,
                messages = listOf(
                    ChatMessage(
                        id = "b1",
                        contactId = "budi",
                        sender = MessageSender.ME,
                        text = "Mas Budi, laporan mingguan sudah aku kirim ke email ya.",
                        timestamp = "16.10",
                        dateGroup = "Kemarin",
                        deliveryStatus = DeliveryStatus.DIBACA
                    ),
                    ChatMessage(
                        id = "b2",
                        contactId = "budi",
                        sender = MessageSender.THEM,
                        senderName = "Budi Santoso",
                        text = "Oke sip, sudah masuk. Nanti jam 2 siang kita sinkronisasi sebentar ya.",
                        timestamp = "08.22",
                        dateGroup = "Hari ini"
                    ),
                    ChatMessage(
                        id = "b4",
                        contactId = "budi",
                        sender = MessageSender.THEM,
                        senderName = "Budi Santoso",
                        type = MessageType.VOICE_NOTE,
                        text = "Pesan suara",
                        timestamp = "08.35",
                        dateGroup = "Hari ini",
                        voiceDurationSec = 42
                    )
                )
            ),
            ChatThread(
                chatId = "demo_dewi",
                contact = dewi,
                unreadCount = 3,
                sortEpochMs = 2000L,
                isDemo = true,
                messages = listOf(
                    ChatMessage(
                        id = "d1",
                        contactId = "dewi",
                        sender = MessageSender.THEM,
                        senderName = "Dewi Lestari",
                        text = "Hai! Kamu masih simpan catatan buku desain kemarin?",
                        timestamp = "17.20",
                        dateGroup = "Kemarin"
                    ),
                    ChatMessage(
                        id = "d2",
                        contactId = "dewi",
                        sender = MessageSender.ME,
                        text = "Masih kok, nanti aku kirimin PDF ringkasannya ya.",
                        timestamp = "17.35",
                        dateGroup = "Kemarin",
                        deliveryStatus = DeliveryStatus.DIBACA
                    ),
                    ChatMessage(
                        id = "d3",
                        contactId = "dewi",
                        sender = MessageSender.THEM,
                        senderName = "Dewi Lestari",
                        type = MessageType.PHOTO,
                        text = "Lagi kangen suasana pagi sejuk di gunung kayak gini nih.",
                        timestamp = "07.45",
                        dateGroup = "Hari ini",
                        imageRes = R.drawable.img_chat_bromo_1796727375221
                    ),
                    ChatMessage(
                        id = "d5",
                        contactId = "dewi",
                        sender = MessageSender.THEM,
                        senderName = "Dewi Lestari",
                        text = "Kabarin ya kalau nanti sore senggang buat ngopi!",
                        timestamp = "08.12",
                        dateGroup = "Hari ini"
                    )
                )
            ),
            ChatThread(
                chatId = "demo_andi",
                contact = andi,
                unreadCount = 0,
                sortEpochMs = 1000L,
                isDemo = true,
                messages = listOf(
                    ChatMessage(
                        id = "a1",
                        contactId = "andi",
                        sender = MessageSender.THEM,
                        senderName = "Andi Wijaya",
                        text = "Bro, malam Jumat jadi main futsal di Senayan?",
                        timestamp = "21.15",
                        dateGroup = "Kemarin"
                    ),
                    ChatMessage(
                        id = "a2",
                        contactId = "andi",
                        sender = MessageSender.ME,
                        text = "Gas! Lapangan 2 jam 8 malam kan?",
                        timestamp = "21.20",
                        dateGroup = "Kemarin",
                        deliveryStatus = DeliveryStatus.DIBACA
                    ),
                    ChatMessage(
                        id = "a4",
                        contactId = "andi",
                        sender = MessageSender.THEM,
                        senderName = "Andi Wijaya",
                        type = MessageType.VOICE_NOTE,
                        text = "Pesan suara",
                        timestamp = "07.55",
                        dateGroup = "Hari ini",
                        voiceDurationSec = 42
                    )
                )
            )
        )
    }

    fun extraContacts(): List<Contact> = listOf(
        Contact(
            id = "nadia",
            name = "Nadia Kusuma",
            phoneNumber = "+62 815-9901-4420",
            bio = "Product Designer • Jakarta",
            isOnline = true,
            lastSeenText = "online",
            avatarColorStart = Color(0xFF25D366),
            avatarColorEnd = Color(0xFF005C4B),
            initials = "NK",
            isDemo = true
        ),
        Contact(
            id = "fajar",
            name = "Fajar Nugroho",
            phoneNumber = "+62 821-4470-8832",
            bio = "Android & Kotlin Enthusiast",
            isOnline = false,
            lastSeenText = "terakhir dilihat hari ini pukul 07.30",
            avatarColorStart = Color(0xFF00A884),
            avatarColorEnd = Color(0xFF111B21),
            initials = "FN",
            isDemo = true
        )
    )

    fun initialDemoStories(): List<StoryItem> = listOf(
        StoryItem(
            id = "story_raka",
            uid = "raka",
            authorName = "Raka",
            isPhoto = true,
            text = "Pagi cerah di Penanjakan Bromo 🌄",
            imageRes = R.drawable.img_chat_bromo_1796727375221,
            timeLabel = "25 menit lalu"
        ),
        StoryItem(
            id = "story_sinta",
            uid = "sinta",
            authorName = "Sinta",
            isPhoto = true,
            text = "Kuliner siang ini juara banget!",
            imageRes = R.drawable.img_chat_kuliner_1796727376695,
            timeLabel = "1 jam lalu"
        ),
        StoryItem(
            id = "story_dewi",
            uid = "dewi",
            authorName = "Dewi",
            isPhoto = false,
            text = "Selamat pagi semuanya! Jangan lupa minum kopi hari ini ☕",
            backgroundColor = Color(0xFF005C4B),
            timeLabel = "3 jam lalu"
        )
    )

    fun generateContextualReply(
        contactId: String,
        contactName: String,
        incomingMessage: String,
        messageType: MessageType,
        replyIndex: Int
    ): String {
        val text = incomingMessage.lowercase()

        when (messageType) {
            MessageType.PHOTO -> return "Wah fotonya bagus banget! Pengen ke sana juga deh kapan-kapan."
            MessageType.VOICE_NOTE -> return "Sip, pesan suaranya sudah aku dengerin jelas. Setuju banget sama idenya!"
            MessageType.DOCUMENT -> return "Dokumennya sudah aku terima ya, nanti langsung aku baca detailnya."
            MessageType.AUDIO -> return "Audionya jernih banget! Makasih ya sudah dikirimin rekamannya."
            MessageType.LOCATION -> return "Oke siap, titik lokasinya sudah masuk! Aku cek rutenya dulu ya."
            MessageType.TEXT -> Unit
        }

        return when {
            listOf("halo", "hai", "pagi", "siang", "sore", "malam", "assalam").any { text.contains(it) } ->
                "Halo juga! Apa kabar hari ini? Lagi sibuk apa nih?"
            listOf("apa kabar", "gimana", "sehat", "lagi apa").any { text.contains(it) } ->
                "Alhamdulillah baik banget! Ini lagi santai sambil cek chat kamu."
            listOf("makan", "kopi", "ngopi", "lapar", "nasi", "cafe", "minum").any { text.contains(it) } ->
                "Wah kebetulan banget, aku juga lagi pengen ngopi nih! Mau ketemuan jam berapa?"
            listOf("foto", "keren", "bagus", "bromo", "pemandangan", "gunung").any { text.contains(it) } ->
                "Iya kan! Aslinya jauh lebih indah lagi suasananya, sejuk banget."
            listOf("lokasi", "dimana", "di mana", "tempat", "alamat", "kesana", "ke sana").any { text.contains(it) } ->
                "Lokasinya gampang diakses kok, nanti aku share patokan lengkapnya ya."
            listOf("kerja", "meeting", "rapat", "proyek", "dokumen", "file", "tugas").any { text.contains(it) } ->
                "Siap, untuk urusan itu aman kok. Nanti kita bahas bareng biar makin rapi."
            listOf("telepon", "call", "video", "vc", "suara", "vn").any { text.contains(it) } ->
                "Boleh banget, kalau mau telepon langsung pencet ikon telepon di atas aja ya!"
            listOf("oke", "siap", "makasih", "terima kasih", "mantap", "sip", "gas", "yuk").any { text.contains(it) } ->
                "Mantap! Kabarin aja kalau udah jalan atau butuh apa-apa ya."
            else -> {
                val firstName = contactName.substringBefore(" ")
                val pool = when (contactId) {
                    "raka" -> listOf(
                        "Seriusan? Wah ide bagus banget tuh, gas lah kita atur jadwalnya!",
                        "Setuju banget! Nanti kabarin aja kalau udah siap berangkat ya.",
                        "Asik, makin seru nih kalau jadi bareng akhir pekan ini!"
                    )
                    "sinta" -> listOf(
                        "Noted ya! Aku catat dulu biar nanti nggak kelewat pas diskusi.",
                        "Wah keren banget tuh, aku juga kepikiran hal yang sama tadi!",
                        "Sip deh, nanti kita lanjut ngobrol lagi habis makan siang ya."
                    )
                    "budi" -> listOf(
                        "Baik, terima kasih infonya. Nanti aku tindak lanjuti secepatnya.",
                        "Oke jelas banget, lanjutkan aja sesuai rencana awal kita ya.",
                        "Siap, nanti kita sinkronisasi lagi pas jam istirahat."
                    )
                    "dewi" -> listOf(
                        "Haha iya bener banget! Kadang emang butuh waktu santai sebentar.",
                        "Menarik nih, nanti ceritain detailnya pas kita ketemu ya!",
                        "Oke siap, aku tunggu kabarnya sore nanti."
                    )
                    else -> listOf(
                        "Siap $firstName di sini standby! Kabarin aja kalau mau lanjut bahas.",
                        "Mantap, aku ngerti maksudnya. Langsung aja kita eksekusi!",
                        "Oke banget tuh! Nanti aku kabarin update terbarunya ya."
                    )
                }
                pool[replyIndex % pool.size]
            }
        }
    }
}
