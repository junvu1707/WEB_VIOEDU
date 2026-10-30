package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChibiAvatarItem
import com.example.data.model.UserProfile

@Composable
fun CompositeAvatarView(
    userProfile: UserProfile,
    modifier: Modifier = Modifier,
    sizeDp: Int = 72,
    fontSizeSp: Int = 42
) {
    val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == userProfile.currentAvatarId }
        ?: ChibiAvatarItem.SAMPLE_AVATARS.first()

    val hairItem = ChibiAvatarItem.HAIR_ITEMS.find { it.id == userProfile.equippedHairId }
    val clothesItem = ChibiAvatarItem.CLOTHES_ITEMS.find { it.id == userProfile.equippedClothesId }
    val accItem = ChibiAvatarItem.ACCESSORY_ITEMS.find { it.id == userProfile.equippedAccessoryId }

    Box(
        modifier = modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(Color.White)
            .border(3.dp, Color(0xFFEAB308), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // 1. Base Avatar Emoji Character (Face base)
        Text(
            text = activeAvatar.emojiIcon,
            fontSize = fontSizeSp.sp,
            modifier = Modifier.align(Alignment.Center)
        )

        // 2. Equipped Clothes (Torso / Bottom Center layer)
        if (clothesItem != null && clothesItem.id != "cloth_none") {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 3.dp)
            ) {
                Text(clothesItem.emojiIcon, fontSize = (fontSizeSp * 0.36).sp)
            }
        }

        // 3. Equipped Hair / Hairstyle (Head layer - TopCenter)
        if (hairItem != null && hairItem.id != "hair_none") {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-fontSizeSp * 0.04).dp)
            ) {
                Text(hairItem.emojiIcon, fontSize = (fontSizeSp * 0.42).sp)
            }
        }

        // 4. Equipped Accessory / Headwear (Top layer over hair - TopCenter)
        if (accItem != null && accItem.id != "acc_none") {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-fontSizeSp * 0.12).dp)
            ) {
                Text(accItem.emojiIcon, fontSize = (fontSizeSp * 0.38).sp)
            }
        }
    }
}
