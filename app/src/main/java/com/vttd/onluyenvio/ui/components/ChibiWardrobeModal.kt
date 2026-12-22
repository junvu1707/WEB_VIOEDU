package com.vttd.onluyenvio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.data.model.ChibiAvatarItem
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.util.AdManager

@Composable
fun ChibiWardrobeModal(
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onSelectAvatar: (String) -> Unit,
    onEquipHair: (String) -> Unit = {},
    onEquipClothes: (String) -> Unit = {},
    onEquipAccessory: (String) -> Unit = {},
    onBuyAvatarWithStars: (String, Int) -> Unit = { _, _ -> },
    onWatchAdForStars: () -> Unit = {}
) {
    val context = LocalContext.current
    var previewAvatarId by remember { mutableStateOf(userProfile.currentAvatarId) }
    var selectedGenderFilter by remember { mutableStateOf("Tất cả") }

    val allItems = ChibiAvatarItem.SAMPLE_AVATARS
    val filteredItems = remember(selectedGenderFilter) {
        when (selectedGenderFilter) {
            "Bé Gái" -> allItems.filter { it.category == "Bé Gái" }
            "Bé Trai" -> allItems.filter { it.category == "Bé Trai" }
            "Thú cưng" -> allItems.filter { it.category == "Thú cưng" }
            else -> allItems
        }
    }

    val previewProfile = userProfile.copy(currentAvatarId = previewAvatarId)
    val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == previewAvatarId }
        ?: ChibiAvatarItem.SAMPLE_AVATARS.first()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFFEFCE8),
        border = BorderStroke(3.dp, Color(0xFFEAB308))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFDC2626))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🎭 Tủ Đồ Nhân Vật Chibi",
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFFEF08A))
                            .border(1.dp, Color(0xFFEAB308), RoundedCornerShape(16.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐", fontSize = 14.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${userProfile.totalStars} Sao",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF854D0E),
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Đóng", tint = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Current Preview Avatar Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9C3)),
                border = BorderStroke(2.dp, Color(0xFFFDE047))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompositeAvatarView(
                        userProfile = previewProfile,
                        sizeDp = 90,
                        fontSizeSp = 50
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile.studentName.ifBlank { activeAvatar.name },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color(0xFF1E293B)
                        )
                        Text(
                            text = activeAvatar.name,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD97706)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                AdManager.triggerRewardedAction(context, userProfile) {
                                    onWatchAdForStars()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+30 ⭐ (Xem Ad Nhận Sao)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Gender / Category Filter Tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val filters = listOf("Tất cả", "Bé Gái", "Bé Trai", "Thú cưng")
                filters.forEach { filter ->
                    val isSelected = selectedGenderFilter == filter
                    val label = when (filter) {
                        "Bé Gái" -> "👧 Bé Gái"
                        "Bé Trai" -> "👦 Bé Trai"
                        "Thú cưng" -> "🐾 Thú cưng"
                        else -> "✨ Tất cả"
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFFDC2626) else Color(0xFFFEF08A))
                            .border(1.dp, if (isSelected) Color(0xFF991B1B) else Color(0xFFEAB308), RoundedCornerShape(12.dp))
                            .clickable { selectedGenderFilter = filter }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF854D0E)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Items List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredItems) { item ->
                    val isEquipped = userProfile.currentAvatarId == item.id
                    val isPreviewing = previewAvatarId == item.id
                    val isUnlocked = userProfile.isAdmin || (item.id in userProfile.unlockedAvatarIds) || (item.priceStars == 0)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { previewAvatarId = item.id },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(
                            width = if (isEquipped || isPreviewing) 2.dp else 1.dp,
                            color = if (isEquipped) Color(0xFFDC2626) else if (isPreviewing) Color(0xFF10B981) else Color(0xFFFDE047)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFEF08A)),
                                contentAlignment = Alignment.Center
                            ) {
                                ChibiImageView(
                                    assetFileName = item.assetFileName,
                                    contentDescription = item.name,
                                    fallbackEmoji = item.emojiIcon,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            // Name column
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = item.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = Color(0xFF0F172A)
                                    )
                                    if (item.priceStars == 0) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(Color(0xFF16A34A))
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text("FREE", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(6.dp))

                            if (isEquipped) {
                                Button(
                                    onClick = {},
                                    enabled = false,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "Đang dùng ✓",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else if (isUnlocked) {
                                Button(
                                    onClick = {
                                        previewAvatarId = item.id
                                        onSelectAvatar(item.id)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = "Bấm dùng ✓",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else {
                                // Locked character: 3 options (Mở vĩnh viễn | Thử 30⭐ | Thử Xem 🎬)
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    // Option 1: Mở vĩnh viễn (item.priceStars ⭐)
                                    Button(
                                        onClick = {
                                            if (userProfile.totalStars >= item.priceStars) {
                                                onBuyAvatarWithStars(item.id, item.priceStars)
                                                previewAvatarId = item.id
                                                onSelectAvatar(item.id)
                                            }
                                        },
                                        enabled = userProfile.totalStars >= item.priceStars,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFF59E0B),
                                            disabledContainerColor = Color(0xFFCBD5E1)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Mở vĩnh viễn (${item.priceStars} ⭐)",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    // Option 2: Dùng thử 1 lần bằng 30 Sao
                                    Button(
                                        onClick = {
                                            if (userProfile.totalStars >= 30) {
                                                onBuyAvatarWithStars("trial_${item.id}", 30)
                                                previewAvatarId = item.id
                                                onSelectAvatar(item.id)
                                            }
                                        },
                                        enabled = userProfile.totalStars >= 30,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFD97706),
                                            disabledContainerColor = Color(0xFFCBD5E1)
                                        ),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = "Thử 1 lần (30 ⭐)",
                                            fontSize = 9.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }

                                    // Option 3: Dùng thử 1 lần bằng Xem Video 🎬
                                    Button(
                                        onClick = {
                                            AdManager.triggerRewardedAction(context, userProfile) {
                                                previewAvatarId = item.id
                                                onSelectAvatar(item.id)
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(10.dp), tint = Color.White)
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Thử 1 lần (Xem 🎬)", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Footer Close Button
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Đóng Tủ Đồ", fontWeight = FontWeight.Bold, color = Color(0xFF334155))
            }
        }
    }
}
