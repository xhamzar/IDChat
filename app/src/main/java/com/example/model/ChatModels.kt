package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.AccentBright
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.BubbleSent

enum class MessageSender {
    ME,
    THEM
}

enum class MessageType {
    TEXT,
    PHOTO,
    VOICE_NOTE,
    DOCUMENT,
    AUDIO,
    LOCATION
}

enum class DeliveryStatus {
    TERKIRIM,
    DITERIMA,
    DIBACA
}

enum class AttachmentOption {
    DOKUMEN,
    KAMERA,
    GALERI,
    AUDIO,
    LOKASI
}

data class Contact(
    val id: String,
    val name: String,
    val phoneNumber: String = "",
    val bio: String = "Tersedia di IDChat",
    val isOnline: Boolean = false,
    val lastSeenText: String = "",
    val fotoUrl: String = "",
    val avatarColorStart: Color = AccentTeal,
    val avatarColorEnd: Color = BubbleSent,
    val initials: String = "ID",
    val isDemo: Boolean = false
)

data class ChatMessage(
    val id: String,
    val contactId: String,
    val sender: MessageSender,
    val senderName: String = "",
    val type: MessageType = MessageType.TEXT,
    val text: String = "",
    val timestamp: String = "",
    val dateGroup: String = "Hari ini",
    val isRead: Boolean = true,
    val deliveryStatus: DeliveryStatus = DeliveryStatus.DIBACA,
    @DrawableRes val imageRes: Int? = null,
    val mediaData: String? = null,
    val voiceDurationSec: Int = 42,
    val attachmentTitle: String? = null,
    val attachmentSubtitle: String? = null,
    val reactions: Map<String, String> = emptyMap(),
    val replyToId: String? = null,
    val replyPreview: String? = null,
    val isDeleted: Boolean = false
)

data class ChatThread(
    val chatId: String = "",
    val contact: Contact,
    val messages: List<ChatMessage>,
    val unreadCount: Int = 0,
    val isTyping: Boolean = false,
    val isGroup: Boolean = false,
    val memberIds: List<String> = emptyList(),
    val adminIds: List<String> = emptyList(),
    val lastMessagePreviewOverride: String? = null,
    val lastMessageTimeOverride: String? = null,
    val sortEpochMs: Long = 0L,
    val isDemo: Boolean = false
) {
    val lastMessage: ChatMessage?
        get() = messages.lastOrNull()
}

data class StoryItem(
    val id: String,
    val uid: String,
    val authorName: String,
    val authorFoto: String = "",
    val isPhoto: Boolean = false,
    val text: String = "",
    val mediaData: String? = null,
    @DrawableRes val imageRes: Int? = null,
    val backgroundColor: Color = BubbleSent,
    val timeLabel: String = "Baru saja",
    val isMine: Boolean = false,
    val isViewed: Boolean = false
)

sealed interface AppScreen {
    data object ChatList : AppScreen
    data class Conversation(val chatId: String) : AppScreen
    data class ContactProfile(val contactId: String, val chatId: String) : AppScreen
    data object NewChat : AppScreen
    data object CreateGroup : AppScreen
    data class MediaGallery(val chatId: String) : AppScreen
    data object Settings : AppScreen
    data class StoryViewer(val storyId: String) : AppScreen
    data class CallSimulation(val contactId: String, val isVideo: Boolean) : AppScreen
}

data class VoicePlaybackState(
    val playingMessageId: String? = null,
    val elapsedSec: Int = 0,
    val isPlaying: Boolean = false
)

data class ChatUiState(
    val myUid: String = "",
    val myName: String = "Pengguna IDChat",
    val myBio: String = "Tersedia di IDChat",
    val myPhone: String = "",
    val myFotoUrl: String = "",
    val notificationsEnabled: Boolean = true,
    val darkThemeEnabled: Boolean = true,
    val blockedUids: Set<String> = emptySet(),
    val archivedChatIds: Set<String> = emptySet(),
    val showArchivedOnly: Boolean = false,
    val threads: List<ChatThread> = emptyList(),
    val extraContacts: List<Contact> = emptyList(),
    val realContacts: List<Contact> = emptyList(),
    val stories: List<StoryItem> = emptyList(),
    val searchQuery: String = "",
    val isSearchBarVisible: Boolean = true,
    val inChatSearchQuery: String = "",
    val isInChatSearchOpen: Boolean = false,
    val messageInput: String = "",
    val replyingToMessage: ChatMessage? = null,
    val forwardingMessage: ChatMessage? = null,
    val selectedMessageForAction: ChatMessage? = null,
    val isAttachmentMenuOpen: Boolean = false,
    val isEmojiPickerOpen: Boolean = false,
    val isRecordingVoice: Boolean = false,
    val recordingElapsedSec: Int = 0,
    val previewImageRes: Int? = null,
    val previewImageDataUri: String? = null,
    val previewImageCaption: String? = null,
    val showMyProfileSheet: Boolean = false,
    val showCreateStorySheet: Boolean = false,
    val screenStack: List<AppScreen> = listOf(AppScreen.ChatList),
    val voicePlayback: VoicePlaybackState = VoicePlaybackState(),
    val callElapsedSec: Int = 0,
    val isCallConnected: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isVideoEnabled: Boolean = true,
    val bannerMessage: String? = null
) {
    val currentScreen: AppScreen
        get() = screenStack.lastOrNull() ?: AppScreen.ChatList

    val filteredThreads: List<ChatThread>
        get() {
            val base = threads.filter { thread ->
                val archived = archivedChatIds.contains(thread.chatId)
                if (showArchivedOnly) archived else !archived
            }
            val query = searchQuery.trim()
            if (query.isEmpty()) return base
            return base.filter { it.contact.name.contains(query, ignoreCase = true) }
        }

    val archivedCount: Int
        get() = threads.count { archivedChatIds.contains(it.chatId) }

    val allContacts: List<Contact>
        get() = (realContacts + threads.filter { !it.isGroup }.map { it.contact } + extraContacts)
            .distinctBy { it.id }

    fun findThread(chatId: String): ChatThread? =
        threads.find { it.chatId == chatId || it.contact.id == chatId }

    fun findContact(contactId: String): Contact? =
        allContacts.find { it.id == contactId }

    fun findStory(storyId: String): StoryItem? =
        stories.find { it.id == storyId }
}

val DefaultPaletteAccent = AccentBright
val DefaultPaletteTeal = AccentTeal
