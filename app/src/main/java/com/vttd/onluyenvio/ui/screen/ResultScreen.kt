package com.vttd.onluyenvio.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.data.model.ChibiAvatarItem
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier
import com.vttd.onluyenvio.ui.components.ChibiWardrobeModal
import com.vttd.onluyenvio.viewmodel.ExamState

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
    BackHandler { onHomeClick() }

    LaunchedEffect(Unit) {
        if (finishedState.correctCount > 0) {
            com.vttd.onluyenvio.util.SoundManager.playVictoryFanfare(userProfile.soundEnabled)
        }
    }

    var showWardrobeModal by remember { mutableStateOf(false) }

    // Mặc định mở khóa nếu là Tài khoản VIP 1 trở lên hoặc Admin
    val isDefaultUnlocked = userProfile.isAdmin || userProfile.vipTier != VipTier.FREE
    var isAdUnlocked by remember { mutableStateOf(false) }
    val isUnlocked = isDefaultUnlocked || isAdUnlocked

    val mins = finishedState.timeTakenSeconds / 60
    val secs = finishedState.timeTakenSeconds % 60
    val timeFormatted = String.format(java.util.Locale.ROOT, "%d phút %02d giây", mins, secs)

    // Calculate accuracy percentage
    val accuracyPct = if (finishedState.totalQuestions > 0) {
        (finishedState.correctCount * 100) / finishedState.totalQuestions
    } else 0

    // Dynamic Honor Milestone Title & Description (Thiết kế danh hiệu vinh danh độc quyền Vio)
    val (honorTitle, honorBadge, honorShortDesc, adviceMessage) = when {
        finishedState.correctCount == finishedState.totalQuestions && finishedState.totalQuestions > 0 -> {
            Tuple4(
                "Ngôi Sao Tri Thức Vio",
                "🌟",
                "Xuất sắc đạt điểm tuyệt đối!",
                "Bé làm bài rất tuyệt vời và đạt điểm số tối đa! Mèo Con Vio vô cùng tự hào về thành tích học tập đỉnh cao của bé!"
            )
        }
        accuracyPct >= 70 -> {
            Tuple4(
                "Chiến Binh Thông Thái Vio",
                "🥇",
                "Thành tích rất tốt!",
                "Bé có tư duy rất nhạy bén và hoàn thành bài thi rất tốt! Hãy tiếp tục rèn luyện để vươn tới mốc điểm tuyệt đối trong lần thi sau nha!"
            )
        }
        accuracyPct >= 40 -> {
            Tuple4(
                "Mèo Con Chăm Học",
                "📘",
                "Hoàn thành bài thi tích cực",
                "Bé đã nỗ lực hoàn thành bài thi rất tích cực. Hãy tiếp tục ôn luyện các dạng bài chưa đạt điểm tối đa để đạt kết quả cao hơn nhé!"
            )
        }
        else -> {
            Tuple4(
                "Mầm Xanh Tri Thức",
                "🌱",
                "Nỗ lực trải nghiệm bài thi",
                "Mỗi lần thử sức là một cơ hội rèn luyện kiến thức bổ ích. Bé đừng nản lòng, hãy bấm nút \"Thi Lại Đề Khác\" bên dưới để thử sức lại nha!"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBEB)) // Tông màu Cream/Vàng ấm áp chuẩn Ôn Luyện Vio
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // TOP AVATAR & NAVIGATION HEADER (Trang Chủ & Thi Đề Khác ở 2 bên Chibi Avatar)
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header Row: Trang Chủ (Left) - Avatar (Center) - Thi Đề Khác (Right)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Button: 🏠 Trang Chủ
                Button(
                    onClick = onHomeClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🏠", fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Trang Chủ", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Center Avatar Profile
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .clickable { showWardrobeModal = true }
                ) {
                    com.vttd.onluyenvio.ui.components.CompositeAvatarView(
                        userProfile = userProfile,
                        sizeDp = 72,
                        fontSizeSp = 42
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right Button: 🎲 Thi Đề Khác
                Button(
                    onClick = onSelectOtherExamClick,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🎲", fontSize = 13.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Thi Đề Khác", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Đổi tên Bảng Vàng tránh trùng lặp bản quyền app khác: BẢNG VÀNG VINH DANH VIO
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFEA580C)) // Tông Cam Chủ Đạo Ôn Luyện Vio
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "BẢNG VÀNG VINH DANH VIO",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Khối Lớp ${userProfile.selectedGrade}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF78350F)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = honorTitle,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFF78350F)
            )

            Text(
                text = "Thí sinh ${userProfile.displayName} vừa hoàn thành đề thi.",
                fontSize = 12.sp,
                color = Color(0xFF64748B)
            )
        }

        // 3 STAT CARDS GRID (Thẻ Thống kê 3 Cột)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // CARD 1: KẾT QUẢ THI
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, Color(0xFFFDE047))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFEF08A))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("ĐIỂM SỐ", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF854D0E))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🏆", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(text = "KẾT QUẢ THI", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                            Text(
                                text = "${finishedState.totalScore}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFFEA580C)
                            )
                        }
                    }

                    Text(
                        text = "Thưởng: +${finishedState.starsEarned} ⭐",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD97706)
                    )
                }
            }

            // CARD 2: THỜI GIAN LÀM
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, Color(0xFFBAE6FD))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE0F2FE))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("THỜI GIAN", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0369A1))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("⏱️", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(text = "THỜI GIAN LÀM", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
                            Text(
                                text = timeFormatted,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }

                    Text(
                        text = "Đúng / Tổng: ${finishedState.correctCount}/${finishedState.totalQuestions}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0284C7)
                    )
                }
            }

            // CARD 3: DANH HIỆU VINH DANH
            Card(
                modifier = Modifier
                    .weight(1f)
                    .height(130.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, Color(0xFFFED7AA))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFFEDD5))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text("VINH DANH", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9A3412))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(honorBadge, fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(text = "DANH HIỆU", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9A3412))
                            Text(
                                text = honorTitle,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9A3412),
                                maxLines = 2
                            )
                        }
                    }

                    Text(
                        text = honorShortDesc,
                        fontSize = 9.5.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1
                    )
                }
            }
        }

        // SECTION 1: ĐÁNH GIÁ NĂNG LỰC & ĐỀ XUẤT ÔN LUYỆN
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, Color(0xFFFDE047))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("📊", fontSize = 24.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Đánh Giá Năng Lực & Đề Xuất Ôn Luyện",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF78350F)
                            )
                            Text(
                                text = "Phân tích tự động dựa trên kết quả làm bài của bé",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFEF3C7))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = honorTitle,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                    }
                }

                // Độ chính xác theo từng dạng bài
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    border = BorderStroke(1.dp, Color(0xFFFDE047))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "📈 Tỷ lệ chính xác theo dạng câu hỏi:",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF78350F)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        if (finishedState.correctCount == 0 && finishedState.totalQuestions > 0) {
                            Text(
                                text = "Chưa có dữ liệu làm bài do bé chưa thực hiện câu hỏi nào trước khi nộp bài.",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            )
                        } else {
                            val typeResults = finishedState.questionResults.groupBy { it.question.type }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                typeResults.forEach { (type, list) ->
                                    val correctInType = list.count { it.isCorrect }
                                    val typePct = (correctInType * 100) / list.size
                                    val typeLabel = when (type) {
                                        "tn" -> "Trắc nghiệm 1 đáp án"
                                        "dt" -> "Điền từ / Điền số"
                                        "noi" -> "Nối cặp tương ứng"
                                        "sx" -> "Sắp xếp thứ tự"
                                        "chon" -> "Chọn nhiều đáp án"
                                        else -> "Cơ bản"
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(typeLabel, fontSize = 11.5.sp, fontWeight = FontWeight.Medium, color = Color(0xFF334155))
                                        Text("$correctInType/${list.size} câu ($typePct%)", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = if (typePct >= 70) Color(0xFF16A34A) else Color(0xFFDC2626))
                                    }
                                }
                            }
                        }
                    }
                }

                // Gợi ý từ Mèo Con Vio (Sử dụng biểu tượng nhận diện độc quyền của Ôn Luyện Vio)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEFCE8)),
                    border = BorderStroke(1.dp, Color(0xFFFDE047))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🐱", fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Gợi ý từ Mèo Con Vio:",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78350F)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = adviceMessage,
                            fontSize = 11.5.sp,
                            color = Color(0xFF475569),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // SECTION 2: LỜI GIẢI CHI TIẾT & MẸO LÀM BÀI
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = Color.White,
            border = BorderStroke(1.5.dp, Color(0xFFFDE047))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Section Header Row with Lock/Unlock Badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📑", fontSize = 22.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Lời Giải Chi Tiết & Mẹo Làm Bài",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF78350F)
                        )
                    }

                    // Lock/Unlock status badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isUnlocked) Color(0xFFDCFCE7) else Color(0xFFFEF3C7))
                            .border(1.dp, if (isUnlocked) Color(0xFF16A34A) else Color(0xFFF59E0B), RoundedCornerShape(12.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isUnlocked) "🔓 Đã mở khóa" else "🔒 Đang khóa",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isUnlocked) Color(0xFF166534) else Color(0xFF92400E)
                        )
                    }
                }

                if (!isUnlocked) {
                    // LOCKED STATE CARD
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.5.dp, Color(0xFFFDE047), RoundedCornerShape(16.dp))
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("🔒", fontSize = 42.sp)

                            Text(
                                text = "Mở Khóa Lời Giải Chi Tiết Toàn Bộ Đề Thi",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF78350F),
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = "Xem toàn bộ đáp án đúng, mẹo phân tích bẫy đề thi và ghi chú ngữ pháp chuyên sâu cho từng câu.",
                                fontSize = 12.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center,
                                lineHeight = 16.sp
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            // Green Button: Xem 1 Video Miễn Phí
                            Button(
                                onClick = {
                                    com.vttd.onluyenvio.util.AdManager.triggerRewardedAction(userProfile) {
                                        isAdUnlocked = true
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .height(46.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🎬", fontSize = 16.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Xem 1 Video Miễn Phí",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // UNLOCKED STATE: SHOW ALL SOLUTIONS & EXPLANATIONS
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        finishedState.questionResults.forEachIndexed { index, result ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (result.isCorrect) Color(0xFFF0FDF4) else Color(0xFFFEF2F2)
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (result.isCorrect) Color(0xFF86EFAC) else Color(0xFFFCA5A5)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Câu ${index + 1}",
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp,
                                            color = Color(0xFF0F172A)
                                        )

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (result.isCorrect) Color(0xFFDCFCE7) else Color(0xFFFEE2E2))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = if (result.isCorrect) "✅ Đúng (+10đ)" else "❌ Chưa chính xác",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (result.isCorrect) Color(0xFF166534) else Color(0xFF991B1B)
                                            )
                                        }
                                    }

                                    Text(
                                        text = result.question.question,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1E293B)
                                    )

                                    Divider(color = Color(0xFFE2E8F0))

                                    Text(
                                        text = "Bạn chọn: ${result.userAnswerStr}",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (result.isCorrect) Color(0xFF16A34A) else Color(0xFFDC2626)
                                    )

                                    if (!result.isCorrect && result.question.answer.isNotBlank()) {
                                        Text(
                                            text = "Đáp án đúng: ${result.question.answer}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF16A34A)
                                        )
                                    }

                                    // Mẹo làm bài & Lời giải chi tiết
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFFFEFCE8))
                                            .border(1.dp, Color(0xFFFDE047), RoundedCornerShape(10.dp))
                                            .padding(10.dp)
                                    ) {
                                        Column {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text("💡", fontSize = 14.sp)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Mẹo làm bài & Lời giải chi tiết:",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF854D0E)
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = result.question.explanation,
                                                fontSize = 11.5.sp,
                                                color = Color(0xFF475569),
                                                lineHeight = 15.sp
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

        // BOTTOM ACTION BUTTONS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = onSelectOtherExamClick,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C))
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Thi Lại Đề Khác", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onHomeClick,
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Icon(Icons.Default.Home, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Về Trang Chủ", fontSize = 14.sp, fontWeight = FontWeight.Bold)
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

private data class Tuple4<A, B, C, D>(
    val a: A,
    val b: B,
    val c: C,
    val d: D
)
