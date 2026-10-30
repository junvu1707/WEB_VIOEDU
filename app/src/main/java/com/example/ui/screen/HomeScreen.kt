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
    onEquipHair: (String) -> Unit = {},
    onEquipClothes: (String) -> Unit = {},
    onEquipAccessory: (String) -> Unit = {},
    onBuyAvatarWithStars: (String, Int) -> Unit,
    onToggleSound: () -> Unit,
    onUpdateStudentName: (String) -> Unit = {}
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
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { showWardrobeModal = true }
                    ) {
                        com.example.ui.components.CompositeAvatarView(
                            userProfile = userProfile,
                            sizeDp = 38,
                            fontSizeSp = 22
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 2-LINE BANNER BESIDE CHIBI AVATAR
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickable { showAccountModal = true }
                            .padding(4.dp)
                    ) {
                        // Dòng 1: Tên tài khoản hoặc tên nhân vật Chibi
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val displayName = userProfile.studentName.ifBlank { activeAvatar.name }
                            Text(
                                text = displayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Đổi tên/ID",
                                tint = Color(0xFFFEF08A),
                                modifier = Modifier.size(13.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        // Dòng 2: Lớp, loại tài khoản
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF78350F))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Lớp $selectedGrade", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }

                            val tierText = if (userProfile.isAdmin) "Admin VIP ⚡" else when (userProfile.vipTier) {
                                VipTier.SIEU_VIP -> "SIÊU VIP 👑"
                                VipTier.VIP_LEVEL_2 -> "VIP 2"
                                VipTier.VIP_LEVEL_1 -> "VIP 1"
                                VipTier.FREE -> "Thường"
                            }
                            val tierBg = if (userProfile.isAdmin) Color(0xFF2563EB) else Color(0xFF15803D)

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tierBg)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = tierText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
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
                        // Left Circular App Logo Badge
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .border(2.dp, Color(0xFFF59E0B), CircleShape)
                        ) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.app_logo),
                                contentDescription = "Logo App",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Center Title
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ôn Luyện Vio",
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF991B1B)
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

                        // Right Buttons: Tủ Đồ & Tài Khoản
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Button 1: Tủ Đồ
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .border(1.5.dp, Color(0xFFF59E0B), RoundedCornerShape(12.dp))
                                    .clickable { showWardrobeModal = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("✨", fontSize = 11.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tủ Đồ", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF78350F))
                                }
                            }

                            // Button 2: Tài Khoản
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White)
                                    .border(1.5.dp, Color(0xFFFDE047), RoundedCornerShape(12.dp))
                                    .clickable { showAccountModal = true }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFF0284C7), modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tài Khoản", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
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
                                    .background(if (isSelected) Color(0xFFDC2626) else Color(0xFFE0F2FE))
                                    .border(1.dp, if (isSelected) Color(0xFF991B1B) else Color(0xFF38BDF8), RoundedCornerShape(10.dp))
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
                                    color = if (isSelected) Color.White else Color(0xFF0369A1)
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
                                    .background(if (isSelected) Color(0xFFDC2626) else Color(0xFFE0F2FE))
                                    .border(1.dp, if (isSelected) Color(0xFF991B1B) else Color(0xFF38BDF8), RoundedCornerShape(10.dp))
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
                                    color = if (isSelected) Color.White else Color(0xFF0369A1)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // MULTI-SUBJECT SELECTION BUTTONS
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
                                        if (isChecked) selectedBgColor else Color(0xFFE0F2FE)
                                    )
                                    .border(
                                        width = if (isChecked) 2.dp else 1.dp,
                                        color = if (isChecked) selectedBgColor else Color(0xFF38BDF8),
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
                                    color = if (isChecked) Color.White else Color(0xFF0369A1)
                                )
                            }
                        }
                    }
                }
            }

            // SECTION: HỆ THỐNG 18 THỬ THÁCH
            Text(
                text = "📌 Hệ Thống 18 Thử Thách",
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF991B1B)
            )

            ChallengeStage.ALL_STAGES.forEach { stage ->
                val stageBg = Color(0xFFE0F2FE) // Unify to light sky blue
                val stageBorder = Color(0xFF38BDF8)
                val stageCircleBg = Color(0xFF0284C7)
                val stageTextColor = Color(0xFF075985)

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Stage Header Banner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(stageBg)
                            .border(1.dp, stageBorder, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(stageCircleBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${stage.id}", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = stage.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = stageTextColor
                        )
                    }

                    // Grid of Rounds in this stage (3 rounds per row)
                    val roundsList = stage.roundsRange.toList()
                    val itemsPerRow = 3
                    val rowCount = (roundsList.size + itemsPerRow - 1) / itemsPerRow
                    for (row in 0 until rowCount) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (col in 0 until itemsPerRow) {
                                val idx = row * itemsPerRow + col
                                if (idx < roundsList.size) {
                                    val r = roundsList[idx]
                                    val isUnlocked = userProfile.isAdmin || r <= userProfile.unlockedRound || r <= 3
                                    val isFree = r <= 3 || userProfile.isAdmin

                                    RoundCardItem(
                                        round = r,
                                        isUnlocked = isUnlocked,
                                        isFree = isFree,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (r <= 3 || userProfile.vipTier != VipTier.FREE || userProfile.isAdmin) {
                                                onStartExamClick(selectedGrade, selectedSubjects.toList(), r)
                                            } else {
                                                showAdDialogForRound = r
                                            }
                                        }
                                    )
                                } else {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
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
            onToggleSound = onToggleSound,
            onUpdateStudentName = onUpdateStudentName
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
            onEquipHair = onEquipHair,
            onEquipClothes = onEquipClothes,
            onEquipAccessory = onEquipAccessory,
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

    // Watch Ad to Unlock Round Dialog (Matching Screenshot 3)
    showAdDialogForRound?.let { roundNum ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showAdDialogForRound = null }
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color.White,
                border = BorderStroke(3.dp, Color(0xFFF59E0B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Top Right Close Button
                    IconButton(
                        onClick = { showAdDialogForRound = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Đóng",
                            tint = Color(0xFF94A3B8)
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Ticket Icon in Yellow Container
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFFEF9C3))
                                .border(1.5.dp, Color(0xFFFDE047), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎟️", fontSize = 32.sp)
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Mở 1 Lượt Thi Vòng $roundNum",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF991B1B)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Green Button: Xem Video
                        Button(
                            onClick = {
                                showAdDialogForRound = null
                                onStartExamClick(selectedGrade, selectedSubjects.toList(), roundNum)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("🎬", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Xem Video (Nhận 1 Lượt Thi)",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Orange/Gold Button: Nâng Cấp VIP
                        Button(
                            onClick = {
                                showAdDialogForRound = null
                                onVipStoreClick()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("👑", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Nâng Cấp VIP (Mở 18 Vòng Trọn Đời)",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// COMPACT SQUARE ROUND CARD ITEM (Matching Screenshot 20261030_065923)
@Composable
private fun RoundCardItem(
    round: Int,
    isUnlocked: Boolean,
    isFree: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val stage = ChallengeStage.getStageForRound(round)

    Box(
        modifier = modifier
            .padding(top = 8.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onClick() },
            colors = CardDefaults.cardColors(
                containerColor = if (isUnlocked) Color.White else Color(0xFFFAFAFA)
            ),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (isUnlocked) Color(0xFF4ADE80) else Color(0xFF86EFAC)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(2.dp))

                // Center Icon (Stage themed icon / emoji)
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFEF3C7))
                        .border(1.dp, Color(0xFFFDE68A), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stage.emojiIcon,
                        fontSize = 20.sp
                    )
                }

                // Title & Subtitle
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Chặng $round",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )

                    val shortName = when (stage.id) {
                        1 -> "Mèo Con"
                        2 -> "Khu Vườn"
                        3 -> "Ngân Hà"
                        4 -> "Đỉnh Cao"
                        else -> "Thử Thách"
                    }
                    Text(
                        text = "$shortName • 30 câu",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B)
                    )
                }

                // Bottom Button ("Khám Phá" if unlocked, "Mở Khóa >" if locked)
                Box(
                    modifier = Modifier
                        .height(24.dp)
                        .aspectRatio(2.4f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isUnlocked) Color(0xFFF59E0B) else Color(0xFFE2E8F0))
                        .border(
                            width = if (isUnlocked) 0.dp else 1.dp,
                            color = if (isUnlocked) Color.Transparent else Color(0xFFCBD5E1),
                            shape = RoundedCornerShape(12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isUnlocked) "Khám Phá" else "Mở Khóa >",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isUnlocked) Color.White else Color(0xFF0284C7)
                    )
                }
            }
        }

        // Floating Top Badge
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-7).dp)
                .height(24.dp)
                .aspectRatio(2.4f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isUnlocked) Color(0xFF10B981) else Color(0xFF94A3B8)),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isUnlocked) "Đã Mở" else "Khóa",
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = if (isUnlocked) "✔" else "🔒",
                    fontSize = 8.sp,
                    color = Color.White
                )
            }
        }
    }
}
