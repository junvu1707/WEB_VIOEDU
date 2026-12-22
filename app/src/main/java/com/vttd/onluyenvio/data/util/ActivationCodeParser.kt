package com.vttd.onluyenvio.data.util

import com.vttd.onluyenvio.data.model.VipTier

object ActivationCodeParser {
    // Regex format: V<goi><lop>_<5_ky_tu>_<so_thu_tu>
    // e.g. V14_X7K92_001, V25_A8B1C_0005, V30_SVIP1_001
    private val CODE_REGEX = Regex("""^V([123])([0-9])_([A-Za-z0-9]{5})_([0-9]{3,7})$""", RegexOption.IGNORE_CASE)

    data class ParsedCode(
        val rawCode: String,
        val vipTier: VipTier,
        val targetGrade: Int,
        val randomTag: String,
        val sequenceNumber: String,
        val tierName: String
    )

    fun parse(code: String): ParsedCode? {
        val cleanCode = code.trim()
        val match = CODE_REGEX.matchEntire(cleanCode) ?: return null

        val packageDigit = match.groupValues[1] // 1, 2, or 3
        val gradeDigit = match.groupValues[2].toIntOrNull() ?: 4
        val tag = match.groupValues[3]
        val seq = match.groupValues[4]

        val (tier, tierName) = when (packageDigit) {
            "1" -> Pair(VipTier.VIP_LEVEL_1, "VIP 1 (1 Năm)")
            "2" -> Pair(VipTier.VIP_LEVEL_2, "VIP 2 (3 Năm - 1 Cấp Học)")
            "3" -> Pair(VipTier.SIEU_VIP, "SIÊU VIP (9 Lớp - 5 Năm)")
            else -> Pair(VipTier.VIP_LEVEL_1, "VIP 1 (1 Năm)")
        }

        return ParsedCode(
            rawCode = cleanCode,
            vipTier = tier,
            targetGrade = if (gradeDigit in 1..9) gradeDigit else 4,
            randomTag = tag,
            sequenceNumber = seq,
            tierName = tierName
        )
    }
}
