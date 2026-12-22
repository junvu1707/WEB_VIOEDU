package com.vttd.onluyenvio.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier
import com.vttd.onluyenvio.data.repository.PreferencesRepository

@Composable
fun VipStoreScreen(
    userProfile: UserProfile,
    onBackClick: () -> Unit,
    onBuyVipPackage: (VipTier) -> Unit,
    onRegisterVip: (accountName: String, parentEmail: String, tier: VipTier) -> Unit = { _, _, _ -> },
    onRestoreVip: (accountName: String, parentEmail: String) -> Pair<Boolean, String> = { _, _ -> Pair(false, "") }
) {
    BackHandler { onBackClick() }

    val context = LocalContext.current
    val prefsRepo = remember { PreferencesRepository(context) }

    var selectedTierToBuy by remember { mutableStateOf<VipTier?>(null) }
    var showActivationModal by remember { mutableStateOf(false) }

    var inputAccountName by remember { mutableStateOf(userProfile.studentName) }
    var inputParentEmail by remember { mutableStateOf("") }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessFeedback by remember { mutableStateOf(true) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x99000000)),
        contentAlignment = Alignment.Center
    ) {
        // MAIN VIP MODAL CARD (Matching Screenshot 1)
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(3.dp, Color(0xFFFDE047)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.92f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Right Close Icon 'X'
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Đóng",
                        tint = Color(0xFF94A3B8)
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Golden Crown Icon Box
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color(0xFFFEF08A))
                            .border(2.dp, Color(0xFFFDE047), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👑", fontSize = 34.sp)
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "NÂNG CẤP TÀI KHOẢN VIP",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF78350F)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Trải nghiệm học tập & ôn luyện đỉnh cao không giới hạn",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF475569)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // CARD GÓI VIP 1 (49.000đ - Screenshot 1)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, Color(0xFFFEF08A))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("⭐", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Gói VIP 1 (1 Năm)",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF1E293B)
                                    )
                                }
                                Text(
                                    text = "49.000đ",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFDC2626)
                                )
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            VipBulletItem("Mở khóa toàn bộ vòng thi lớp được chọn trong 1 năm")
                            VipBulletItem("Xem đáp án chi tiết và mẹo làm bài chuẩn tất cả các đề")

                            Spacer(modifier = Modifier.height(12.dp))

                            Button(
                                onClick = {
                                    selectedTierToBuy = VipTier.VIP_LEVEL_1
                                    showActivationModal = true
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                            ) {
                                Text("Kích Hoạt VIP 1 (1 Năm - 49k)", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // CARD GÓI VIP 2 (3 Năm - 1 Cấp Học)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                            border = BorderStroke(2.dp, Color(0xFFEF4444))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("👑", fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Gói VIP 2 (3 Năm - 1 Cấp Học)",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF1E293B)
                                        )
                                    }
                                    Text(
                                        text = "99.000đ",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFFDC2626)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                VipBulletItem("TẤT CẢ quyền lợi của VIP 1 trong 3 NĂM", isBold = true)
                                VipBulletItem("Mở khóa toàn bộ các lớp trong 1 cấp học (Tiểu học / THCS)", isBold = true)
                                VipBulletItem("TỰ ĐỘNG KHÔNG QUẢNG CÁO 100%", isBold = true, textColor = Color(0xFF16A34A))

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        selectedTierToBuy = VipTier.VIP_LEVEL_2
                                        showActivationModal = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                                ) {
                                    Text("Nâng Cấp VIP 2 (3 Năm - 99k)", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                        }

                        // ƯU ĐÃI NHẤT BADGE
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(RoundedCornerShape(topEnd = 16.dp, bottomStart = 10.dp))
                                .background(Color(0xFFDC2626))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ƯU ĐÃI NHẤT",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // CARD GÓI SIÊU VIP (9 Lớp - 5 Năm)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF3E8FF)),
                            border = BorderStroke(2.dp, Color(0xFF7C3AED))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("🚀", fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Gói SIÊU VIP (9 Lớp - 5 Năm)",
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF5B21B6)
                                        )
                                    }
                                    Text(
                                        text = "149.000đ",
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF7C3AED)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                VipBulletItem("Mở khóa TOÀN BỘ 9 KHỐI LỚP (Lớp 1 đến Lớp 9) trong 5 NĂM", isBold = true, textColor = Color(0xFF6D28D9))
                                VipBulletItem("Mở khóa 100% Trang Phục & Phụ Kiện Chibi", isBold = true)
                                VipBulletItem("Tự động gửi thông tin kích hoạt về junvu1707@gmail.com qua FormSubmit")

                                Spacer(modifier = Modifier.height(12.dp))

                                Button(
                                    onClick = {
                                        selectedTierToBuy = VipTier.SIEU_VIP
                                        showActivationModal = true
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                                ) {
                                    Text("Nâng Cấp SIÊU VIP (5 Năm - 149k)", fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                }
                            }
                        }

                        // HOT BADGE
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .clip(RoundedCornerShape(topEnd = 16.dp, bottomStart = 10.dp))
                                .background(Color(0xFF7C3AED))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "HOT KHUYÊN DÙNG",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // BOTTOM ACTION ROW (Screenshot 1: Link "Nhập mã kích hoạt / ID" and Button "Đóng")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Nhập mã kích hoạt / ID",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0284C7),
                            textDecoration = TextDecoration.Underline,
                            modifier = Modifier
                                .clickable {
                                    if (selectedTierToBuy == null) {
                                        selectedTierToBuy = VipTier.VIP_LEVEL_2
                                    }
                                    showActivationModal = true
                                }
                                .padding(vertical = 6.dp)
                        )

                        Button(
                            onClick = onBackClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = Color(0xFF334155)),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)
                        ) {
                            Text("Đóng", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // DISCLAIMER CARD
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                    ) {
                        Text(
                            text = "⚠️ Tuyên bố độc lập: Gói VIP hỗ trợ mở khóa tính năng ứng dụng Ôn Luyện Vio. Phần mềm hoàn toàn độc lập và KHÔNG LIÊN QUAN đến cuộc thi VioEdu hay bất kỳ đơn vị tổ chức cuộc thi trực tuyến nào.",
                            fontSize = 10.5.sp,
                            color = Color(0xFF991B1B),
                            lineHeight = 15.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }

    // LOGIN & VIP ACTIVATION MODAL (3 Input fields)
    if (showActivationModal) {
        com.vttd.onluyenvio.ui.components.LoginActivationModal(
            userProfile = userProfile,
            onDismiss = { showActivationModal = false },
            onActivateCode = { code, email, pass ->
                prefsRepo.activateVipWithCode(code, email, pass)
            }
        )
    }

    // Feedback Dialog
    feedbackMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { feedbackMessage = null },
            title = {
                Text(
                    text = if (isSuccessFeedback) "Thông Báo Thành Công ✨" else "Thông Báo ⚠️",
                    fontWeight = FontWeight.Bold,
                    color = if (isSuccessFeedback) Color(0xFF059669) else Color(0xFFDC2626)
                )
            },
            text = { Text(msg, fontSize = 13.5.sp) },
            confirmButton = {
                Button(
                    onClick = { feedbackMessage = null },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isSuccessFeedback) Color(0xFF059669) else Color(0xFFDC2626))
                ) {
                    Text("Đóng")
                }
            }
        )
    }
}

@Composable
private fun VipBulletItem(
    text: String,
    isBold: Boolean = false,
    textColor: Color = Color(0xFF334155)
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Text("✓ ", fontSize = 13.sp, fontWeight = FontWeight.Black, color = Color(0xFF16A34A))
        Text(
            text = text,
            fontSize = 12.5.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = textColor
        )
    }
}
