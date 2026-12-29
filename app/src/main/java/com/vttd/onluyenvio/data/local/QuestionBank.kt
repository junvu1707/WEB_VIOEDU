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
        val baseVal = grade * 20 + index * 11
        val num1 = baseVal + (index * 3) % 40
        val num2 = (index * 7) % 25 + 5
        val sum = num1 + num2
        val prod = (num1 % 12) + 2
        val prod2 = (num2 % 9) + 2
        val product = prod * prod2

        return when (type) {
            "tn" -> {
                val qTypeVariant = index % 3
                when (qTypeVariant) {
                    0 -> Question(
                        id = id, grade = grade, subject = "t", difficulty = difficulty, type = "tn",
                        question = "[$stage Lớp $grade] Câu $index: Kết quả của phép tính $num1 + $num2 là bao nhiêu?",
                        options = listOf("$sum", "${sum + 3}", "${sum - 2}", "${sum + 5}"),
                        answer = "$sum",
                        explanation = "Thực hiện phép cộng: $num1 + $num2 = $sum."
                    )
                    1 -> Question(
                        id = id, grade = grade, subject = "t", difficulty = difficulty, type = "tn",
                        question = "[$stage Lớp $grade] Câu $index: Tính giá trị biểu thức: $product : $prod = ?",
                        options = listOf("$prod2", "${prod2 + 1}", "${prod2 - 1}", "${prod2 + 2}"),
                        answer = "$prod2",
                        explanation = "Thực hiện phép chia: $product : $prod = $prod2."
                    )
                    else -> Question(
                        id = id, grade = grade, subject = "t", difficulty = difficulty, type = "tn",
                        question = "[$stage Lớp $grade] Câu $index: Tìm x, biết x - $num2 = $num1?",
                        options = listOf("${num1 + num2}", "$num1", "$num2", "${num1 - num2}"),
                        answer = "${num1 + num2}",
                        explanation = "x = $num1 + $num2 = ${num1 + num2}."
                    )
                }
            }
            "dt" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "dt",
                question = "[$stage Lớp $grade] Câu $index: Điền số thích hợp vào chỗ trống: $sum - $num1 = ...",
                answer = "$num2",
                explanation = "Ta có: $sum - $num1 = $num2."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "chon",
                question = "[$stage Lớp $grade] Câu $index: Chọn TẤT CẢ các số chẵn trong các số dưới đây:",
                options = listOf("${num1 * 2}", "${num1 * 2 + 1}", "${num2 * 2}", "${num2 * 2 + 3}"),
                correctAnswersList = listOf("${num1 * 2}", "${num2 * 2}"),
                explanation = "Các số có chữ số tận cùng là 0, 2, 4, 6, 8 là số chẵn chia hết cho 2."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "t", difficulty = difficulty, type = "sx",
                question = "[$stage Lớp $grade] Câu $index: Sắp xếp các số sau theo thứ tự từ bé đến lớn:",
                sequenceItems = listOf("${num1 + 15}", "$num1", "${num1 + 8}", "${num1 + 3}"),
                correctSequence = listOf("$num1", "${num1 + 3}", "${num1 + 8}", "${num1 + 15}"),
                explanation = "Sắp xếp các số tự nhiên theo thứ tự tăng dần."
            )
            else -> {
                val left = listOf("$num1 + $num2", "$prod x $prod2", "$sum - $num1")
                val right = listOf("$sum", "$product", "$num2")
                Question(
                    id = id, grade = grade, subject = "t", difficulty = difficulty, type = "noi",
                    question = "[$stage Lớp $grade] Câu $index: Nối phép tính ở cột trái với kết quả đúng ở cột phải:",
                    matchingLeft = left,
                    matchingRight = right,
                    correctMatches = left.zip(right).toMap(),
                    explanation = "Nối các phép tính toán học cơ bản với kết quả chính xác."
                )
            }
        }
    }

    private fun generateVietnameseQuestion(
        id: String, grade: Int, stage: String, type: String, difficulty: Int, index: Int
    ): Question {
        return when (type) {
            "tn" -> {
                val tnList = listOf(
                    Triple("Từ nào dưới đây viết ĐÚNG chính tả?", listOf("chăm chỉ", "trăm chỉ", "chăm trỉ", "trăm trỉ"), "chăm chỉ"),
                    Triple("Từ nào là từ chỉ hoạt động?", listOf("chạy nhảy", "quyển vở", "thước kẻ", "bàn học"), "chạy nhảy"),
                    Triple("Bộ phận nào trả lời cho câu hỏi 'Ai?' trong câu 'Em chăm chú nghe giảng'?", listOf("Em", "chăm chú", "nghe giảng", "cô giáo"), "Em"),
                    Triple("Dấu câu nào thích hợp điền vào cuối câu cảm thán?", listOf("Dấu chấm than (!)", "Dấu chấm (.)", "Dấu hỏi (?)", "Dấu phẩy (,)"), "Dấu chấm than (!)")
                )
                val item = tnList[(index - 1) % tnList.size]
                Question(
                    id = id, grade = grade, subject = "v", difficulty = difficulty, type = "tn",
                    question = "[$stage Lớp $grade] Câu $index: ${item.first}",
                    options = item.second,
                    answer = item.third,
                    explanation = "Đáp án chính xác theo quy tắc ngữ pháp Tiếng Việt."
                )
            }
            "dt" -> {
                val dtList = listOf(
                    Pair("Điền từ còn thiếu vào câu thành ngữ: 'Ăn quả nhớ kẻ trồng ...'", "cây"),
                    Pair("Điền từ còn thiếu: 'Uống nước nhớ ...'", "nguồn"),
                    Pair("Điền từ còn thiếu: 'Lá lành đùm lá ...'", "rách"),
                    Pair("Điền từ còn thiếu: 'Một con ngựa đau cả tàu bỏ ...'", "cỏ")
                )
                val item = dtList[(index - 1) % dtList.size]
                Question(
                    id = id, grade = grade, subject = "v", difficulty = difficulty, type = "dt",
                    question = "[$stage Lớp $grade] Câu $index: ${item.first}",
                    answer = item.second,
                    explanation = "Thành ngữ, tục ngữ truyền thống Việt Nam."
                )
            }
            "chon" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "chon",
                question = "[$stage Lớp $grade] Câu $index: Chọn TẤT CẢ các danh từ chỉ người trong các từ dưới đây:",
                options = listOf("Học sinh", "Bút chì", "Giáo viên", "Bác sĩ", "Thước kẻ"),
                correctAnswersList = listOf("Học sinh", "Giáo viên", "Bác sĩ"),
                explanation = "Học sinh, giáo viên, bác sĩ là các danh từ chỉ người."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "v", difficulty = difficulty, type = "sx",
                question = "[$stage Lớp $grade] Câu $index: Sắp xếp các từ sau thành câu hoàn chỉnh:",
                sequenceItems = listOf("chăm ngoan", "Học sinh", "rất", "lớp $grade"),
                correctSequence = listOf("Học sinh", "lớp $grade", "rất", "chăm ngoan"),
                explanation = "Sắp xếp từ tạo câu đúng ngữ pháp."
            )
            else -> {
                val vPairsList = listOf(
                    listOf("Học sinh", "Chăm chỉ", "Đọc sách") to listOf("Danh từ", "Tính từ", "Động từ"),
                    listOf("Xe đạp", "Vui vẻ", "Nhà cửa") to listOf("Từ ghép", "Từ láy", "Từ ghép tổng hợp"),
                    listOf("Ăn quả", "Uống nước", "Lá lành") to listOf("nhớ trồng cây", "nhớ nguồn", "đùm lá rách"),
                    listOf("Trung thực", "Nhân hậu", "Quê hương") to listOf("Thật thà", "Yêu thương", "Nơi sinh"),
                    listOf("Mặt trời", "Mùa xuân", "Cây bàng") to listOf("Sưởi ấm", "Tươi vui", "Tỏa bóng")
                )
                val pair = vPairsList[(index - 1) % vPairsList.size]
                val left = pair.first
                val right = pair.second
                Question(
                    id = id, grade = grade, subject = "v", difficulty = difficulty, type = "noi",
                    question = "[$stage Lớp $grade] Câu $index: Nối từ ở cột trái với ý nghĩa / loại từ ở cột phải:",
                    matchingLeft = left,
                    matchingRight = right,
                    correctMatches = left.zip(right).toMap(),
                    explanation = "Nối từ vựng và ngữ nghĩa Tiếng Việt chính xác."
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
                question = "[$stage Grade $grade] Question $index: Choose the correct answer: What ______ your name?",
                options = listOf("is", "are", "am", "be"),
                answer = "is",
                explanation = "Verb 'to be' with singular noun 'name' is 'is'."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "dt",
                question = "[$stage Grade $grade] Question $index: Fill in the blank: How ______ are you?",
                answer = "are",
                explanation = "Complete greeting question: 'How are you?'."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "chon",
                question = "[$stage Grade $grade] Question $index: Select ALL English vocabulary words related to school items:",
                options = listOf("pencil", "dog", "ruler", "cat", "book"),
                correctAnswersList = listOf("pencil", "ruler", "book"),
                explanation = "Pencil, ruler, and book are school items."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "a", difficulty = difficulty, type = "sx",
                question = "[$stage Grade $grade] Question $index: Reorder words to make a complete sentence:",
                sequenceItems = listOf("my", "is", "This", "school"),
                correctSequence = listOf("This", "is", "my", "school"),
                explanation = "Correct sentence structure: This + is + my + school."
            )
            else -> {
                val aPairsList = listOf(
                    listOf("Teacher", "Student", "School") to listOf("Giáo viên", "Học sinh", "Trường học"),
                    listOf("Doctor", "Pilot", "Architect") to listOf("Bác sĩ", "Phi công", "Kiến trúc sư"),
                    listOf("A piece of cake", "Turn off", "Look after") to listOf("Rất dễ dàng", "Tắt thiết bị", "Chăm sóc"),
                    listOf("Delicious", "Generous", "Ancient") to listOf("Ngon miệng", "Rộng lượng", "Cổ kính")
                )
                val pair = aPairsList[(index - 1) % aPairsList.size]
                val left = pair.first
                val right = pair.second
                Question(
                    id = id, grade = grade, subject = "a", difficulty = difficulty, type = "noi",
                    question = "[$stage Grade $grade] Question $index: Match English words with Vietnamese meanings:",
                    matchingLeft = left,
                    matchingRight = right,
                    correctMatches = left.zip(right).toMap(),
                    explanation = "English vocabulary and meaning matching."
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
                question = "[$stage Grade $grade] Question $index: Math in English: What is $num1 multiplied by $num2?",
                options = listOf("$ans", "${ans + 2}", "${ans - 1}", "${ans + 5}"),
                answer = "$ans",
                explanation = "$num1 x $num2 = $ans."
            )
            "dt" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "dt",
                question = "[$stage Grade $grade] Question $index: Fill in the number: $ans divided by $num1 equals ...",
                answer = "$num2",
                explanation = "$ans / $num1 = $num2."
            )
            "chon" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "chon",
                question = "[$stage Grade $grade] Question $index: Select ALL even numbers from the list below:",
                options = listOf("${num1 * 2}", "${num1 * 2 + 1}", "${num2 * 2}", "9"),
                correctAnswersList = listOf("${num1 * 2}", "${num2 * 2}"),
                explanation = "Even numbers are divisible by 2."
            )
            "sx" -> Question(
                id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "sx",
                question = "[$stage Grade $grade] Question $index: Arrange numbers in ascending order:",
                sequenceItems = listOf("${ans + 10}", "$ans", "${ans + 5}", "${ans + 2}"),
                correctSequence = listOf("$ans", "${ans + 2}", "${ans + 5}", "${ans + 10}"),
                explanation = "Ascending order means from smallest to largest."
            )
            else -> {
                val ttaPairsList = listOf(
                    listOf("Addition", "Subtraction", "Multiplication") to listOf("Phép cộng", "Phép trừ", "Phép nhân"),
                    listOf("Numerator", "Denominator", "Fraction") to listOf("Tử số", "Mẫu số", "Phân số"),
                    listOf("Perimeter", "Area", "Volume") to listOf("Chu vi", "Diện tích", "Thể tích")
                )
                val pair = ttaPairsList[(index - 1) % ttaPairsList.size]
                val left = pair.first
                val right = pair.second
                Question(
                    id = id, grade = grade, subject = "tta", difficulty = difficulty, type = "noi",
                    question = "[$stage Grade $grade] Question $index: Match Math terms with meanings:",
                    matchingLeft = left,
                    matchingRight = right,
                    correctMatches = left.zip(right).toMap(),
                    explanation = "Math terminology in English."
                )
            }
        }
    }
}
