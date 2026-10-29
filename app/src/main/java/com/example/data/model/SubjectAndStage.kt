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
    VIP_LEVEL_2
}

data class ChibiAvatarItem(
    val id: String,
    val name: String,
    val description: String,
    val category: String = "Set Mẫu",
    val priceStars: Int = 0,
    val emojiIcon: String = "👧"
) {
    companion object {
        val SAMPLE_AVATARS = listOf(
            ChibiAvatarItem("chibi_1", "Công chúa tóc mây", "Mái tóc mây bồng bềnh, bờm ren trắng thanh tú (Nửa thân trên)", "Set Mẫu", 0, "👧🏻"),
            ChibiAvatarItem("chibi_2", "Cô bé dễ thương", "Cô bé dễ thương với nụ cười trong sáng, cài nơ vàng xinh xắn", "Set Mẫu", 100, "👧🏽"),
            ChibiAvatarItem("chibi_3", "Nữ sinh áo dài hồng", "Áo dài truyền thống thướt tha, nụ cười anime trong sáng", "Set Mẫu", 200, "👘"),
            ChibiAvatarItem("chibi_4", "Công chúa thông thái", "Vương miện lấp lánh, kính mắt tri thức và trí tuệ vượt trội", "Set Mẫu", 300, "👸")
        )

        val GLASSES_ITEMS = listOf(
            ChibiAvatarItem("glass_1", "Kính tròn trí thức", "Kính gọng tròn giúp tăng nét thông minh trí tuệ", "Kính Mắt", 50, "👓"),
            ChibiAvatarItem("glass_2", "Kính râm cực ngầu", "Kính râm cá tính rạng rỡ cho các vòng thi xuất sắc", "Kính Mắt", 80, "🕶️")
        )

        val CLOTHES_ITEMS = listOf(
            ChibiAvatarItem("cloth_1", "Áo dài hồng truyền thống", "Bộ áo dài hồng thướt tha duyên dáng", "Quần Áo", 150, "👗"),
            ChibiAvatarItem("cloth_2", "Đồng phục học sinh ưu tú", "Trang phục thanh lịch sẵn sàng cho kỳ thi", "Quần Áo", 120, "👔")
        )

        val ACCESSORY_ITEMS = listOf(
            ChibiAvatarItem("acc_1", "Bờm ren trắng thanh tú", "Bờm cài tóc ren trắng tiểu thư xinh xắn", "Phụ Kiện", 60, "🎀"),
            ChibiAvatarItem("acc_2", "Nơ cài tóc vàng", "Nơ cài tóc lấp lánh ngôi sao may mắn", "Phụ Kiện", 90, "⭐")
        )
    }
}

data class UserProfile(
    val studentName: String = "Công chúa tóc mây",
    val selectedGrade: Int = 4, // 1..9
    val vipTier: VipTier = VipTier.FREE,
    val unlockedRound: Int = 3, // 1..20
    val coins: Int = 180,
    val totalStars: Int = 16024,
    val completedExamsCount: Int = 5,
    val highestScore: Int = 300,
    val currentAvatarId: String = "chibi_1",
    val unlockedAvatarIds: Set<String> = setOf("chibi_1"),
    val soundEnabled: Boolean = true
) {
    fun isGradeUnlocked(grade: Int): Boolean {
        // Tất cả các lớp 1 đến 9 đều mở sẵn 3 vòng thi miễn phí (Khám phá)
        return true
    }
}
