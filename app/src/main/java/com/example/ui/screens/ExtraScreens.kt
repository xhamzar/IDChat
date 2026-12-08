package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.media.MediaUtils
import com.example.media.VoiceAudioController
import com.example.model.ChatThread
import com.example.model.ChatUiState
import com.example.model.Contact
import com.example.model.MessageType
import com.example.model.StoryItem
import com.example.model.VoicePlaybackState
import com.example.ui.components.ChatPhotoContent
import com.example.ui.components.ContactAvatar
import com.example.ui.components.IDChatTopBar
import com.example.ui.components.MyProfileAvatar
import com.example.ui.components.formatCallTimer
import com.example.ui.components.formatDuration
import com.example.ui.theme.LocalIDChatColors
import kotlinx.coroutines.delay

@Composable
fun ContactProfileScreen(
    contact: Contact,
    chatId: String,
    isGroup: Boolean,
    memberNames: List<String>,
    isBlocked: Boolean,
    isArchived: Boolean,
    onBack: () -> Unit,
    onChatClick: (String) -> Unit,
    onVoiceCallClick: (String) -> Unit,
    onVideoCallClick: (String) -> Unit,
    onOpenMediaGallery: (String) -> Unit,
    onToggleArchive: (String) -> Unit,
    onToggleBlock: (String) -> Unit
) {
    val colors = LocalIDChatColors.current
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = colors.bgPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            IDChatTopBar {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("profile_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(if (isGroup) R.string.group_profile_title else R.string.contact_profile_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ContactAvatar(
                contact = contact,
                size = 112.dp,
                fontSize = 36.sp,
                showOnlineIndicator = !isGroup
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = contact.name,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isGroup) {
                    contact.phoneNumber.ifBlank { "Grup IDChat" }
                } else {
                    contact.phoneNumber.ifBlank { "IDChat User" }
                },
                style = MaterialTheme.typography.bodyLarge.copy(color = colors.textSecondary)
            )

            Spacer(modifier = Modifier.height(4.dp))

            if (!isGroup) {
                Text(
                    text = if (contact.isOnline) {
                        stringResource(R.string.status_online)
                    } else {
                        contact.lastSeenText.ifBlank { "offline" }
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (contact.isOnline) colors.accentBright else colors.textSecondary,
                        fontWeight = FontWeight.Medium
                    )
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileQuickActionCard(
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    label = stringResource(R.string.action_chat),
                    onClick = { onChatClick(chatId) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_chat_button")
                )
                ProfileQuickActionCard(
                    icon = Icons.Rounded.Call,
                    label = stringResource(R.string.action_call),
                    onClick = { onVoiceCallClick(contact.id) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_call_button")
                )
                ProfileQuickActionCard(
                    icon = Icons.Rounded.Videocam,
                    label = stringResource(R.string.action_video),
                    onClick = { onVideoCallClick(contact.id) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("profile_video_button")
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                color = colors.bgSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = if (isGroup) "Deskripsi & Anggota" else "Info & Bio",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = colors.accentBright,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = contact.bio.ifBlank { "Tersedia di IDChat" },
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = colors.textPrimary,
                            lineHeight = 22.sp
                        )
                    )
                    if (isGroup && memberNames.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = colors.divider)
                        Spacer(modifier = Modifier.height(10.dp))
                        memberNames.forEach { member ->
                            Text(
                                text = "• $member",
                                color = colors.textSecondary,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = colors.bgSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    ProfileActionListItem(
                        icon = Icons.Outlined.PhotoLibrary,
                        title = "Galeri Media",
                        subtitle = "Lihat semua foto dan pesan suara di obrolan ini",
                        tint = colors.accentBright,
                        onClick = { onOpenMediaGallery(chatId) },
                        testTag = "profile_media_gallery_button"
                    )
                    HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 16.dp))
                    ProfileActionListItem(
                        icon = Icons.Outlined.Archive,
                        title = if (isArchived) "Keluarkan dari Arsip" else "Arsipkan Chat",
                        subtitle = if (isArchived) "Tampilkan kembali di daftar utama" else "Sembunyikan sementara dari daftar utama",
                        tint = colors.accentTeal,
                        onClick = { onToggleArchive(chatId) },
                        testTag = "profile_archive_button"
                    )
                    if (!isGroup) {
                        HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 16.dp))
                        ProfileActionListItem(
                            icon = Icons.Outlined.Block,
                            title = if (isBlocked) "Buka Blokir Kontak" else "Blokir Kontak",
                            subtitle = if (isBlocked) "Kontak saat ini diblokir" else "Berhenti menerima pesan dari kontak ini",
                            tint = colors.callEndRed,
                            onClick = { onToggleBlock(contact.id) },
                            testTag = "profile_block_button"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileQuickActionCard(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalIDChatColors.current
    Surface(
        color = colors.bgSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.accentBright,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                color = colors.textPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ProfileActionListItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = LocalIDChatColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = if (tint == colors.callEndRed) tint else colors.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                color = colors.textSecondary,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun NewChatScreen(
    contacts: List<Contact>,
    onBack: () -> Unit,
    onSelectContact: (String) -> Unit,
    onCreateGroupClick: () -> Unit
) {
    val colors = LocalIDChatColors.current
    var query by remember { mutableStateOf("") }
    BackHandler(onBack = onBack)

    val filtered = remember(contacts, query) {
        val q = query.trim()
        if (q.isEmpty()) contacts else contacts.filter {
            it.name.contains(q, ignoreCase = true) || it.phoneNumber.contains(q, ignoreCase = true)
        }
    }

    Scaffold(
        containerColor = colors.bgPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            IDChatTopBar {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("new_chat_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.new_chat_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.bgSearch)
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = colors.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Cari nama atau nomor HP...",
                            color = colors.textSecondary,
                            fontSize = 14.sp
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        cursorBrush = SolidColor(colors.accentBright),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = colors.textPrimary,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Create Group entry card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCreateGroupClick)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .testTag("create_group_entry"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.accentTeal),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.GroupAdd,
                        contentDescription = stringResource(R.string.create_group_title),
                        tint = Color.White
                    )
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column {
                    Text(
                        text = stringResource(R.string.create_group_title),
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Undang beberapa kontak ke obrolan grup",
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }

            HorizontalDivider(color = colors.divider, modifier = Modifier.padding(horizontal = 16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(filtered, key = { it.id }) { contact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectContact(contact.id) }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("new_chat_contact_${contact.id}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContactAvatar(contact = contact, size = 48.dp)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = contact.name,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                )
                                if (!contact.isDemo) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        color = colors.accentTeal.copy(alpha = 0.22f),
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = "Live",
                                            color = colors.accentBright,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = contact.bio.ifBlank { contact.lastSeenText },
                                color = colors.textSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CreateGroupScreen(
    contacts: List<Contact>,
    onBack: () -> Unit,
    onCreateGroup: (String, List<String>) -> Unit
) {
    val colors = LocalIDChatColors.current
    var groupName by remember { mutableStateOf("") }
    val selectedIds = remember { mutableStateListOf<String>() }
    BackHandler(onBack = onBack)

    Scaffold(
        containerColor = colors.bgPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            IDChatTopBar {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.create_group_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .navigationBarsPadding()
        ) {
            OutlinedTextField(
                value = groupName,
                onValueChange = { groupName = it },
                label = { Text("Nama Grup") },
                placeholder = { Text("Contoh: Tim Proyek IDChat") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.accentBright,
                    unfocusedBorderColor = colors.divider,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary,
                    focusedLabelColor = colors.accentBright,
                    unfocusedLabelColor = colors.textSecondary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("group_name_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Pilih Anggota (${selectedIds.size} dipilih)",
                color = colors.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                items(contacts, key = { it.id }) { contact ->
                    val checked = selectedIds.contains(contact.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (checked) selectedIds.remove(contact.id) else selectedIds.add(contact.id)
                            }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = {
                                if (checked) selectedIds.remove(contact.id) else selectedIds.add(contact.id)
                            },
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.accentTeal,
                                checkmarkColor = Color.White,
                                uncheckedColor = colors.textSecondary
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        ContactAvatar(contact = contact, size = 42.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = contact.name,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = contact.bio,
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onCreateGroup(groupName, selectedIds.toList()) },
                enabled = groupName.isNotBlank() && selectedIds.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentTeal,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("create_group_submit")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Buat Grup", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun MediaGalleryScreen(
    thread: ChatThread,
    voicePlayback: VoicePlaybackState,
    onBack: () -> Unit,
    onImageClick: (Int?, String?, String?) -> Unit,
    onVoicePlayPause: (String, Int, (String) -> Unit, () -> Unit) -> Unit
) {
    val colors = LocalIDChatColors.current
    val context = LocalContext.current
    val audioController = remember(context) { VoiceAudioController(context) }
    var selectedTab by remember { mutableStateOf(0) }

    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose {
            audioController.stopPlayback()
        }
    }

    BackHandler(onBack = onBack)

    val photoMessages = remember(thread.messages) {
        thread.messages.filter { !it.isDeleted && it.type == MessageType.PHOTO }
    }
    val voiceMessages = remember(thread.messages) {
        thread.messages.filter {
            !it.isDeleted && (it.type == MessageType.VOICE_NOTE || it.type == MessageType.AUDIO)
        }
    }

    Scaffold(
        containerColor = colors.bgPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Column {
                IDChatTopBar {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = colors.textPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.media_gallery_title),
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = colors.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                        Text(
                            text = thread.contact.name,
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = colors.bgSurface,
                    contentColor = colors.accentBright,
                    indicator = { positions ->
                        if (selectedTab < positions.size) {
                            TabRowDefaults.SecondaryIndicator(
                                modifier = Modifier.tabIndicatorOffset(positions[selectedTab]),
                                color = colors.accentBright
                            )
                        }
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Foto (${photoMessages.size})") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Voice Note (${voiceMessages.size})") }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
        ) {
            if (selectedTab == 0) {
                if (photoMessages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada foto di obrolan ini", color = colors.textSecondary)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(photoMessages, key = { it.id }) { msg ->
                            ChatPhotoContent(
                                imageRes = msg.imageRes,
                                mediaData = msg.mediaData,
                                contentDescription = msg.text.ifBlank { "Foto" },
                                modifier = Modifier
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onImageClick(msg.imageRes, msg.mediaData, msg.text)
                                    }
                            )
                        }
                    }
                }
            } else {
                if (voiceMessages.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada pesan suara di obrolan ini", color = colors.textSecondary)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(voiceMessages, key = { it.id }) { msg ->
                            val isPlaying = voicePlayback.playingMessageId == msg.id && voicePlayback.isPlaying
                            Surface(
                                color = colors.bgSurface,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(colors.accentTeal)
                                            .clickable {
                                                onVoicePlayPause(
                                                    msg.id,
                                                    msg.voiceDurationSec,
                                                    { uri -> audioController.playAudioDataUri(uri) },
                                                    { audioController.stopPlayback() }
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color.White
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = msg.attachmentTitle ?: "Pesan Suara",
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            text = "${formatDuration(msg.voiceDurationSec)} • ${msg.timestamp}",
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
    }
}

@Composable
fun SettingsScreen(
    state: ChatUiState,
    onBack: () -> Unit,
    onSaveProfile: (String, String, String, String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit
) {
    val colors = LocalIDChatColors.current
    val context = LocalContext.current

    var namaInput by remember(state.myName) { mutableStateOf(state.myName) }
    var bioInput by remember(state.myBio) { mutableStateOf(state.myBio) }
    var phoneInput by remember(state.myPhone) { mutableStateOf(state.myPhone) }
    var fotoInput by remember(state.myFotoUrl) { mutableStateOf(state.myFotoUrl) }

    BackHandler(onBack = onBack)

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val encoded = MediaUtils.compressImageUriToDataUri(context, uri, maxDim = 320)
            if (encoded != null) {
                fotoInput = encoded
            }
        }
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onToggleNotifications(granted)
    }

    Scaffold(
        containerColor = colors.bgPrimary,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            IDChatTopBar {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = colors.textPrimary
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 18.sp
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                MyProfileAvatar(fotoUrl = fotoInput, size = 96.dp)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.accentTeal)
                        .clickable {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PhotoCamera,
                        contentDescription = "Ubah foto profil",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.accentBright,
                unfocusedBorderColor = colors.divider,
                focusedTextColor = colors.textPrimary,
                unfocusedTextColor = colors.textPrimary,
                focusedLabelColor = colors.accentBright,
                unfocusedLabelColor = colors.textSecondary
            )

            OutlinedTextField(
                value = namaInput,
                onValueChange = { namaInput = it },
                label = { Text("Nama Tampilan") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = bioInput,
                onValueChange = { bioInput = it },
                label = { Text("Bio / Status") },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                label = { Text("Nomor HP") },
                leadingIcon = {
                    Icon(Icons.Outlined.Phone, contentDescription = null, tint = colors.accentBright)
                },
                singleLine = true,
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { onSaveProfile(namaInput, bioInput, phoneInput, fotoInput) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentTeal,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_profile_button")
            ) {
                Text("Simpan Profil", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                color = colors.bgSurface,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = null,
                            tint = colors.accentBright
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Notifikasi Pesan", color = colors.textPrimary, fontWeight = FontWeight.Medium)
                            Text(
                                "Tampilkan notifikasi saat pesan baru tiba",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = state.notificationsEnabled,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) onToggleNotifications(true)
                                    else notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleNotifications(enable)
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.accentTeal
                            )
                        )
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DarkMode,
                            contentDescription = null,
                            tint = colors.accentBright
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Tema Dark Hijau", color = colors.textPrimary, fontWeight = FontWeight.Medium)
                            Text(
                                if (state.darkThemeEnabled) "Mode gelap aktif" else "Mode terang hijau aktif",
                                color = colors.textSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = state.darkThemeEnabled,
                            onCheckedChange = onToggleDarkTheme,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = colors.accentTeal
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            OutlinedButton(
                onClick = onSignOut,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.callEndRed),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.callEndRed.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Keluar Akun", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun StoryViewerScreen(
    story: StoryItem,
    onClose: () -> Unit
) {
    val colors = LocalIDChatColors.current
    var progress by remember(story.id) { mutableStateOf(0f) }

    BackHandler(onBack = onClose)

    LaunchedEffect(story.id) {
        val steps = 60
        repeat(steps) { idx ->
            delay(85L)
            progress = (idx + 1).toFloat() / steps.toFloat()
        }
        onClose()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (story.isPhoto) Color.Black else story.backgroundColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .clickable(onClick = onClose)
    ) {
        if (story.isPhoto) {
            ChatPhotoContent(
                imageRes = story.imageRes,
                mediaData = story.mediaData,
                contentDescription = story.text,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = story.text,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 32.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress },
                color = colors.accentBright,
                trackColor = Color.White.copy(alpha = 0.3f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MyProfileAvatar(fotoUrl = story.authorFoto, size = 38.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = story.authorName,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = story.timeLabel,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Tutup story",
                        tint = Color.White
                    )
                }
            }
        }

        if (story.isPhoto && story.text.isNotBlank()) {
            Surface(
                color = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp, start = 20.dp, end = 20.dp)
            ) {
                Text(
                    text = story.text,
                    color = Color.White,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
fun CallSimulationScreen(
    contact: Contact,
    isVideo: Boolean,
    isConnected: Boolean,
    elapsedSec: Int,
    isMuted: Boolean,
    isSpeakerOn: Boolean,
    isVideoEnabled: Boolean,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleVideo: () -> Unit,
    onEndCall: () -> Unit
) {
    val colors = LocalIDChatColors.current
    BackHandler(onBack = onEndCall)

    val pulseTransition = rememberInfiniteTransition(label = "callPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bgPrimary)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(top = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isVideo) "Panggilan Video IDChat" else "Panggilan Suara IDChat",
                style = MaterialTheme.typography.labelLarge.copy(color = colors.accentBright)
            )
            Spacer(modifier = Modifier.height(28.dp))

            Box(contentAlignment = Alignment.Center) {
                if (!isConnected) {
                    Box(
                        modifier = Modifier
                            .size((136f * pulseScale).dp)
                            .clip(CircleShape)
                            .border(2.dp, colors.accentBright.copy(alpha = 0.35f), CircleShape)
                    )
                }
                ContactAvatar(
                    contact = contact,
                    size = 116.dp,
                    fontSize = 38.sp,
                    showOnlineIndicator = false
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = contact.name,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isConnected) formatCallTimer(elapsedSec) else "Memanggil...",
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = if (isConnected) colors.accentBright else colors.textSecondary
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.bgSurface)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CallControlCircle(
                    icon = if (isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                    label = if (isMuted) "Dibisukan" else "Mikrofon",
                    active = isMuted,
                    onClick = onToggleMute
                )
                if (isVideo) {
                    CallControlCircle(
                        icon = if (isVideoEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                        label = if (isVideoEnabled) "Kamera" else "Mati",
                        active = !isVideoEnabled,
                        onClick = onToggleVideo
                    )
                }
                CallControlCircle(
                    icon = Icons.Rounded.VolumeUp,
                    label = "Speaker",
                    active = isSpeakerOn,
                    onClick = onToggleSpeaker
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(colors.callEndRed)
                    .clickable(onClick = onEndCall)
                    .testTag("end_call_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CallEnd,
                    contentDescription = stringResource(R.string.cd_end_call),
                    tint = Color.White,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
    }
}

@Composable
private fun CallControlCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalIDChatColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(if (active) colors.accentTeal else colors.bgElevated)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 11.sp
        )
    }
}
