package com.example.ui.screen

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChallengeStage
import com.example.data.model.ChibiAvatarItem
import com.example.data.model.Subject
import com.example.data.model.UserProfile
import com.example.data.model.VipTier
import com.example.ui.components.AccountInfoModal
import com.example.ui.components.AchievementBadgesModal
import com.example.ui.components.ChibiWardrobeModal
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    onGradeSelected: (Int) -> Unit,
    onStartExamClick: (grade: Int, subjects: List<String>, round: Int) -> Unit,
    onVipStoreClick: () -> Unit,
    onSelectAvatar: (String) -> Unit,
    onBuyAvatarWithStars: (String, Int) -> Unit,
    onToggleSound: () -> Unit
) {
    var selectedGrade by remember { mutableStateOf(userProfile.selectedGrade) }
    var selectedSubjects by remember { mutableStateOf(mutableSetOf("toan", "tv", "tta", "ta")) }
    var showWardrobeModal by remember { mutableStateOf(false) }
    var showAccountModal by remember { mutableStateOf(false) }
    var showBadgesModal by remember { mutableStateOf(false) }
    var showAdDialogForRound by remember { mutableStateOf<Int?>(null) }

    val subjects = Subject.getAllSubjects(selectedGrade)
    val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == userProfile.currentAvatarId }
        ?: ChibiAvatarItem.SAMPLE_AVATARS.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBEB)) // Warm Pastel Cream/Gold Background matching screenshots
            .verticalScroll(rememberScrollState())
    ) {
        // TOP RED-GOLD GRADIENT HEADER BAR (Matching Reference Screenshots)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFB91C1C), Color(0xFFD97706))
                    )
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User Avatar, Name & Badges
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showAccountModal = true }
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFEF08A))
                            .border(2.dp, Color(0xFFEAB308), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(activeAvatar.emojiIcon, fontSize = 22.sp)
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (userProfile.studentName.length > 8) "A" else userProfile.studentName,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Icon(Icons.Default.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF78350F)) // Brown grade pill
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("Lớp $selectedGrade", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF15803D)) // Green status pill matching screenshot
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = when (userProfile.vipTier) {
                                    VipTier.VIP_LEVEL_2 -> "VIP 2"
                                    VipTier.VIP_LEVEL_1 -> "VIP 1"
                                    VipTier.FREE -> "Thường"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Right Bar Controls (Crown, Stars, Badges, Sound)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                            .clickable { showBadgesModal = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🏆", fontSize = 15.sp)
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF59E0B))
                            .clickable { onVipStoreClick() },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👑", fontSize = 15.sp)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF78350F))
                            .clickable { showWardrobeModal = true }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⭐", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${userProfile.totalStars}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF78350F))
                            .clickable { onToggleSound() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (userProfile.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                            contentDescription = "Âm thanh",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {

            // MAIN HERO CARD (Matching Reference Screenshot Logo & Golden Border)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color(0xFFFDE047))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left Circular Logo Badge
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFEF9C3))
                                .border(3.dp, Color(0xFFFDE047), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("👦🏻👧🏻", fontSize = 26.sp)
                                Text("📖📜", fontSize = 14.sp)
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Center Title & Subtitle
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ôn Luyện Vio",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF991B1B)
                            )

                            Text(
                                text = "Lớp 1 - Lớp 9",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF15803D)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFF1F5F9))
                                    .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "DÀNH CHO HỌC SINH & GIÁO VIÊN",
                                    fontSize = 8.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF475569)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Right Buttons: Huy Hiệu, Tài Khoản & Tủ Đồ
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            // Button 1: Huy Hiệu
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .border(1.5.dp, Color(0xFFF59E0B), RoundedCornerShape(12.dp))
                                    .clickable { showBadgesModal = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🏆", fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Huy Hiệu", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF78350F))
                                }
                            }

                            // Button 2: Tài Khoản
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, Color(0xFFFDE047), RoundedCornerShape(12.dp))
                                    .clickable { showAccountModal = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Tài Khoản", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                                }
                            }

                            // Button 3: Tủ Đồ
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFEF9C3))
                                    .border(1.5.dp, Color(0xFFFDE047), RoundedCornerShape(12.dp))
                                    .clickable { showWardrobeModal = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🎭", fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Tủ Đồ", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // GRADE SELECTION ROW (Cấp 1, Cấp 2 labels on same row)
                    Text(
                        text = "🎓 KHỐI LỚP CỦA BÉ (Đang chọn: Lớp $selectedGrade):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Cấp 1 Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Cấp 1:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309),
                            modifier = Modifier.width(42.dp)
                        )
                        (1..5).forEach { g ->
                            val isSelected = selectedGrade == g
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFFDC2626) else Color(0xFFFEF9C3))
                                    .border(1.dp, if (isSelected) Color(0xFF991B1B) else Color(0xFFFDE047), RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedGrade = g
                                        onGradeSelected(g)
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Lớp $g",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color(0xFF1E293B)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Cấp 2 Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Cấp 2:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309),
                            modifier = Modifier.width(42.dp)
                        )
                        (6..9).forEach { g ->
                            val isSelected = selectedGrade == g
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSelected) Color(0xFFDC2626) else Color(0xFFFEF9C3))
                                    .border(1.dp, if (isSelected) Color(0xFF991B1B) else Color(0xFFFDE047), RoundedCornerShape(10.dp))
                                    .clickable {
                                        selectedGrade = g
                                        onGradeSelected(g)
                                    }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Lớp $g",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else Color(0xFF1E293B)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // MULTI-SUBJECT SELECTION BUTTONS (Yellow unselected, Orange/Green/Blue selected)
                    Text(
                        text = "📚 CHỌN MÔN THI (Bấm chọn nhiều môn cùng lúc):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        subjects.forEach { subj ->
                            val isChecked = selectedSubjects.contains(subj.id)

                            // Vibrant selected color per subject
                            val selectedBgColor = when (subj.id) {
                                "toan" -> Color(0xFFEA580C) // Cam đậm
                                "tv" -> Color(0xFF16A34A)   // Xanh lá đậm
                                "tta" -> Color(0xFF0284C7)  // Xanh da trời
                                else -> Color(0xFF2563EB)   // Xanh dương
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isChecked) selectedBgColor else Color(0xFFFEF9C3) // Vàng nhạt khi chưa chọn
                                    )
                                    .border(
                                        width = if (isChecked) 2.dp else 1.dp,
                                        color = if (isChecked) selectedBgColor else Color(0xFFFDE047),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        if (isChecked && selectedSubjects.size > 1) {
                                            selectedSubjects = selectedSubjects.toMutableSet().apply { remove(subj.id) }
                                        } else if (!isChecked) {
                                            selectedSubjects = selectedSubjects.toMutableSet().apply { add(subj.id) }
                                        }
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = subj.name,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isChecked) Color.White else Color(0xFF78350F)
                                )
                            }
                        }
                    }
                }
            }

            // SECTION: HỆ THỐNG 20 THỬ THÁCH (CHIA THEO 4 CHẶNG)
            Text(
                text = "📌 Hệ Thống 20 Thử Thách (4 Chặng)",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF991B1B)
            )

            ChallengeStage.ALL_STAGES.forEach { stage ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Stage Header Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEF3C7))
                            .border(1.dp, Color(0xFFFDE047), RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${stage.id}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Column {
                            Text(
                                text = "Chặng ${stage.id}: \"${stage.name}\" (Vòng ${stage.roundsRange.first}–${stage.roundsRange.last})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF78350F)
                            )
                            Text(
                                text = stage.description,
                                fontSize = 10.sp,
                                color = Color(0xFFB45309)
                            )
                        }
                    }

                    // Grid of Rounds in this stage
                    val roundsList = stage.roundsRange.toList()
                    val rowCount = (roundsList.size + 1) / 2
                    for (row in 0 until rowCount) {
                        val idx1 = row * 2
                        val idx2 = row * 2 + 1
                        val r1 = roundsList[idx1]

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            RoundCardItem(
                                round = r1,
                                isUnlocked = r1 <= userProfile.unlockedRound || r1 <= 3,
                                isFree = r1 <= 3,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    if (r1 <= 3 || userProfile.vipTier != VipTier.FREE) {
                                        onStartExamClick(selectedGrade, selectedSubjects.toList(), r1)
                                    } else {
                                        showAdDialogForRound = r1
                                    }
                                }
                            )

                            if (idx2 < roundsList.size) {
                                val r2 = roundsList[idx2]
                                RoundCardItem(
                                    round = r2,
                                    isUnlocked = r2 <= userProfile.unlockedRound || r2 <= 3,
                                    isFree = r2 <= 3,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        if (r2 <= 3 || userProfile.vipTier != VipTier.FREE) {
                                            onStartExamClick(selectedGrade, selectedSubjects.toList(), r2)
                                        } else {
                                            showAdDialogForRound = r2
                                        }
                                    }
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }

    // Account Info Modal
    if (showAccountModal) {
        AccountInfoModal(
            userProfile = userProfile,
            onDismiss = { showAccountModal = false },
            onVipStoreClick = onVipStoreClick,
            onWardrobeClick = {
                showAccountModal = false
                showWardrobeModal = true
            },
            onBadgesClick = {
                showAccountModal = false
                showBadgesModal = true
            },
            onToggleSound = onToggleSound
        )
    }

    // Chibi Wardrobe Modal
    if (showWardrobeModal) {
        ChibiWardrobeModal(
            userProfile = userProfile,
            onDismiss = { showWardrobeModal = false },
            onSelectAvatar = { id ->
                onSelectAvatar(id)
                showWardrobeModal = false
            },
            onBuyAvatarWithStars = { id, stars ->
                onBuyAvatarWithStars(id, stars)
            },
            onWatchAdForStars = {}
        )
    }

    // Achievement Badges Modal
    if (showBadgesModal) {
        AchievementBadgesModal(
            userProfile = userProfile,
            onDismiss = { showBadgesModal = false }
        )
    }

    // Watch Ad to Unlock Round Dialog
    showAdDialogForRound?.let { roundNum ->
        AlertDialog(
            onDismissRequest = { showAdDialogForRound = null },
            title = { Text("Xem Quảng Cáo Để Thi Vòng $roundNum") },
            text = { Text("Từ Vòng 4 trở đi, bạn có thể xem 1 đoạn quảng cáo video ngắn để mở khóa thi miễn phí Vòng $roundNum!") },
            confirmButton = {
                Button(
                    onClick = {
                        showAdDialogForRound = null
                        onStartExamClick(selectedGrade, selectedSubjects.toList(), roundNum)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Icon(Icons.Default.PlayCircleFilled, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Xem Quảng Cáo & Thi Ngay")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAdDialogForRound = null }) {
                    Text("Đóng")
                }
            }
        )
    }
}

// COMPACT VERTICAL ROUND CARD ITEM
@Composable
private fun RoundCardItem(
    round: Int,
    isUnlocked: Boolean,
    isFree: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) Color.White else Color(0xFFF8FAFC)
        ),
        border = BorderStroke(
            width = 1.5.dp,
            color = if (isUnlocked) Color(0xFFFDE047) else Color(0xFFCBD5E1)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isFree) Color(0xFF10B981) else if (isUnlocked) Color(0xFFF59E0B) else Color(0xFF64748B))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isFree) "Khám Phá ✨" else if (isUnlocked) "Đã Mở 🔓" else "Khóa 🔒",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text("📜", fontSize = 20.sp)

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "Vòng $round",
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1E293B)
            )

            Text(
                text = "Tự luyện • Minigame",
                fontSize = 10.sp,
                color = Color(0xFF64748B)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isUnlocked || isFree) "Vào Thi >" else "Xem QC >",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isUnlocked || isFree) Color(0xFFB45309) else Color(0xFF64748B)
            )
        }
    }
}
