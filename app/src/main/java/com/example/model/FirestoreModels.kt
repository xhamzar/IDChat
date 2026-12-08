package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserPrivate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nama: String = "",
    val fotoUrl: String = "",
    val nomorHp: String = "",
    val bio: String = "Tersedia di IDChat",
    val statusOnline: Boolean = true,
    val notifAktif: Boolean = true,
    val temaGelap: Boolean = true,
    val blockedUids: List<String> = emptyList(),
    val archivedChatIds: List<String> = emptyList(),
    @ServerTimestamp val terakhirDilihat: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nama: String = "",
    val fotoUrl: String = "",
    val nomorHp: String = "",
    val bio: String = "Tersedia di IDChat",
    val statusOnline: Boolean = false,
    @ServerTimestamp val terakhirDilihat: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatDoc(
    @DocumentId val id: String = "",
    val anggota: List<String> = emptyList(),
    val tipeChat: String = "direct",
    val namaGrup: String = "",
    val fotoGrup: String = "",
    val adminIds: List<String> = emptyList(),
    val pesanTerakhir: String = "",
    val jenisPesanTerakhir: String = "",
    val pengirimTerakhir: String = "",
    val typingUids: List<String> = emptyList(),
    @ServerTimestamp val waktuPesanTerakhir: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MessageDoc(
    @DocumentId val id: String = "",
    val chatId: String = "",
    val anggota: List<String> = emptyList(),
    val pengirim: String = "",
    val namaPengirim: String = "",
    val teks: String = "",
    val jenis: String = "teks",
    val mediaData: String = "",
    val durasiDetik: Long = 0L,
    val attachmentTitle: String = "",
    val attachmentSubtitle: String = "",
    val statusKirim: String = "terkirim",
    val reaksi: Map<String, String> = emptyMap(),
    val replyToId: String = "",
    val replyPreview: String = "",
    val dihapus: Boolean = false,
    @ServerTimestamp val waktu: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StoryDoc(
    @DocumentId val id: String = "",
    val uid: String = "",
    val nama: String = "",
    val fotoProfil: String = "",
    val audienceUids: List<String> = emptyList(),
    val jenis: String = "teks",
    val teks: String = "",
    val mediaData: String = "",
    val warnaLatar: Long = 0xFF005C4B,
    @ServerTimestamp val createdAt: Timestamp? = null,
    val expiresAt: Timestamp? = null
)
