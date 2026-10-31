package com.vttd.onluyenvio.data.model

import kotlinx.serialization.Serializable

/**
 * Question Model conforming to specified standard ID structure:
 * [Cấp học]-[Khối lớp]-[Môn thi]-[Level độ khó]-[Loại câu hỏi]-[Số thứ tự]
 * Example: c1-k1-t-l1-tn-001
 *
 * Question Types (Loại câu hỏi):
 * - tn: Trắc nghiệm (Multiple Choice 1 of 4)
 * - noi: Nối 2 dãy tương ứng (Matching Pairs)
 * - dt: Điền từ hoặc điền số (Fill in blank)
 * - sx: Sắp xếp các thành phần theo thứ tự (Sequence/Ordering)
 * - chon: Chọn nhiều đáp án đúng (Multiple Selection / Checkboxes)
 */
@Serializable
data class Question(
    val id: String,
    val grade: Int, // 1 to 9
    val subject: String, // "toan", "tv", "tta", "ta"
    val difficulty: Int, // 1 to 5
    val type: String, // "tn", "noi", "dt", "sx", "chon"
    val question: String,
    val options: List<String>? = null, // for tn, chon
    val answer: String = "", // for tn, dt
    val correctAnswersList: List<String>? = null, // for chon
    val sequenceItems: List<String>? = null, // for sx (initial shuffled)
    val correctSequence: List<String>? = null, // for sx (correct ordered list)
    val matchingLeft: List<String>? = null, // for noi
    val matchingRight: List<String>? = null, // for noi
    val correctMatches: Map<String, String>? = null, // for noi (left item -> right item)
    val explanation: String = "Kiến thức lý thuyết nâng cao SGK và tư duy logic."
)
