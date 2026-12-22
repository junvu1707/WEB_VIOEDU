package com.vttd.onluyenvio.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.R
import com.vttd.onluyenvio.ScreenRoute
import com.vttd.onluyenvio.data.model.UserProfile

@Composable
fun WebDesktopLayout(
    currentRoute: ScreenRoute,
    userProfile: UserProfile,
    onNavigate: (ScreenRoute) -> Unit,
    onToggleSound: () -> Unit,
    onSaveAdminSettings: (freeRounds: Int, durationMins: Int) -> Unit = { _, _ -> },
    content: @Composable () -> Unit
) {
    var showJunvuAdminModal by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F172A), // Dark Slate Web Canvas
                        Color(0xFF1E293B),
                        Color(0xFF334155)
                    )
                )
            )
    ) {
        val isWideScreen = maxWidth >= 768.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // DESKTOP WEB NAVIGATION TOP HEADER BAR
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .border(1.dp, Color(0xFF334155))
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // LEFT: Web Logo & Title
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onNavigate(ScreenRoute.HOME) }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(2.dp, Color(0xFFF59E0B), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.app_logo),
                                contentDescription = "Logo",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .scale(1.2f),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "Ôn Luyện Vio",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFEF08A)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFF0284C7))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "WEB PC",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "Hệ thống Ôn luyện Học giỏi Toán, Tiếng Việt & Tiếng Anh",
                                fontSize = 11.sp,
                                color = Color(0xFF94A3B8)
                            )
                        }
                    }

                    // CENTER / NAVIGATION LINKS (On Wide Screens)
                    if (isWideScreen && currentRoute != ScreenRoute.SPLASH && currentRoute != ScreenRoute.EXAM) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WebNavTab(
                                label = "Trang Chủ",
                                icon = Icons.Default.Home,
                                isSelected = currentRoute == ScreenRoute.HOME,
                                onClick = { onNavigate(ScreenRoute.HOME) }
                            )
                            WebNavTab(
                                label = "Chọn Môn Thi",
                                icon = Icons.Default.MenuBook,
                                isSelected = currentRoute == ScreenRoute.SUBJECT_SELECTION,
                                onClick = { onNavigate(ScreenRoute.SUBJECT_SELECTION) }
                            )
                            WebNavTab(
                                label = "Bản Đồ Vòng Thi",
                                icon = Icons.Default.Map,
                                isSelected = currentRoute == ScreenRoute.CHALLENGE_MAP,
                                onClick = { onNavigate(ScreenRoute.CHALLENGE_MAP) }
                            )
                            WebNavTab(
                                label = "Cửa Hàng VIP",
                                icon = Icons.Default.WorkspacePremium,
                                isSelected = currentRoute == ScreenRoute.VIP_STORE,
                                onClick = { onNavigate(ScreenRoute.VIP_STORE) }
                            )
                        }
                    }

                    // RIGHT: Sound Toggle, Admin Settings & User Info
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (userProfile.isAdmin) {
                            // Admin Settings Button for junvu
                            IconButton(
                                onClick = { showJunvuAdminModal = true },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF2563EB))
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Cài đặt Admin",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Sound Button
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF334155))
                        ) {
                            Icon(
                                imageVector = if (userProfile.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                contentDescription = "Âm thanh",
                                tint = if (userProfile.soundEnabled) Color(0xFF4ADE80) else Color(0xFF94A3B8),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // User Stars Badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF451A03))
                                .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "⭐ ${userProfile.totalStars} Sao",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFFDE047)
                            )
                        }
                    }
                }
            }

            if (showJunvuAdminModal) {
                JunvuAdminSettingsModal(
                    userProfile = userProfile,
                    onDismiss = { showJunvuAdminModal = false },
                    onSaveSettings = onSaveAdminSettings
                )
            }

            // MAIN CONTAINER (Centered desktop web card container max 1240dp)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(if (isWideScreen) 16.dp else 0.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 1240.dp),
                    shape = if (isWideScreen) RoundedCornerShape(20.dp) else RoundedCornerShape(0.dp),
                    color = Color.White,
                    shadowElevation = if (isWideScreen) 8.dp else 0.dp
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun WebNavTab(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val bgColor = if (isSelected) Color(0xFF0284C7) else Color(0xFF334155)
    val textColor = if (isSelected) Color.White else Color(0xFFCBD5E1)

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = textColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.5.sp,
                fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}
