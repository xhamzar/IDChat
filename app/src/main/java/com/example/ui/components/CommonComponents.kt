package com.example.ui.components

import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.media.MediaUtils
import com.example.model.Contact
import com.example.model.DeliveryStatus
import com.example.ui.theme.LocalIDChatColors

@Composable
fun IDChatTopBar(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    val colors = LocalIDChatColors.current
    Surface(
        color = colors.bgSurface,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content
        )
    }
}

@Composable
fun ContactAvatar(
    contact: Contact,
    size: Dp = 52.dp,
    fontSize: TextUnit = 18.sp,
    showOnlineIndicator: Boolean = true,
    modifier: Modifier = Modifier
) {
    val colors = LocalIDChatColors.current
    val indicatorSize = (size.value * 0.27f).dp.coerceIn(10.dp, 18.dp)

    Box(modifier = modifier.size(size)) {
        val decodedBitmap: Bitmap? = remember(contact.fotoUrl) {
            MediaUtils.decodeDataUriToBitmap(contact.fotoUrl)
        }

        if (decodedBitmap != null) {
            Image(
                bitmap = decodedBitmap.asImageBitmap(),
                contentDescription = contact.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.dp, colors.accentTeal.copy(alpha = 0.45f), CircleShape)
            )
        } else if (contact.fotoUrl.startsWith("http")) {
            AsyncImage(
                model = contact.fotoUrl,
                contentDescription = contact.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.dp, colors.accentTeal.copy(alpha = 0.45f), CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(contact.avatarColorStart, contact.avatarColorEnd)
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = contact.initials,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = fontSize,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }

        if (showOnlineIndicator && contact.isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 1.dp, y = 1.dp)
                    .size(indicatorSize)
                    .clip(CircleShape)
                    .background(colors.bgPrimary)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(colors.accentBright)
                )
            }
        }
    }
}

@Composable
fun MyProfileAvatar(
    fotoUrl: String = "",
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalIDChatColors.current
    val decodedBitmap = remember(fotoUrl) { MediaUtils.decodeDataUriToBitmap(fotoUrl) }
    val imageModifier = modifier
        .size(size)
        .clip(CircleShape)
        .border(1.5.dp, colors.accentTeal, CircleShape)

    when {
        decodedBitmap != null -> {
            Image(
                bitmap = decodedBitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.cd_my_profile),
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        }
        fotoUrl.startsWith("http") -> {
            AsyncImage(
                model = fotoUrl,
                contentDescription = stringResource(R.string.cd_my_profile),
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        }
        else -> {
            Image(
                painter = painterResource(id = R.drawable.img_avatar_me_1796727377184),
                contentDescription = stringResource(R.string.cd_my_profile),
                contentScale = ContentScale.Crop,
                modifier = imageModifier
            )
        }
    }
}

@Composable
fun ChatPhotoContent(
    @DrawableRes imageRes: Int?,
    mediaData: String?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val decoded = remember(mediaData) { MediaUtils.decodeDataUriToBitmap(mediaData) }
    when {
        decoded != null -> {
            Image(
                bitmap = decoded.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        !mediaData.isNullOrBlank() && mediaData.startsWith("http") -> {
            AsyncImage(
                model = mediaData,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
        imageRes != null -> {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    }
}

@Composable
fun DeliveryStatusIcon(
    status: DeliveryStatus,
    modifier: Modifier = Modifier
) {
    val colors = LocalIDChatColors.current
    val icon = when (status) {
        DeliveryStatus.TERKIRIM -> Icons.Rounded.Done
        DeliveryStatus.DITERIMA, DeliveryStatus.DIBACA -> Icons.Rounded.DoneAll
    }
    val tint = when (status) {
        DeliveryStatus.DIBACA -> colors.readReceiptBlue
        DeliveryStatus.TERKIRIM, DeliveryStatus.DITERIMA -> colors.textSecondary
    }
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = tint,
        modifier = modifier.size(16.dp)
    )
}

fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "$mins:${secs.toString().padStart(2, '0')}"
}

fun formatCallTimer(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
}
