package com.example.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.data.model.ChibiAvatarItem
import com.example.data.model.UserProfile
import com.example.data.model.VipTier
import com.example.ui.components.ChibiWardrobeModal
import com.example.ui.theme.*
import com.example.viewmodel.ExamState

@Composable
fun ResultScreen(
    finishedState: ExamState.Finished,
    userProfile: UserProfile,
    onRetryClick: () -> Unit,
    onHomeClick: () -> Unit,
    onSelectOtherExamClick: () -> Unit,
    onWatchAdRewardClick: () -> Unit,
    onSelectAvatar: (String) -> Unit,
    onEquipHair: (String) -> Unit = {},
    onEquipClothes: (String) -> Unit = {},
    onEquipAccessory: (String) -> Unit = {},
    onBuyAvatarWithStars: (String, Int) -> Unit
) {
    var showDetailedReview by remember { mutableStateOf(false) }
    var showWardrobeModal by remember { mutableStateOf(false) }
    var adRewarded by remember { mutableStateOf(false) }

    val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == userProfile.currentAvatarId }
        ?: ChibiAvatarItem.SAMPLE_AVATARS.first()

    val mins = finishedState.timeTakenSeconds / 60
    val secs = finishedState.timeTakenSeconds % 60
    val timeFormatted = "${mins} phút ${secs} giây"

    // Calculate accuracy percentage
    val accuracyPct = if (finishedState.totalQuestions > 0) {
        (finishedState.correctCount * 100) / finishedState.totalQuestions
    } else 0

    // Find weak topics if any
    val wrongQuestions = finishedState.questionResults.filter { !it.isCorrect }
    val weakTopicName = if (wrongQuestions.isNotEmpty()) {
        val sampleWrong = wrongQuestions.first()
        when (sampleWrong.question.type) {
            "noi" -> "Nối cặp từ & Thành ngữ"
            "sx" -> "Sắp xếp câu & Thứ tự phép tính"
            "dt" -> "Điền số & Từ ngữ chính tả"
            "chon" -> "Chọn nhiều đáp án đúng"
            else -> "Lý thuyết cơ bản ${sampleWrong.question.subject.uppercase()}"
        }
    } else "Bé làm bài rất xuất sắc! Không có chuyên đề yếu."

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF15803D)) // Green header background matching Image 2
            .verticalScroll(rememberScrollState())
    ) {
        // TOP HEADER BAR (Matching Image 2)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar & Name
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showWardrobeModal = true }
                ) {
                    com.example.ui.components.CompositeAvatarView(
                        userProfile = userProfile,
                        sizeDp = 38,
                        fontSizeSp = 22
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = userProfile.studentName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFB91C1C))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Lớp ${userProfile.selectedGrade}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFF59E0B))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("VIP 2", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }

                // Right Bar Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("👑", fontSize = 16.sp)

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF78350F))
                            .clickable { showWardrobeModal = true }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐", fontSize = 13.sp)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${userProfile.totalStars}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // MAIN CERTIFICATE CONTAINER CARD (Matching Image 2)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFFFFFBEB), // Cream background as in Image 2
            border = BorderStroke(3.dp, Color(0xFFFDE047))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ACTION BUTTONS GRID (Matching Image 2 top buttons)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Trang chủ Button
                    Button(
                        onClick = onHomeClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Text("🏠 Trang chủ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }

                    // Thi đề khác Button
                    Button(
                        onClick = onSelectOtherExamClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Text("🎲 Thi đề khác", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // +30 Stars Watch Video Button
                    Button(
                        onClick = {
                            if (!adRewarded) {
                                adRewarded = true
                                onWatchAdRewardClick()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Text(
                            text = if (adRewarded) "✓ Đã nhận +30 ⭐" else "🎬 +30 ⭐ (Xem Video)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    // Tủ Đồ Chibi Button
                    Button(
                        onClick = { showWardrobeModal = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        Text("🎭 Tủ Đồ (⭐ ${userProfile.totalStars})", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // SCROLL / BANNER ICON & TITLE
                Text("📜", fontSize = 36.sp)

                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFB91C1C))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "BẢNG VÀNG TRẠNG NGUYÊN NHÍ - 2026",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Học Sĩ Chăm Chỉ",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF78350F)
                )

                Text(
                    text = "Chúc mừng thí sinh ${userProfile.studentName} đã hoàn thành Thử thách!",
                    fontSize = 12.sp,
                    color = Color(0xFF475569)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // CARD 1: KẾT QUẢ THI (Matching Image 2)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, Color(0xFFFDE047))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "KẾT QUẢ THI", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF334155))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFEF08A))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("ĐIỂM SỐ", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF854D0E))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🏆", fontSize = 32.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${finishedState.totalScore} / ${finishedState.totalQuestions * 10} đ",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFDC2626)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Divider(color = Color(0xFFE2E8F0))
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sao thưởng:", fontSize = 12.sp, color = Color(0xFF64748B))
                            Text("+${finishedState.starsEarned} ⭐", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CARD 2: THỜI GIAN LÀM (Matching Image 2)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, Color(0xFFBAE6FD))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "THỜI GIAN LÀM", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF334155))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFE0F2FE))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("THỜI GIAN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⏱️", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = timeFormatted,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Divider(color = Color(0xFFE2E8F0))
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Đúng / Tổng:", fontSize = 12.sp, color = Color(0xFF64748B))
                            Text("${finishedState.correctCount} / ${finishedState.totalQuestions} câu", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0284C7))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // CARD 3: CHUYÊN ĐỀ CẦN RÈN LUYỆN (Matching Image 2)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, Color(0xFFFECDD3))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "CHUYÊN ĐỀ CẦN RÈN LUYỆN", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF991B1B))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFECDD3))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("CẦN ÔN TẬP", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF991B1B))
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🎯", fontSize = 28.sp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = weakTopicName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF991B1B)
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Divider(color = Color(0xFFE2E8F0))
                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Tỷ lệ chính xác: $accuracyPct%. Bé nên xem lại lý thuyết phần này.",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Detailed Review Drawer Toggle
                TextButton(onClick = { showDetailedReview = !showDetailedReview }) {
                    Icon(
                        if (showDetailedReview) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (showDetailedReview) "Ẩn đáp án chi tiết" else "Xem đáp án chi tiết (${finishedState.questionResults.size} câu)")
                }

                AnimatedVisibility(visible = showDetailedReview) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        finishedState.questionResults.forEachIndexed { index, result ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (result.isCorrect) Color(0xFFDCFCE7) else Color(0xFFFEE2E2)
                                )
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Câu ${index + 1}: ${result.question.question}", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    Text("Bạn chọn: ${result.userAnswerStr}", fontSize = 11.sp)
                                    if (!result.isCorrect) {
                                        Text("Đáp án đúng: ${result.question.answer}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Wardrobe Modal
    if (showWardrobeModal) {
        ChibiWardrobeModal(
            userProfile = userProfile,
            onDismiss = { showWardrobeModal = false },
            onSelectAvatar = { id ->
                onSelectAvatar(id)
                showWardrobeModal = false
            },
            onEquipHair = onEquipHair,
            onEquipClothes = onEquipClothes,
            onEquipAccessory = onEquipAccessory,
            onBuyAvatarWithStars = { id, stars ->
                onBuyAvatarWithStars(id, stars)
            },
            onWatchAdForStars = {}
        )
    }
}
