package com.example.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AttachFile
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EmojiEmotions
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.R
import com.example.media.MediaUtils
import com.example.media.VoiceAudioController
import com.example.model.AttachmentOption
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.ChatUiState
import com.example.model.MessageSender
import com.example.model.MessageType
import com.example.ui.components.ChatPhotoContent
import com.example.ui.components.ContactAvatar
import com.example.ui.components.DeliveryStatusIcon
import com.example.ui.components.IDChatTopBar
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalIDChatColors
import kotlin.math.sin

private val quickEmojis = listOf(
    "😀", "😂", "😍", "🙏", "👍", "🔥", "🎉", "❤️",
    "😎", "🤔", "🥳", "☕", "🍛", "📸", "⛰️", "✅"
)

private val reactionPalette = listOf("👍", "❤️", "😂", "😮", "😢", "🙏")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    thread: ChatThread,
    state: ChatUiState,
    onBack: () -> Unit,
    onContactHeaderClick: (String, String) -> Unit,
    onVideoCallClick: (String) -> Unit,
    onVoiceCallClick: (String) -> Unit,
    onToggleInChatSearch: () -> Unit,
    onInChatSearchQueryChange: (String) -> Unit,
    onInputChange: (String) -> Unit,
    onSendText: (String) -> Unit,
    onSendRealPhotoDataUri: (String, String, String) -> Unit,
    onSendCameraFallback: (String) -> Unit,
    onSendRecordedVoiceNote: (String, String?, Int) -> Unit,
    onStartRecordingTicker: () -> Unit,
    onStopRecordingTicker: () -> Unit,
    onToggleAttachmentMenu: () -> Unit,
    onAttachmentSelect: (String, AttachmentOption) -> Unit,
    onToggleEmojiPicker: () -> Unit,
    onEmojiSelect: (String) -> Unit,
    onVoicePlayPause: (String, Int, (String) -> Unit, () -> Unit) -> Unit,
    onImageClick: (Int?, String?, String?) -> Unit,
    onDismissImagePreview: () -> Unit,
    onSelectMessageForAction: (ChatMessage?) -> Unit,
    onStartReply: (ChatMessage) -> Unit,
    onCancelReply: () -> Unit,
    onStartForward: (ChatMessage) -> Unit,
    onCancelForward: () -> Unit,
    onForwardToChat: (String) -> Unit,
    onToggleReaction: (String, ChatMessage, String) -> Unit,
    onDeleteMessage: (String, ChatMessage) -> Unit
) {
    val colors = LocalIDChatColors.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val listState = rememberLazyListState()
    val audioController = remember(context) { VoiceAudioController(context) }

    DisposableEffect(Unit) {
        onDispose {
            audioController.stopPlayback()
            audioController.stopRecording()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = MediaUtils.compressImageUriToDataUri(context, uri)
            if (encoded != null) {
                onSendRealPhotoDataUri(thread.chatId, encoded, "Foto dari galeri")
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            val encoded = MediaUtils.compressBitmapToDataUri(bitmap)
            if (encoded != null) {
                onSendRealPhotoDataUri(thread.chatId, encoded, "Hasil jepretan kamera")
            }
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val started = audioController.startRecording()
            if (started) {
                onStartRecordingTicker()
            } else {
                onAttachmentSelect(thread.chatId, AttachmentOption.AUDIO)
            }
        } else {
            onAttachmentSelect(thread.chatId, AttachmentOption.AUDIO)
        }
    }

    val displayedMessages = remember(thread.messages, state.inChatSearchQuery) {
        val q = state.inChatSearchQuery.trim()
        if (q.isEmpty()) thread.messages
        else thread.messages.filter {
            it.text.contains(q, ignoreCase = true) ||
                it.attachmentTitle.orEmpty().contains(q, ignoreCase = true) ||
                it.senderName.contains(q, ignoreCase = true)
        }
    }

    BackHandler {
        when {
            state.previewImageRes != null || !state.previewImageDataUri.isNullOrBlank() -> onDismissImagePreview()
            state.selectedMessageForAction != null -> onSelectMessageForAction(null)
            state.forwardingMessage != null -> onCancelForward()
            state.isAttachmentMenuOpen -> onToggleAttachmentMenu()
            state.isEmojiPickerOpen -> onToggleEmojiPicker()
            state.isInChatSearchOpen -> onToggleInChatSearch()
            else -> onBack()
        }
    }

    LaunchedEffect(displayedMessages.size, thread.isTyping) {
        val targetIndex = (displayedMessages.size + if (thread.isTyping) 1 else 0) - 1
        if (targetIndex >= 0 && state.inChatSearchQuery.isBlank()) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    Scaffold(
        containerColor = colors.bgPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                IDChatTopBar {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = colors.textPrimary
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onContactHeaderClick(thread.contact.id, thread.chatId) }
                            .padding(horizontal = 6.dp, vertical = 6.dp)
                            .testTag("conversation_contact_header"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContactAvatar(
                            contact = thread.contact,
                            size = 40.dp,
                            fontSize = 15.sp,
                            showOnlineIndicator = !thread.isGroup
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = thread.contact.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val statusText = when {
                                thread.isTyping -> stringResource(R.string.status_typing)
                                thread.isGroup -> "${thread.memberIds.size.coerceAtLeast(2)} anggota"
                                thread.contact.isOnline -> stringResource(R.string.status_online)
                                else -> thread.contact.lastSeenText.ifBlank { "offline" }
                            }
                            val statusColor = when {
                                thread.isTyping || thread.contact.isOnline -> colors.accentBright
                                else -> colors.textSecondary
                            }
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = statusColor,
                                    fontSize = 12.sp
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleInChatSearch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("in_chat_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = colors.textPrimary
                        )
                    }

                    IconButton(
                        onClick = { onVideoCallClick(thread.contact.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("video_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = stringResource(R.string.cd_video_call),
                            tint = colors.textPrimary
                        )
                    }

                    IconButton(
                        onClick = { onVoiceCallClick(thread.contact.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("voice_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = stringResource(R.string.cd_voice_call),
                            tint = colors.textPrimary
                        )
                    }
                }

                AnimatedVisibility(
                    visible = state.isInChatSearchOpen,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Surface(
                        color = colors.bgSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(colors.bgSearch)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = colors.textSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (state.inChatSearchQuery.isEmpty()) {
                                    Text(
                                        text = "Cari pesan di obrolan...",
                                        color = colors.textSecondary,
                                        fontSize = 14.sp
                                    )
                                }
                                BasicTextField(
                                    value = state.inChatSearchQuery,
                                    onValueChange = onInChatSearchQueryChange,
                                    singleLine = true,
                                    cursorBrush = SolidColor(colors.accentBright),
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = colors.textPrimary,
                                        fontSize = 14.sp
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("in_chat_search_input")
                                )
                            }
                            if (state.inChatSearchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.cd_close_search),
                                    tint = colors.textSecondary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onInChatSearchQueryChange("") }
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(colors.bgPrimary)
                .imePadding()
                .navigationBarsPadding()
        ) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                if (displayedMessages.isEmpty() && !thread.isTyping) {
                    EmptyMessagesPlaceholder(
                        contactName = thread.contact.name,
                        isSearchFiltered = state.inChatSearchQuery.isNotBlank()
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(
                            items = displayedMessages,
                            key = { _, msg -> msg.id }
                        ) { index, message ->
                            val previousGroup = if (index > 0) displayedMessages[index - 1].dateGroup else null
                            if (message.dateGroup.isNotBlank() && message.dateGroup != previousGroup) {
                                DateDividerPill(
                                    label = message.dateGroup,
                                    modifier = Modifier.padding(vertical = 6.dp)
                                )
                            }

                            val isVoicePlaying = state.voicePlayback.playingMessageId == message.id &&
                                state.voicePlayback.isPlaying
                            val voiceElapsed = if (state.voicePlayback.playingMessageId == message.id) {
                                state.voicePlayback.elapsedSec
                            } else {
                                0
                            }

                            MessageBubbleRow(
                                message = message,
                                isGroup = thread.isGroup,
                                isVoicePlaying = isVoicePlaying,
                                voiceElapsedSec = voiceElapsed,
                                onVoicePlayToggle = {
                                    onVoicePlayPause(
                                        message.id,
                                        message.voiceDurationSec,
                                        { dataUri ->
                                            audioController.playAudioDataUri(dataUri)
                                        },
                                        {
                                            audioController.stopPlayback()
                                        }
                                    )
                                },
                                onPhotoClick = {
                                    onImageClick(message.imageRes, message.mediaData, message.text)
                                },
                                onLongPress = {
                                    if (!message.isDeleted) {
                                        onSelectMessageForAction(message)
                                    }
                                }
                            )
                        }

                        if (thread.isTyping) {
                            item(key = "typing_indicator") {
                                TypingIndicatorBubble()
                            }
                        }
                    }
                }
            }

            // Reply bar
            AnimatedVisibility(
                visible = state.replyingToMessage != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                state.replyingToMessage?.let { replyMsg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(colors.bgSurface)
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(36.dp)
                                .background(colors.accentBright, RoundedCornerShape(2.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (replyMsg.sender == MessageSender.ME) "Membalas Anda" else "Membalas ${replyMsg.senderName.ifBlank { thread.contact.name }}",
                                color = colors.accentBright,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = replyMsg.text.ifBlank { "Lampiran media" },
                                color = colors.textSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = onCancelReply) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Batal balas",
                                tint = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // Attachment Grid Menu (strictly uniform green accents #00A884 / #25D366)
            AnimatedVisibility(
                visible = state.isAttachmentMenuOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                AttachmentMenuSheet(
                    onSelect = { option ->
                        when (option) {
                            AttachmentOption.GALERI -> {
                                onToggleAttachmentMenu()
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            AttachmentOption.KAMERA -> {
                                onToggleAttachmentMenu()
                                try {
                                    cameraLauncher.launch(null)
                                } catch (_: ActivityNotFoundException) {
                                    onSendCameraFallback(thread.chatId)
                                }
                            }
                            else -> onAttachmentSelect(thread.chatId, option)
                        }
                    }
                )
            }

            // Emoji Tray
            AnimatedVisibility(
                visible = state.isEmojiPickerOpen,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    color = colors.bgSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(quickEmojis) { emoji ->
                            Text(
                                text = emoji,
                                fontSize = 24.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onEmojiSelect(emoji) }
                                    .padding(6.dp)
                            )
                        }
                    }
                }
            }

            // Active Voice Recording Banner
            AnimatedVisibility(
                visible = state.isRecordingVoice,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Surface(
                    color = colors.bgElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(colors.callEndRed)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Merekam suara ${formatDuration(state.recordingElapsedSec)}",
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "Batal",
                            color = colors.textSecondary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    audioController.stopRecording()
                                    onStopRecordingTicker()
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = colors.accentTeal,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.clickable {
                                val (audioUri, secs) = audioController.stopAndEncodeRecording()
                                onStopRecordingTicker()
                                onSendRecordedVoiceNote(thread.chatId, audioUri, secs)
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Selesai rekam",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Kirim",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Composer Bar
            Surface(
                color = colors.bgSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(26.dp))
                            .background(colors.bgElevated)
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onToggleEmojiPicker,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("emoji_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEmotions,
                                contentDescription = stringResource(R.string.cd_emoji),
                                tint = if (state.isEmojiPickerOpen) colors.accentBright else colors.textSecondary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (state.messageInput.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.input_placeholder),
                                    color = colors.textSecondary,
                                    fontSize = 15.sp
                                )
                            }
                            BasicTextField(
                                value = state.messageInput,
                                onValueChange = onInputChange,
                                maxLines = 4,
                                cursorBrush = SolidColor(colors.accentBright),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    color = colors.textPrimary,
                                    fontSize = 15.sp
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("message_input")
                            )
                        }

                        IconButton(
                            onClick = onToggleAttachmentMenu,
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("attachment_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AttachFile,
                                contentDescription = stringResource(R.string.cd_attachment),
                                tint = if (state.isAttachmentMenuOpen) colors.accentBright else colors.textSecondary
                            )
                        }

                        IconButton(
                            onClick = {
                                try {
                                    cameraLauncher.launch(null)
                                } catch (_: ActivityNotFoundException) {
                                    onSendCameraFallback(thread.chatId)
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .testTag("camera_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = stringResource(R.string.cd_camera),
                                tint = colors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val hasText = state.messageInput.isNotBlank()
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(colors.accentTeal)
                            .clickable {
                                if (hasText) {
                                    onSendText(thread.chatId)
                                } else if (state.isRecordingVoice) {
                                    val (audioUri, secs) = audioController.stopAndEncodeRecording()
                                    onStopRecordingTicker()
                                    onSendRecordedVoiceNote(thread.chatId, audioUri, secs)
                                } else {
                                    val hasPerm = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (hasPerm) {
                                        val started = audioController.startRecording()
                                        if (started) {
                                            onStartRecordingTicker()
                                        } else {
                                            onAttachmentSelect(thread.chatId, AttachmentOption.AUDIO)
                                        }
                                    } else {
                                        recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            }
                            .testTag(if (hasText) "send_button" else "mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasText) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                            contentDescription = stringResource(if (hasText) R.string.cd_send else R.string.cd_voice_record),
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }

    // Long-press Message Action Sheet
    state.selectedMessageForAction?.let { selectedMsg ->
        ModalBottomSheet(
            onDismissRequest = { onSelectMessageForAction(null) },
            containerColor = colors.bgSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(colors.bgElevated)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    reactionPalette.forEach { emoji ->
                        Text(
                            text = emoji,
                            fontSize = 24.sp,
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { onToggleReaction(thread.chatId, selectedMsg, emoji) }
                                .padding(6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                MessageActionRow(
                    icon = Icons.AutoMirrored.Rounded.Reply,
                    label = "Balas",
                    onClick = { onStartReply(selectedMsg) }
                )
                MessageActionRow(
                    icon = Icons.AutoMirrored.Rounded.Forward,
                    label = "Teruskan",
                    onClick = { onStartForward(selectedMsg) }
                )
                if (selectedMsg.text.isNotBlank()) {
                    MessageActionRow(
                        icon = Icons.Outlined.ContentCopy,
                        label = "Salin Teks",
                        onClick = {
                            clipboardManager.setText(AnnotatedString(selectedMsg.text))
                            onSelectMessageForAction(null)
                        }
                    )
                }
                if (selectedMsg.sender == MessageSender.ME) {
                    MessageActionRow(
                        icon = Icons.Outlined.Delete,
                        label = "Hapus Pesan",
                        tint = colors.callEndRed,
                        onClick = { onDeleteMessage(thread.chatId, selectedMsg) }
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    // Forward Target Picker Sheet
    if (state.forwardingMessage != null) {
        ModalBottomSheet(
            onDismissRequest = onCancelForward,
            containerColor = colors.bgSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Teruskan Pesan ke...",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
                )
                HorizontalDivider(color = colors.divider)
                LazyColumn(
                    modifier = Modifier.height(300.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(state.threads, key = { it.chatId }) { target ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onForwardToChat(target.chatId) }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ContactAvatar(
                                contact = target.contact,
                                size = 44.dp,
                                showOnlineIndicator = !target.isGroup
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = target.contact.name,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = target.contact.lastSeenText.ifBlank { "Tersedia di IDChat" },
                                    color = colors.textSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

}

@Composable
private fun MessageActionRow(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    onClick: () -> Unit
) {
    val colors = LocalIDChatColors.current
    val resolvedTint = tint ?: colors.textPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = resolvedTint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = label,
            color = resolvedTint,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DateDividerPill(
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalIDChatColors.current
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = colors.bgSurface,
            shape = RoundedCornerShape(12.dp),
            tonalElevation = 1.dp
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = colors.textSecondary,
                    fontWeight = FontWeight.Medium
                ),
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubbleRow(
    message: ChatMessage,
    isGroup: Boolean,
    isVoicePlaying: Boolean,
    voiceElapsedSec: Int,
    onVoicePlayToggle: () -> Unit,
    onPhotoClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val colors = LocalIDChatColors.current
    val isMe = message.sender == MessageSender.ME
    val bubbleColor = if (isMe) colors.bubbleSent else colors.bubbleReceived
    val bubbleShape = if (isMe) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 4.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    } else {
        RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val bubbleMaxWidth = maxWidth * 0.75f

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
        ) {
            Surface(
                color = bubbleColor,
                shape = bubbleShape,
                modifier = Modifier
                    .widthIn(min = 96.dp, max = bubbleMaxWidth)
                    .combinedClickable(
                        onClick = {},
                        onLongClick = onLongPress
                    )
                    .testTag("message_bubble_${message.id}")
            ) {
                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                    if (isGroup && !isMe && !message.isDeleted && message.senderName.isNotBlank()) {
                        Text(
                            text = message.senderName,
                            color = colors.accentBright,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(bottom = 2.dp)
                        )
                    }

                    if (!message.replyPreview.isNullOrBlank() && !message.isDeleted) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.22f))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(24.dp)
                                    .background(colors.accentBright, RoundedCornerShape(2.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = message.replyPreview,
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (message.isDeleted) {
                        Text(
                            text = message.text.ifBlank { "Pesan ini telah dihapus" },
                            color = colors.textSecondary,
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic
                        )
                    } else {
                        when (message.type) {
                            MessageType.TEXT -> {
                                Text(
                                    text = message.text,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = colors.textPrimary,
                                        fontSize = 15.sp,
                                        lineHeight = 20.sp
                                    )
                                )
                            }

                            MessageType.PHOTO -> {
                                ChatPhotoContent(
                                    imageRes = message.imageRes,
                                    mediaData = message.mediaData,
                                    contentDescription = message.text.ifBlank { "Foto" },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(onClick = onPhotoClick)
                                )
                                if (message.text.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = message.text,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            color = colors.textPrimary,
                                            fontSize = 14.sp
                                        )
                                    )
                                }
                            }

                            MessageType.VOICE_NOTE, MessageType.AUDIO -> {
                                VoiceNoteContent(
                                    message = message,
                                    isPlaying = isVoicePlaying,
                                    elapsedSec = voiceElapsedSec,
                                    onPlayToggle = onVoicePlayToggle
                                )
                            }

                            MessageType.DOCUMENT -> {
                                AttachmentInfoCard(
                                    icon = Icons.Outlined.Description,
                                    title = message.attachmentTitle ?: "Dokumen.pdf",
                                    subtitle = message.attachmentSubtitle ?: "Dokumen"
                                )
                            }

                            MessageType.LOCATION -> {
                                AttachmentInfoCard(
                                    icon = Icons.Outlined.LocationOn,
                                    title = message.attachmentTitle ?: "Lokasi Terkini",
                                    subtitle = message.attachmentSubtitle ?: "Lokasi dibagikan"
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = message.timestamp,
                            color = colors.textSecondary,
                            fontSize = 11.sp
                        )
                        if (isMe && !message.isDeleted) {
                            DeliveryStatusIcon(status = message.deliveryStatus)
                        }
                    }
                }
            }

            if (message.reactions.isNotEmpty() && !message.isDeleted) {
                val grouped = message.reactions.values.groupingBy { it }.eachCount()
                Row(
                    modifier = Modifier.padding(top = 3.dp, start = 4.dp, end = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    grouped.forEach { (emoji, count) ->
                        Surface(
                            color = colors.bgElevated,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.border(1.dp, colors.divider, RoundedCornerShape(12.dp))
                        ) {
                            Text(
                                text = if (count > 1) "$emoji $count" else emoji,
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceNoteContent(
    message: ChatMessage,
    isPlaying: Boolean,
    elapsedSec: Int,
    onPlayToggle: () -> Unit
) {
    val colors = LocalIDChatColors.current
    val totalSec = message.voiceDurationSec.coerceAtLeast(1)
    val progress = if (isPlaying || elapsedSec > 0) {
        (elapsedSec.toFloat() / totalSec.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    val infiniteTransition = rememberInfiniteTransition(label = "waveform")
    val animPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(750),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )

    val heights = remember {
        listOf(0.35f, 0.7f, 0.5f, 0.9f, 0.45f, 0.8f, 0.6f, 0.95f, 0.5f, 0.75f, 0.4f, 0.85f, 0.6f, 0.45f, 0.7f, 0.55f)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        if (message.type == MessageType.AUDIO && !message.attachmentTitle.isNullOrBlank()) {
            Text(
                text = message.attachmentTitle,
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(colors.accentTeal)
                    .clickable(onClick = onPlayToggle)
                    .testTag("voice_play_button_${message.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(if (isPlaying) R.string.cd_pause_voice else R.string.cd_play_voice),
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp),
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    heights.forEachIndexed { idx, baseHeight ->
                        val ratio = idx.toFloat() / heights.size.toFloat()
                        val animatedMultiplier = if (isPlaying) {
                            (0.65f + 0.35f * sin(animPhase + idx * 0.7f)).coerceIn(0.3f, 1.1f)
                        } else {
                            1f
                        }
                        val barColor = if (ratio <= progress || isPlaying && idx % 2 == 0) {
                            colors.accentBright
                        } else {
                            colors.textSecondary.copy(alpha = 0.55f)
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height((24.dp * baseHeight * animatedMultiplier).coerceIn(5.dp, 24.dp))
                                .clip(RoundedCornerShape(2.dp))
                                .background(barColor)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (isPlaying || elapsedSec > 0) {
                        "${formatDuration(elapsedSec)} / ${formatDuration(totalSec)}"
                    } else {
                        formatDuration(totalSec)
                    },
                    color = colors.textSecondary,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun AttachmentInfoCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val colors = LocalIDChatColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Color.Black.copy(alpha = 0.2f))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(colors.accentTeal),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                color = colors.textSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TypingIndicatorBubble() {
    val colors = LocalIDChatColors.current
    val transition = rememberInfiniteTransition(label = "typing")
    val dot1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450), RepeatMode.Reverse),
        label = "d1"
    )
    val dot2 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450, delayMillis = 150), RepeatMode.Reverse),
        label = "d2"
    )
    val dot3 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(450, delayMillis = 300), RepeatMode.Reverse),
        label = "d3"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Surface(
            color = colors.bubbleReceived,
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 16.dp),
            modifier = Modifier.testTag("typing_indicator")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(dot1, dot2, dot3).forEach { alpha ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colors.textSecondary.copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentMenuSheet(
    onSelect: (AttachmentOption) -> Unit
) {
    val colors = LocalIDChatColors.current
    val options = listOf(
        Triple(AttachmentOption.DOKUMEN, R.string.attachment_document, Icons.Outlined.Description),
        Triple(AttachmentOption.KAMERA, R.string.attachment_camera, Icons.Outlined.PhotoCamera),
        Triple(AttachmentOption.GALERI, R.string.attachment_gallery, Icons.Outlined.PhotoLibrary),
        Triple(AttachmentOption.AUDIO, R.string.attachment_audio, Icons.Outlined.Headphones),
        Triple(AttachmentOption.LOKASI, R.string.attachment_location, Icons.Outlined.LocationOn)
    )

    Surface(
        color = colors.bgSurface,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("attachment_menu")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            options.forEach { (option, labelRes, icon) ->
                val bgTint = if (option == AttachmentOption.KAMERA || option == AttachmentOption.LOKASI) {
                    colors.accentBright
                } else {
                    colors.accentTeal
                }
                val label = stringResource(labelRes)
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(option) }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("attachment_option_${option.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(bgTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = label,
                        color = colors.textPrimary,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyMessagesPlaceholder(
    contactName: String,
    isSearchFiltered: Boolean
) {
    val colors = LocalIDChatColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .testTag("empty_messages_state"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(modifier = Modifier.size(110.dp)) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                color = colors.bubbleReceived,
                topLeft = Offset(w * 0.08f, h * 0.14f),
                size = Size(w * 0.62f, h * 0.36f),
                cornerRadius = CornerRadius(22f, 22f)
            )
            val tailLeft = Path().apply {
                moveTo(w * 0.14f, h * 0.48f)
                lineTo(w * 0.06f, h * 0.58f)
                lineTo(w * 0.24f, h * 0.48f)
                close()
            }
            drawPath(tailLeft, color = colors.bubbleReceived)

            drawRoundRect(
                color = colors.accentTeal,
                topLeft = Offset(w * 0.30f, h * 0.46f),
                size = Size(w * 0.62f, h * 0.36f),
                cornerRadius = CornerRadius(22f, 22f)
            )
            val tailRight = Path().apply {
                moveTo(w * 0.78f, h * 0.80f)
                lineTo(w * 0.90f, h * 0.90f)
                lineTo(w * 0.68f, h * 0.80f)
                close()
            }
            drawPath(tailRight, color = colors.accentTeal)

            // Decorative lines inside green bubble
            drawRoundRect(
                color = Color.White.copy(alpha = 0.85f),
                topLeft = Offset(w * 0.42f, h * 0.57f),
                size = Size(w * 0.38f, 7f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.65f),
                topLeft = Offset(w * 0.42f, h * 0.68f),
                size = Size(w * 0.25f, 7f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isSearchFiltered) "Pesan tidak ditemukan" else stringResource(R.string.empty_messages_title),
            style = MaterialTheme.typography.titleMedium.copy(
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold
            ),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isSearchFiltered) {
                "Coba kata kunci lain di percakapan ini"
            } else {
                "Kirim sapaan pertama ke $contactName untuk memulai obrolan"
            },
            style = MaterialTheme.typography.bodyMedium.copy(color = colors.textSecondary),
            textAlign = TextAlign.Center
        )
    }
}
