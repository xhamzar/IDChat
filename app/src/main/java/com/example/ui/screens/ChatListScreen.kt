package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Headphones
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.media.MediaUtils
import com.example.model.ChatThread
import com.example.model.ChatUiState
import com.example.model.MessageSender
import com.example.model.MessageType
import com.example.model.StoryItem
import com.example.ui.components.ChatPhotoContent
import com.example.ui.components.ContactAvatar
import com.example.ui.components.DeliveryStatusIcon
import com.example.ui.components.IDChatTopBar
import com.example.ui.components.MyProfileAvatar
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalIDChatColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatListScreen(
    state: ChatUiState,
    onSearchQueryChange: (String) -> Unit,
    onToggleSearch: () -> Unit,
    onToggleArchiveFilter: (Boolean) -> Unit,
    onThreadClick: (String) -> Unit,
    onNewChatClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onShowMyProfile: (Boolean) -> Unit,
    onOpenStory: (String) -> Unit,
    onShowCreateStory: (Boolean) -> Unit,
    onPostTextStory: (String, Color) -> Unit,
    onPostPhotoStory: (String, String) -> Unit
) {
    val colors = LocalIDChatColors.current

    Scaffold(
        containerColor = colors.bgPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNewChatClick,
                containerColor = colors.accentBright,
                contentColor = colors.bgPrimary,
                shape = RoundedCornerShape(16.dp),
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .navigationBarsPadding()
                    .testTag("new_chat_fab")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_new_chat),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
            ) {
                // Consistent 64.dp Top Bar
                IDChatTopBar {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.header_messages),
                            style = MaterialTheme.typography.headlineSmall,
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(colors.accentBright)
                        )
                    }

                    IconButton(
                        onClick = onToggleSearch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("search_toggle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = colors.textPrimary
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = colors.textPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { onShowMyProfile(true) }
                            .padding(4.dp)
                            .testTag("my_profile_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        MyProfileAvatar(fotoUrl = state.myFotoUrl, size = 36.dp)
                    }
                }

                // Search bar + Stories container
                Surface(color = colors.bgSurface) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AnimatedVisibility(
                            visible = state.isSearchBarVisible,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            SearchBarField(
                                query = state.searchQuery,
                                onQueryChange = onSearchQueryChange,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                            )
                        }

                        // Stories / Status 24h strip
                        StoriesStripRow(
                            myName = state.myName,
                            myFotoUrl = state.myFotoUrl,
                            stories = state.stories,
                            onCreateStory = { onShowCreateStory(true) },
                            onOpenStory = onOpenStory
                        )
                    }
                }

                // Archive / All filter chips when archived chats exist
                if (state.archivedCount > 0 || state.showArchivedOnly) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !state.showArchivedOnly,
                            onClick = { onToggleArchiveFilter(false) },
                            label = { Text("Semua Chat") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accentTeal,
                                selectedLabelColor = Color.White,
                                containerColor = colors.bgSurface,
                                labelColor = colors.textSecondary
                            )
                        )
                        FilterChip(
                            selected = state.showArchivedOnly,
                            onClick = { onToggleArchiveFilter(true) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Archive,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Arsip (${state.archivedCount})") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.accentTeal,
                                selectedLabelColor = Color.White,
                                containerColor = colors.bgSurface,
                                labelColor = colors.textSecondary
                            )
                        )
                    }
                }

                val threads = state.filteredThreads
                if (threads.isEmpty()) {
                    EmptySearchState(
                        isArchiveView = state.showArchivedOnly,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(
                            items = threads,
                            key = { it.chatId.ifBlank { it.contact.id } }
                        ) { thread ->
                            ChatThreadRow(
                                thread = thread,
                                onClick = { onThreadClick(thread.chatId.ifBlank { thread.contact.id }) }
                            )
                            HorizontalDivider(
                                color = colors.divider,
                                thickness = 0.6.dp,
                                modifier = Modifier.padding(start = 84.dp, end = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.showMyProfileSheet) {
        ModalBottomSheet(
            onDismissRequest = { onShowMyProfile(false) },
            containerColor = colors.bgSurface,
            contentColor = colors.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MyProfileAvatar(fotoUrl = state.myFotoUrl, size = 84.dp)
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.myName,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (state.myPhone.isNotBlank()) "${state.myPhone} • Online" else "Online di IDChat",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.accentBright
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = colors.bgElevated,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Info",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.accentTeal
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = state.myBio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        onShowMyProfile(false)
                        onOpenSettings()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.accentTeal,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Edit Profil & Pengaturan")
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    if (state.showCreateStorySheet) {
        CreateStoryBottomSheet(
            onDismiss = { onShowCreateStory(false) },
            onPostText = onPostTextStory,
            onPostPhoto = onPostPhotoStory
        )
    }
}

@Composable
private fun StoriesStripRow(
    myName: String,
    myFotoUrl: String,
    stories: List<StoryItem>,
    onCreateStory: () -> Unit,
    onOpenStory: (String) -> Unit
) {
    val colors = LocalIDChatColors.current

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "add_story") {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .clickable(onClick = onCreateStory)
                    .testTag("add_story_button")
            ) {
                Box(modifier = Modifier.size(56.dp)) {
                    MyProfileAvatar(fotoUrl = myFotoUrl, size = 56.dp)
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(colors.accentBright)
                            .border(2.dp, colors.bgSurface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Tambah Status",
                            tint = colors.bgPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = "Status Saya",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        items(items = stories, key = { it.id }) { story ->
            val ringColor = if (story.isViewed) colors.textSecondary.copy(alpha = 0.45f) else colors.accentBright
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .width(64.dp)
                    .clickable { onOpenStory(story.id) }
                    .testTag("story_item_${story.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .border(2.2.dp, ringColor, CircleShape)
                        .padding(3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (story.isPhoto) {
                        ChatPhotoContent(
                            imageRes = story.imageRes,
                            mediaData = story.mediaData,
                            contentDescription = story.authorName,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(story.backgroundColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = story.authorName.take(2).uppercase(),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(5.dp))
                Text(
                    text = story.authorName,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateStoryBottomSheet(
    onDismiss: () -> Unit,
    onPostText: (String, Color) -> Unit,
    onPostPhoto: (String, String) -> Unit
) {
    val colors = LocalIDChatColors.current
    val context = LocalContext.current
    var storyText by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedColor by remember { mutableStateOf(Color(0xFF005C4B)) }

    val swatchColors = listOf(
        Color(0xFF005C4B),
        Color(0xFF00A884),
        Color(0xFF1A3A32),
        Color(0xFF202C33)
    )

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        selectedPhotoUri = uri
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.bgSurface,
        contentColor = colors.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding()
        ) {
            Text(
                text = "Buat Status 24 Jam",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = storyText,
                onValueChange = { storyText = it },
                label = { Text("Tulis status atau caption...") },
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accentBright,
                    unfocusedBorderColor = colors.textSecondary.copy(alpha = 0.4f),
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                swatchColors.forEach { swatch ->
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(swatch)
                            .border(
                                width = if (selectedColor == swatch) 2.5.dp else 1.dp,
                                color = if (selectedColor == swatch) colors.accentBright else Color.White.copy(alpha = 0.2f),
                                shape = CircleShape
                            )
                            .clickable { selectedColor = swatch }
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.bgElevated,
                        contentColor = colors.accentBright
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (selectedPhotoUri != null) "Foto Dipilih" else "Pilih Foto")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val uri = selectedPhotoUri
                    if (uri != null) {
                        val encoded = MediaUtils.compressImageUriToDataUri(context, uri)
                        if (encoded != null) {
                            onPostPhoto(encoded, storyText)
                        }
                    } else if (storyText.isNotBlank()) {
                        onPostText(storyText, selectedColor)
                    }
                },
                enabled = storyText.isNotBlank() || selectedPhotoUri != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentTeal,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("Bagikan Status", fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SearchBarField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalIDChatColors.current

    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(colors.bgSearch)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = colors.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = stringResource(R.string.search_placeholder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textPrimary),
                cursorBrush = SolidColor(colors.accentBright),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier
                    .size(32.dp)
                    .testTag("clear_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.cd_close_search),
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ChatThreadRow(
    thread: ChatThread,
    onClick: () -> Unit
) {
    val colors = LocalIDChatColors.current
    val lastMessage = thread.lastMessage

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("chat_item_${thread.contact.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ContactAvatar(
            contact = thread.contact,
            size = 54.dp,
            fontSize = 18.sp,
            showOnlineIndicator = !thread.isGroup
        )

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = thread.contact.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = lastMessage?.timestamp ?: thread.lastMessageTimeOverride.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (thread.unreadCount > 0) colors.accentBright else colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (thread.isTyping) {
                    Text(
                        text = stringResource(R.string.status_typing),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = colors.accentBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                } else if (lastMessage != null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (lastMessage.sender == MessageSender.ME) {
                            DeliveryStatusIcon(status = lastMessage.deliveryStatus)
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        val previewIcon = when (lastMessage.type) {
                            MessageType.PHOTO -> Icons.Outlined.PhotoCamera
                            MessageType.VOICE_NOTE -> Icons.Outlined.Mic
                            MessageType.DOCUMENT -> Icons.Outlined.Description
                            MessageType.AUDIO -> Icons.Outlined.Headphones
                            MessageType.LOCATION -> Icons.Outlined.LocationOn
                            MessageType.TEXT -> null
                        }
                        if (previewIcon != null) {
                            Icon(
                                imageVector = previewIcon,
                                contentDescription = null,
                                tint = if (lastMessage.type == MessageType.VOICE_NOTE) colors.accentBright else colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }

                        val previewText = when {
                            lastMessage.isDeleted -> "Pesan ini telah dihapus"
                            lastMessage.type == MessageType.PHOTO -> "Foto • ${lastMessage.text}"
                            lastMessage.type == MessageType.VOICE_NOTE -> "Pesan suara (${formatDuration(lastMessage.voiceDurationSec)})"
                            lastMessage.type == MessageType.DOCUMENT -> lastMessage.attachmentTitle ?: "Dokumen"
                            lastMessage.type == MessageType.AUDIO -> lastMessage.attachmentTitle ?: "Audio"
                            lastMessage.type == MessageType.LOCATION -> lastMessage.attachmentTitle ?: "Lokasi"
                            else -> lastMessage.text
                        }

                        Text(
                            text = previewText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Text(
                        text = thread.lastMessagePreviewOverride ?: "Belum ada pesan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (thread.unreadCount > 0) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(colors.accentBright),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = thread.unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = colors.bgPrimary
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptySearchState(
    isArchiveView: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = LocalIDChatColors.current
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(colors.bgElevated),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isArchiveView) Icons.Outlined.Archive else Icons.Rounded.Search,
                contentDescription = null,
                tint = colors.accentTeal,
                modifier = Modifier.size(34.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (isArchiveView) "Belum ada chat diarsipkan" else stringResource(R.string.empty_search_title),
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (isArchiveView) "Arsipkan chat melalui Info Kontak" else stringResource(R.string.empty_search_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )
    }
}
