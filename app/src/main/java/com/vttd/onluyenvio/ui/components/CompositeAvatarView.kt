package com.vttd.onluyenvio.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.vttd.onluyenvio.data.model.ChibiAvatarItem
import com.vttd.onluyenvio.data.model.UserProfile
import java.net.URLEncoder

@Composable
fun rememberAssetBitmap(assetName: String): ImageBitmap? {
    val context = LocalContext.current
    return remember(assetName) {
        if (assetName.isBlank()) null
        else {
            try {
                context.assets.open(assetName).use { inputStream ->
                    BitmapFactory.decodeStream(inputStream)?.asImageBitmap()
                }
            } catch (e: Exception) {
                null
            }
        }
    }
}

@Composable
fun ChibiImageView(
    assetFileName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallbackEmoji: String = "👧",
    fontSizeSp: Int = 32
) {
    val context = LocalContext.current
    val localBitmap = rememberAssetBitmap(assetFileName)

    val githubUrl = remember(assetFileName) {
        if (assetFileName.isBlank()) ""
        else {
            val encoded = URLEncoder.encode(assetFileName, "UTF-8").replace("+", "%20")
            "https://raw.githubusercontent.com/junvu1707/chibi/main/$encoded"
        }
    }

    if (localBitmap != null) {
        Image(
            bitmap = localBitmap,
            contentDescription = contentDescription,
            modifier = modifier.aspectRatio(1f),
            contentScale = ContentScale.Fit
        )
    } else if (githubUrl.isNotBlank()) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(githubUrl)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            modifier = modifier.aspectRatio(1f),
            contentScale = ContentScale.Fit
        )
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(text = fallbackEmoji.ifBlank { "👧" }, fontSize = fontSizeSp.sp)
        }
    }
}

@Composable
fun CompositeAvatarView(
    userProfile: UserProfile,
    modifier: Modifier = Modifier,
    sizeDp: Int = 72,
    fontSizeSp: Int = 42
) {
    val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == userProfile.currentAvatarId }
        ?: ChibiAvatarItem.SAMPLE_AVATARS.first()

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(2.5.dp, Color(0xFFF59E0B), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        ChibiImageView(
            assetFileName = activeAvatar.assetFileName,
            contentDescription = activeAvatar.name,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape),
            fallbackEmoji = activeAvatar.emojiIcon,
            fontSizeSp = (fontSizeSp * 0.65).toInt()
        )
    }
}
