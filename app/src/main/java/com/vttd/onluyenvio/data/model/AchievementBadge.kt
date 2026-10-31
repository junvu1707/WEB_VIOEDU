package com.vttd.onluyenvio.data.model

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val iconEmoji: String,
    val badgeColorHex: String,
    val requiredProgress: Int,
    val currentProgress: Int,
    val isUnlocked: Boolean = false
) {
    companion object {
        fun getDefaultBadges(
            completedExamsCount: Int,
            totalStars: Int,
            unlockedAvatarsCount: Int
        ): List<AchievementBadge> {
            return listOf(
                AchievementBadge(
                    id = "fast_learner",
                    title = "⚡ Học Giỏi Thần Tốc (Fast Learner)",
                    description = "Hoàn thành bài thi trong vòng dưới 3 phút",
                    iconEmoji = "⚡",
                    badgeColorHex = "#F59E0B",
                    requiredProgress = 1,
                    currentProgress = if (completedExamsCount >= 1) 1 else 0,
                    isUnlocked = completedExamsCount >= 1
                ),
                AchievementBadge(
                    id = "math_wizard",
                    title = "🧙‍♂️ Phù Thủy Toán Học (Math Wizard)",
                    description = "Đạt điểm tối đa trong các câu hỏi môn Toán",
                    iconEmoji = "🧙‍♂️",
                    badgeColorHex = "#8B5CF6",
                    requiredProgress = 3,
                    currentProgress = completedExamsCount.coerceAtMost(3),
                    isUnlocked = completedExamsCount >= 3
                ),
                AchievementBadge(
                    id = "star_collector",
                    title = "🌟 Siêu Sưu Tầm Sao (Star Collector)",
                    description = "Tích lũy tổng cộng từ 500 Sao trở lên",
                    iconEmoji = "🌟",
                    badgeColorHex = "#EAB308",
                    requiredProgress = 500,
                    currentProgress = totalStars.coerceAtMost(500),
                    isUnlocked = totalStars >= 500
                ),
                AchievementBadge(
                    id = "exam_master",
                    title = "🏆 Trạng Nguyên Nhí (Exam Master)",
                    description = "Hoàn thành 5 vòng thi khác nhau",
                    iconEmoji = "🏆",
                    badgeColorHex = "#10B981",
                    requiredProgress = 5,
                    currentProgress = completedExamsCount.coerceAtMost(5),
                    isUnlocked = completedExamsCount >= 5
                ),
                AchievementBadge(
                    id = "grammar_master",
                    title = "📖 Bậc Thầy Ngôn Ngữ (Grammar Master)",
                    description = "Hoàn thành xuất sắc các bài thi Tiếng Việt / Ngữ Văn",
                    iconEmoji = "📖",
                    badgeColorHex = "#EF4444",
                    requiredProgress = 2,
                    currentProgress = if (completedExamsCount >= 2) 2 else completedExamsCount,
                    isUnlocked = completedExamsCount >= 2
                ),
                AchievementBadge(
                    id = "chibi_fashionista",
                    title = "🎨 Thời Trang Chibi (Chibi Fashionista)",
                    description = "Sở hữu từ 2 trang phục/phụ kiện Chibi trở lên",
                    iconEmoji = "🎨",
                    badgeColorHex = "#EC4899",
                    requiredProgress = 2,
                    currentProgress = unlockedAvatarsCount.coerceAtMost(2),
                    isUnlocked = unlockedAvatarsCount >= 2
                )
            )
        }
    }
}
