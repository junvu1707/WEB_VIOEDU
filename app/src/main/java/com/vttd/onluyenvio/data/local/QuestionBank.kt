package com.vttd.onluyenvio.data.local

import com.vttd.onluyenvio.data.model.Question

/**
 * Built-in Question Bank for Offline-first & Fallback execution.
 * Preloads curriculum-aligned 30-question sets per stage for Grade 1..9,
 * matching exact subject & question-type distribution tables:
 * - Grade 1-3 Combined: 16 Math (TV) + 13 Vietnamese + 1 Math English
 * - Grade 4-5 Combined: 14 Math (TV) + 10 Vietnamese + 6 Math English
 *   - Math (14): 5 TN, 1 CHON, 4 DT, 1 NOI, 1 SX
 *   - Vietnamese (10): 4 TN, 2 CHON, 2 DT, 1 NOI, 1 SX
 *   - Math English (6): 3 TN, 2 DT, 1 SX
 * - Grade 6-9 Math: 30 Math (TV) (12 TN, 5 CHON, 7 DT, 3 NOI, 3 SX)
 * - English (All Grades): 30 English (12 TN, 4 CHON, 6 DT, 4 NOI, 4 SX)
 */
object QuestionBank {

    fun getStageCode(round: Int): String {
        return when (round) {
            19 -> "c1" // Vòng Loại (l4c1.json / l5c1.json)
            20 -> "c2" // Vòng Trường (l4c2.json / l5c2.json)
            21 -> "c3" // Vòng Phường (l4c3.json / l5c3.json)
            22 -> "c4" // Vòng Tỉnh (l4c4.json / l5c4.json)
            else -> when {
                round <= 6 -> "c1"
                round <= 12 -> "c2"
                round <= 15 -> "c3"
                else -> "c4"
            }
        }
    }

    fun normalizeSubject(subj: String): String {
        return when (subj.trim().lowercase()) {
            "toan", "toán", "math", "t" -> "t"
            "tv", "v", "ngu_van", "van", "tieng_viet", "tiếng việt" -> "v"
            "ta", "a", "en", "eng", "english", "tieng_anh", "tieng anh", "tiếng anh" -> "a"
            "tta", "mt", "math_en", "toan_tieng_anh", "toán tiếng anh" -> "tta"
            else -> subj.trim().lowercase()
        }
    }

    fun getSubjectBreakdown(
        grade: Int,
        subjects: List<String>,
        questionCount: Int
    ): Map<String, Int> {
        val firstSubj = subjects.firstOrNull()?.let { normalizeSubject(it) } ?: "kethop"

        if (firstSubj in listOf("t", "v", "a", "tta", "toan", "tv", "tieng_anh", "toan_tieng_anh")) {
            val normalized = normalizeSubject(firstSubj)
            return mapOf(normalized to questionCount)
        }

        if (grade >= 6) {
            return mapOf("t" to questionCount)
        }

        // Grade 1-5 "Kết hợp"
        return if (grade <= 3) {
            // Lớp 1, 2, 3: 16 Toán (TV) + 13 Tiếng Việt + 1 Toán Tiếng Anh
            val tCount = (questionCount * 16 / 30).coerceAtLeast(1)
            val vCount = (questionCount * 13 / 30).coerceAtLeast(1)
            val ttaCount = (questionCount - tCount - vCount).coerceAtLeast(0)
            mapOf("t" to tCount, "v" to vCount, "tta" to ttaCount)
        } else {
            // Lớp 4, 5: 14 Toán (TV) + 10 Tiếng Việt + 6 Toán Tiếng Anh
            val tCount = (questionCount * 14 / 30).coerceAtLeast(1)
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

        return result.take(questionCount)
    }

    private fun getTypeDistribution(subject: String, grade: Int, count: Int): List<String> {
        val types = mutableListOf<String>()
        when {
            // Grade 4-5 "t" (14 câu: 5 tn, 1 chon, 4 dt, 1 noi, 1 sx)
            grade in 4..5 && subject == "t" && count == 14 -> {
                repeat(5) { types.add("tn") }
                repeat(1) { types.add("chon") }
                repeat(4) { types.add("dt") }
                repeat(1) { types.add("noi") }
                repeat(1) { types.add("sx") }
            }
            // Grade 4-5 "v" (10 câu: 4 tn, 2 chon, 2 dt, 1 noi, 1 sx)
            grade in 4..5 && subject == "v" && count == 10 -> {
                repeat(4) { types.add("tn") }
                repeat(2) { types.add("chon") }
                repeat(2) { types.add("dt") }
                repeat(1) { types.add("noi") }
                repeat(1) { types.add("sx") }
            }
            // Grade 4-5 "tta" (6 câu: 3 tn, 2 dt, 1 sx)
            grade in 4..5 && subject == "tta" && count == 6 -> {
                repeat(3) { types.add("tn") }
                repeat(2) { types.add("dt") }
                repeat(1) { types.add("sx") }
            }
            // English "a" (30 câu: 12 tn, 4 chon, 6 dt, 4 noi, 4 sx)
            subject == "a" && count == 30 -> {
                repeat(12) { types.add("tn") }
                repeat(4) { types.add("chon") }
                repeat(6) { types.add("dt") }
                repeat(4) { types.add("noi") }
                repeat(4) { types.add("sx") }
            }
            // Grade 1-3 "t" (16 câu: 8 tn, 3 chon, 3 dt, 1 noi, 1 sx)
            grade in 1..3 && subject == "t" && count == 16 -> {
                repeat(8) { types.add("tn") }
                repeat(3) { types.add("chon") }
                repeat(3) { types.add("dt") }
                repeat(1) { types.add("noi") }
                repeat(1) { types.add("sx") }
            }
            // Grade 1-3 "v" (13 câu: 6 tn, 3 chon, 2 dt, 1 noi, 1 sx)
            grade in 1..3 && subject == "v" && count == 13 -> {
                repeat(6) { types.add("tn") }
                repeat(3) { types.add("chon") }
                repeat(2) { types.add("dt") }
                repeat(1) { types.add("noi") }
                repeat(1) { types.add("sx") }
            }
            // Grade 1-3 "tta" (1 câu: 1 tn)
            grade in 1..3 && subject == "tta" && count == 1 -> {
                repeat(1) { types.add("tn") }
            }
            // Grade 6-9 "t" (30 câu: 12 tn, 5 chon, 7 dt, 3 noi, 3 sx)
            grade >= 6 && subject == "t" && count == 30 -> {
                repeat(12) { types.add("tn") }
                repeat(5) { types.add("chon") }
                repeat(7) { types.add("dt") }
                repeat(3) { types.add("noi") }
                repeat(3) { types.add("sx") }
            }
            else -> {
                val base = listOf("tn", "dt", "chon", "sx", "noi")
                for (i in 0 until count) {
                    types.add(base[i % base.size])
                }
            }
        }
        return types
    }

    private fun generateFallbackQuestions(
        grade: Int,
        stageCode: String,
        subject: String,
        difficulty: Int,
        count: Int
    ): List<Question> {
        val typeList = getTypeDistribution(subject, grade, count)
        val questions = mutableListOf<Question>()

        for (i in 1..count) {
            val type = typeList.getOrElse(i - 1) { "tn" }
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
        // Special sample questions for Grade 4 Stage 1
        if (grade == 4 && stage == "c1") {
            if (index == 1 && type == "tn") {
                return Question(
                    id = id, grade = 4, subject = "t", difficulty = 1, type = "tn",
                    question = "Mẹ mua một chiếc máy giặt có giá 12 485 000 đồng. Trong số 12 485 000, chữ số 4 có giá trị là bao nhiêu?",
                    options = listOf("400 000", "40 000", "4 000 000", "4 000"),
                    answer = "400 000",
                    explanation = "Chữ số 4 nằm ở hàng trăm nghìn (lớp nghìn gồm 485) nên có giá trị là 400 000."
                )
            }
            if (index == 2 && type == "tn") {
                return Question(
                    id = id, grade = 4, subject = "t", difficulty = 1, type = "tn",
                    question = "Một tấm thảm hình chữ nhật có diện tích là 3 m² 5 dm². Khi đổi sang đơn vị đề-xi-mét vuông, diện tích tấm thảm đó là bao nhiêu?",
                    options = listOf("35 dm²", "305 dm²", "350 dm²", "3 005 dm²"),
                    answer = "305 dm²",
                    explanation = "Vì 1 m² = 100 dm² nên 3 m² 5 dm² = 300 dm² + 5 dm² = 305 dm²."
                )
            }
            if (index == 3 && type == "tn") {
                return Question(
                    id = id, grade = 4, subject = "t", difficulty = 1, type = "tn",
                    question = "Vào đúng 4 giờ chiều, kim giờ và kim phút của một chiếc đồng hồ tạo với nhau thành góc gì?",
                    options = listOf("Góc nhọn", "Góc vuông", "Góc tù", "Góc bẹt"),
                    answer = "Góc tù",
                    explanation = "Lúc 4 giờ đúng, kim phút chỉ số 12 và kim giờ chỉ số 4, tạo thành góc lớn hơn góc vuông và nhỏ hơn góc bẹt (góc tù)."
                )
            }
        }

        val num1 = grade * 10 + index * 2
        val num2 = index * 5 + 3
        val sum = num1 + num2

        return when (type) {
            "tn" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "tn",
                question = "[$stage Lớp $grade] Tính giá trị biểu thức: $num1 + $num2 = ?",
                options = listOf("$sum", "${sum + 2}", "${sum - 1}", "${sum + 5}"),
                answer = "$sum",
                explanation = "Thực hiện phép cộng đơn giản: $num1 + $num2 = $sum."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "dt",
                question = "[$stage Lớp $grade] Điền số thích hợp vào chỗ trống: $sum - $num1 = ...",
                answer = "$num2",
                explanation = "Ta có: $sum - $num1 = $num2."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "chon",
                question = "[$stage Lớp $grade] Chọn TẤT CẢ các số chia hết cho 2 trong các số dưới đây:",
                options = listOf("${num1 * 2}", "${num1 * 2 + 1}", "${num2 * 2}", "${num2 * 2 + 3}"),
                correctAnswersList = listOf("${num1 * 2}", "${num2 * 2}"),
                explanation = "Các số chẵn (có tận cùng 0, 2, 4, 6, 8) chia hết cho 2."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "sx",
                question = "[$stage Lớp $grade] Sắp xếp các số sau theo thứ tự từ bé đến lớn:",
                sequenceItems = listOf("${num1 + 10}", "$num1", "${num1 + 5}", "${num1 + 2}"),
                correctSequence = listOf("$num1", "${num1 + 2}", "${num1 + 5}", "${num1 + 10}"),
                explanation = "So sánh giá trị các số tự nhiên."
            )
            else -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "noi",
                question = "[$stage Lớp $grade] Nối phép tính ở cột trái với kết quả tương ứng ở cột phải:",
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
                question = "[$stage Lớp $grade] Từ nào dưới đây viết ĐÚNG chính tả (Bài $index)?",
                options = listOf("chăm chỉ", "trăm chỉ", "chăm trỉ", "trăm trỉ"),
                answer = "chăm chỉ",
                explanation = "Từ 'chăm chỉ' viết đúng chính tả âm đầu ch."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "dt",
                question = "[$stage Lớp $grade] Điền từ còn thiếu vào câu thành ngữ (Bài $index): 'Ăn quả nhớ kẻ trồng ...'",
                answer = "cây",
                explanation = "Câu thành ngữ đầy đủ là: 'Ăn quả nhớ kẻ trồng cây'."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "chon",
                question = "[$stage Lớp $grade] Chọn TẤT CẢ các danh từ chỉ người trong các từ dưới đây (Bài $index):",
                options = listOf("Học sinh", "Bút chì", "Giáo viên", "Bác sĩ", "Thước kẻ"),
                correctAnswersList = listOf("Học sinh", "Giáo viên", "Bác sĩ"),
                explanation = "Học sinh, giáo viên, bác sĩ là các danh từ chỉ người."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "sx",
                question = "[$stage Lớp $grade] Sắp xếp các từ sau thành câu hoàn chỉnh (Bài $index):",
                sequenceItems = listOf("chăm ngoan", "Học sinh", "rất", "lớp $grade"),
                correctSequence = listOf("Học sinh", "lớp $grade", "rất", "chăm ngoan"),
                explanation = "Sắp xếp từ tạo câu đúng ngữ pháp."
            )
            else -> {
                val vPairs = listOf(
                    listOf("Học sinh", "Chăm chỉ", "Đọc sách") to listOf("Danh từ", "Tính từ", "Động từ"),
                    listOf("Xe đạp", "Vui vẻ", "Nhà cửa") to listOf("Từ ghép phân loại", "Từ láy", "Từ ghép tổng hợp"),
                    listOf("Ăn quả", "Uống nước", "Lá lành") to listOf("nhớ kẻ trồng cây", "nhớ nguồn", "đùm lá rách"),
                    listOf("Trung thực", "Nhân hậu", "Quê hương") to listOf("Thật thà, ngay thẳng", "Yêu thương, đùm bọc", "Nơi sinh ra và lớn lên")
                )
                val pair = vPairs[(index - 1) % vPairs.size]
                val left = pair.first
                val right = pair.second
                val matches = left.zip(right).toMap()

                Question(
                    id = id, grade = grade, subject = "v", difficulty = difficulty, type = "noi",
                    question = "[$stage Lớp $grade] Nối từ ở cột trái với từ loại / ý nghĩa ở cột phải (Bài $index):",
                    matchingLeft = left,
                    matchingRight = right,
                    correctMatches = matches,
                    explanation = "Phân loại từ loại và ngữ nghĩa Tiếng Việt."
                )
            }
        }
    }

    private fun generateEnglishQuestion(
        id: String, grade: Int, stage: String, type: String, difficulty: Int, index: Int
    ): Question {
        return when (type) {
            "tn" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "tn",
                question = "[$stage Grade $grade] Choose the correct answer (Ex $index): What ______ your name?",
                options = listOf("is", "are", "am", "be"),
                answer = "is",
                explanation = "Verb 'to be' with singular noun 'name' is 'is'."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "dt",
                question = "[$stage Grade $grade] Fill in the blank (Ex $index): How ______ are you? - I'm fine, thank you.",
                answer = "are",
                explanation = "Complete greeting question: 'How are you?'."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "chon",
                question = "[$stage Grade $grade] Select ALL English vocabulary words related to school items (Ex $index):",
                options = listOf("pencil", "dog", "ruler", "cat", "book"),
                correctAnswersList = listOf("pencil", "ruler", "book"),
                explanation = "Pencil, ruler, and book are school items."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "sx",
                question = "[$stage Grade $grade] Reorder words to make a complete sentence (Ex $index):",
                sequenceItems = listOf("my", "is", "This", "school"),
                correctSequence = listOf("This", "is", "my", "school"),
                explanation = "Correct sentence structure: This + is + my + school."
            )
            else -> {
                val aPairs = listOf(
                    listOf("Teacher", "Student", "School") to listOf("Giáo viên", "Học sinh", "Trường học"),
                    listOf("Doctor", "Pilot", "Architect") to listOf("Bác sĩ", "Phi công", "Kiến trúc sư"),
                    listOf("A piece of cake", "Turn off", "Look after") to listOf("Rất dễ dàng", "Tắt thiết bị điện", "Chăm sóc"),
                    listOf("Delicious", "Generous", "Ancient") to listOf("Ngon miệng", "Rộng lượng", "Cổ kính")
                )
                val pair = aPairs[(index - 1) % aPairs.size]
                val left = pair.first
                val right = pair.second
                val matches = left.zip(right).toMap()

                Question(
                    id = id, grade = grade, subject = "a", difficulty = difficulty, type = "noi",
                    question = "[$stage Grade $grade] Match English words with their Vietnamese meanings (Ex $index):",
                    matchingLeft = left,
                    matchingRight = right,
                    correctMatches = matches,
                    explanation = "English to Vietnamese vocabulary matching."
                )
            }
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
                question = "[$stage Grade $grade] Math in English: What is $num1 multiplied by $num2?",
                options = listOf("$ans", "${ans + 2}", "${ans - 1}", "${ans + 5}"),
                answer = "$ans",
                explanation = "$num1 x $num2 = $ans."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "dt",
                question = "[$stage Grade $grade] Fill in the number: $ans divided by $num1 equals ...",
                answer = "$num2",
                explanation = "$ans / $num1 = $num2."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "chon",
                question = "[$stage Grade $grade] Select ALL even numbers from the list below:",
                options = listOf("${num1 * 2}", "${num1 * 2 + 1}", "${num2 * 2}", "9"),
                correctAnswersList = listOf("${num1 * 2}", "${num2 * 2}"),
                explanation = "Even numbers are divisible by 2."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "sx",
                question = "[$stage Grade $grade] Arrange numbers in ascending order:",
                sequenceItems = listOf("${ans + 10}", "$ans", "${ans + 5}", "${ans + 2}"),
                correctSequence = listOf("$ans", "${ans + 2}", "${ans + 5}", "${ans + 10}"),
                explanation = "Ascending order means from smallest to largest."
            )
            else -> {
                val ttaPairs = listOf(
                    listOf("Addition", "Subtraction", "Multiplication") to listOf("Phép cộng", "Phép trừ", "Phép nhân"),
                    listOf("Numerator", "Denominator", "Fraction") to listOf("Tử số", "Mẫu số", "Phân số"),
                    listOf("Perimeter", "Area", "Volume") to listOf("Chu vi", "Diện tích", "Thể tích")
                )
                val pair = ttaPairs[(index - 1) % ttaPairs.size]
                val left = pair.first
                val right = pair.second
                val matches = left.zip(right).toMap()

                Question(
                    id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "noi",
                    question = "[$stage Grade $grade] Match the Math terms with their meanings (Ex $index):",
                    matchingLeft = left,
                    matchingRight = right,
                    correctMatches = matches,
                    explanation = "Math terminology in English."
                )
            }
        }
    }
}
