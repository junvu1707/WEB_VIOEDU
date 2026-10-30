package com.example.data.model

data class Subject(
    val id: String, // "toan", "tv", "tta", "ta"
    val name: String, // "Toán", "Tiếng Việt / Ngữ Văn", "Toán Tiếng Anh", "Tiếng Anh"
    val iconResName: String,
    val description: String,
    val primaryColorHex: String
) {
    companion object {
        fun getAllSubjects(grade: Int): List<Subject> {
            val tvName = if (grade >= 6) "Ngữ Văn" else "Tiếng Việt"
            return listOf(
                Subject("toan", "Toán", "functions", "Số học, đại số, hình học & toán đố", "#EAB308"),
                Subject("tv", tvName, "menu_book", "Từ vựng, ngữ pháp & đọc hiểu", "#EF4444"),
                Subject("tta", "Toán Tiếng Anh", "calculate", "Math in English, thuật ngữ quốc tế", "#3B82F6"),
                Subject("ta", "Tiếng Anh", "language", "Grammar, Vocabulary & Communication", "#8B5CF6")
            )
        }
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
    val emojiIcon: String = "🐱"
) {
    companion object {
        val ALL_STAGES = listOf(
            ChallengeStage(
                id = 1,
                name = "Mèo con chăm học",
                roundsRange = 1..6,
                basicRatio = 70,
                advancedRatio = 30,
                description = "70% Cơ bản SGK + 30% Nâng cao nhẹ",
                badgeIconName = "pets",
                emojiIcon = "🐱"
            ),
            ChallengeStage(
                id = 2,
                name = "Khám phá thế giới",
                roundsRange = 7..12,
                basicRatio = 70,
                advancedRatio = 30,
                description = "70% Cơ bản SGK + 30% Nâng cao",
                badgeIconName = "explore",
                emojiIcon = "🌍"
            ),
            ChallengeStage(
                id = 3,
                name = "Bay tới ngân hà",
                roundsRange = 13..15,
                basicRatio = 50,
                advancedRatio = 50,
                description = "50% Cơ bản + 50% Nâng cao tư duy logic",
                badgeIconName = "rocket_launch",
                emojiIcon = "🚀"
            ),
            ChallengeStage(
                id = 4,
                name = "Chinh phục đỉnh cao",
                roundsRange = 16..18,
                basicRatio = 30,
                advancedRatio = 70,
                description = "30% Cơ bản + 70% Nâng cao tư duy chuyên sâu",
                badgeIconName = "emoji_events",
                emojiIcon = "🏆"
            )
        )

        fun getStageForRound(round: Int): ChallengeStage {
            return ALL_STAGES.find { round in it.roundsRange } ?: ALL_STAGES.first()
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
    val description: String,
    val category: String = "Hình Mẫu",
    val priceStars: Int = 0,
    val emojiIcon: String = "👧"
) {
    companion object {
        val SAMPLE_AVATARS = listOf(
            // 5 Nữ
            ChibiAvatarItem("chibi_f1", "Cô bé dễ thương", "Nụ cười trong sáng, cài nơ vàng xinh xắn", "Hình Mẫu", 0, "👧🏽"),
            ChibiAvatarItem("chibi_f2", "Công chúa tóc mây", "Mái tóc mây bồng bềnh, bờm ren trắng thanh tú", "Hình Mẫu", 0, "👧🏻"),
            ChibiAvatarItem("chibi_f3", "Nữ sinh đáng yêu", "Áo dài truyền thống thướt tha, nụ cười trong sáng", "Hình Mẫu", 0, "👩🏻"),
            ChibiAvatarItem("chibi_f4", "Công chúa thông thái", "Tóc bím cài nơ duyên dáng, thông minh", "Hình Mẫu", 0, "👸"),
            ChibiAvatarItem("chibi_f5", "Thiếu nữ mộng mơ", "Ánh mắt long lanh, nụ cười rạng rỡ", "Hình Mẫu", 0, "👩‍🦰"),
            // 5 Nam
            ChibiAvatarItem("chibi_m1", "Cậu bé tinh nghịch", "Nụ cười rạng rỡ, năng động thông minh", "Hình Mẫu", 0, "👦🏽"),
            ChibiAvatarItem("chibi_m2", "Hoàng tử thông minh", "Khuôn mặt thông minh, khôi ngô tuấn tú", "Hình Mẫu", 0, "👦🏻"),
            ChibiAvatarItem("chibi_m3", "Nam sinh năng động", "Áo đồng phục chỉnh tề, chăm chỉ học tập", "Hình Mẫu", 0, "🧑‍🎓"),
            ChibiAvatarItem("chibi_m4", "Hiệp sĩ tương lai", "Tinh thần dũng cảm, luôn giúp đỡ bạn bè", "Hình Mẫu", 0, "🦸‍♂️"),
            ChibiAvatarItem("chibi_m5", "Trạng nguyên trẻ tuổi", "Tư chất thông minh, đỗ đạt Trạng Nguyên", "Hình Mẫu", 0, "🧙‍♂️")
        )

        val HAIR_ITEMS = listOf(
            ChibiAvatarItem("hair_none", "Tóc Mặc Định", "Kiểu tóc tự nhiên cơ bản", "Kiểu Tóc", 0, "👦"),
            ChibiAvatarItem("hair_short", "Tóc Bob Ngắn", "Kiểu tóc ngắn năng động trẻ trung", "Kiểu Tóc", 0, "💇"),
            ChibiAvatarItem("hair_long", "Tóc Dài Thướt Tha", "Mái tóc dài suôn mượt dịu dàng", "Kiểu Tóc", 0, "👱‍♀️"),
            ChibiAvatarItem("hair_curly", "Tóc Xoăn Bồng Bềnh", "Tóc xoăn lọn bồng bềnh búp bê", "Kiểu Tóc", 0, "👩‍🦱"),
            ChibiAvatarItem("hair_spiky", "Tóc Dựng Cá Tính", "Tóc dựng năng động mạnh mẽ", "Kiểu Tóc", 0, "🧑‍🎤"),
            ChibiAvatarItem("hair_braid", "Tóc Tết Bím Đôi", "Tóc tết hai bên xinh xắn", "Kiểu Tóc", 0, "👧")
        )

        val CLOTHES_ITEMS = listOf(
            ChibiAvatarItem("cloth_gam", "Áo Gấm Cung Đình", "Áo trạng truyền thống màu đỏ hoàng gia", "Quần Áo", 0, "🥋"),
            ChibiAvatarItem("cloth_aodai_hong", "Áo Dài Hồng Thướt Tha", "Áo dài truyền thống màu hồng dịu dàng", "Quần Áo", 0, "👘"),
            ChibiAvatarItem("cloth_aodai", "Áo Dài Hoa Thêu", "Áo dài lụa thêu hoa sen tinh tế", "Quần Áo", 0, "🌸"),
            ChibiAvatarItem("cloth_sen", "Đồng Phục Áo Cổ Sen", "Trang phục đến trường năng động", "Quần Áo", 0, "👕"),
            ChibiAvatarItem("cloth_dam", "Đầm Dạ Hội Hoàng Gia", "Trang phục dạ hội lộng lẫy", "Quần Áo", 50, "👑")
        )

        val ACCESSORY_ITEMS = listOf(
            ChibiAvatarItem("acc_none", "Tự nhiên", "Giữ nguyên nét đẹp tự nhiên", "Phụ Kiện", 0, "✨"),
            ChibiAvatarItem("acc_no_do", "Nơ Cài Tóc Đỏ", "Nơ cài nhung đỏ duyên dáng", "Phụ Kiện", 0, "🎀"),
            ChibiAvatarItem("acc_bom_hoa", "Bờm Hoa Dại", "Bờm hoa tươi tắn rạng rỡ", "Phụ Kiện", 0, "🌺"),
            ChibiAvatarItem("acc_vuong_mien", "Vương Miện Lấp Lánh", "Vương miện công chúa đính ngọc", "Phụ Kiện", 50, "👑")
        )
    }
}

data class UserProfile(
    val studentName: String = "Cô bé dễ thương",
    val selectedGrade: Int = 4, // 1..9
    val vipTier: VipTier = VipTier.FREE,
    val unlockedRound: Int = 3, // 1..20
    val coins: Int = 180,
    val totalStars: Int = 180,
    val completedExamsCount: Int = 5,
    val highestScore: Int = 300,
    val currentAvatarId: String = "chibi_f1",
    val equippedHairId: String = "hair_none",
    val equippedClothesId: String = "cloth_aodai",
    val equippedAccessoryId: String = "acc_no_do",
    val unlockedAvatarIds: Set<String> = setOf(
        "chibi_f1", "chibi_f2", "chibi_f3", "chibi_f4", "chibi_f5",
        "chibi_m1", "chibi_m2", "chibi_m3", "chibi_m4", "chibi_m5",
        "hair_none", "hair_short", "hair_long", "hair_curly", "hair_spiky", "hair_braid",
        "cloth_gam", "cloth_aodai_hong", "cloth_aodai", "cloth_sen", "cloth_dam",
        "acc_none", "acc_no_do", "acc_bom_hoa", "acc_vuong_mien"
    ),
    val soundEnabled: Boolean = true
) {
    val isAdmin: Boolean
        get() {
            val name = studentName.trim().lowercase()
            return name == "testapp" || name == "uyenlp1310"
        }

    fun isGradeUnlocked(grade: Int): Boolean {
        if (isAdmin || vipTier == VipTier.SIEU_VIP) return true
        if (vipTier == VipTier.VIP_LEVEL_1 || vipTier == VipTier.VIP_LEVEL_2) return true
        return true
    }
}
