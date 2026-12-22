package com.vttd.onluyenvio.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ExamHistoryRecord(
    val id: String = System.currentTimeMillis().toString(),
    val grade: Int,
    val round: Int,
    val subjects: List<String>,
    val score: Int,
    val maxScore: Int,
    val correctAnswersCount: Int,
    val totalQuestionsCount: Int,
    val timeTakenSeconds: Int,
    val timestamp: Long = System.currentTimeMillis()
) {
    val formattedDate: String
        get() {
            val sdf = SimpleDateFormat("HH:mm - dd/MM/yyyy", Locale.getDefault())
            return sdf.format(Date(timestamp))
        }

    val formattedDuration: String
        get() {
            val mins = timeTakenSeconds / 60
            val secs = timeTakenSeconds % 60
            return "${mins} phút ${secs} giây"
        }

    val subjectsLabel: String
        get() {
            val firstSubj = subjects.firstOrNull()?.lowercase() ?: "kethop"
            return when (firstSubj) {
                "kethop" -> "Kết hợp"
                "t", "toan" -> "Toán"
                "v", "tv" -> "Tiếng Việt"
                "tta" -> "Toán Tiếng Anh"
                "a", "ta", "tieng_anh" -> "Tiếng Anh"
                else -> "Kết hợp"
            }
        }
}
