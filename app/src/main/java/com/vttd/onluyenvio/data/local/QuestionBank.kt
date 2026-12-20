package com.vttd.onluyenvio.data.local

import com.vttd.onluyenvio.data.model.Question

/**
 * Built-in Question Bank for Offline-first & Fallback execution.
 * Follows standard ID and file structure conventions:
 * - ID Format: l{grade}_c{stage}_{subj}_{type}_{stt} (e.g. l4_c1_t_tn_001)
 * - Stage Codes: c1 (Rounds 1-6), c2 (Rounds 7-12), c3 (Rounds 13-15), c4 (Rounds 16-18)
 * - Subject Codes: t (Toán), v (Tiếng Việt), a (Tiếng Anh), tta (Toán Tiếng Anh)
 * - Types: tn (Trắc nghiệm), chon (Chọn nhiều đáp án), noi (Nối), sx (Sắp xếp), dt (Điền từ/số)
 */
object QuestionBank {

    fun getStageCode(round: Int): String {
        return when {
            round <= 6 -> "c1"
            round <= 12 -> "c2"
            round <= 15 -> "c3"
            else -> "c4"
        }
    }

    fun normalizeSubject(subj: String): String {
        return when (subj.lowercase()) {
            "toan", "t" -> "t"
            "tv", "v", "ngu_van", "van" -> "v"
            "ta", "a", "tieng_anh" -> "a"
            "tta" -> "tta"
            else -> subj.lowercase()
        }
    }

    fun getSubjectBreakdown(
        grade: Int,
        subjects: List<String>,
        questionCount: Int
    ): Map<String, Int> {
        val firstSubj = subjects.firstOrNull()?.let { normalizeSubject(it) } ?: "kethop"

        if (firstSubj == "a") {
            return mapOf("a" to questionCount)
        }

        if (grade >= 6) {
            return mapOf("t" to questionCount)
        }

        // Grade 1-5 "Kết hợp"
        return if (grade <= 3) {
            // Lớp 1, 2, 3: 16 Toán (TV) + 10 Tiếng Việt + 4 Toán Tiếng Anh
            val tCount = (questionCount * 16 / 30).coerceAtLeast(1)
            val vCount = (questionCount * 10 / 30).coerceAtLeast(1)
            val ttaCount = (questionCount - tCount - vCount).coerceAtLeast(0)
            mapOf("t" to tCount, "v" to vCount, "tta" to ttaCount)
        } else {
            // Lớp 4, 5: 12 Toán (TV) + 10 Tiếng Việt + 8 Toán Tiếng Anh
            val tCount = (questionCount * 12 / 30).coerceAtLeast(1)
            val vCount = (questionCount * 10 / 30).coerceAtLeast(1)
            val ttaCount = (questionCount - tCount - vCount).coerceAtLeast(0)
            mapOf("t" to tCount, "v" to vCount, "tta" to ttaCount)
        }
    }

    fun getQuestionsForGradeAndSubjects(
        grade: Int,
        subjects: List<String>,
        round: Int = 1,
        questionCount: Int = 30
    ): List<Question> {
        val stageCode = getStageCode(round)
        val difficulty = when (stageCode) {
            "c1" -> 1
            "c2" -> 2
            "c3" -> 3
            else -> 4
        }

        val breakdown = getSubjectBreakdown(grade, subjects, questionCount)
        val result = mutableListOf<Question>()

        breakdown.forEach { (subj, count) ->
            if (count > 0) {
                result.addAll(generateFallbackQuestions(grade, stageCode, subj, difficulty, count))
            }
        }

        return result.take(questionCount).shuffled()
    }

    private fun generateFallbackQuestions(
        grade: Int,
        stageCode: String,
        subject: String,
        difficulty: Int,
        count: Int
    ): List<Question> {
        val types = listOf("tn", "dt", "chon", "sx", "noi")
        val questions = mutableListOf<Question>()

        for (i in 1..count) {
            val type = types[(i - 1) % types.size]
            val seqNum = String.format(java.util.Locale.ROOT, "%03d", i)
            val id = "l${grade}_${stageCode}_${subject}_${type}_$seqNum"

            val q = when (subject) {
                "v" -> generateVietnameseQuestion(id, grade, stageCode, type, difficulty, i)
                "a" -> generateEnglishQuestion(id, grade, stageCode, type, difficulty, i)
                "tta" -> generateMathEnglishQuestion(id, grade, stageCode, type, difficulty, i)
                else -> generateMathQuestion(id, grade, stageCode, type, difficulty, i)
            }
            questions.add(q)
        }

        return questions
    }

    private fun generateMathQuestion(
        id: String, grade: Int, stage: String, type: String, difficulty: Int, index: Int
    ): Question {
        val num1 = grade * 10 + index * 2
        val num2 = index * 5 + 3
        val sum = num1 + num2

        return when (type) {
            "tn" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "tn",
                question = "[$stage] Tính giá trị phép tính: $num1 + $num2 = ?",
                options = listOf("$sum", "${sum + 2}", "${sum - 1}", "${sum + 5}"),
                answer = "$sum",
                explanation = "Thực hiện phép cộng đơn giản: $num1 + $num2 = $sum."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "dt",
                question = "[$stage] Điền số thích hợp vào chỗ trống: $sum - $num1 = ...",
                answer = "$num2",
                explanation = "Ta có: $sum - $num1 = $num2."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "chon",
                question = "[$stage] Chọn tất cả các số chia hết cho 2 trong danh sách dưới đây:",
                options = listOf("${num1 * 2}", "${num1 * 2 + 1}", "${num2 * 2}", "${num2 * 2 + 3}"),
                correctAnswersList = listOf("${num1 * 2}", "${num2 * 2}"),
                explanation = "Số chia hết cho 2 là các số chẵn."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "sx",
                question = "[$stage] Sắp xếp các số sau theo thứ tự từ bé đến lớn:",
                sequenceItems = listOf("${num1 + 10}", "$num1", "${num1 + 5}", "${num1 + 2}"),
                correctSequence = listOf("$num1", "${num1 + 2}", "${num1 + 5}", "${num1 + 10}"),
                explanation = "So sánh các giá trị số tự nhiên."
            )
            else -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "noi",
                question = "[$stage] Nối phép tính ở cột trái với kết quả tương ứng ở cột phải:",
                matchingLeft = listOf("$num1 + $num2", "$num1 x 2", "$sum - $num1"),
                matchingRight = listOf("$sum", "${num1 * 2}", "$num2"),
                correctMatches = mapOf(
                    "$num1 + $num2" to "$sum",
                    "$num1 x 2" to "${num1 * 2}",
                    "$sum - $num1" to "$num2"
                ),
                explanation = "Nối phép tính với kết quả đúng."
            )
        }
    }

    private fun generateVietnameseQuestion(
        id: String, grade: Int, stage: String, type: String, difficulty: Int, index: Int
    ): Question {
        return when (type) {
            "tn" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "tn",
                question = "[$stage] Từ nào dưới đây viết ĐÚNG chính tả (Bài tập $index)?",
                options = listOf("chăm chỉ", "trăm chỉ", "chăm trỉ", "trăm trỉ"),
                answer = "chăm chỉ",
                explanation = "Từ 'chăm chỉ' viết đúng chính tả âm đầu ch."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "dt",
                question = "[$stage] Điền từ còn thiếu vào câu thành ngữ (Bài tập $index): 'Ăn quả nhớ kẻ trồng ...'",
                answer = "cây",
                explanation = "Câu thành ngữ đầy đủ là: 'Ăn quả nhớ kẻ trồng cây'."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "chon",
                question = "[$stage] Chọn TẤT CẢ các danh từ chỉ người trong các từ dưới đây (Bài tập $index):",
                options = listOf("Học sinh", "Bút chì", "Giáo viên", "Bác sĩ", "Thước kẻ"),
                correctAnswersList = listOf("Học sinh", "Giáo viên", "Bác sĩ"),
                explanation = "Học sinh, giáo viên, bác sĩ là các danh từ chỉ người."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "sx",
                question = "[$stage] Sắp xếp các từ sau thành câu hoàn chỉnh:",
                sequenceItems = listOf("chăm ngoan", "Học sinh", "rất", "lớp $grade"),
                correctSequence = listOf("Học sinh", "lớp $grade", "rất", "chăm ngoan"),
                explanation = "Sắp xếp từ tạo câu đúng ngữ pháp."
            )
            else -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "noi",
                question = "[$stage] Nối từ ở cột trái với từ loại tương ứng ở cột phải (Bài tập $index):",
                matchingLeft = listOf("Học sinh", "Chăm chỉ", "Đọc sách"),
                matchingRight = listOf("Danh từ", "Tính từ", "Động từ"),
                correctMatches = mapOf(
                    "Học sinh" to "Danh từ",
                    "Chăm chỉ" to "Tính từ",
                    "Đọc sách" to "Động từ"
                ),
                explanation = "Phân loại từ loại Tiếng Việt."
            )
        }
    }

    private fun generateEnglishQuestion(
        id: String, grade: Int, stage: String, type: String, difficulty: Int, index: Int
    ): Question {
        return when (type) {
            "tn" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "tn",
                question = "[$stage] Choose the correct answer (Ex $index): What ______ your name?",
                options = listOf("is", "are", "am", "be"),
                answer = "is",
                explanation = "Verb 'to be' with singular noun 'name' is 'is'."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "dt",
                question = "[$stage] Fill in the blank (Ex $index): How ______ are you? - I'm fine, thank you.",
                answer = "are",
                explanation = "Complete greeting question: 'How are you?'."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "chon",
                question = "[$stage] Select ALL English vocabulary words related to school items (Ex $index):",
                options = listOf("pencil", "dog", "ruler", "cat", "book"),
                correctAnswersList = listOf("pencil", "ruler", "book"),
                explanation = "Pencil, ruler, and book are school items."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "sx",
                question = "[$stage] Reorder words to make a complete sentence:",
                sequenceItems = listOf("my", "is", "This", "school"),
                correctSequence = listOf("This", "is", "my", "school"),
                explanation = "Correct sentence structure: This + is + my + school."
            )
            else -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "noi",
                question = "[$stage] Match English words with their Vietnamese meanings:",
                matchingLeft = listOf("Teacher", "Student", "School"),
                matchingRight = listOf("Giáo viên", "Học sinh", "Trường học"),
                correctMatches = mapOf(
                    "Teacher" to "Giáo viên",
                    "Student" to "Học sinh",
                    "School" to "Trường học"
                ),
                explanation = "English to Vietnamese vocabulary matching."
            )
        }
    }

    private fun generateMathEnglishQuestion(
        id: String, grade: Int, stage: String, type: String, difficulty: Int, index: Int
    ): Question {
        val num1 = index + 2
        val num2 = index + 3
        val ans = num1 * num2

        return when (type) {
            "tn" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "tn",
                question = "[$stage] Math in English: What is $num1 multiplied by $num2?",
                options = listOf("$ans", "${ans + 2}", "${ans - 1}", "${ans + 5}"),
                answer = "$ans",
                explanation = "$num1 x $num2 = $ans."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "dt",
                question = "[$stage] Fill in the number: $ans divided by $num1 equals ...",
                answer = "$num2",
                explanation = "$ans / $num1 = $num2."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "chon",
                question = "[$stage] Select ALL even numbers from the list below:",
                options = listOf("${num1 * 2}", "${num1 * 2 + 1}", "${num2 * 2}", "9"),
                correctAnswersList = listOf("${num1 * 2}", "${num2 * 2}"),
                explanation = "Even numbers are divisible by 2."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "sx",
                question = "[$stage] Arrange numbers in ascending order:",
                sequenceItems = listOf("${ans + 10}", "$ans", "${ans + 5}", "${ans + 2}"),
                correctSequence = listOf("$ans", "${ans + 2}", "${ans + 5}", "${ans + 10}"),
                explanation = "Ascending order means from smallest to largest."
            )
            else -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "noi",
                question = "[$stage] Match the Math terms with their meanings:",
                matchingLeft = listOf("Addition", "Subtraction", "Multiplication"),
                matchingRight = listOf("Phép cộng", "Phép trừ", "Phép nhân"),
                correctMatches = mapOf(
                    "Addition" to "Phép cộng",
                    "Subtraction" to "Phép trừ",
                    "Multiplication" to "Phép nhân"
                ),
                explanation = "Math terminology in English."
            )
        }
    }
}
