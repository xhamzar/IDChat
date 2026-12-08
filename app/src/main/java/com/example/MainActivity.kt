package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthManager
import com.example.auth.authStateFlow
import com.example.data.FirebaseChatRepository
import com.example.model.AppScreen
import com.example.notifications.ChatNotificationHelper
import com.example.ui.components.ChatPhotoContent
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CallSimulationScreen
import com.example.ui.screens.ChatListScreen
import com.example.ui.screens.ContactProfileScreen
import com.example.ui.screens.ConversationScreen
import com.example.ui.screens.CreateGroupScreen
import com.example.ui.screens.MediaGalleryScreen
import com.example.ui.screens.NewChatScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StoryViewerScreen
import com.example.ui.theme.IDChatTheme
import com.example.ui.theme.LocalIDChatColors
import com.example.viewmodel.ChatViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ChatNotificationHelper.ensureChannel(this)
        setContent {
            val currentUser by Firebase.auth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

            IDChatTheme(darkTheme = true) {
                val user = currentUser
                if (user == null) {
                    AuthScreen(onAuthSuccess = {})
                } else {
                    key(user.uid) {
                        AuthenticatedIDChatApp(user = user)
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedIDChatApp(user: FirebaseUser) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: ChatViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                val dbId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                val repository = FirebaseChatRepository(firestore, Firebase.auth)
                ChatViewModel(
                    repository = repository,
                    currentUserId = user.uid,
                    onBackgroundNotification = { senderName, preview, notifId ->
                        ChatNotificationHelper.showIncomingMessageNotification(
                            context = app,
                            senderName = senderName,
                            messagePreview = preview,
                            notificationId = notifId
                        )
                    }
                )
            }
        }
    )

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(user.uid) {
        viewModel.syncSignedInUser(user)
    }

    DisposableEffect(lifecycleOwner, user.uid) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.onAppForegroundChanged(true)
                Lifecycle.Event.ON_STOP -> viewModel.onAppForegroundChanged(false)
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.onAppForegroundChanged(false)
        }
    }

    LaunchedEffect(state.bannerMessage) {
        val message = state.bannerMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBanner()
        }
    }

    IDChatTheme(darkTheme = state.darkThemeEnabled) {
        val colors = LocalIDChatColors.current
        Box(modifier = Modifier.fillMaxSize().background(colors.bgPrimary)) {
            AnimatedContent(
                targetState = state.currentScreen,
                transitionSpec = {
                    if (targetState == AppScreen.ChatList) {
                        (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                            (slideOutHorizontally { it / 3 } + fadeOut())
                    } else {
                        (slideInHorizontally { it / 3 } + fadeIn()) togetherWith
                            (slideOutHorizontally { -it / 4 } + fadeOut())
                    }
                },
                label = "idchat_nav"
            ) { screen ->
                when (screen) {
                    AppScreen.ChatList -> {
                        ChatListScreen(
                            state = state,
                            onSearchQueryChange = viewModel::updateSearchQuery,
                            onToggleSearch = viewModel::toggleSearchVisibility,
                            onToggleArchiveFilter = viewModel::setShowArchivedOnly,
                            onThreadClick = viewModel::openConversation,
                            onNewChatClick = viewModel::openNewChat,
                            onOpenSettings = viewModel::openSettings,
                            onShowMyProfile = viewModel::setShowMyProfileSheet,
                            onOpenStory = viewModel::openStoryViewer,
                            onShowCreateStory = viewModel::setShowCreateStorySheet,
                            onPostTextStory = viewModel::postTextStory,
                            onPostPhotoStory = viewModel::postPhotoStory
                        )
                    }

                    is AppScreen.Conversation -> {
                        val thread = state.findThread(screen.chatId)
                        if (thread != null) {
                            ConversationScreen(
                                thread = thread,
                                state = state,
                                onBack = viewModel::navigateBack,
                                onContactHeaderClick = viewModel::openContactProfile,
                                onVideoCallClick = { cid -> viewModel.startCall(cid, isVideo = true) },
                                onVoiceCallClick = { cid -> viewModel.startCall(cid, isVideo = false) },
                                onToggleInChatSearch = viewModel::toggleInChatSearch,
                                onInChatSearchQueryChange = viewModel::updateInChatSearchQuery,
                                onInputChange = viewModel::updateMessageInput,
                                onSendText = viewModel::sendTextMessage,
                                onSendRealPhotoDataUri = viewModel::sendRealPhotoDataUri,
                                onSendCameraFallback = viewModel::sendCameraSample,
                                onSendRecordedVoiceNote = viewModel::sendRecordedVoiceNote,
                                onStartRecordingTicker = viewModel::startRecordingTicker,
                                onStopRecordingTicker = viewModel::stopRecordingTicker,
                                onToggleAttachmentMenu = viewModel::toggleAttachmentMenu,
                                onAttachmentSelect = viewModel::sendAttachment,
                                onToggleEmojiPicker = viewModel::toggleEmojiPicker,
                                onEmojiSelect = viewModel::appendEmoji,
                                onVoicePlayPause = viewModel::toggleVoicePlayback,
                                onImageClick = viewModel::openImagePreview,
                                onDismissImagePreview = viewModel::dismissImagePreview,
                                onSelectMessageForAction = viewModel::setSelectedMessageForAction,
                                onStartReply = viewModel::startReply,
                                onCancelReply = viewModel::cancelReply,
                                onStartForward = viewModel::startForwarding,
                                onCancelForward = viewModel::cancelForwarding,
                                onForwardToChat = viewModel::forwardMessageTo,
                                onToggleReaction = viewModel::toggleReaction,
                                onDeleteMessage = viewModel::deleteMessage
                            )
                        } else {
                            LaunchedEffect(screen.chatId) {
                                viewModel.navigateBack()
                            }
                        }
                    }

                    is AppScreen.ContactProfile -> {
                        val thread = state.findThread(screen.chatId)
                        val contact = thread?.contact ?: state.findContact(screen.contactId)
                        if (contact != null) {
                            val memberNames = if (thread != null && thread.isGroup) {
                                thread.memberIds.map { uid ->
                                    if (uid == user.uid) "${state.myName} (Anda)"
                                    else state.findContact(uid)?.name ?: uid.take(8)
                                }
                            } else {
                                emptyList()
                            }
                            ContactProfileScreen(
                                contact = contact,
                                chatId = screen.chatId,
                                isGroup = thread?.isGroup == true,
                                memberNames = memberNames,
                                isBlocked = state.blockedUids.contains(contact.id),
                                isArchived = state.archivedChatIds.contains(screen.chatId),
                                onBack = viewModel::navigateBack,
                                onChatClick = viewModel::openChatFromProfile,
                                onVoiceCallClick = { cid -> viewModel.startCall(cid, isVideo = false) },
                                onVideoCallClick = { cid -> viewModel.startCall(cid, isVideo = true) },
                                onOpenMediaGallery = viewModel::openMediaGallery,
                                onToggleArchive = viewModel::toggleArchiveChat,
                                onToggleBlock = viewModel::toggleBlockUser
                            )
                        } else {
                            LaunchedEffect(screen.contactId) {
                                viewModel.navigateBack()
                            }
                        }
                    }

                    AppScreen.NewChat -> {
                        NewChatScreen(
                            contacts = state.allContacts,
                            onBack = viewModel::navigateBack,
                            onSelectContact = viewModel::openConversationByContact,
                            onCreateGroupClick = viewModel::openCreateGroup
                        )
                    }

                    AppScreen.CreateGroup -> {
                        CreateGroupScreen(
                            contacts = state.allContacts,
                            onBack = viewModel::navigateBack,
                            onCreateGroup = viewModel::createGroup
                        )
                    }

                    is AppScreen.MediaGallery -> {
                        val thread = state.findThread(screen.chatId)
                        if (thread != null) {
                            MediaGalleryScreen(
                                thread = thread,
                                voicePlayback = state.voicePlayback,
                                onBack = viewModel::navigateBack,
                                onImageClick = viewModel::openImagePreview,
                                onVoicePlayPause = viewModel::toggleVoicePlayback
                            )
                        } else {
                            LaunchedEffect(screen.chatId) {
                                viewModel.navigateBack()
                            }
                        }
                    }

                    AppScreen.Settings -> {
                        SettingsScreen(
                            state = state,
                            onBack = viewModel::navigateBack,
                            onSaveProfile = viewModel::updateMyProfile,
                            onToggleNotifications = { enabled ->
                                viewModel.updatePreferences(enabled, state.darkThemeEnabled)
                            },
                            onToggleDarkTheme = { dark ->
                                viewModel.updatePreferences(state.notificationsEnabled, dark)
                            },
                            onSignOut = {
                                AuthManager.signOut(
                                    credentialManager = credentialManager,
                                    scope = scope,
                                    onBeforeSignOut = {
                                        val dbId = context.getString(R.string.firestore_database_id)
                                        val firestore = FirebaseFirestore.getInstance(dbId)
                                        FirebaseChatRepository(firestore, Firebase.auth)
                                            .setOnlineStatus(user.uid, false)
                                    }
                                )
                            }
                        )
                    }

                    is AppScreen.StoryViewer -> {
                        val story = state.findStory(screen.storyId)
                        if (story != null) {
                            StoryViewerScreen(
                                story = story,
                                onClose = viewModel::navigateBack
                            )
                        } else {
                            LaunchedEffect(screen.storyId) {
                                viewModel.navigateBack()
                            }
                        }
                    }

                    is AppScreen.CallSimulation -> {
                        val contact = state.findThread(screen.contactId)?.contact
                            ?: state.findContact(screen.contactId)
                        if (contact != null) {
                            CallSimulationScreen(
                                contact = contact,
                                isVideo = screen.isVideo,
                                isConnected = state.isCallConnected,
                                elapsedSec = state.callElapsedSec,
                                isMuted = state.isMuted,
                                isSpeakerOn = state.isSpeakerOn,
                                isVideoEnabled = state.isVideoEnabled,
                                onToggleMute = viewModel::toggleMute,
                                onToggleSpeaker = viewModel::toggleSpeaker,
                                onToggleVideo = viewModel::toggleVideoEnabled,
                                onEndCall = viewModel::endCall
                            )
                        } else {
                            LaunchedEffect(screen.contactId) {
                                viewModel.navigateBack()
                            }
                        }
                    }
                }
            }

            // Root Full-screen Photo Preview Dialog (works from both Conversation and MediaGallery)
            if (state.previewImageRes != null || !state.previewImageDataUri.isNullOrBlank()) {
                Dialog(
                    onDismissRequest = viewModel::dismissImagePreview,
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black)
                            .padding(16.dp)
                    ) {
                        ChatPhotoContent(
                            imageRes = state.previewImageRes,
                            mediaData = state.previewImageDataUri,
                            contentDescription = state.previewImageCaption ?: "Pratinjau Foto",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .align(Alignment.Center)
                        )
                        IconButton(
                            onClick = viewModel::dismissImagePreview,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 16.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup foto",
                                tint = Color.White
                            )
                        }
                        if (!state.previewImageCaption.isNullOrBlank()) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.65f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 24.dp)
                            ) {
                                Text(
                                    text = state.previewImageCaption ?: "",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 12.dp)
            ) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = colors.bgElevated,
                    contentColor = colors.textPrimary,
                    actionColor = colors.accentBright
                )
            }
        }
    }
}
