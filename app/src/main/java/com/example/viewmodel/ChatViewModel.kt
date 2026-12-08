package com.example.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.FirebaseChatRepository
import com.example.data.SampleChatRepository
import com.example.model.AppScreen
import com.example.model.AttachmentOption
import com.example.model.ChatDoc
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.ChatUiState
import com.example.model.Contact
import com.example.model.DeliveryStatus
import com.example.model.MessageDoc
import com.example.model.MessageSender
import com.example.model.MessageType
import com.example.model.PublicProfile
import com.example.model.StoryDoc
import com.example.model.StoryItem
import com.example.model.VoicePlaybackState
import com.example.ui.theme.AccentBright
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.BubbleSent
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    private val repository: FirebaseChatRepository?,
    private val currentUserId: String,
    private val onBackgroundNotification: (senderName: String, preview: String, id: Int) -> Unit = { _, _, _ -> }
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ChatUiState(
            myUid = currentUserId,
            threads = SampleChatRepository.initialThreads(),
            extraContacts = SampleChatRepository.extraContacts(),
            stories = SampleChatRepository.initialDemoStories()
        )
    )
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var demoThreads: List<ChatThread> = SampleChatRepository.initialThreads()
    private var realChats: List<ChatDoc> = emptyList()
    private var realProfilesById: Map<String, PublicProfile> = emptyMap()
    private val realMessagesByChat: MutableMap<String, List<MessageDoc>> = mutableMapOf()
    private var realStories: List<StoryDoc> = emptyList()
    private val demoStories: MutableList<StoryItem> = SampleChatRepository.initialDemoStories().toMutableList()
    private val viewedStoryIds = mutableSetOf<String>()

    private var activeMessagesJob: Job? = null
    private var typingResetJob: Job? = null
    private var voiceTimerJob: Job? = null
    private var recordTimerJob: Job? = null
    private var callTimerJob: Job? = null
    private val autoReplyJobs = mutableMapOf<String, Job>()
    private val replyCounters = mutableMapOf<String, Int>()
    private val knownLastMessageTimestamps = mutableMapOf<String, Long>()
    private var isAppForeground = true
    private var cameraToggle = false

    init {
        if (repository != null && currentUserId.isNotBlank()) {
            observeFirestoreData()
        }
    }

    fun syncSignedInUser(user: FirebaseUser) {
        if (repository == null) return
        viewModelScope.launch {
            repository.ensureUserProfiles(user)
        }
    }

    fun onAppForegroundChanged(inForeground: Boolean) {
        isAppForeground = inForeground
        if (repository != null && currentUserId.isNotBlank()) {
            viewModelScope.launch {
                repository.setOnlineStatus(currentUserId, inForeground)
            }
        }
    }

    private fun observeFirestoreData() {
        val repo = repository ?: return

        viewModelScope.launch {
            repo.observeMyProfile(currentUserId)
                .catch { /* logged by repository */ }
                .collect { profile ->
                    if (profile != null) {
                        _uiState.update { state ->
                            state.copy(
                                myName = profile.nama.ifBlank { state.myName },
                                myBio = profile.bio.ifBlank { state.myBio },
                                myPhone = profile.nomorHp,
                                myFotoUrl = profile.fotoUrl,
                                notificationsEnabled = profile.notifAktif,
                                darkThemeEnabled = profile.temaGelap,
                                blockedUids = profile.blockedUids.toSet(),
                                archivedChatIds = profile.archivedChatIds.toSet()
                            )
                        }
                    }
                }
        }

        viewModelScope.launch {
            repo.observePublicProfiles(currentUserId)
                .catch { /* logged by repository */ }
                .collect { profiles ->
                    realProfilesById = profiles.associateBy { it.userId }
                    val contacts = profiles.map { it.toContact() }
                    _uiState.update { it.copy(realContacts = contacts) }
                    rebuildMergedThreads()
                }
        }

        viewModelScope.launch {
            repo.observeMyChats(currentUserId)
                .catch { /* logged by repository */ }
                .collect { chats ->
                    realChats = chats
                    checkBackgroundNotifications(chats)
                    rebuildMergedThreads()
                }
        }

        viewModelScope.launch {
            repo.observeStories(currentUserId)
                .catch { /* logged by repository */ }
                .collect { docs ->
                    realStories = docs
                    rebuildStories()
                }
        }
    }

    private fun checkBackgroundNotifications(chats: List<ChatDoc>) {
        val state = _uiState.value
        if (!state.notificationsEnabled) return
        chats.forEach { chat ->
            val msgTime = chat.waktuPesanTerakhir?.toDate()?.time ?: 0L
            val prevTime = knownLastMessageTimestamps[chat.id]
            knownLastMessageTimestamps[chat.id] = msgTime
            if (prevTime != null && msgTime > prevTime &&
                chat.pengirimTerakhir.isNotBlank() &&
                chat.pengirimTerakhir != currentUserId &&
                !isAppForeground
            ) {
                val senderName = if (chat.tipeChat == "group") {
                    chat.namaGrup.ifBlank { "Grup IDChat" }
                } else {
                    realProfilesById[chat.pengirimTerakhir]?.nama ?: "Pesan Baru"
                }
                onBackgroundNotification(
                    senderName,
                    chat.pesanTerakhir.ifBlank { "Mengirim pesan baru" },
                    chat.id.hashCode()
                )
            }
        }
    }

    private fun rebuildMergedThreads() {
        val realMapped = realChats.map { chat ->
            val isGroup = chat.tipeChat == "group"
            val otherUid = chat.anggota.firstOrNull { it != currentUserId }.orEmpty()
            val otherProfile = realProfilesById[otherUid]
            val contact = if (isGroup) {
                val gName = chat.namaGrup.ifBlank { "Grup IDChat" }
                Contact(
                    id = chat.id,
                    name = gName,
                    phoneNumber = "${chat.anggota.size} anggota",
                    bio = "Grup percakapan IDChat",
                    isOnline = false,
                    lastSeenText = "${chat.anggota.size} anggota",
                    fotoUrl = chat.fotoGrup,
                    avatarColorStart = AccentTeal,
                    avatarColorEnd = BubbleSent,
                    initials = initialsFor(gName),
                    isDemo = false
                )
            } else {
                otherProfile?.toContact() ?: Contact(
                    id = otherUid.ifBlank { chat.id },
                    name = "Pengguna IDChat",
                    isOnline = false,
                    lastSeenText = "offline",
                    initials = "ID",
                    isDemo = false
                )
            }

            val docs = realMessagesByChat[chat.id].orEmpty()
            val msgs = docs.map { it.toUiMessage(contact.id) }
            val unread = docs.count { it.pengirim != currentUserId && it.statusKirim != "dibaca" }
            val typingByOther = chat.typingUids.any { it != currentUserId }

            ChatThread(
                chatId = chat.id,
                contact = contact,
                messages = msgs,
                unreadCount = unread,
                isTyping = typingByOther,
                isGroup = isGroup,
                memberIds = chat.anggota,
                adminIds = chat.adminIds,
                lastMessagePreviewOverride = chat.pesanTerakhir.ifBlank { null },
                lastMessageTimeOverride = formatTime(chat.waktuPesanTerakhir),
                sortEpochMs = chat.waktuPesanTerakhir?.toDate()?.time ?: chat.createdAt?.toDate()?.time ?: 0L,
                isDemo = false
            )
        }

        val combined = (realMapped + demoThreads).sortedByDescending { it.sortEpochMs }
        _uiState.update { it.copy(threads = combined) }
    }

    private fun rebuildStories() {
        val realMapped = realStories.map { doc ->
            StoryItem(
                id = doc.id,
                uid = doc.uid,
                authorName = doc.nama,
                authorFoto = doc.fotoProfil,
                isPhoto = doc.jenis == "foto",
                text = doc.teks,
                mediaData = doc.mediaData.ifBlank { null },
                backgroundColor = Color(doc.warnaLatar),
                timeLabel = formatRelativeTime(doc.createdAt),
                isMine = doc.uid == currentUserId,
                isViewed = viewedStoryIds.contains(doc.id)
            )
        }
        val merged = (realMapped + demoStories).map {
            it.copy(isViewed = viewedStoryIds.contains(it.id))
        }
        _uiState.update { it.copy(stories = merged) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleSearchVisibility() {
        _uiState.update { state ->
            val next = !state.isSearchBarVisible
            state.copy(
                isSearchBarVisible = next,
                searchQuery = if (!next) "" else state.searchQuery
            )
        }
    }

    fun setShowArchivedOnly(archived: Boolean) {
        _uiState.update { it.copy(showArchivedOnly = archived) }
    }

    fun openConversationByContact(contactId: String) {
        val existing = _uiState.value.threads.find {
            (!it.isGroup && it.contact.id == contactId) || it.chatId == contactId
        }
        if (existing != null) {
            openConversation(existing.chatId)
            return
        }

        val contact = _uiState.value.findContact(contactId) ?: return
        if (!contact.isDemo && repository != null) {
            viewModelScope.launch {
                val res = repository.getOrCreateDirectChat(contact.id)
                res.onSuccess { chatId ->
                    openConversation(chatId)
                }.onFailure { err ->
                    showBanner(err.localizedMessage ?: "Gagal membuka obrolan.")
                }
            }
        } else {
            val newThread = ChatThread(
                chatId = "demo_${contact.id}",
                contact = contact,
                messages = emptyList(),
                unreadCount = 0,
                sortEpochMs = System.currentTimeMillis(),
                isDemo = true
            )
            demoThreads = listOf(newThread) + demoThreads
            rebuildMergedThreads()
            openConversation(newThread.chatId)
        }
    }

    fun openConversation(chatId: String) {
        val targetThread = _uiState.value.findThread(chatId) ?: return
        if (targetThread.isDemo) {
            demoThreads = demoThreads.map {
                if (it.chatId == targetThread.chatId) it.copy(unreadCount = 0) else it
            }
            rebuildMergedThreads()
        } else if (repository != null && currentUserId.isNotBlank()) {
            startListeningToRealMessages(targetThread.chatId)
        }

        _uiState.update { state ->
            val cleanedStack = state.screenStack.filterNot { it is AppScreen.NewChat || it is AppScreen.CreateGroup }
            val dest = AppScreen.Conversation(targetThread.chatId)
            val nextStack = if (cleanedStack.lastOrNull() == dest) cleanedStack else cleanedStack + dest
            state.copy(
                screenStack = nextStack,
                isAttachmentMenuOpen = false,
                isEmojiPickerOpen = false,
                isInChatSearchOpen = false,
                inChatSearchQuery = "",
                replyingToMessage = null,
                messageInput = ""
            )
        }
    }

    private fun startListeningToRealMessages(chatId: String) {
        val repo = repository ?: return
        activeMessagesJob?.cancel()
        activeMessagesJob = viewModelScope.launch {
            repo.observeMessages(chatId, currentUserId)
                .catch { /* logged by repository */ }
                .collect { docs ->
                    realMessagesByChat[chatId] = docs
                    rebuildMergedThreads()

                    // Automatically mark incoming messages as "dibaca"
                    val unreadIds = docs
                        .filter { it.pengirim != currentUserId && it.statusKirim != "dibaca" }
                        .map { it.id }
                    if (unreadIds.isNotEmpty()) {
                        repo.markMessagesStatus(unreadIds, "dibaca")
                    }
                }
        }
    }

    fun openContactProfile(contactId: String, chatId: String) {
        _uiState.update { state ->
            state.copy(
                screenStack = state.screenStack + AppScreen.ContactProfile(contactId, chatId),
                isAttachmentMenuOpen = false,
                isEmojiPickerOpen = false
            )
        }
    }

    fun openChatFromProfile(chatId: String) {
        _uiState.update { state ->
            val stackWithoutProfile = state.screenStack.filterNot { it is AppScreen.ContactProfile }
            val dest = AppScreen.Conversation(chatId)
            val targetStack = if (stackWithoutProfile.any { it == dest }) stackWithoutProfile else stackWithoutProfile + dest
            state.copy(screenStack = targetStack)
        }
    }

    fun openMediaGallery(chatId: String) {
        _uiState.update { it.copy(screenStack = it.screenStack + AppScreen.MediaGallery(chatId)) }
    }

    fun openNewChat() {
        _uiState.update {
            it.copy(
                screenStack = it.screenStack + AppScreen.NewChat,
                isAttachmentMenuOpen = false,
                isEmojiPickerOpen = false
            )
        }
    }

    fun openCreateGroup() {
        _uiState.update {
            it.copy(
                screenStack = it.screenStack + AppScreen.CreateGroup,
                isAttachmentMenuOpen = false,
                isEmojiPickerOpen = false
            )
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(screenStack = it.screenStack + AppScreen.Settings) }
    }

    fun openStoryViewer(storyId: String) {
        viewedStoryIds.add(storyId)
        rebuildStories()
        _uiState.update { it.copy(screenStack = it.screenStack + AppScreen.StoryViewer(storyId)) }
    }

    fun startCall(contactId: String, isVideo: Boolean) {
        callTimerJob?.cancel()
        _uiState.update { state ->
            state.copy(
                screenStack = state.screenStack + AppScreen.CallSimulation(contactId, isVideo),
                callElapsedSec = 0,
                isCallConnected = false,
                isMuted = false,
                isSpeakerOn = isVideo,
                isVideoEnabled = isVideo,
                isAttachmentMenuOpen = false,
                isEmojiPickerOpen = false
            )
        }
        callTimerJob = viewModelScope.launch {
            delay(1600L)
            _uiState.update { it.copy(isCallConnected = true) }
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(callElapsedSec = it.callElapsedSec + 1) }
            }
        }
    }

    fun toggleMute() {
        _uiState.update { it.copy(isMuted = !it.isMuted) }
    }

    fun toggleSpeaker() {
        _uiState.update { it.copy(isSpeakerOn = !it.isSpeakerOn) }
    }

    fun toggleVideoEnabled() {
        _uiState.update { it.copy(isVideoEnabled = !it.isVideoEnabled) }
    }

    fun endCall() {
        callTimerJob?.cancel()
        callTimerJob = null
        navigateBack()
    }

    fun navigateBack() {
        val current = _uiState.value.currentScreen
        if (current is AppScreen.CallSimulation) {
            callTimerJob?.cancel()
            callTimerJob = null
        }
        if (current is AppScreen.Conversation) {
            stopVoicePlayback()
            activeMessagesJob?.cancel()
            activeMessagesJob = null
            setRealTyping(current.chatId, false)
        }
        _uiState.update { state ->
            val popped = if (state.screenStack.size > 1) {
                state.screenStack.dropLast(1)
            } else {
                listOf(AppScreen.ChatList)
            }
            state.copy(
                screenStack = popped,
                isAttachmentMenuOpen = false,
                isEmojiPickerOpen = false,
                isInChatSearchOpen = false,
                inChatSearchQuery = "",
                replyingToMessage = null,
                selectedMessageForAction = null,
                forwardingMessage = null,
                previewImageRes = null,
                previewImageDataUri = null,
                previewImageCaption = null
            )
        }
    }

    fun updateMessageInput(text: String) {
        _uiState.update { it.copy(messageInput = text) }
        val screen = _uiState.value.currentScreen
        if (screen is AppScreen.Conversation) {
            val thread = _uiState.value.findThread(screen.chatId)
            if (thread != null && !thread.isDemo && repository != null) {
                setRealTyping(thread.chatId, text.isNotBlank())
                typingResetJob?.cancel()
                if (text.isNotBlank()) {
                    typingResetJob = viewModelScope.launch {
                        delay(2500L)
                        setRealTyping(thread.chatId, false)
                    }
                }
            }
        }
    }

    private fun setRealTyping(chatId: String, typing: Boolean) {
        val repo = repository ?: return
        val chat = realChats.find { it.id == chatId } ?: return
        viewModelScope.launch {
            repo.setTyping(chatId, chat.typingUids, typing)
        }
    }

    fun toggleInChatSearch() {
        _uiState.update {
            val next = !it.isInChatSearchOpen
            it.copy(
                isInChatSearchOpen = next,
                inChatSearchQuery = if (!next) "" else it.inChatSearchQuery
            )
        }
    }

    fun updateInChatSearchQuery(query: String) {
        _uiState.update { it.copy(inChatSearchQuery = query) }
    }

    fun toggleAttachmentMenu() {
        _uiState.update {
            it.copy(
                isAttachmentMenuOpen = !it.isAttachmentMenuOpen,
                isEmojiPickerOpen = false
            )
        }
    }

    fun toggleEmojiPicker() {
        _uiState.update {
            it.copy(
                isEmojiPickerOpen = !it.isEmojiPickerOpen,
                isAttachmentMenuOpen = false
            )
        }
    }

    fun appendEmoji(emoji: String) {
        _uiState.update { it.copy(messageInput = it.messageInput + emoji) }
    }

    fun setSelectedMessageForAction(message: ChatMessage?) {
        _uiState.update { it.copy(selectedMessageForAction = message) }
    }

    fun startReply(message: ChatMessage) {
        _uiState.update {
            it.copy(
                replyingToMessage = message,
                selectedMessageForAction = null
            )
        }
    }

    fun cancelReply() {
        _uiState.update { it.copy(replyingToMessage = null) }
    }

    fun startForwarding(message: ChatMessage) {
        _uiState.update {
            it.copy(
                forwardingMessage = message,
                selectedMessageForAction = null
            )
        }
    }

    fun cancelForwarding() {
        _uiState.update { it.copy(forwardingMessage = null) }
    }

    fun forwardMessageTo(targetChatId: String) {
        val msg = _uiState.value.forwardingMessage ?: return
        _uiState.update { it.copy(forwardingMessage = null) }
        val thread = _uiState.value.findThread(targetChatId) ?: return
        dispatchMessage(
            thread = thread,
            type = msg.type,
            text = msg.text,
            imageRes = msg.imageRes,
            mediaData = msg.mediaData,
            voiceDurationSec = msg.voiceDurationSec,
            attachmentTitle = msg.attachmentTitle,
            attachmentSubtitle = msg.attachmentSubtitle,
            clearInput = false
        )
        showBanner("Pesan diteruskan ke ${thread.contact.name}")
    }

    fun toggleReaction(chatId: String, message: ChatMessage, emoji: String) {
        _uiState.update { it.copy(selectedMessageForAction = null) }
        val thread = _uiState.value.findThread(chatId) ?: return
        if (thread.isDemo || repository == null) {
            val uidKey = currentUserId.ifBlank { "me" }
            val nextReactions = message.reactions.toMutableMap()
            if (nextReactions[uidKey] == emoji) nextReactions.remove(uidKey) else nextReactions[uidKey] = emoji
            demoThreads = demoThreads.map { item ->
                if (item.chatId == thread.chatId) {
                    item.copy(
                        messages = item.messages.map { m ->
                            if (m.id == message.id) m.copy(reactions = nextReactions) else m
                        }
                    )
                } else item
            }
            rebuildMergedThreads()
        } else {
            viewModelScope.launch {
                repository.toggleReaction(message.id, message.reactions, emoji)
            }
        }
    }

    fun deleteMessage(chatId: String, message: ChatMessage) {
        _uiState.update { it.copy(selectedMessageForAction = null) }
        val thread = _uiState.value.findThread(chatId) ?: return
        if (thread.isDemo || repository == null) {
            demoThreads = demoThreads.map { item ->
                if (item.chatId == thread.chatId) {
                    item.copy(
                        messages = item.messages.map { m ->
                            if (m.id == message.id) {
                                m.copy(
                                    isDeleted = true,
                                    text = "Pesan ini telah dihapus",
                                    imageRes = null,
                                    mediaData = null
                                )
                            } else m
                        }
                    )
                } else item
            }
            rebuildMergedThreads()
        } else {
            viewModelScope.launch {
                repository.softDeleteMessage(message.id)
            }
        }
    }

    fun openImagePreview(imageRes: Int?, dataUri: String?, caption: String?) {
        _uiState.update {
            it.copy(
                previewImageRes = imageRes,
                previewImageDataUri = dataUri,
                previewImageCaption = caption
            )
        }
    }

    fun dismissImagePreview() {
        _uiState.update {
            it.copy(
                previewImageRes = null,
                previewImageDataUri = null,
                previewImageCaption = null
            )
        }
    }

    fun setShowMyProfileSheet(show: Boolean) {
        _uiState.update { it.copy(showMyProfileSheet = show) }
    }

    fun setShowCreateStorySheet(show: Boolean) {
        _uiState.update { it.copy(showCreateStorySheet = show) }
    }

    fun clearBanner() {
        _uiState.update { it.copy(bannerMessage = null) }
    }

    private fun showBanner(msg: String) {
        _uiState.update { it.copy(bannerMessage = msg) }
    }

    fun sendTextMessage(chatId: String) {
        val trimmed = _uiState.value.messageInput.trim()
        if (trimmed.isEmpty()) return
        val thread = _uiState.value.findThread(chatId) ?: return
        if (_uiState.value.blockedUids.contains(thread.contact.id)) {
            showBanner("Kontak ini sedang diblokir. Buka blokir di Info Kontak untuk mengirim pesan.")
            return
        }
        dispatchMessage(
            thread = thread,
            type = MessageType.TEXT,
            text = trimmed,
            clearInput = true
        )
    }

    fun sendRealPhotoDataUri(chatId: String, dataUri: String, caption: String = "Foto") {
        val thread = _uiState.value.findThread(chatId) ?: return
        dispatchMessage(
            thread = thread,
            type = MessageType.PHOTO,
            text = caption,
            mediaData = dataUri,
            clearInput = false
        )
    }

    fun sendRecordedVoiceNote(chatId: String, audioDataUri: String?, durationSec: Int) {
        val thread = _uiState.value.findThread(chatId) ?: return
        dispatchMessage(
            thread = thread,
            type = MessageType.VOICE_NOTE,
            text = "Pesan suara",
            mediaData = audioDataUri,
            voiceDurationSec = durationSec.coerceAtLeast(1),
            clearInput = false
        )
    }

    fun startRecordingTicker() {
        recordTimerJob?.cancel()
        _uiState.update { it.copy(isRecordingVoice = true, recordingElapsedSec = 0) }
        recordTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { it.copy(recordingElapsedSec = it.recordingElapsedSec + 1) }
            }
        }
    }

    fun stopRecordingTicker() {
        recordTimerJob?.cancel()
        recordTimerJob = null
        _uiState.update { it.copy(isRecordingVoice = false, recordingElapsedSec = 0) }
    }

    fun sendCameraSample(chatId: String) {
        val thread = _uiState.value.findThread(chatId) ?: return
        cameraToggle = !cameraToggle
        val imageRes = if (cameraToggle) R.drawable.img_chat_bromo_1796727375221 else R.drawable.img_chat_kuliner_1796727376695
        val caption = if (cameraToggle) "Baru foto pemandangan barusan!" else "Lagi makan enak nih!"
        dispatchMessage(
            thread = thread,
            type = MessageType.PHOTO,
            text = caption,
            imageRes = imageRes,
            clearInput = false
        )
    }

    fun sendAttachment(chatId: String, option: AttachmentOption) {
        val thread = _uiState.value.findThread(chatId) ?: return
        when (option) {
            AttachmentOption.DOKUMEN -> dispatchMessage(
                thread = thread,
                type = MessageType.DOCUMENT,
                text = "Dokumen terlampir",
                attachmentTitle = "Rencana_Perjalanan_2026.pdf",
                attachmentSubtitle = "1.4 MB • Dokumen PDF",
                clearInput = false
            )
            AttachmentOption.KAMERA -> dispatchMessage(
                thread = thread,
                type = MessageType.PHOTO,
                text = "Hasil jepretan kamera pagi ini!",
                imageRes = R.drawable.img_chat_bromo_1796727375221,
                clearInput = false
            )
            AttachmentOption.GALERI -> dispatchMessage(
                thread = thread,
                type = MessageType.PHOTO,
                text = "Foto kuliner favorit dari galeri.",
                imageRes = R.drawable.img_chat_kuliner_1796727376695,
                clearInput = false
            )
            AttachmentOption.AUDIO -> dispatchMessage(
                thread = thread,
                type = MessageType.AUDIO,
                text = "Rekaman audio",
                voiceDurationSec = 42,
                attachmentTitle = "Catatan_Suara_Santai.m4a",
                attachmentSubtitle = "0:42 • Audio",
                clearInput = false
            )
            AttachmentOption.LOKASI -> dispatchMessage(
                thread = thread,
                type = MessageType.LOCATION,
                text = "Lokasi terkini dibagikan",
                attachmentTitle = "Senayan Park, Jakarta Pusat",
                attachmentSubtitle = "Jl. Gerbang Pemuda No. 3 • Lokasi saat ini",
                clearInput = false
            )
        }
    }

    private fun dispatchMessage(
        thread: ChatThread,
        type: MessageType,
        text: String,
        imageRes: Int? = null,
        mediaData: String? = null,
        voiceDurationSec: Int = 42,
        attachmentTitle: String? = null,
        attachmentSubtitle: String? = null,
        clearInput: Boolean
    ) {
        val replyMsg = _uiState.value.replyingToMessage
        val replyPreview = replyMsg?.let {
            val who = if (it.sender == MessageSender.ME) "Anda" else it.senderName.ifBlank { thread.contact.name }
            "$who: ${it.text.ifBlank { "Media" }}".take(120)
        }

        if (thread.isDemo || repository == null) {
            val msg = ChatMessage(
                id = "msg_${System.currentTimeMillis()}",
                contactId = thread.contact.id,
                sender = MessageSender.ME,
                senderName = _uiState.value.myName,
                type = type,
                text = text,
                timestamp = currentTimestamp(),
                dateGroup = "Hari ini",
                deliveryStatus = DeliveryStatus.DIBACA,
                imageRes = imageRes,
                mediaData = mediaData,
                voiceDurationSec = voiceDurationSec,
                attachmentTitle = attachmentTitle,
                attachmentSubtitle = attachmentSubtitle,
                replyToId = replyMsg?.id,
                replyPreview = replyPreview
            )
            demoThreads = demoThreads.map { item ->
                if (item.chatId == thread.chatId) {
                    item.copy(
                        messages = item.messages + msg,
                        sortEpochMs = System.currentTimeMillis()
                    )
                } else item
            }
            rebuildMergedThreads()
            _uiState.update {
                it.copy(
                    messageInput = if (clearInput) "" else it.messageInput,
                    replyingToMessage = null,
                    isAttachmentMenuOpen = false,
                    isEmojiPickerOpen = false
                )
            }
            if (!thread.isGroup) {
                scheduleDemoAutoReply(thread.chatId, thread.contact.id, text, type)
            }
        } else {
            _uiState.update {
                it.copy(
                    messageInput = if (clearInput) "" else it.messageInput,
                    replyingToMessage = null,
                    isAttachmentMenuOpen = false,
                    isEmojiPickerOpen = false
                )
            }
            val jenisStr = when (type) {
                MessageType.TEXT -> "teks"
                MessageType.PHOTO -> "foto"
                MessageType.VOICE_NOTE, MessageType.AUDIO -> "voice"
                MessageType.DOCUMENT -> "dokumen"
                MessageType.LOCATION -> "lokasi"
            }
            viewModelScope.launch {
                setRealTyping(thread.chatId, false)
                val res = repository.sendMessage(
                    chatId = thread.chatId,
                    members = thread.memberIds,
                    senderName = _uiState.value.myName,
                    jenis = jenisStr,
                    teks = text,
                    mediaData = mediaData,
                    durasiDetik = if (type == MessageType.VOICE_NOTE || type == MessageType.AUDIO) voiceDurationSec else null,
                    attachmentTitle = attachmentTitle,
                    attachmentSubtitle = attachmentSubtitle,
                    replyToId = replyMsg?.id,
                    replyPreview = replyPreview
                )
                res.onFailure { err ->
                    showBanner(err.localizedMessage ?: "Gagal mengirim pesan.")
                }
            }
        }
    }

    private fun scheduleDemoAutoReply(
        chatId: String,
        contactId: String,
        triggerText: String,
        messageType: MessageType
    ) {
        autoReplyJobs[chatId]?.cancel()
        autoReplyJobs[chatId] = viewModelScope.launch {
            delay(200L)
            demoThreads = demoThreads.map {
                if (it.chatId == chatId) it.copy(isTyping = true) else it
            }
            rebuildMergedThreads()

            delay(800L)

            val currentThread = demoThreads.find { it.chatId == chatId } ?: return@launch
            val count = replyCounters[chatId] ?: 0
            replyCounters[chatId] = count + 1
            val replyText = SampleChatRepository.generateContextualReply(
                contactId = contactId,
                contactName = currentThread.contact.name,
                incomingMessage = triggerText,
                messageType = messageType,
                replyIndex = count
            )
            val replyMessage = ChatMessage(
                id = "reply_${System.currentTimeMillis()}",
                contactId = contactId,
                sender = MessageSender.THEM,
                senderName = currentThread.contact.name,
                type = MessageType.TEXT,
                text = replyText,
                timestamp = currentTimestamp(),
                dateGroup = "Hari ini"
            )
            val isViewing = _uiState.value.currentScreen == AppScreen.Conversation(chatId)
            demoThreads = demoThreads.map {
                if (it.chatId == chatId) {
                    it.copy(
                        isTyping = false,
                        unreadCount = if (isViewing) 0 else it.unreadCount + 1,
                        messages = it.messages + replyMessage,
                        sortEpochMs = System.currentTimeMillis()
                    )
                } else it
            }
            rebuildMergedThreads()
        }
    }

    fun createGroup(groupName: String, selectedContactIds: List<String>) {
        val cleanName = groupName.trim()
        if (cleanName.isBlank() || selectedContactIds.isEmpty()) {
            showBanner("Isi nama grup dan pilih minimal 1 anggota.")
            return
        }
        val selectedContacts = selectedContactIds.mapNotNull { _uiState.value.findContact(it) }
        val allReal = selectedContacts.all { !it.isDemo } && repository != null && currentUserId.isNotBlank()
        if (allReal && repository != null) {
            viewModelScope.launch {
                val res = repository.createGroupChat(cleanName, selectedContactIds)
                res.onSuccess { newChatId ->
                    openConversation(newChatId)
                }.onFailure { err ->
                    showBanner(err.localizedMessage ?: "Gagal membuat grup.")
                }
            }
        } else {
            val groupId = "demo_group_${System.currentTimeMillis()}"
            val groupContact = Contact(
                id = groupId,
                name = cleanName,
                phoneNumber = "${selectedContactIds.size + 1} anggota",
                bio = "Anggota: Kamu, ${selectedContacts.joinToString(", ") { it.name.substringBefore(" ") }}",
                isOnline = true,
                lastSeenText = "${selectedContactIds.size + 1} anggota",
                avatarColorStart = AccentTeal,
                avatarColorEnd = BubbleSent,
                initials = initialsFor(cleanName),
                isDemo = true
            )
            val welcome = ChatMessage(
                id = "grp_init_${System.currentTimeMillis()}",
                contactId = groupId,
                sender = MessageSender.THEM,
                senderName = selectedContacts.firstOrNull()?.name ?: "Anggota",
                text = "Halo semuanya! Grup \"$cleanName\" sudah siap dipakai ngobrol.",
                timestamp = currentTimestamp(),
                dateGroup = "Hari ini"
            )
            val groupThread = ChatThread(
                chatId = groupId,
                contact = groupContact,
                messages = listOf(welcome),
                isGroup = true,
                memberIds = listOf(currentUserId.ifBlank { "me" }) + selectedContactIds,
                adminIds = listOf(currentUserId.ifBlank { "me" }),
                sortEpochMs = System.currentTimeMillis(),
                isDemo = true
            )
            demoThreads = listOf(groupThread) + demoThreads
            rebuildMergedThreads()
            openConversation(groupId)
        }
    }

    fun postTextStory(text: String, backgroundColor: Color) {
        val clean = text.trim()
        if (clean.isBlank()) return
        if (repository != null && currentUserId.isNotBlank()) {
            val audience = _uiState.value.realContacts.map { it.id }
            viewModelScope.launch {
                repository.postStory(
                    nama = _uiState.value.myName,
                    fotoProfil = _uiState.value.myFotoUrl,
                    contactUids = audience,
                    jenis = "teks",
                    teks = clean,
                    warnaLatar = backgroundColor.toArgb().toLong()
                )
            }
        }
        demoStories.add(
            0,
            StoryItem(
                id = "my_story_${System.currentTimeMillis()}",
                uid = currentUserId.ifBlank { "me" },
                authorName = "Status Saya",
                authorFoto = _uiState.value.myFotoUrl,
                isPhoto = false,
                text = clean,
                backgroundColor = backgroundColor,
                timeLabel = "Baru saja",
                isMine = true
            )
        )
        rebuildStories()
        _uiState.update { it.copy(showCreateStorySheet = false) }
    }

    fun postPhotoStory(dataUri: String, caption: String) {
        if (repository != null && currentUserId.isNotBlank()) {
            val audience = _uiState.value.realContacts.map { it.id }
            viewModelScope.launch {
                repository.postStory(
                    nama = _uiState.value.myName,
                    fotoProfil = _uiState.value.myFotoUrl,
                    contactUids = audience,
                    jenis = "foto",
                    teks = caption.trim(),
                    mediaData = dataUri
                )
            }
        }
        demoStories.add(
            0,
            StoryItem(
                id = "my_story_${System.currentTimeMillis()}",
                uid = currentUserId.ifBlank { "me" },
                authorName = "Status Saya",
                authorFoto = _uiState.value.myFotoUrl,
                isPhoto = true,
                text = caption.trim(),
                mediaData = dataUri,
                timeLabel = "Baru saja",
                isMine = true
            )
        )
        rebuildStories()
        _uiState.update { it.copy(showCreateStorySheet = false) }
    }

    fun toggleBlockUser(targetUid: String) {
        val current = _uiState.value.blockedUids.toMutableSet()
        val nowBlocked = if (current.contains(targetUid)) {
            current.remove(targetUid)
            false
        } else {
            current.add(targetUid)
            true
        }
        _uiState.update { it.copy(blockedUids = current) }
        showBanner(if (nowBlocked) "Kontak diblokir" else "Blokir kontak dibuka")
        if (repository != null && currentUserId.isNotBlank()) {
            viewModelScope.launch {
                repository.updateBlockedUids(current.toList())
            }
        }
    }

    fun toggleArchiveChat(chatId: String) {
        val current = _uiState.value.archivedChatIds.toMutableSet()
        val archivedNow = if (current.contains(chatId)) {
            current.remove(chatId)
            false
        } else {
            current.add(chatId)
            true
        }
        _uiState.update { it.copy(archivedChatIds = current) }
        showBanner(if (archivedNow) "Chat diarsipkan" else "Chat dikeluarkan dari arsip")
        if (repository != null && currentUserId.isNotBlank()) {
            viewModelScope.launch {
                repository.updateArchivedChatIds(current.toList())
            }
        }
    }

    fun updateMyProfile(nama: String, bio: String, nomorHp: String, fotoUrl: String) {
        val cleanName = nama.trim().ifBlank { _uiState.value.myName }
        _uiState.update {
            it.copy(
                myName = cleanName,
                myBio = bio.trim(),
                myPhone = nomorHp.trim(),
                myFotoUrl = fotoUrl
            )
        }
        if (repository != null && currentUserId.isNotBlank()) {
            viewModelScope.launch {
                repository.updateMyProfile(cleanName, bio, nomorHp, fotoUrl)
                showBanner("Profil berhasil diperbarui")
            }
        } else {
            showBanner("Profil diperbarui")
        }
    }

    fun updatePreferences(notifAktif: Boolean, temaGelap: Boolean) {
        _uiState.update {
            it.copy(
                notificationsEnabled = notifAktif,
                darkThemeEnabled = temaGelap
            )
        }
        if (repository != null && currentUserId.isNotBlank()) {
            viewModelScope.launch {
                repository.updatePreferences(notifAktif, temaGelap)
            }
        }
    }

    fun toggleVoicePlayback(
        messageId: String,
        totalDurationSec: Int,
        onPlayRealAudio: (String) -> Unit = {},
        onStopRealAudio: () -> Unit = {}
    ) {
        val current = _uiState.value.voicePlayback
        if (current.playingMessageId == messageId && current.isPlaying) {
            voiceTimerJob?.cancel()
            onStopRealAudio()
            _uiState.update { it.copy(voicePlayback = current.copy(isPlaying = false)) }
            return
        }

        val targetMsg = _uiState.value.threads.flatMap { it.messages }.find { it.id == messageId }
        val startSec = if (current.playingMessageId == messageId && current.elapsedSec < totalDurationSec) {
            current.elapsedSec
        } else {
            0
        }

        voiceTimerJob?.cancel()
        onStopRealAudio()
        if (!targetMsg?.mediaData.isNullOrBlank() && targetMsg?.mediaData?.startsWith("data:audio") == true) {
            onPlayRealAudio(targetMsg.mediaData)
        }

        _uiState.update {
            it.copy(
                voicePlayback = VoicePlaybackState(
                    playingMessageId = messageId,
                    elapsedSec = startSec,
                    isPlaying = true
                )
            )
        }

        voiceTimerJob = viewModelScope.launch {
            var elapsed = startSec
            while (elapsed < totalDurationSec) {
                delay(1000L)
                elapsed += 1
                _uiState.update { state ->
                    if (state.voicePlayback.playingMessageId == messageId && state.voicePlayback.isPlaying) {
                        state.copy(voicePlayback = state.voicePlayback.copy(elapsedSec = elapsed))
                    } else state
                }
            }
            delay(250L)
            onStopRealAudio()
            _uiState.update { it.copy(voicePlayback = VoicePlaybackState()) }
        }
    }

    fun stopVoicePlayback() {
        voiceTimerJob?.cancel()
        voiceTimerJob = null
        _uiState.update { it.copy(voicePlayback = VoicePlaybackState()) }
    }

    private fun PublicProfile.toContact(): Contact {
        val lastSeen = if (statusOnline) {
            "online"
        } else {
            terakhirDilihat?.let { "terakhir dilihat jam ${formatTime(it)}" } ?: "offline"
        }
        return Contact(
            id = userId,
            name = nama.ifBlank { "Pengguna IDChat" },
            phoneNumber = nomorHp,
            bio = bio.ifBlank { "Tersedia di IDChat" },
            isOnline = statusOnline,
            lastSeenText = lastSeen,
            fotoUrl = fotoUrl,
            avatarColorStart = AccentTeal,
            avatarColorEnd = BubbleSent,
            initials = initialsFor(nama),
            isDemo = false
        )
    }

    private fun MessageDoc.toUiMessage(contactId: String): ChatMessage {
        val sender = if (pengirim == currentUserId) MessageSender.ME else MessageSender.THEM
        val type = when (jenis) {
            "foto" -> MessageType.PHOTO
            "voice" -> MessageType.VOICE_NOTE
            "dokumen" -> MessageType.DOCUMENT
            "lokasi" -> MessageType.LOCATION
            else -> MessageType.TEXT
        }
        val status = when (statusKirim) {
            "dibaca" -> DeliveryStatus.DIBACA
            "diterima" -> DeliveryStatus.DITERIMA
            else -> DeliveryStatus.TERKIRIM
        }
        return ChatMessage(
            id = id,
            contactId = contactId,
            sender = sender,
            senderName = namaPengirim,
            type = type,
            text = teks,
            timestamp = formatTime(waktu),
            dateGroup = formatDateGroup(waktu),
            isRead = status == DeliveryStatus.DIBACA,
            deliveryStatus = status,
            mediaData = mediaData.ifBlank { null },
            voiceDurationSec = durasiDetik.toInt().coerceAtLeast(1),
            attachmentTitle = attachmentTitle.ifBlank { null },
            attachmentSubtitle = attachmentSubtitle.ifBlank { null },
            reactions = reaksi,
            replyToId = replyToId.ifBlank { null },
            replyPreview = replyPreview.ifBlank { null },
            isDeleted = dihapus
        )
    }

    private fun initialsFor(name: String): String {
        val parts = name.trim().split(" ").filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "ID"
        }
    }

    private fun formatTime(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: return currentTimestamp()
        return SimpleDateFormat("HH.mm", Locale.getDefault()).format(date)
    }

    private fun formatDateGroup(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: return "Hari ini"
        val msgCal = Calendar.getInstance().apply { time = date }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return when {
            msgCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                msgCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "Hari ini"
            msgCal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                msgCal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "Kemarin"
            else -> SimpleDateFormat("d MMM yyyy", Locale("id", "ID")).format(date)
        }
    }

    private fun formatRelativeTime(timestamp: Timestamp?): String {
        val date = timestamp?.toDate() ?: return "Baru saja"
        val diffMin = ((System.currentTimeMillis() - date.time) / 60_000L).coerceAtLeast(0L)
        return when {
            diffMin < 1L -> "Baru saja"
            diffMin < 60L -> "$diffMin menit lalu"
            else -> "${diffMin / 60L} jam lalu"
        }
    }

    private fun currentTimestamp(): String =
        SimpleDateFormat("HH.mm", Locale.getDefault()).format(Date())
}
