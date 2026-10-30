package com.example.ui.components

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChibiAvatarItem
import com.example.data.model.UserProfile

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
    var selectedCategory by remember { mutableStateOf("Hình Mẫu") }

    val categories = listOf("✨ Hình Mẫu", "💇 Kiểu Tóc", "👘 Quần Áo", "🎀 Phụ Kiện")

    val currentItems = when (selectedCategory) {
        "Kiểu Tóc", "💇 Kiểu Tóc" -> ChibiAvatarItem.HAIR_ITEMS
        "Quần Áo", "👘 Quần Áo" -> ChibiAvatarItem.CLOTHES_ITEMS
        "Phụ Kiện", "🎀 Phụ Kiện" -> ChibiAvatarItem.ACCESSORY_ITEMS
        else -> ChibiAvatarItem.SAMPLE_AVATARS
    }

    val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == userProfile.currentAvatarId }
        ?: ChibiAvatarItem.SAMPLE_AVATARS.first()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFFEFCE8), // Warm cream background matching Screenshots 1-4
        border = BorderStroke(3.dp, Color(0xFFEAB308))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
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
                        .background(Color(0xFFDC2626)) // Red header badge
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "🎭 Tủ Đồ & Cửa Hàng Sao",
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

            Spacer(modifier = Modifier.height(12.dp))

            // Current Active Avatar Card Preview (Dynamically updates when glasses, clothes, accessories change)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF9C3)),
                border = BorderStroke(2.dp, Color(0xFFFDE047))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CompositeAvatarView(
                        userProfile = userProfile,
                        sizeDp = 140,
                        fontSizeSp = 78
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userProfile.studentName.ifBlank { activeAvatar.name },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = Color(0xFF1E293B)
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Button(
                            onClick = onWatchAdForStars,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Movie, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("+30 ⭐ (Xem Video)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Tab Buttons Row (Matching Reference Screenshots)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.forEach { cat ->
                    val isSelected = selectedCategory == cat || selectedCategory.contains(cat.replace(Regex("[^a-zA-Z0-9 Á-ỹ]"), "").trim())

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) Color(0xFFDC2626) else Color(0xFFE0F2FE))
                            .clickable {
                                selectedCategory = cat.replace(Regex("[^a-zA-Z0-9 Á-ỹ]"), "").trim()
                            }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = cat,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF0369A1)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Items List
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(currentItems) { item ->
                    val isEquipped = when (item.category) {
                        "Kiểu Tóc" -> userProfile.equippedHairId == item.id
                        "Quần Áo" -> userProfile.equippedClothesId == item.id
                        "Phụ Kiện" -> userProfile.equippedAccessoryId == item.id
                        else -> userProfile.currentAvatarId == item.id
                    }

                    val isUnlocked = userProfile.isAdmin || userProfile.unlockedAvatarIds.contains(item.id) || item.priceStars == 0

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(
                            width = if (isEquipped) 2.dp else 1.dp,
                            color = if (isEquipped) Color(0xFFDC2626) else Color(0xFFFDE047)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFEF08A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(item.emojiIcon, fontSize = 32.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = item.description,
                                    fontSize = 11.sp,
                                    color = Color(0xFF64748B),
                                    lineHeight = 14.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            if (isEquipped) {
                                Button(
                                    onClick = {},
                                    enabled = false,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = if (item.category == "Hình Mẫu") "Đang chọn ✓" else "Đang dùng ✓",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else if (isUnlocked) {
                                Button(
                                    onClick = {
                                        when (item.category) {
                                            "Kiểu Tóc" -> onEquipHair(item.id)
                                            "Quần Áo" -> onEquipClothes(item.id)
                                            "Phụ Kiện" -> onEquipAccessory(item.id)
                                            else -> onSelectAvatar(item.id)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = if (item.category == "Hình Mẫu") "Chọn avatar" else "Mặc ngay",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            } else {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Button(
                                        onClick = {
                                            if (onBuyAvatarWithStars(item.id, item.priceStars) == Unit) {
                                                when (item.category) {
                                                    "Kiểu Tóc" -> onEquipHair(item.id)
                                                    "Quần Áo" -> onEquipClothes(item.id)
                                                    "Phụ Kiện" -> onEquipAccessory(item.id)
                                                    else -> onSelectAvatar(item.id)
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Đổi ${item.priceStars} ⭐", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Hoàn thành vòng thi để nhận thêm Sao!",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF64748B),
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Footer Close Button
            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Đóng Tủ Đồ", fontWeight = FontWeight.Bold, color = Color(0xFF334155))
            }
        }
    }
}
