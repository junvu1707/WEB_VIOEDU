package com.vttd.onluyenvio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.data.model.ChibiAvatarItem
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier

@Composable
fun AccountInfoModal(
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onVipStoreClick: () -> Unit,
    onWardrobeClick: () -> Unit,
    onBadgesClick: () -> Unit = {},
    onToggleSound: () -> Unit,
    onUpdateStudentName: (String) -> Unit = {},
    onSaveAdminSettings: (freeRounds: Int, durationMins: Int) -> Unit = { _, _ -> },
    historyList: List<com.vttd.onluyenvio.data.model.ExamHistoryRecord> = emptyList(),
    onActivateCode: (code: String, email: String, password: String) -> Pair<Boolean, String> = { _, _, _ -> Pair(false, "") }
) {
    var showEditNameDialog by remember { mutableStateOf(false) }
    var showPrivacyPolicyModal by remember { mutableStateOf(false) }
    var showAdminSettingsModal by remember { mutableStateOf(false) }
    var showExamHistoryModal by remember { mutableStateOf(false) }
    var showLoginActivationModal by remember { mutableStateOf(false) }
    var inputName by remember { mutableStateOf(userProfile.studentName) }

    val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == userProfile.currentAvatarId }
        ?: ChibiAvatarItem.SAMPLE_AVATARS.first()

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(3.dp, Color(0xFFFDE047))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0369A1))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "THÔNG TIN TÀI KHOẢN",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF0F172A)
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Đóng", tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Large Avatar & Name Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color(0xFFFDE047))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CompositeAvatarView(
                        userProfile = userProfile,
                        modifier = Modifier.clickable { onWardrobeClick() },
                        sizeDp = 72,
                        fontSizeSp = 42
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.clickable { showEditNameDialog = true }
                    ) {
                        Text(
                            text = userProfile.displayName,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(Icons.Default.Edit, contentDescription = "Đổi ID / Tên", tint = Color(0xFF0284C7), modifier = Modifier.size(16.dp))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF78350F))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Đang học: Lớp ${userProfile.selectedGrade}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        val statusBg = if (userProfile.isAdmin) Color(0xFF2563EB) else Color(0xFF10B981)
                        val statusText = if (userProfile.isAdmin) "ADMIN VIP ⚡" else when (userProfile.vipTier) {
                            VipTier.SIEU_VIP -> "SIÊU VIP TOÀN DIỆN 👑"
                            VipTier.VIP_LEVEL_2 -> "VIP 2 TRỌN ĐỜI"
                            VipTier.VIP_LEVEL_1 -> "VIP 1 (HỌC KỲ)"
                            VipTier.FREE -> "Tài Khoản Thường"
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(statusBg)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = statusText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            if (showEditNameDialog) {
                AlertDialog(
                    onDismissRequest = { showEditNameDialog = false },
                    title = { Text("Đổi Tên Tài Khoản", fontWeight = FontWeight.Bold) },
                    text = {
                        Column {
                            Text("Nhập tên hiển thị của học sinh trên ứng dụng:", fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedTextField(
                                value = inputName,
                                onValueChange = { inputName = it },
                                singleLine = true,
                                label = { Text("Tên tài khoản học sinh") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                onUpdateStudentName(inputName.trim())
                                showEditNameDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                        ) {
                            Text("Lưu Tên")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditNameDialog = false }) {
                            Text("Hủy")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats summary card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF08A))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⭐ Sao Tích Lũy", fontSize = 11.sp, color = Color(0xFF78350F))
                        Text("${userProfile.totalStars}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFFD97706))
                    }

                    Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color(0xFFEAB308)))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🪙 Xu Thưởng", fontSize = 11.sp, color = Color(0xFF78350F))
                        Text("${userProfile.coins}", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFFD97706))
                    }

                    Box(modifier = Modifier.width(1.dp).height(32.dp).background(Color(0xFFEAB308)))

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("📜 Đã Thi", fontSize = 11.sp, color = Color(0xFF78350F))
                        Text("${userProfile.completedExamsCount} bài", fontSize = 18.sp, fontWeight = FontWeight.Black, color = Color(0xFF15803D))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        onDismiss()
                        onVipStoreClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("NÂNG CẤP VIP TÀI KHOẢN", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Button(
                    onClick = {
                        onDismiss()
                        onBadgesClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🏆 HUY HIỆU THÀNH TÍCH HỌC TẬP", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Button(
                    onClick = {
                        onDismiss()
                        onWardrobeClick()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🎭 TỦ ĐỒ CHIBI & PHỤ KIỆN", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Button(
                    onClick = { showExamHistoryModal = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("📜 LỊCH SỬ BÀI THI & ĐIỂM SỐ", fontWeight = FontWeight.Bold, color = Color.White)
                }

                Button(
                    onClick = { showLoginActivationModal = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("🔑 ĐĂNG NHẬP / KÍCH HOẠT VIP", fontWeight = FontWeight.Bold, color = Color.White)
                }

                OutlinedButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        if (userProfile.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (userProfile.soundEnabled) "Âm Thanh: ĐANG BẬT 🔊" else "Âm Thanh: ĐÃ TẮT 🔇", fontSize = 12.sp)
                }

                if (userProfile.isAdmin) {
                    Button(
                        onClick = { showAdminSettingsModal = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("⚙️ CÀI ĐẶT QUYỀN ADMIN (JUNVU)", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                OutlinedButton(
                    onClick = { showPrivacyPolicyModal = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF0284C7))
                ) {
                    Icon(Icons.Default.Security, contentDescription = null, tint = Color(0xFF0284C7))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("CHÍNH SÁCH BẢO MẬT & BẢN QUYỀN 🔒", fontWeight = FontWeight.Bold, color = Color(0xFF0284C7), fontSize = 11.5.sp)
                }
            }

            if (showExamHistoryModal) {
                ExamHistoryModal(
                    historyList = historyList,
                    onDismiss = { showExamHistoryModal = false }
                )
            }

            if (showLoginActivationModal) {
                LoginActivationModal(
                    userProfile = userProfile,
                    onDismiss = { showLoginActivationModal = false },
                    onActivateCode = onActivateCode
                )
            }

            if (showPrivacyPolicyModal) {
                PrivacyPolicyModal(
                    onDismiss = { showPrivacyPolicyModal = false }
                )
            }

            if (showAdminSettingsModal) {
                JunvuAdminSettingsModal(
                    userProfile = userProfile,
                    onDismiss = { showAdminSettingsModal = false },
                    onSaveSettings = onSaveAdminSettings
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCBD5E1)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Đóng", fontWeight = FontWeight.Bold, color = Color(0xFF334155))
            }
        }
    }
}

