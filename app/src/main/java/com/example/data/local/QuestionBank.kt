package com.example.data.local

import com.example.data.model.Question

/**
 * Built-in Question Bank for Offline-first & Demo execution.
 * Covers Grades 1 to 9, across all 4 subjects:
 * - Toán (toan)
 * - Tiếng Việt / Ngữ Văn (tv)
 * - Toán Tiếng Anh (tta)
 * - Tiếng Anh (ta)
 *
 * Implements 5 Question Types:
 * - tn: Trắc nghiệm (Multiple Choice 1 of 4)
 * - noi: Nối 2 dãy tương ứng (Matching Pairs)
 * - dt: Điền từ / điền số (Fill in Blank)
 * - sx: Sắp xếp đúng thứ tự (Reorder Items)
 * - chon: Chọn nhiều đáp án đúng (Multiple Selection)
 */
object QuestionBank {

    fun getQuestionsForGradeAndSubjects(
        grade: Int,
        subjects: List<String>,
        round: Int = 1,
        questionCount: Int = 30
    ): List<Question> {
        val targetSubjects = if (subjects.isNotEmpty()) subjects else listOf("toan", "tv", "tta", "ta")

        // Strictly filter questions matching selected grade AND selected subjects
        val matchingQuestions = ALL_QUESTIONS.filter { q ->
            q.grade == grade && q.subject in targetSubjects
        }

        val resultList = mutableListOf<Question>()

        if (matchingQuestions.isNotEmpty()) {
            val perSubjectCount = (questionCount / targetSubjects.size).coerceAtLeast(1)
            for (subj in targetSubjects) {
                val subjQuestions = matchingQuestions.filter { it.subject == subj }
                if (subjQuestions.isNotEmpty()) {
                    resultList.addAll(subjQuestions.shuffled().take(perSubjectCount))
                }
            }
        }

        // Fill remaining questions strictly for selected subjects using synthetic generator
        if (resultList.size < questionCount) {
            val needed = questionCount - resultList.size
            val synthetic = generateSyntheticQuestions(grade, targetSubjects, needed)
            resultList.addAll(synthetic)
        }

        return resultList.take(questionCount).shuffled()
    }

    private val ALL_QUESTIONS = listOf(
        // ==================== GRADE 1 ====================
        // TOÁN LỚP 1
        Question(
            id = "c1-k1-t-l1-tn-001",
            grade = 1,
            subject = "toan",
            difficulty = 1,
            type = "tn",
            question = "Kết quả của phép tính 7 + 8 là bao nhiêu?",
            options = listOf("13", "14", "15", "16"),
            answer = "15",
            explanation = "7 + 8 = 15. Bạn có thể tách 8 = 3 + 5, sau đó 7 + 3 = 10; 10 + 5 = 15."
        ),
        Question(
            id = "c1-k1-t-l1-dt-002",
            grade = 1,
            subject = "toan",
            difficulty = 1,
            type = "dt",
            question = "Điền số thích hợp vào chỗ trống: 20 - ... = 12",
            answer = "8",
            explanation = "Ta có: 20 - 12 = 8, vậy số cần điền là 8."
        ),
        Question(
            id = "c1-k1-t-l2-sx-003",
            grade = 1,
            subject = "toan",
            difficulty = 2,
            type = "sx",
            question = "Sắp xếp các số sau theo thứ tự từ bé đến lớn:",
            sequenceItems = listOf("45", "12", "89", "34"),
            correctSequence = listOf("12", "34", "45", "89"),
            explanation = "Thứ tự từ nhỏ đến lớn: 12 < 34 < 45 < 89."
        ),
        Question(
            id = "c1-k1-t-l2-noi-004",
            grade = 1,
            subject = "toan",
            difficulty = 2,
            type = "noi",
            question = "Nối các phép tính ở cột trái với kết quả tương ứng ở cột phải:",
            matchingLeft = listOf("5 + 5", "10 - 3", "4 + 8"),
            matchingRight = listOf("7", "10", "12"),
            correctMatches = mapOf("5 + 5" to "10", "10 - 3" to "7", "4 + 8" to "12"),
            explanation = "5+5=10; 10-3=7; 4+8=12."
        ),
        Question(
            id = "c1-k1-t-l3-chon-005",
            grade = 1,
            subject = "toan",
            difficulty = 3,
            type = "chon",
            question = "Chọn TẤT CẢ các phép tính có kết quả bằng 10:",
            options = listOf("6 + 4", "5 + 6", "15 - 5", "3 + 7", "2 + 7"),
            correctAnswersList = listOf("6 + 4", "15 - 5", "3 + 7"),
            explanation = "6+4=10, 15-5=10, 3+7=10."
        ),

        // TIẾNG VIỆT LỚP 1
        Question(
            id = "c1-k1-tv-l1-tn-001",
            grade = 1,
            subject = "tv",
            difficulty = 1,
            type = "tn",
            question = "Từ nào dưới đây là từ chỉ con vật?",
            options = listOf("Bàn học", "Mèo con", "Chạy nhảy", "Xanh lam"),
            answer = "Mèo con",
            explanation = "'Mèo con' là danh từ chỉ loài vật."
        ),
        Question(
            id = "c1-k1-tv-l2-sx-002",
            grade = 1,
            subject = "tv",
            difficulty = 2,
            type = "sx",
            question = "Sắp xếp các từ sau để tạo thành câu hoàn chỉnh:",
            sequenceItems = listOf("chăm học", "Bé", "rất"),
            correctSequence = listOf("Bé", "rất", "chăm học"),
            explanation = "Câu hoàn chỉnh đúng ngữ pháp: 'Bé rất chăm học'."
        ),
        Question(
            id = "c1-k1-tv-l1-dt-003",
            grade = 1,
            subject = "tv",
            difficulty = 1,
            type = "dt",
            question = "Điền chữ còn thiếu vào chỗ trống để được từ đúng: 'con ... ếch'",
            answer = "ch",
            explanation = "Chữ 'ch' ghép với 'ếch' thành từ 'chếch' hoặc điền vần/chữ thích hợp."
        ),

        // TOÁN TIẾNG ANH LỚP 1
        Question(
            id = "c1-k1-tta-l1-tn-001",
            grade = 1,
            subject = "tta",
            difficulty = 1,
            type = "tn",
            question = "What is 'Three plus Four' in numbers?",
            options = listOf("6", "7", "8", "9"),
            answer = "7",
            explanation = "Three (3) + Four (4) = 7."
        ),
        Question(
            id = "c1-k1-tta-l2-noi-002",
            grade = 1,
            subject = "tta",
            difficulty = 2,
            type = "noi",
            question = "Match the English math word with its Vietnamese meaning:",
            matchingLeft = listOf("Plus", "Minus", "Equal"),
            matchingRight = listOf("Bằng", "Cộng", "Trừ"),
            correctMatches = mapOf("Plus" to "Cộng", "Minus" to "Trừ", "Equal" to "Bằng"),
            explanation = "Plus = Cộng, Minus = Trừ, Equal = Bằng."
        ),

        // TIẾNG ANH LỚP 1
        Question(
            id = "c1-k1-ta-l1-tn-001",
            grade = 1,
            subject = "ta",
            difficulty = 1,
            type = "tn",
            question = "Which word means 'Quả táo' in English?",
            options = listOf("Banana", "Apple", "Orange", "Cat"),
            answer = "Apple",
            explanation = "Apple = Quả táo."
        ),
        Question(
            id = "c1-k1-ta-l1-dt-002",
            grade = 1,
            subject = "ta",
            difficulty = 1,
            type = "dt",
            question = "Complete the greeting: 'Good morn...' (nhập 3 chữ cái còn thiếu)",
            answer = "ing",
            explanation = "Good morning = Chào buổi sáng."
        ),

        // ==================== GRADE 5 ====================
        Question(
            id = "c1-k5-t-l1-tn-001",
            grade = 5,
            subject = "toan",
            difficulty = 2,
            type = "tn",
            question = "Diện tích hình tam giác có độ dài đáy 8 cm và chiều cao 5 cm là bao nhiêu?",
            options = listOf("20 cm²", "40 cm²", "13 cm²", "25 cm²"),
            answer = "20 cm²",
            explanation = "Diện tích tam giác = (đáy x chiều cao) / 2 = (8 x 5) / 2 = 20 cm²."
        ),
        Question(
            id = "c1-k5-tv-l3-chon-002",
            grade = 5,
            subject = "tv",
            difficulty = 3,
            type = "chon",
            question = "Chọn TẤT CẢ các cặp từ trái nghĩa trong danh sách dưới đây:",
            options = listOf("Cao - Thấp", "Chăm chỉ - Siêng năng", "Sáng - Tối", "Rộng - Hẹp", "Sạch sẽ - Tinh tươm"),
            correctAnswersList = listOf("Cao - Thấp", "Sáng - Tối", "Rộng - Hẹp"),
            explanation = "Cao-Thấp, Sáng-Tối, Rộng-Hẹp là các cặp từ trái nghĩa."
        ),

        // ==================== GRADE 6 ====================
        Question(
            id = "c2-k6-t-l1-tn-001",
            grade = 6,
            subject = "toan",
            difficulty = 2,
            type = "tn",
            question = "Giá trị của biểu thức 2³ + 5 x 2 là bao nhiêu?",
            options = listOf("16", "18", "26", "20"),
            answer = "18",
            explanation = "2³ = 8; 5 x 2 = 10; 8 + 10 = 18."
        ),
        Question(
            id = "c2-k6-tv-l2-noi-002",
            grade = 6,
            subject = "tv",
            difficulty = 2,
            type = "noi",
            question = "Nối biện pháp tu từ với ví dụ tương ứng:",
            matchingLeft = listOf("So sánh", "Nhân hóa", "Ẩn dụ"),
            matchingRight = listOf("Con sông như một dải lụa", "Tre xung phong vào xe tăng", "Thuyền về có nhớ bến giằng"),
            correctMatches = mapOf(
                "So sánh" to "Con sông như một dải lụa",
                "Nhân hóa" to "Tre xung phong vào xe tăng",
                "Ẩn dụ" to "Thuyền về có nhớ bến giằng"
            ),
            explanation = "Từ 'như' chỉ so sánh; 'xung phong' gán cho Tre là nhân hóa; 'Thuyền/Bến' là ẩn dụ."
        ),
        Question(
            id = "c2-k6-tta-l3-dt-003",
            grade = 6,
            subject = "tta",
            difficulty = 3,
            type = "dt",
            question = "If x + 15 = 35, what is the value of x?",
            answer = "20",
            explanation = "x = 35 - 15 = 20."
        ),
        Question(
            id = "c2-k6-ta-l2-sx-004",
            grade = 6,
            subject = "ta",
            difficulty = 2,
            type = "sx",
            question = "Reorder words to make a correct sentence:",
            sequenceItems = listOf("often", "They", "play", "football"),
            correctSequence = listOf("They", "often", "play", "football"),
            explanation = "Adverb of frequency 'often' stands before main verb 'play'."
        ),

        // ==================== GRADE 9 ====================
        Question(
            id = "c2-k9-t-l4-tn-001",
            grade = 9,
            subject = "toan",
            difficulty = 4,
            type = "tn",
            question = "Phương trình x² - 5x + 6 = 0 có hai nghiệm x₁, x₂ là gì?",
            options = listOf("x₁ = 1, x₂ = 6", "x₁ = 2, x₂ = 3", "x₁ = -2, x₂ = -3", "x₁ = 0, x₂ = 5"),
            answer = "x₁ = 2, x₂ = 3",
            explanation = "x² - 5x + 6 = (x - 2)(x - 3) = 0 => x₁ = 2, x₂ = 3."
        )
    )

    private fun generateSyntheticQuestions(
        grade: Int,
        subjects: List<String>,
        count: Int
    ): List<Question> {
        val result = mutableListOf<Question>()
        val actualSubjects = if (subjects.isNotEmpty()) subjects else listOf("toan", "tv", "tta", "ta")

        for (i in 1..count) {
            val subj = actualSubjects[i % actualSubjects.size]
            val type = listOf("tn", "dt", "noi", "sx", "chon")[i % 5]
            val diff = (i % 5) + 1

            val q = when (subj) {
                "tv" -> when (type) {
                    "dt" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tv",
                        difficulty = diff,
                        type = "dt",
                        question = "Điền từ thích hợp vào câu ca dao: 'Uống nước nhớ ...'",
                        answer = "nguồn",
                        explanation = "Câu tục ngữ đầy đủ là 'Uống nước nhớ nguồn'."
                    )
                    "sx" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tv",
                        difficulty = diff,
                        type = "sx",
                        question = "Sắp xếp các từ sau thành câu Tiếng Việt hoàn chỉnh:",
                        sequenceItems = listOf("học sinh", "Chúng em", "chăm ngoan", "là"),
                        correctSequence = listOf("Chúng em", "là", "học sinh", "chăm ngoan"),
                        explanation = "Cấu trúc câu khẳng định: Chủ ngữ + Động từ + Bổ ngữ."
                    )
                    "noi" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tv",
                        difficulty = diff,
                        type = "noi",
                        question = "Nối từ ở cột A với từ đồng nghĩa tương ứng ở cột B:",
                        matchingLeft = listOf("Chăm chỉ", "Dũng cảm", "Nhân hậu"),
                        matchingRight = listOf("Cần cù", "Gan dạ", "Tốt bụng"),
                        correctMatches = mapOf("Chăm chỉ" to "Cần cù", "Dũng cảm" to "Gan dạ", "Nhân hậu" to "Tốt bụng"),
                        explanation = "Các từ có nghĩa tương đương trong Tiếng Việt."
                    )
                    "chon" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tv",
                        difficulty = diff,
                        type = "chon",
                        question = "Chọn tất cả các từ láy trong danh sách dưới đây:",
                        options = listOf("Lung linh", "Cây cối", "Xanh xao", "Mượt mà", "Rong đuổi"),
                        correctAnswersList = listOf("Lung linh", "Xanh xao", "Mượt mà"),
                        explanation = "Từ láy là từ ghép có sự lặp lại âm đầu hoặc vần."
                    )
                    else -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tv",
                        difficulty = diff,
                        type = "tn",
                        question = "Từ nào dưới đây viết ĐÚNG chính tả?",
                        options = listOf("Ghế gỗ", "Gế gỗ", "Gía gỗ", "Bàn ghỗ"),
                        answer = "Ghế gỗ",
                        explanation = "Quy tắc chính tả: 'gh' đi cùng e, ê, i."
                    )
                }

                "ta" -> when (type) {
                    "dt" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "ta",
                        difficulty = diff,
                        type = "dt",
                        question = "Complete the sentence: She ... to school every morning.",
                        answer = "goes",
                        explanation = "Present simple tense with third-person singular 'She'."
                    )
                    "sx" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "ta",
                        difficulty = diff,
                        type = "sx",
                        question = "Reorder the words to make a correct sentence:",
                        sequenceItems = listOf("often", "They", "football", "play"),
                        correctSequence = listOf("They", "often", "play", "football"),
                        explanation = "Subject + Adverb of frequency + Verb + Object."
                    )
                    "noi" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "ta",
                        difficulty = diff,
                        type = "noi",
                        question = "Match English words with their Vietnamese meanings:",
                        matchingLeft = listOf("Teacher", "Student", "School"),
                        matchingRight = listOf("Giáo viên", "Học sinh", "Trường học"),
                        correctMatches = mapOf("Teacher" to "Giáo viên", "Student" to "Học sinh", "School" to "Trường học"),
                        explanation = "English vocabulary translation."
                    )
                    "chon" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "ta",
                        difficulty = diff,
                        type = "chon",
                        question = "Select all fruit names from the list below:",
                        options = listOf("Apple", "Carrot", "Banana", "Onion", "Orange"),
                        correctAnswersList = listOf("Apple", "Banana", "Orange"),
                        explanation = "Apple, Banana, Orange are fruits."
                    )
                    else -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "ta",
                        difficulty = diff,
                        type = "tn",
                        question = "Which phrase is used to greet someone in the morning?",
                        options = listOf("Good morning", "Good night", "Good evening", "Goodbye"),
                        answer = "Good morning",
                        explanation = "'Good morning' is used for morning greetings."
                    )
                }

                "tta" -> when (type) {
                    "dt" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tta",
                        difficulty = diff,
                        type = "dt",
                        question = "Math in English: Find the missing number: 15 + ... = 25",
                        answer = "10",
                        explanation = "25 - 15 = 10."
                    )
                    "sx" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tta",
                        difficulty = diff,
                        type = "sx",
                        question = "Arrange the numbers from smallest to largest:",
                        sequenceItems = listOf("45", "12", "89", "34"),
                        correctSequence = listOf("12", "34", "45", "89"),
                        explanation = "Ascending order: 12 < 34 < 45 < 89."
                    )
                    "noi" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tta",
                        difficulty = diff,
                        type = "noi",
                        question = "Match fractions to their decimal equivalents:",
                        matchingLeft = listOf("1/2", "1/4", "3/4"),
                        matchingRight = listOf("0.5", "0.25", "0.75"),
                        correctMatches = mapOf("1/2" to "0.5", "1/4" to "0.25", "3/4" to "0.75"),
                        explanation = "Fractions converted to decimals."
                    )
                    "chon" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tta",
                        difficulty = diff,
                        type = "chon",
                        question = "Select all even numbers from the list below:",
                        options = listOf("14", "7", "22", "15", "30"),
                        correctAnswersList = listOf("14", "22", "30"),
                        explanation = "14, 22, 30 are divisible by 2."
                    )
                    else -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "tta",
                        difficulty = diff,
                        type = "tn",
                        question = "What is the result of 20 + ($i x $grade)?",
                        options = listOf("${20 + i * grade}", "${10 + i * grade}", "${25 + i * grade}", "${20 + i}"),
                        answer = "${20 + i * grade}",
                        explanation = "20 + ($i x $grade) = ${20 + i * grade}."
                    )
                }

                else -> when (type) { // "toan"
                    "dt" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "toan",
                        difficulty = diff,
                        type = "dt",
                        question = "Tính giá trị biểu thức: $i x 10 + $grade = ?",
                        answer = "${i * 10 + grade}",
                        explanation = "$i x 10 + $grade = ${i * 10 + grade}."
                    )
                    "sx" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "toan",
                        difficulty = diff,
                        type = "sx",
                        question = "Sắp xếp dãy số sau theo thứ tự tăng dần:",
                        sequenceItems = listOf("${grade + 20}", "${grade + 5}", "${grade + 10}", "${grade + 1}"),
                        correctSequence = listOf("${grade + 1}", "${grade + 5}", "${grade + 10}", "${grade + 20}"),
                        explanation = "Sắp xếp các số theo giá trị tăng dần."
                    )
                    "noi" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "toan",
                        difficulty = diff,
                        type = "noi",
                        question = "Nối các phép tính với kết quả đúng tương ứng:",
                        matchingLeft = listOf("5 x 4", "12 + 8", "30 - 10"),
                        matchingRight = listOf("20", "20", "20"),
                        correctMatches = mapOf("5 x 4" to "20", "12 + 8" to "20", "30 - 10" to "20"),
                        explanation = "Các phép tính đều có kết quả bằng 20."
                    )
                    "chon" -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "toan",
                        difficulty = diff,
                        type = "chon",
                        question = "Chọn tất cả các số chẵn trong danh sách sau:",
                        options = listOf("12", "15", "28", "33", "40"),
                        correctAnswersList = listOf("12", "28", "40"),
                        explanation = "Các số 12, 28, 40 chia hết cho 2."
                    )
                    else -> Question(
                        id = "syn-$grade-$subj-$i",
                        grade = grade,
                        subject = "toan",
                        difficulty = diff,
                        type = "tn",
                        question = "Kết quả của phép tính ($grade x 10) + $i là bao nhiêu?",
                        options = listOf("${grade * 10 + i}", "${grade * 10 + i + 1}", "${grade * 10 + i - 1}", "${grade * 10}"),
                        answer = "${grade * 10 + i}",
                        explanation = "($grade x 10) + $i = ${grade * 10 + i}."
                    )
                }
            }
            result.add(q)
        }
        return result
    }
}
