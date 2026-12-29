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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.data.model.ChallengeStage
import com.vttd.onluyenvio.data.model.ChibiAvatarItem
import com.vttd.onluyenvio.data.model.Subject
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier
import com.vttd.onluyenvio.ui.components.AccountInfoModal
import com.vttd.onluyenvio.ui.components.AchievementBadgesModal
import com.vttd.onluyenvio.ui.components.ChibiWardrobeModal
import com.vttd.onluyenvio.ui.components.PrivacyPolicyModal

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
    onUpdateStudentName: (String) -> Unit = {},
    onSaveAdminSettings: (freeRounds: Int, durationMins: Int) -> Unit = { _, _ -> },
    historyList: List<com.vttd.onluyenvio.data.model.ExamHistoryRecord> = emptyList(),
    onActivateCode: (code: String, email: String, password: String) -> Pair<Boolean, String> = { _, _, _ -> Pair(false, "") }
) {
    var selectedGrade by remember { mutableStateOf(userProfile.selectedGrade) }
    var selectedOptionId by remember(selectedGrade) {
        mutableStateOf(Subject.getOptionsForGrade(selectedGrade).first().id)
    }
    var showWardrobeModal by remember { mutableStateOf(false) }
    var showAccountModal by remember { mutableStateOf(false) }
    var showBadgesModal by remember { mutableStateOf(false) }
    var showPrivacyModal by remember { mutableStateOf(false) }
    var showParentalGateForVip by remember { mutableStateOf(false) }
    var showAdDialogForRound by remember { mutableStateOf<Int?>(null) }
    var showContestPassModalForRound by remember { mutableStateOf<Int?>(null) }

    // Intercept back button when any modal (Tủ đồ, Huy hiệu, Tài khoản, Điều khoản) is open
    if (showWardrobeModal || showBadgesModal || showAccountModal || showPrivacyModal) {
        BackHandler {
            showWardrobeModal = false
            showBadgesModal = false
            showAccountModal = false
            showPrivacyModal = false
        }
    }

    val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == userProfile.currentAvatarId }
        ?: ChibiAvatarItem.SAMPLE_AVATARS.first()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBEB)) // Warm Pastel Cream/Gold Background matching screenshots
            .verticalScroll(rememberScrollState())
    ) {
        // TOP RED-GOLD GRADIENT HEADER BAR (Tông màu nhạt hơn)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(Color(0xFFF87171), Color(0xFFFB923C))
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // LEFT SIDE: Avatar & 1 Character Name (Clicking Avatar -> Wardrobe, Clicking Name -> Account)
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar Badge (Size = 68.dp) -> Clicking opens Wardrobe
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .clickable { showWardrobeModal = true }
                    ) {
                        com.vttd.onluyenvio.ui.components.CompositeAvatarView(
                            userProfile = userProfile,
                            sizeDp = 68,
                            fontSizeSp = 40
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Single Character Name & Grade/VIP Tag -> Clicking opens Account Modal
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clickable { showAccountModal = true }
                            .padding(2.dp)
                    ) {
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
                                contentDescription = "Sửa thông tin",
                                tint = Color(0xFFFEF08A),
                                modifier = Modifier.size(13.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Lớp $selectedGrade", fontSize = 9.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                            }

                            val tierText = if (userProfile.isAdmin) "Admin VIP ⚡" else when (userProfile.vipTier) {
                                VipTier.SIEU_VIP -> "SIÊU VIP 👑"
                                VipTier.VIP_LEVEL_2 -> "VIP 2"
                                VipTier.VIP_LEVEL_1 -> "VIP 1"
                                VipTier.FREE -> "Thường"
                            }
                            val tierBg = if (userProfile.isAdmin) Color(0xFFDBEAFE) else Color(0xFFDCFCE7)
                            val tierBorder = if (userProfile.isAdmin) Color(0xFF2563EB) else Color(0xFF16A34A)
                            val tierTextColor = if (userProfile.isAdmin) Color(0xFF1E40AF) else Color(0xFF166534)

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(tierBg)
                                    .border(1.dp, tierBorder, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = tierText,
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tierTextColor
                                )
                            }
                        }
                    }
                }

                // RIGHT SIDE: 2 Rows of Controls on Left, Logo Badge on EXTREME FAR RIGHT
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.End
                    ) {
                        // Row 1: Huy hiệu (🏆) & VIP (👑) - Soft pastel buttons (Kích thước 60%)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                            modifier = Modifier.width(62.dp)
                        ) {
                            // Button 1: Huy hiệu (🏆)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                    .clickable { showBadgesModal = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🏆", fontSize = 11.sp)
                            }

                            // Button 2: VIP (👑)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(24.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFEF3C7))
                                    .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                    .clickable { showParentalGateForVip = true },
                                contentAlignment = Alignment.Center
                            ) {
                                Text("👑", fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        // Row 2: Số sao (⭐) - Kích thước 60%
                        Box(
                            modifier = Modifier
                                .width(62.dp)
                                .height(24.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFEF3C7))
                                .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                .clickable { showWardrobeModal = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "⭐ ${userProfile.totalStars}",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF92400E),
                                maxLines = 1
                            )
                        }
                    }

                    // Logo Badge on EXTREME FAR RIGHT (Ngoài cùng bên phải - Tràn to toàn bộ hình tròn)
                    Box(
                        modifier = Modifier
                            .size(82.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(2.5.dp, Color(0xFFF59E0B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.vttd.onluyenvio.R.drawable.logo),
                            contentDescription = "Logo App Mèo Con",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {

            // MAIN HERO CARD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color(0xFFFDE047))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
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

                    // SINGLE-CHOICE SUBJECT OPTIONS (2 options per grade)
                    Text(
                        text = "📚 Chọn môn thi (Lớp $selectedGrade - Chọn 1 trong 2):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    val currentOptions = Subject.getOptionsForGrade(selectedGrade)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currentOptions.forEach { option ->
                            val isSelected = selectedOptionId == option.id

                            val selectedBgColor = when (option.id) {
                                "a" -> Color(0xFF2563EB) // Xanh dương
                                else -> Color(0xFFEA580C) // Cam
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSelected) selectedBgColor else Color(0xFFE0F2FE)
                                    )
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) selectedBgColor else Color(0xFF38BDF8),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable {
                                        selectedOptionId = option.id
                                    }
                                    .padding(vertical = 8.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = option.name,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color.White else Color(0xFF0369A1),
                                        maxLines = 1
                                    )
                                    val shortDesc = option.description.substringBefore(" (")
                                    Text(
                                        text = shortDesc,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isSelected) Color(0xFFFFEDD5) else Color(0xFF0284C7),
                                        maxLines = 1
                                    )
                                }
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

            val isUyenLpAdmin = userProfile.studentName.trim().equals("uyenlp1310", ignoreCase = true) && (selectedGrade == 4 || selectedGrade == 5)

            val displayStages = if (isUyenLpAdmin) {
                ChallengeStage.ALL_STAGES + ChallengeStage(
                    id = 5,
                    name = "Vòng Thi Đấu Đặc Biệt (Loại, Trường, Phường, Tỉnh)",
                    roundsRange = 19..22,
                    basicRatio = 10,
                    advancedRatio = 90,
                    description = "Vòng thi đấu chính thức cấp Loại, Trường, Phường, Tỉnh",
                    badgeIconName = "emoji_events",
                    emojiIcon = "🏆",
                    imageRes = com.vttd.onluyenvio.R.drawable.stage_chinh_phuc
                )
            } else {
                ChallengeStage.ALL_STAGES
            }

            displayStages.forEach { stage ->
                val stageBg = Color(0xFFE0F2FE) // Unify to light sky blue
                val stageBorder = Color(0xFF38BDF8)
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
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${stage.id}. ${stage.name}",
                            fontSize = 14.sp,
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
                                    val freeRounds = userProfile.freeRoundsCount
                                    val isUnlocked = userProfile.isAdmin || r <= userProfile.unlockedRound || r <= freeRounds
                                    val isFree = r <= freeRounds || userProfile.isAdmin || userProfile.vipTier != VipTier.FREE

                                    RoundCardItem(
                                        round = r,
                                        isUnlocked = isUnlocked,
                                        isFree = isFree,
                                        modifier = Modifier.weight(1f),
                                        onClick = {
                                            if (r >= 16 && !userProfile.isAdmin) {
                                                if (r <= freeRounds || userProfile.vipTier != VipTier.FREE || userProfile.isAdmin || r <= userProfile.unlockedRound) {
                                                    showContestPassModalForRound = r
                                                } else {
                                                    showAdDialogForRound = r
                                                }
                                            } else {
                                                if (r <= freeRounds || userProfile.vipTier != VipTier.FREE || userProfile.isAdmin || r <= userProfile.unlockedRound) {
                                                    onStartExamClick(selectedGrade, listOf(selectedOptionId), r)
                                                } else {
                                                    showAdDialogForRound = r
                                                }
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

        // FOOTER: APP INFORMATION & INDEPENDENT COPYRIGHT DISCLAIMER
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
            border = BorderStroke(1.dp, Color(0xFFFDE047))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("🐱", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ứng Dụng Ôn Luyện Vio • v2.0",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF78350F)
                    )
                }

                // Tuyên bố bản quyền rèn luyện độc lập
                Text(
                    text = "Tuyên bố bản quyền rèn luyện độc lập:\nỨng dụng 'Ôn Luyện Vio' là phần mềm hỗ trợ học sinh tự rèn luyện và ôn tập kiến thức độc lập. Mọi quyền nội dung và tài nguyên thuộc về đơn vị phát triển. Không liên kết chính thức với bất kỳ tổ chức giáo dục nào khác.",
                    fontSize = 11.sp,
                    color = Color(0xFF92400E),
                    textAlign = TextAlign.Center,
                    lineHeight = 15.sp
                )

                HorizontalDivider(color = Color(0xFFFDE047), thickness = 1.dp)

                // Clickable Links for Privacy Policy & Copyright
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showPrivacyModal = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text("📄", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Chính sách bản quyền & Quyền riêng tư (Privacy Policy)",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2563EB)
                    )
                }
            }
        }
    }

    // Privacy Policy & Copyright Modal
    if (showPrivacyModal) {
        PrivacyPolicyModal(
            onDismiss = { showPrivacyModal = false }
        )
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
            onUpdateStudentName = onUpdateStudentName,
            onSaveAdminSettings = onSaveAdminSettings,
            historyList = historyList,
            onActivateCode = onActivateCode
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
            onWatchAdForStars = {
                com.vttd.onluyenvio.util.AdManager.triggerRewardedAction(userProfile) {
                    onBuyAvatarWithStars("stars_reward", -30)
                }
            }
        )
    }

    // Achievement Badges Modal
    if (showBadgesModal) {
        AchievementBadgesModal(
            userProfile = userProfile,
            onDismiss = { showBadgesModal = false }
        )
    }

    // Parental Gate Modal for VIP Store
    if (showParentalGateForVip) {
        com.vttd.onluyenvio.ui.components.ParentalGateModal(
            onDismiss = { showParentalGateForVip = false },
            onSuccess = {
                showParentalGateForVip = false
                onVipStoreClick()
            }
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

                        // Green Button: Mở Ngay Miễn Phí
                        Button(
                            onClick = {
                                val targetRound = roundNum
                                showAdDialogForRound = null
                                onStartExamClick(selectedGrade, listOf(selectedOptionId), targetRound)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("⚡", fontSize = 16.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Mở Lượt Thi Ngay (Miễn Phí)",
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

    // Contest Passcode Modal for Online Rounds (Vòng 16-18)
    showContestPassModalForRound?.let { roundNum ->
        ContestPasscodeDialog(
            round = roundNum,
            userProfile = userProfile,
            onDismiss = { showContestPassModalForRound = null },
            onSubmitPasscode = { name, grade, school, passcode ->
                showContestPassModalForRound = null
                onStartExamClick(selectedGrade, listOf(selectedOptionId), roundNum)
            }
        )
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
                .aspectRatio(if (isUnlocked) 1f else 1.11f)
                .clip(RoundedCornerShape(16.dp))
                .clickable { onClick() },
            colors = CardDefaults.cardColors(
                containerColor = if (isUnlocked) Color.White else Color(0xFFFEF3C7)
            ),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (isUnlocked) Color(0xFF4ADE80) else Color(0xFFF59E0B)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp, bottom = 6.dp, start = 4.dp, end = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Center Icon (Stage image - 80% size) placed in center box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.dp, Color(0xFFFDE68A), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (stage.imageRes != 0) {
                            androidx.compose.foundation.Image(
                                painter = androidx.compose.ui.res.painterResource(id = stage.imageRes),
                                contentDescription = "Hình thử thách $round",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = stage.emojiIcon,
                                fontSize = 18.sp
                            )
                        }
                    }
                }

                val roundTitle = when (round) {
                    19 -> "Vòng Loại"
                    20 -> "Vòng Trường"
                    21 -> "Vòng Phường"
                    22 -> "Vòng Tỉnh"
                    else -> "Thử thách $round"
                }

                // Title "Thử thách $round" shifted down lower
                Text(
                    text = roundTitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )

                Spacer(modifier = Modifier.height(3.dp))

                // Bottom Button ("Khám Phá" if unlocked, "Mở Khóa >" if locked)
                Box(
                    modifier = Modifier
                        .height(22.dp)
                        .padding(horizontal = 4.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isUnlocked) Color(0xFFF59E0B) else Color(0xFFD97706)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isUnlocked) "Khám Phá" else "Mở Khóa >",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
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

@Composable
fun ContestPasscodeDialog(
    round: Int,
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onSubmitPasscode: (String, String, String, String) -> Unit
) {
    var studentName by remember { mutableStateOf(userProfile.studentName.ifBlank { "Cô bé dễ thương" }) }
    var gradeText by remember { mutableStateOf("Lớp ${userProfile.selectedGrade}") }
    var schoolText by remember { mutableStateOf("TH Tiểu Học") }
    var passcode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val roundTitleStr = when (round) {
        16, 19 -> "VÒNG LOẠI"
        17, 20 -> "VÒNG TRƯỜNG"
        18, 21 -> "VÒNG PHƯỜNG"
        22 -> "VÒNG TỈNH"
        else -> "VÒNG THI ĐẤU ONLINE VÒNG $round"
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(3.dp, Color(0xFFFDE047)), // Giống giao diện đăng nhập VIP
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Right Close Button
                IconButton(
                    onClick = onDismiss,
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
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Crown Icon Box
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
                        text = roundTitleStr,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF1E293B)
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Thời gian làm bài: 30 Phút • Đề thi đồng nhất theo ngày",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // INPUT FIELDS
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it },
                            label = { Text("👤 HỌ VÀ TÊN CỦA BÉ (*)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = gradeText,
                            onValueChange = { gradeText = it },
                            label = { Text("🏠 LỚP (*)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        OutlinedTextField(
                            value = schoolText,
                            onValueChange = { schoolText = it },
                            label = { Text("🎓 TRƯỜNG (*)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Password field with ADMIN tag
                        OutlinedTextField(
                            value = passcode,
                            onValueChange = {
                                passcode = it
                                errorMessage = null
                            },
                            label = { Text("🔑 MẬT KHẨU THI (*)") },
                            placeholder = { Text("Nhập mật khẩu ca thi...") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFE0F2FE))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text("ADMIN", fontSize = 9.sp, fontWeight = FontWeight.Black, color = Color(0xFF0284C7))
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Text(
                            text = "💡 Hãy nhập mật khẩu ca thi được cung cấp bởi admin.",
                            fontSize = 11.sp,
                            color = Color(0xFF64748B),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    errorMessage?.let {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(it, color = Color(0xFFDC2626), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // ACTION BUTTON: XÁC NHẬN & BẮT ĐẦU THI
                    Button(
                        onClick = {
                            if (studentName.isBlank()) {
                                errorMessage = "Vui lòng nhập họ và tên của bé!"
                                return@Button
                            }
                            if (passcode.isBlank()) {
                                errorMessage = "Vui lòng nhập mật khẩu ca thi!"
                                return@Button
                            }
                            onSubmitPasscode(studentName, gradeText, schoolText, passcode.trim())
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🚀", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "XÁC NHẬN & BẮT ĐẦU THI",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}
