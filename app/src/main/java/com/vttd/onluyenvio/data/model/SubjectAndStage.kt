package com.vttd.onluyenvio.data.model

import com.vttd.onluyenvio.R

data class Subject(
    val id: String, // "kethop", "t", "a"
    val name: String, // "Kết hợp", "Toán", "Tiếng Anh"
    val iconResName: String = "menu_book",
    val description: String,
    val primaryColorHex: String = "#EA580C",
    val targetSubjects: List<String> = emptyList()
) {
    companion object {
        fun getOptionsForGrade(grade: Int): List<Subject> {
            return when (grade) {
                1, 2, 3 -> listOf(
                    Subject(
                        id = "kethop",
                        name = "Kết hợp",
                        iconResName = "auto_awesome",
                        description = "30 câu / 20 phút (16 Toán + 13 Tiếng Việt + 1 Toán Tiếng Anh)",
                        primaryColorHex = "#EA580C",
                        targetSubjects = listOf("t", "v", "tta")
                    ),
                    Subject(
                        id = "a",
                        name = "Tiếng Anh",
                        iconResName = "language",
                        description = "30 câu / 20 phút (100% Tiếng Anh)",
                        primaryColorHex = "#2563EB",
                        targetSubjects = listOf("a")
                    )
                )
                4, 5 -> listOf(
                    Subject(
                        id = "kethop",
                        name = "Kết hợp",
                        iconResName = "auto_awesome",
                        description = "30 câu / 20 phút (14 Toán + 10 Tiếng Việt + 6 Toán Tiếng Anh)",
                        primaryColorHex = "#EA580C",
                        targetSubjects = listOf("t", "v", "tta")
                    ),
                    Subject(
                        id = "a",
                        name = "Tiếng Anh",
                        iconResName = "language",
                        description = "30 câu / 20 phút (100% Tiếng Anh)",
                        primaryColorHex = "#2563EB",
                        targetSubjects = listOf("a")
                    )
                )
                else -> listOf(
                    Subject(
                        id = "t",
                        name = "Toán",
                        iconResName = "functions",
                        description = "30 câu / 20 phút (Toán bằng Tiếng Việt)",
                        primaryColorHex = "#EA580C",
                        targetSubjects = listOf("t")
                    ),
                    Subject(
                        id = "a",
                        name = "Tiếng Anh",
                        iconResName = "language",
                        description = "30 câu / 20 phút (100% Tiếng Anh)",
                        primaryColorHex = "#2563EB",
                        targetSubjects = listOf("a")
                    )
                )
            }
        }

        // Backward compatibility method
        fun getAllSubjects(grade: Int): List<Subject> = getOptionsForGrade(grade)
    }
}

data class ChallengeStage(
    val id: Int,
    val name: String,
    val roundsRange: IntRange,
    val basicRatio: Int,
    val advancedRatio: Int,
    val description: String,
    val badgeIconName: String,
    val emojiIcon: String = "🐱",
    val imageRes: Int = 0
) {
    companion object {
        val ALL_STAGES = listOf(
            ChallengeStage(
                id = 1,
                name = "Thi Hương (Mèo con chăm học)",
                roundsRange = 1..6,
                basicRatio = 70,
                advancedRatio = 30,
                description = "Phân loại độ khó: 70% Cơ bản SGK + 30% Nâng cao nhẹ",
                badgeIconName = "pets",
                emojiIcon = "🐱",
                imageRes = R.drawable.stage_meo_con
            ),
            ChallengeStage(
                id = 2,
                name = "Thi Hội (Khám phá thế giới)",
                roundsRange = 7..12,
                basicRatio = 70,
                advancedRatio = 30,
                description = "Phân loại độ khó: 70% Cơ bản SGK + 30% Nâng cao",
                badgeIconName = "explore",
                emojiIcon = "🌍",
                imageRes = R.drawable.stage_kham_pha
            ),
            ChallengeStage(
                id = 3,
                name = "Thi Đình (Bay tới ngân hà)",
                roundsRange = 13..15,
                basicRatio = 50,
                advancedRatio = 50,
                description = "Phân loại độ khó: 50% Cơ bản + 50% Nâng cao tư duy logic",
                badgeIconName = "rocket_launch",
                emojiIcon = "🚀",
                imageRes = R.drawable.stage_bay_ngan_ha
            ),
            ChallengeStage(
                id = 4,
                name = "Hội thi đấu (Chinh phục đỉnh cao)",
                roundsRange = 16..18,
                basicRatio = 30,
                advancedRatio = 70,
                description = "Phân loại độ khó: 30% Cơ bản + 70% Nâng cao tư duy chuyên sâu",
                badgeIconName = "emoji_events",
                emojiIcon = "🏆",
                imageRes = R.drawable.stage_chinh_phuc
            )
        )

        fun getStageForRound(round: Int): ChallengeStage {
            return ALL_STAGES.find { round in it.roundsRange }
                ?: if (round >= 19) ChallengeStage(
                    id = 5,
                    name = "Vòng Thi Đấu Đặc Biệt",
                    roundsRange = 19..22,
                    basicRatio = 10,
                    advancedRatio = 90,
                    description = "Phân loại độ khó: Vòng thi đấu chính thức cấp Loại, Trường, Phường, Tỉnh",
                    badgeIconName = "emoji_events",
                    emojiIcon = "🏆",
                    imageRes = R.drawable.stage_chinh_phuc
                )
                else ALL_STAGES.first()
        }
    }
}

enum class VipTier {
    FREE,
    VIP_LEVEL_1,
    VIP_LEVEL_2,
    SIEU_VIP
}

data class ChibiAvatarItem(
    val id: String,
    val name: String,
    val description: String = "",
    val category: String = "Bé Gái", // "Bé Gái" hoặc "Bé Trai"
    val priceStars: Int = 0,
    val emojiIcon: String = "👧",
    val assetFileName: String = ""
) {
    val githubImageUrl: String
        get() = if (assetFileName.isNotBlank()) "https://raw.githubusercontent.com/junvu1707/chibi/main/$assetFileName" else ""

    companion object {
        val SAMPLE_AVATARS = listOf(
            // --- BÉ GÁI (FEMALE) ---
            ChibiAvatarItem("chibi_f1", "Cô bé gấu nâu", "", "Bé Gái", 0, "🐻", "chibi_f1.webp"),
            ChibiAvatarItem("chibi_f2", "Công chúa tóc mây", "", "Bé Gái", 0, "💐", "chibi_f2.webp"),
            ChibiAvatarItem("chibi_f3", "Tóc ngắn tinh nghịch", "", "Bé Gái", 200, "💇‍♀️", "chibi_f3.webp"),
            ChibiAvatarItem("chibi_f4", "Cô bé hoa đào", "", "Bé Gái", 200, "🌸", "chibi_f4.webp"),
            ChibiAvatarItem("chibi_f5", "Cô bé ham ăn", "", "Bé Gái", 300, "🍡", "chibi_f5.webp"),
            ChibiAvatarItem("chibi_f6", "Cô bé đầm dưa hấu", "", "Bé Gái", 300, "🍉", "chibi_f6.webp"),
            ChibiAvatarItem("chibi_f7", "Cô bé tinh nghịch", "", "Bé Gái", 300, "🌱", "chibi_f7.webp"),
            ChibiAvatarItem("chibi_f8", "Cô bé dễ thương", "", "Bé Gái", 400, "🐰", "chibi_f8.webp"),
            ChibiAvatarItem("chibi_f9", "Cô bé nhút nhát", "", "Bé Gái", 400, "🎀", "chibi_f9.webp"),
            ChibiAvatarItem("chibi_f10", "Cô bé năng động", "", "Bé Gái", 500, "✨", "chibi_f10.webp"),
            ChibiAvatarItem("chibi_f11", "Công chúa mộng mơ", "", "Bé Gái", 500, "👑", "chibi_f11.webp"),

            // --- BÉ TRAI (MALE) ---
            ChibiAvatarItem("chibi_m1", "Cậu bé tai thỏ trắng", "", "Bé Trai", 0, "🐰", "chibi_m1.webp"),
            ChibiAvatarItem("chibi_m2", "Cậu bé chăm chỉ", "", "Bé Trai", 0, "🎒", "chibi_m2.webp"),
            ChibiAvatarItem("chibi_m11", "Cậu bé thủy thủ", "", "Bé Trai", 200, "⚓", "chibi_m11.webp"),
            ChibiAvatarItem("chibi_m4", "Cậu bé thể thao", "", "Bé Trai", 200, "🧢", "chibi_m4.webp"),
            ChibiAvatarItem("chibi_m5", "Trạng nguyên nhí", "", "Bé Trai", 200, "🎓", "chibi_m5.webp"),
            ChibiAvatarItem("chibi_m7", "Chiến sĩ nhí", "", "Bé Trai", 300, "🐱", "chibi_m7.webp"),
            ChibiAvatarItem("chibi_m9", "Nam sinh thanh lịch", "", "Bé Trai", 400, "👓", "chibi_m9.webp"),
            ChibiAvatarItem("chibi_m10", "Cậu bé đáng yêu", "", "Bé Trai", 400, "🐻", "chibi_m10.webp"),
            ChibiAvatarItem("chibi_m3", "Cậu bé sành điệu", "", "Bé Trai", 500, "👑", "chibi_m3.webp"),

            // --- THÚ CƯNG (PETS) ---
            ChibiAvatarItem("pet_1", "Mèo con chăm học", "", "Thú cưng", 0, "🐱", "pet_1.webp"),
            ChibiAvatarItem("pet_5", "Lợn hồng xinh xắn", "", "Thú cưng", 300, "🐷", "pet_5.webp"),
            ChibiAvatarItem("pet_6", "Rồng xanh vui tính", "", "Thú cưng", 300, "🐲", "pet_6.webp"),
            ChibiAvatarItem("pet_7", "Bé lân cute", "", "Thú cưng", 300, "🦄", "pet_7.webp"),
            ChibiAvatarItem("pet_8", "Mèo xám tinh nghịch", "", "Thú cưng", 400, "🐱", "pet_8.webp"),
            ChibiAvatarItem("pet_9", "Cừu vui vẻ", "", "Thú cưng", 400, "🐑", "pet_9.webp"),
            ChibiAvatarItem("pet_10", "Thỏ trắng đáng yêu", "", "Thú cưng", 400, "🐰", "pet_10.webp"),
            ChibiAvatarItem("pet_11", "Bò sữa hay cười", "", "Thú cưng", 400, "🐮", "pet_11.webp"),
            ChibiAvatarItem("pet_12", "Đôi bạn cùng tiến", "", "Thú cưng", 500, "👥", "pet_12.webp"),
            ChibiAvatarItem("pet_13", "Rồng cute", "", "Thú cưng", 500, "🐉", "pet_13.webp"),
            ChibiAvatarItem("pet_14", "Cún con vui vẻ", "", "Thú cưng", 500, "🐶", "pet_14.webp"),
            ChibiAvatarItem("pet_15", "Cáo mắt nai", "", "Thú cưng", 500, "🦊", "pet_15.webp")
        )

        val HAIR_ITEMS = emptyList<ChibiAvatarItem>()
        val CLOTHES_ITEMS = emptyList<ChibiAvatarItem>()
        val ACCESSORY_ITEMS = emptyList<ChibiAvatarItem>()
    }
}

data class UserProfile(
    val studentName: String = "",
    val selectedGrade: Int = 4, // 1..9
    val vipTier: VipTier = VipTier.FREE,
    val unlockedRound: Int = 3, // 1..20 (Mở khóa 3 vòng đầu, từ vòng 4 khóa cần kích hoạt)
    val freeRoundsCount: Int = 3, // 3 vòng thi miễn phí (Admin junvu)
    val freeExamDurationMins: Int = 30, // Cấu hình thời gian thi miễn phí bằng phút (Admin junvu)
    val coins: Int = 180,
    val totalStars: Int = 180,
    val completedExamsCount: Int = 5,
    val highestScore: Int = 300,
    val currentAvatarId: String = "chibi_f1",
    val equippedHairId: String = "hair_none",
    val equippedClothesId: String = "cloth_none",
    val equippedAccessoryId: String = "acc_none",
    val unlockedAvatarIds: Set<String> = setOf(
        "chibi_f1", "chibi_f2", "chibi_m1", "chibi_m2", "pet_1"
    ),
    val soundEnabled: Boolean = true
) {
    val displayName: String
        get() {
            if (studentName.isNotBlank()) return studentName
            val activeAvatar = ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == currentAvatarId }
            return activeAvatar?.name ?: "Bé Thông Thái"
        }

    val isAdmin: Boolean
        get() {
            val name = studentName.trim().lowercase()
            return name == "junvu" || name == "testapp" || name == "uyenlp1310"
        }

    fun isGradeUnlocked(grade: Int): Boolean {
        if (isAdmin || vipTier == VipTier.SIEU_VIP) return true
        if (vipTier == VipTier.VIP_LEVEL_1 || vipTier == VipTier.VIP_LEVEL_2) return true
        return true
    }
}
