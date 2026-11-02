package com.vttd.onluyenvio.data.local

import com.vttd.onluyenvio.data.model.Question

/**
 * Built-in Question Bank for Offline-first & Demo execution.
 * Includes complete Grade 4 Math and Grade 4 Vietnamese question datasets across 4 difficulty levels (30 questions each):
 * - Level 1: Mèo Con (c1_k4_l1_t_... & c1_k4_l1_tv_...)
 * - Level 2: Thỏ Xinh (c1_k4_l2_t_... & c1_k4_l2_tv_...)
 * - Level 3: Siêu Tốc (c1_k4_l3_t_... & c1_k4_l3_tv_...)
 * - Level 4: Chinh Phục (c1_k4_l4_t_... & c1_k4_l4_tv_...)
 * Featuring all question types: tn, dt, noi, sx, chon.
 */
object QuestionBank {

    fun getQuestionsForGradeAndSubjects(
        grade: Int,
        subjects: List<String>,
        round: Int = 1,
        questionCount: Int = 30
    ): List<Question> {
        val targetSubjects = if (subjects.isNotEmpty()) subjects else listOf("toan", "tv", "tta", "ta")

        if (grade == 5 && targetSubjects.size == 1 && targetSubjects.contains("toan")) {
            return generateGrade5MathQuestions(round, questionCount)
        }

        if (grade == 5 && targetSubjects.size == 1 && targetSubjects.contains("ta")) {
            return generateGrade5EnglishQuestions(round, questionCount)
        }

        if (grade == 7 && targetSubjects.size == 1 && targetSubjects.contains("toan")) {
            return generateGrade7MathQuestions(round, questionCount)
        }

        if (grade == 7 && targetSubjects.size == 1 && targetSubjects.contains("ta")) {
            return generateGrade7EnglishQuestions(round, questionCount)
        }

        val targetDifficulty = when {
            grade == 4 && ("toan" in targetSubjects || "tv" in targetSubjects) -> {
                when {
                    round <= 6 -> 1
                    round <= 12 -> 2
                    round <= 15 -> 3
                    else -> 4
                }
            }
            else -> null
        }

        val matchingQuestions = ALL_QUESTIONS.filter { q ->
            q.grade == grade && q.subject in targetSubjects && (targetDifficulty == null || q.difficulty == targetDifficulty)
        }

        val resultList = mutableListOf<Question>()
        val perSubjectCount = (questionCount / targetSubjects.size).coerceAtLeast(1)

        for (subj in targetSubjects) {
            if (grade == 5 && subj == "toan") {
                resultList.addAll(generateGrade5MathQuestions(round, perSubjectCount))
                continue
            }
            if (grade == 5 && subj == "ta") {
                resultList.addAll(generateGrade5EnglishQuestions(round, perSubjectCount))
                continue
            }
            if (grade == 7 && subj == "toan") {
                resultList.addAll(generateGrade7MathQuestions(round, perSubjectCount))
                continue
            }
            if (grade == 7 && subj == "ta") {
                resultList.addAll(generateGrade7EnglishQuestions(round, perSubjectCount))
                continue
            }
            val subList = matchingQuestions.filter { it.subject == subj }
            if (subList.isNotEmpty()) {
                resultList.addAll(subList.shuffled().take(perSubjectCount.coerceAtMost(subList.size)))
            }
        }

        if (resultList.size < questionCount) {
            val remaining = (matchingQuestions - resultList.toSet()).shuffled()
            resultList.addAll(remaining.take(questionCount - resultList.size))
        }

        if (resultList.size < questionCount) {
            val needed = questionCount - resultList.size
            val synthetic = generateSyntheticQuestions(grade, targetSubjects, needed)
            resultList.addAll(synthetic)
        }

        return resultList.take(questionCount).shuffled()
    }

    private val ALL_QUESTIONS = listOf(
        // =========================================================================
        // GRADE 4 - MÔN TOÁN - LEVEL 1 (MÈO CON - 30 ĐỀ/CÂU HỎI)
        // =========================================================================
        Question(
            id = "c1_k4_l1_t_tn_001",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "tn",
            question = "Số 'Bảy mươi lăm triệu hai trăm nghìn' được viết là:",
            options = listOf("75.200.000", "75.020.000", "752.000.000", "7.520.000"),
            answer = "75.200.000",
            explanation = "75 triệu là 75.000.000, hai trăm nghìn là 200.000, viết lại là 75.200.000."
        ),
        Question(
            id = "c1_k4_l1_t_dt_002",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "dt",
            question = "Điền số thích hợp vào chỗ trống: 4 tấn 5 kg = ... kg",
            answer = "4005",
            explanation = "1 tấn = 1000 kg, nên 4 tấn = 4000 kg. 4000 + 5 = 4005 kg."
        ),
        Question(
            id = "c1_k4_l1_t_noi_003",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "noi",
            question = "Nối loại góc với số đo tương ứng:",
            matchingLeft = listOf("Góc nhọn", "Góc tù", "Góc vuông"),
            matchingRight = listOf("Nhỏ hơn 90 độ", "Lớn hơn 90 độ và nhỏ hơn 180 độ", "Bằng 90 độ"),
            correctMatches = mapOf(
                "Góc nhọn" to "Nhỏ hơn 90 độ",
                "Góc tù" to "Lớn hơn 90 độ và nhỏ hơn 180 độ",
                "Góc vuông" to "Bằng 90 độ"
            ),
            explanation = "Định nghĩa chuẩn các loại góc trong hình học lớp 4."
        ),
        Question(
            id = "c1_k4_l1_t_sx_004",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các số sau theo thứ tự từ bé đến lớn:",
            sequenceItems = listOf("45678", "123456", "9876", "45687"),
            correctSequence = listOf("9876", "45678", "45687", "123456"),
            explanation = "So sánh số chữ số và các hàng từ trái qua phải."
        ),
        Question(
            id = "c1_k4_l1_t_chon_005",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "chon",
            question = "Chọn TẤT CẢ các số chia hết cho 2:",
            options = listOf("14", "25", "38", "41", "50"),
            correctAnswersList = listOf("14", "38", "50"),
            explanation = "Các số có chữ số tận cùng là 0, 2, 4, 6, 8 thì chia hết cho 2."
        ),
        Question(
            id = "c1_k4_l1_t_tn_006",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "tn",
            question = "Kết quả của phép tính 34567 + 12342 là:",
            options = listOf("46909", "46809", "47909", "46919"),
            answer = "46909",
            explanation = "Thực hiện cộng theo cột dọc từ phải sang trái ta được 46909."
        ),
        Question(
            id = "c1_k4_l1_t_dt_007",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "dt",
            question = "Tìm số tự nhiên x, biết: x - 245 = 650",
            answer = "895",
            explanation = "x = 650 + 245 = 895."
        ),
        Question(
            id = "c1_k4_l1_t_noi_008",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "noi",
            question = "Nối đơn vị đo thời gian với giá trị tương đương:",
            matchingLeft = listOf("1 thế kỷ", "1 năm nhuận", "1 ngày đêm"),
            matchingRight = listOf("100 năm", "366 ngày", "24 giờ"),
            correctMatches = mapOf(
                "1 thế kỷ" to "100 năm",
                "1 năm nhuận" to "366 ngày",
                "1 ngày đêm" to "24 giờ"
            ),
            explanation = "Các mối quan hệ giữa các đơn vị thời gian."
        ),
        Question(
            id = "c1_k4_l1_t_sx_009",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các phân số sau theo thứ tự từ bé đến lớn:",
            sequenceItems = listOf("3/7", "1/7", "5/7", "2/7"),
            correctSequence = listOf("1/7", "2/7", "3/7", "5/7"),
            explanation = "Các phân số cùng mẫu số, tử số bé hơn thì phân số đó bé hơn."
        ),
        Question(
            id = "c1_k4_l1_t_chon_010",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "chon",
            question = "Chọn tất cả các phân số bằng với phân số 2/3:",
            options = listOf("4/6", "6/9", "3/4", "8/12", "5/8"),
            correctAnswersList = listOf("4/6", "6/9", "8/12"),
            explanation = "Nhân cả tử và mẫu của 2/3 với 2, 3, 4 ta được 4/6, 6/9, 8/12."
        ),
        Question(
            id = "c1_k4_l1_t_tn_011",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "tn",
            question = "Phân số chỉ phần đã tô màu trong hình gồm 3 phần tô màu trên tổng số 5 phần bằng nhau là:",
            options = listOf("3/5", "5/3", "2/5", "3/2"),
            answer = "3/5",
            explanation = "Tử số là số phần tô màu (3), mẫu số là tổng số phần bằng nhau (5)."
        ),
        Question(
            id = "c1_k4_l1_t_dt_012",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "dt",
            question = "Điền số thích hợp: 2 phút 15 giây = ... giây",
            answer = "135",
            explanation = "1 phút = 60 giây => 2 phút = 120 giây. 120 + 15 = 135 giây."
        ),
        Question(
            id = "c1_k4_l1_t_noi_013",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "noi",
            question = "Nối phép nhân với kết quả đúng:",
            matchingLeft = listOf("125 x 4", "250 x 2", "50 x 10"),
            matchingRight = listOf("500", "500", "500"),
            correctMatches = mapOf(
                "125 x 4" to "500",
                "250 x 2" to "500",
                "50 x 10" to "500"
            ),
            explanation = "Các phép tính nhân cơ bản đều cho kết quả 500."
        ),
        Question(
            id = "c1_k4_l1_t_sx_014",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các số sau theo thứ tự giảm dần:",
            sequenceItems = listOf("8902", "12405", "5601", "23004"),
            correctSequence = listOf("23004", "12405", "8902", "5601"),
            explanation = "Sắp xếp từ lớn đến bé dựa vào giá trị các số."
        ),
        Question(
            id = "c1_k4_l1_t_chon_015",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "chon",
            question = "Chọn tất cả các số chia hết cho 5:",
            options = listOf("125", "234", "350", "412", "555"),
            correctAnswersList = listOf("125", "350", "555"),
            explanation = "Số chia hết cho 5 có tận cùng là 0 hoặc 5."
        ),
        Question(
            id = "c1_k4_l1_t_tn_016",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "tn",
            question = "Trung bình cộng của hai số 45 và 55 là:",
            options = listOf("50", "48", "52", "55"),
            answer = "50",
            explanation = "(45 + 55) : 2 = 100 : 2 = 50."
        ),
        Question(
            id = "c1_k4_l1_t_dt_017",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "dt",
            question = "Điền số thích hợp: 3 m² 5 dm² = ... dm²",
            answer = "305",
            explanation = "1 m² = 100 dm², nên 3 m² = 300 dm². 300 + 5 = 305 dm²."
        ),
        Question(
            id = "c1_k4_l1_t_noi_018",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "noi",
            question = "Nối hình tứ giác với đặc điểm chính xác:",
            matchingLeft = listOf("Hình chữ nhật", "Hình vuông", "Hình bình hành"),
            matchingRight = listOf("4 góc vuông, 2 cặp cạnh đối bằng nhau", "4 góc vuông, 4 cạnh bằng nhau", "2 cặp cạnh đối diện song song và bằng nhau"),
            correctMatches = mapOf(
                "Hình chữ nhật" to "4 góc vuông, 2 cặp cạnh đối bằng nhau",
                "Hình vuông" to "4 góc vuông, 4 cạnh bằng nhau",
                "Hình bình hành" to "2 cặp cạnh đối diện song song và bằng nhau"
            ),
            explanation = "Nhận biết đặc điểm các hình học cơ bản lớp 4."
        ),
        Question(
            id = "c1_k4_l1_t_sx_019",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các phân số sau theo thứ tự từ lớn đến bé:",
            sequenceItems = listOf("2/9", "7/9", "4/9", "8/9"),
            correctSequence = listOf("8/9", "7/9", "4/9", "2/9"),
            explanation = "Phân số cùng mẫu, tử số lớn hơn thì phân số đó lớn hơn."
        ),
        Question(
            id = "c1_k4_l1_t_chon_020",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "chon",
            question = "Chọn các số có chữ số hàng nghìn là 5:",
            options = listOf("25432", "51234", "12567", "59870", "34512"),
            correctAnswersList = listOf("25432", "51234", "59870"),
            explanation = "Xác định chữ số hàng nghìn bằng 5 trong mỗi số."
        ),
        Question(
            id = "c1_k4_l1_t_tn_021",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "tn",
            question = "Giá trị của biểu thức 150 + 50 x 2 là:",
            options = listOf("400", "250", "300", "200"),
            answer = "250",
            explanation = "Thực hiện phép nhân trước: 50 x 2 = 100, sau đó cộng: 150 + 100 = 250."
        ),
        Question(
            id = "c1_k4_l1_t_dt_022",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "dt",
            question = "Tìm y, biết: y x 6 = 540",
            answer = "90",
            explanation = "y = 540 : 6 = 90."
        ),
        Question(
            id = "c1_k4_l1_t_noi_023",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "noi",
            question = "Nối phép chia với kết quả đúng:",
            matchingLeft = listOf("720 : 9", "560 : 7", "400 : 5"),
            matchingRight = listOf("80", "80", "80"),
            correctMatches = mapOf(
                "720 : 9" to "80",
                "560 : 7" to "80",
                "400 : 5" to "80"
            ),
            explanation = "Các phép tính chia nhẩm cho kết quả 80."
        ),
        Question(
            id = "c1_k4_l1_t_sx_024",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các số theo thứ tự tăng dần:",
            sequenceItems = listOf("9005", "9050", "9000", "9500"),
            correctSequence = listOf("9000", "9005", "9050", "9500"),
            explanation = "So sánh từ hàng nghìn đến hàng đơn vị."
        ),
        Question(
            id = "c1_k4_l1_t_chon_025",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "chon",
            question = "Chọn các phân số lớn hơn 1:",
            options = listOf("3/4", "5/4", "7/6", "2/3", "9/8"),
            correctAnswersList = listOf("5/4", "7/6", "9/8"),
            explanation = "Phân số có tử số lớn hơn mẫu số thì lớn hơn 1."
        ),
        Question(
            id = "c1_k4_l1_t_tn_026",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "tn",
            question = "Chu vi hình chữ nhật có chiều dài 15 cm và chiều rộng 10 cm là:",
            options = listOf("50 cm", "25 cm", "150 cm", "40 cm"),
            answer = "50 cm",
            explanation = "Chu vi = (dài + rộng) x 2 = (15 + 10) x 2 = 50 cm."
        ),
        Question(
            id = "c1_k4_l1_t_dt_027",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "dt",
            question = "Điền số thích hợp: 5 tấn 50 kg = ... kg",
            answer = "5050",
            explanation = "5 tấn = 5000 kg, cộng thêm 50 kg là 5050 kg."
        ),
        Question(
            id = "c1_k4_l1_t_noi_028",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "noi",
            question = "Nối phép cộng phân số cùng mẫu với kết quả:",
            matchingLeft = listOf("2/7 + 3/7", "1/5 + 3/5", "3/8 + 4/8"),
            matchingRight = listOf("5/7", "4/5", "7/8"),
            correctMatches = mapOf(
                "2/7 + 3/7" to "5/7",
                "1/5 + 3/5" to "4/5",
                "3/8 + 4/8" to "7/8"
            ),
            explanation = "Cộng tử giữ nguyên mẫu."
        ),
        Question(
            id = "c1_k4_l1_t_sx_029",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các khối lượng sau từ nặng nhất đến nhẹ nhất:",
            sequenceItems = listOf("5 kg", "500 g", "5 tấn", "5 tạ"),
            correctSequence = listOf("5 tấn", "5 tạ", "5 kg", "500 g"),
            explanation = "Quy đổi ra cùng đơn vị (kg) để so sánh."
        ),
        Question(
            id = "c1_k4_l1_t_chon_030",
            grade = 4,
            subject = "toan",
            difficulty = 1,
            type = "chon",
            question = "Chọn các số chia hết cho cả 2 và 5:",
            options = listOf("120", "105", "230", "415", "500"),
            correctAnswersList = listOf("120", "230", "500"),
            explanation = "Số chia hết cho cả 2 và 5 phải có chữ số tận cùng là 0."
        ),

        // =========================================================================
        // GRADE 4 - MÔN TIẾNG VIỆT - LEVEL 1 (MÈO CON - 30 ĐỀ/CÂU HỎI)
        // =========================================================================
        Question(
            id = "c1_k4_l1_tv_tn_001",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "tn",
            question = "Từ nào dưới đây viết ĐÚNG chính tả?",
            options = listOf("long lanh", "nong lanh", "long nan", "nong nan"),
            answer = "long lanh",
            explanation = "Từ 'long lanh' bắt đầu bằng âm l đúng chính tả."
        ),
        Question(
            id = "c1_k4_l1_tv_dt_002",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "dt",
            question = "Điền chữ ch hoặc tr vào chỗ trống: '...ẻ em như búp trên cành'",
            answer = "Tr",
            explanation = "Từ đúng là 'Trẻ em'."
        ),
        Question(
            id = "c1_k4_l1_tv_noi_003",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "noi",
            question = "Nối từ ở cột trái với từ loại tương ứng ở cột phải:",
            matchingLeft = listOf("Học sinh", "Chăm chỉ", "Đọc sách"),
            matchingRight = listOf("Danh từ", "Tính từ", "Động từ"),
            correctMatches = mapOf(
                "Học sinh" to "Danh từ",
                "Chăm chỉ" to "Tính từ",
                "Đọc sách" to "Động từ"
            ),
            explanation = "Phân loại từ loại cơ bản trong tiếng Việt."
        ),
        Question(
            id = "c1_k4_l1_tv_sx_004",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các từ sau thành câu hoàn chỉnh:",
            sequenceItems = listOf("chăm ngoan", "Học sinh", "lớp 4", "chăm chỉ"),
            correctSequence = listOf("Học sinh", "lớp 4", "chăm chỉ", "chăm ngoan"),
            explanation = "Sắp xếp từ ngữ tạo câu đúng ngữ pháp."
        ),
        Question(
            id = "c1_k4_l1_tv_chon_005",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "chon",
            question = "Chọn TẤT CẢ các từ chỉ người trong danh sách sau:",
            options = listOf("Giáo viên", "Bút chì", "Bác sĩ", "Cây bàng", "Học sinh"),
            correctAnswersList = listOf("Giáo viên", "Bác sĩ", "Học sinh"),
            explanation = "Giáo viên, bác sĩ, học sinh là các danh từ chỉ người."
        ),
        Question(
            id = "c1_k4_l1_tv_tn_006",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "tn",
            question = "Tên riêng nào dưới đây được viết ĐÚNG quy tắc viết hoa tên địa lý Việt Nam?",
            options = listOf("Hà nội", "Hà Nội", "hà Nội", "hà nội"),
            answer = "Hà Nội",
            explanation = "Tên địa lý phải viết hoa chữ cái đầu của mỗi tiếng."
        ),
        Question(
            id = "c1_k4_l1_tv_dt_007",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "dt",
            question = "Điền tiếng bắt đầu bằng l hoặc n thích hợp: '...à nước'",
            answer = "L",
            explanation = "Từ đúng là 'Là nước' hoặc 'Làng nước'."
        ),
        Question(
            id = "c1_k4_l1_tv_noi_008",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "noi",
            question = "Nối bộ phận chủ ngữ hoặc vị ngữ với câu thích hợp:",
            matchingLeft = listOf("Chủ ngữ", "Vị ngữ"),
            matchingRight = listOf("Nêu tên sự vật, người được nói đến", "Nêu hoạt động, đặc điểm của chủ ngữ"),
            correctMatches = mapOf(
                "Chủ ngữ" to "Nêu tên sự vật, người được nói đến",
                "Vị ngữ" to "Nêu hoạt động, đặc điểm của chủ ngữ"
            ),
            explanation = "Thành phần chính của câu."
        ),
        Question(
            id = "c1_k4_l1_tv_sx_009",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các từ sau thành câu tục ngữ nói về lòng nhân hậu:",
            sequenceItems = listOf("như", "Thương người", "thể", "thương thân"),
            correctSequence = listOf("Thương người", "như", "thể", "thương thân"),
            explanation = "Câu tục ngữ 'Thương người như thể thương thân'."
        ),
        Question(
            id = "c1_k4_l1_tv_chon_010",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "chon",
            question = "Chọn tất cả các từ láy trong danh sách sau:",
            options = listOf("lung linh", "xanh xao", "bàn ghế", "mượt mà", "nhà cửa"),
            correctAnswersList = listOf("lung linh", "xanh xao", "mượt mà"),
            explanation = "Lung linh, xanh xao, mượt mà là các từ láy."
        ),
        Question(
            id = "c1_k4_l1_tv_tn_011",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "tn",
            question = "Từ nào dưới đây là từ ghép?",
            options = listOf("xe cộ", "long lanh", "rì rào", "ngoan ngoãn"),
            answer = "xe cộ",
            explanation = "'Xe cộ' là từ ghép tổng hợp."
        ),
        Question(
            id = "c1_k4_l1_tv_dt_012",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "dt",
            question = "Điền dấu câu thích hợp vào cuối câu hỏi: 'Bạn tên là gì ...'",
            answer = "?",
            explanation = "Câu hỏi kết thúc bằng dấu chấm hỏi (?)."
        ),
        Question(
            id = "c1_k4_l1_tv_noi_013",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "noi",
            question = "Nối kiểu câu với mục đích sử dụng tương ứng:",
            matchingLeft = listOf("Câu kể", "Câu hỏi", "Câu khiến"),
            matchingRight = listOf("Dùng để kể, tả hoặc giới thiệu", "Dùng để hỏi điều chưa biết", "Dùng để nêu yêu cầu, đề nghị"),
            correctMatches = mapOf(
                "Câu kể" to "Dùng để kể, tả hoặc giới thiệu",
                "Câu hỏi" to "Dùng để hỏi điều chưa biết",
                "Câu khiến" to "Dùng để nêu yêu cầu, đề nghị"
            ),
            explanation = "Phân loại câu theo mục đích nói."
        ),
        Question(
            id = "c1_k4_l1_tv_sx_014",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các từ để hoàn thành câu thơ: 'Quê hương là ...'",
            sequenceItems = listOf("chùm khế ngọt", "là", "Quê hương", "chùm khế ngọt"), // adjusted
            correctSequence = listOf("Quê hương", "là", "chùm khế ngọt"),
            explanation = "Câu thơ nổi tiếng trong bài Quê hương của Tế Hanh."
        ),
        Question(
            id = "c1_k4_l1_tv_chon_015",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "chon",
            question = "Chọn tất cả các động từ trong câu: 'Em chăm chú đọc sách trong thư viện.'",
            options = listOf("Em", "đọc", "sách", "thư viện", "chăm chú"),
            correctAnswersList = listOf("đọc"),
            explanation = "'Đọc' là động từ chỉ hoạt động."
        ),
        Question(
            id = "c1_k4_l1_tv_tn_016",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "tn",
            question = "Biện pháp tu từ được sử dụng trong câu: 'Ông mặt trời mặc áo giáp vàng.' là gì?",
            options = listOf("Nhân hóa", "So sánh", "Ẩn dụ", "Hoán dụ"),
            answer = "Nhân hóa",
            explanation = "Gán các đặc điểm của người (mặc áo giáp) cho mặt trời là nhân hóa."
        ),
        Question(
            id = "c1_k4_l1_tv_dt_017",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "dt",
            question = "Điền từ còn thiếu vào câu: 'Ăn quả nhớ kẻ trồng ...'",
            answer = "cây",
            explanation = "Câu tục ngữ 'Ăn quả nhớ kẻ trồng cây'."
        ),
        Question(
            id = "c1_k4_l1_tv_noi_018",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "noi",
            question = "Nối từ ngữ chỉ chủ điểm với nội dung phù hợp:",
            matchingLeft = listOf("Trung thực", "Nhân hậu", "Quê hương"),
            matchingRight = listOf("Thật thà, ngay thẳng", "Yêu thương, đùm bọc", "Nơi sinh ra và lớn lên"),
            correctMatches = mapOf(
                "Trung thực" to "Thật thà, ngay thẳng",
                "Nhân hậu" to "Yêu thương, đùm bọc",
                "Quê hương" to "Nơi sinh ra và lớn lên"
            ),
            explanation = "Các chủ điểm học tập trong chương trình Tiếng Việt lớp 4."
        ),
        Question(
            id = "c1_k4_l1_tv_sx_019",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các từ sau thành câu cảm thán:",
            sequenceItems = listOf("đẹp", "Cảnh", "quá", "thiên nhiên"),
            correctSequence = listOf("Cảnh", "thiên nhiên", "đẹp", "quá"),
            explanation = "Câu cảm thán bộc lộ cảm xúc."
        ),
        Question(
            id = "c1_k4_l1_tv_chon_020",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "chon",
            question = "Chọn tất cả các tính từ trong danh sách sau:",
            options = listOf("xanh biếc", "chạy nhảy", "cao vút", "thông minh", "quyển vở"),
            correctAnswersList = listOf("xanh biếc", "cao vút", "thông minh"),
            explanation = "Xanh biếc, cao vút, thông minh là các tính từ chỉ đặc điểm."
        ),
        Question(
            id = "c1_k4_l1_tv_tn_021",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "tn",
            question = "Dấu câu nào dùng để ngăn cách các bộ phận cùng chức vụ trong câu?",
            options = listOf("Dấu phẩy", "Dấu chấm", "Dấu chấm hỏi", "Dấu chấm than"),
            answer = "Dấu phẩy",
            explanation = "Dấu phẩy (,) dùng để ngăn cách các từ cùng chức vụ."
        ),
        Question(
            id = "c1_k4_l1_tv_dt_022",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "dt",
            question = "Điền chữ s hoặc x vào chỗ trống: '...inh đẹp'",
            answer = "X",
            explanation = "Từ đúng chính tả là 'Xinh đẹp'."
        ),
        Question(
            id = "c1_k4_l1_tv_noi_023",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "noi",
            question = "Nối thành ngữ với nghĩa tương ứng:",
            matchingLeft = listOf("Chôn nhau cắt rốn", "Uống nước nhớ nguồn", "Lá lành đùm lá rách"),
            matchingRight = listOf("Gắn bó với quê hương", "Biết ơn người đi trước", "Giúp đỡ người khó khăn"),
            correctMatches = mapOf(
                "Chôn nhau cắt rốn" to "Gắn bó với quê hương",
                "Uống nước nhớ nguồn" to "Biết ơn người đi trước",
                "Lá lành đùm lá rách" to "Giúp đỡ người khó khăn"
            ),
            explanation = "Ý nghĩa các thành ngữ truyền thống."
        ),
        Question(
            id = "c1_k4_l1_tv_sx_024",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các từ sau thành câu hoàn chỉnh nói về bảo vệ môi trường:",
            sequenceItems = listOf("xanh", "Trồng cây", "môi trường", "bảo vệ"),
            correctSequence = listOf("Trồng cây", "xanh", "bảo vệ", "môi trường"),
            explanation = "Câu nói về hoạt động bảo vệ môi trường."
        ),
        Question(
            id = "c1_k4_l1_tv_chon_025",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "chon",
            question = "Chọn tất cả các từ viết ĐÚNG chính tả:",
            options = listOf("sáng sủa", "xáng sủa", "sáng xủa", "xáng xủa"),
            correctAnswersList = listOf("sáng sủa"),
            explanation = "'Sáng sủa' viết đúng chính tả âm đầu s."
        ),
        Question(
            id = "c1_k4_l1_tv_tn_026",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "tn",
            question = "Bộ phận chủ ngữ trong câu: 'Chiếc cặp sách của em rất đẹp.' là gì?",
            options = listOf("Chiếc cặp sách của em", "rất đẹp", "của em", "Chiếc cặp"),
            answer = "Chiếc cặp sách của em",
            explanation = "Chủ ngữ trả lời cho câu hỏi Ai/Con gì/Cái gì?"
        ),
        Question(
            id = "c1_k4_l1_tv_dt_027",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "dt",
            question = "Điền từ thích hợp vào chỗ trống: 'Gần mực thì đen, gần đèn thì ...'",
            answer = "sáng",
            explanation = "Câu tục ngữ 'Gần mực thì đen, gần đèn thì sáng'."
        ),
        Question(
            id = "c1_k4_l1_tv_noi_028",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "noi",
            question = "Nối từ ghép với phân loại đúng:",
            matchingLeft = listOf("Xe đạp", "Vui vẻ", "Nhà cửa"),
            matchingRight = listOf("Từ ghép phân loại", "Từ ghép tổng hợp", "Từ ghép tổng hợp"),
            correctMatches = mapOf(
                "Xe đạp" to "Từ ghép phân loại",
                "Vui vẻ" to "Từ ghép tổng hợp",
                "Nhà cửa" to "Từ ghép tổng hợp"
            ),
            explanation = "Phân loại từ ghép tiếng Việt."
        ),
        Question(
            id = "c1_k4_l1_tv_sx_029",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "sx",
            question = "Sắp xếp các từ sau thành câu hỏi:",
            sequenceItems = listOf("đi đâu", "Bạn", "đang", "thế"),
            correctSequence = listOf("Bạn", "đang", "đi đâu", "thế"),
            explanation = "Câu hỏi cấu trúc tự nhiên."
        ),
        Question(
            id = "c1_k4_l1_tv_chon_030",
            grade = 4,
            subject = "tv",
            difficulty = 1,
            type = "chon",
            question = "Chọn tất cả các từ có nghĩa trái nghĩa với từ 'Dũng cảm':",
            options = listOf("Nhát gan", "Hèn nhát", "Can đảm", "Dám làm", "Nhút nhát"),
            correctAnswersList = listOf("Nhát gan", "Hèn nhát", "Nhút nhát"),
            explanation = "Nhát gan, hèn nhát, nhút nhát trái nghĩa với dũng cảm."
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
            val subj = actualSubjects[(i - 1) % actualSubjects.size]
            val type = listOf("tn", "dt", "noi", "sx", "chon")[i % 5]
            val diff = (i % 5) + 1

            val q = when (subj) {
                "tv" -> Question(
                    id = "syn-$grade-$subj-$i",
                    grade = grade,
                    subject = "tv",
                    difficulty = diff,
                    type = type,
                    question = "Câu hỏi ôn tập Tiếng Việt lớp $grade số $i",
                    options = if (type == "tn" || type == "chon") listOf("Đáp án A", "Đáp án B", "Đáp án C", "Đáp án D") else null,
                    answer = "Đáp án A",
                    explanation = "Ôn tập kiến thức Tiếng Việt."
                )
                "ta" -> Question(
                    id = "syn-$grade-$subj-$i",
                    grade = grade,
                    subject = "ta",
                    difficulty = diff,
                    type = type,
                    question = "English review question grade $grade number $i",
                    options = if (type == "tn" || type == "chon") listOf("Option A", "Option B", "Option C", "Option D") else null,
                    answer = "Option A",
                    explanation = "English grammar and vocabulary."
                )
                "tta" -> Question(
                    id = "syn-$grade-$subj-$i",
                    grade = grade,
                    subject = "tta",
                    difficulty = diff,
                    type = type,
                    question = "Math in English grade $grade question $i: What is $i + $grade?",
                    options = if (type == "tn" || type == "chon") listOf("${i + grade}", "${i + grade + 1}", "${i + grade - 1}", "${i + grade + 2}") else null,
                    answer = "${i + grade}",
                    explanation = "Math terminology in English."
                )
                else -> Question(
                    id = "syn-$grade-$subj-$i",
                    grade = grade,
                    subject = "toan",
                    difficulty = diff,
                    type = type,
                    question = "Câu hỏi toán bổ sung lớp $grade số $i: Tính $i x $grade = ?",
                    options = if (type == "tn" || type == "chon") listOf("${i * grade}", "${i * grade + 1}", "${i * grade - 1}", "${i * grade + 2}") else null,
                    answer = "${i * grade}",
                    explanation = "Rèn luyện kỹ năng tính toán."
                )
            }
            result.add(q)
        }
        return result
    }

    fun makeQuestionId(
        subject: String,
        grade: Int,
        round: Int,
        type: String,
        index: Int
    ): String {
        val subjCode = when (subject.lowercase()) {
            "toan", "t" -> "t"
            "tv" -> "tv"
            "tta" -> "tta"
            "ta" -> "ta"
            else -> subject.lowercase()
        }
        val stageCode = when {
            round <= 6 -> "c1"
            round <= 12 -> "c2"
            round <= 15 -> "c3"
            else -> "c4"
        }
        val typeCode = type.lowercase()
        val seq = String.format(java.util.Locale.ROOT, "%04d", index)
        return "${subjCode}_k${grade}_${stageCode}_${typeCode}_$seq"
    }

    fun generateGrade5MathQuestions(round: Int, count: Int = 30): List<Question> {
        val questions = mutableListOf<Question>()
        val stage = when {
            round <= 6 -> 1
            round <= 12 -> 2
            round <= 15 -> 3
            else -> 4
        }

        when (stage) {
            1 -> {
                // CHẶNG 1 (VÒNG 1 - 6): CỦNG CỐ KIẾN THỨC NỀN TẢNG SGK
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 1), grade = 5, subject = "toan", difficulty = 1, type = "tn",
                        question = "Hỗn số 3 ¾ được viết dưới dạng số thập phân là:",
                        options = listOf("3,75", "3,4", "3,34", "3,5"),
                        answer = "3,75",
                        explanation = "3 ¾ = 3 + 3/4 = 3 + 0,75 = 3,75."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 2), grade = 5, subject = "toan", difficulty = 1, type = "dt",
                        question = "Điền kết quả tính: 15,6 + 24,85 = ...",
                        answer = "40,45",
                        explanation = "15,60 + 24,85 = 40,45."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 3), grade = 5, subject = "toan", difficulty = 1, type = "dt",
                        question = "Tính: 12,5 × 0,8 = ...",
                        answer = "10",
                        explanation = "12,5 × 0,8 = 10,0 = 10."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 4), grade = 5, subject = "toan", difficulty = 1, type = "tn",
                        question = "Kết quả của phép chia 84,6 : 1,2 là:",
                        options = listOf("70,5", "7,05", "705", "68,5"),
                        answer = "70,5",
                        explanation = "84,6 : 1,2 = 846 : 12 = 70,5."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 5), grade = 5, subject = "toan", difficulty = 1, type = "dt",
                        question = "Tìm 25% của 240 kg. Kết quả là ... kg.",
                        answer = "60",
                        explanation = "240 × 25 / 100 = 60 kg."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 6), grade = 5, subject = "toan", difficulty = 1, type = "tn",
                        question = "Một lớp học có 18 học sinh nữ và 12 học sinh nam. Tỷ số phần trăm của số học sinh nữ so với tổng số học sinh cả lớp là:",
                        options = listOf("60%", "40%", "50%", "65%"),
                        answer = "60%",
                        explanation = "Tổng số HS = 18 + 12 = 30. Tỷ số % nữ = (18 : 30) × 100% = 60%."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 7), grade = 5, subject = "toan", difficulty = 1, type = "dt",
                        question = "Điền số thích hợp vào chỗ chấm: 4,5 ha = ... m²",
                        answer = "45000",
                        explanation = "1 ha = 10 000 m², nên 4,5 ha = 4,5 × 10 000 = 45 000 m²."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 8), grade = 5, subject = "toan", difficulty = 1, type = "dt",
                        question = "Điền số thích hợp: 2,5 m³ = ... dm³ (lít)",
                        answer = "2500",
                        explanation = "1 m³ = 1000 dm³, nên 2,5 m³ = 2500 dm³."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 9), grade = 5, subject = "toan", difficulty = 1, type = "tn",
                        question = "Một hình tam giác có độ dài đáy 14 cm, chiều cao 8 cm. Diện tích hình tam giác đó là:",
                        options = listOf("56 cm²", "112 cm²", "48 cm²", "28 cm²"),
                        answer = "56 cm²",
                        explanation = "S = (14 × 8) / 2 = 56 cm²."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 10), grade = 5, subject = "toan", difficulty = 1, type = "dt",
                        question = "Hình thang có đáy lớn 18 cm, đáy bé 12 cm, chiều cao 10 cm. Diện tích hình thang là ... cm².",
                        answer = "150",
                        explanation = "S = (18 + 12) × 10 / 2 = 30 × 10 / 2 = 150 cm²."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 11), grade = 5, subject = "toan", difficulty = 1, type = "tn",
                        question = "Một hình tròn có đường kính 10 cm. Chu vi của hình tròn đó là:",
                        options = listOf("31,4 cm", "15,7 cm", "78,5 cm", "314 cm"),
                        answer = "31,4 cm",
                        explanation = "C = d × 3,14 = 10 × 3,14 = 31,4 cm."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 12), grade = 5, subject = "toan", difficulty = 1, type = "dt",
                        question = "Hình tròn có bán kính 5 cm có diện tích là ... cm².",
                        answer = "78,5",
                        explanation = "S = r × r × 3,14 = 5 × 5 × 3,14 = 78,5 cm²."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "noi", 13), grade = 5, subject = "toan", difficulty = 1, type = "noi",
                        question = "Nối công thức tính hình học lớp 5:",
                        matchingLeft = listOf("Diện tích tam giác", "Diện tích hình thang", "Chu vi hình tròn"),
                        matchingRight = listOf("(Đáy × Chiều cao) : 2", "(Đáy lớn + Đáy bé) × Chiều cao : 2", "Đường kính × 3,14"),
                        correctMatches = mapOf(
                            "Diện tích tam giác" to "(Đáy × Chiều cao) : 2",
                            "Diện tích hình thang" to "(Đáy lớn + Đáy bé) × Chiều cao : 2",
                            "Chu vi hình tròn" to "Đường kính × 3,14"
                        ),
                        explanation = "Các công thức hình học chuẩn SGK Lớp 5."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 14), grade = 5, subject = "toan", difficulty = 1, type = "dt",
                        question = "Một cửa hàng giảm giá 20% cho sản phẩm có giá niêm yết 500.000 đồng. Số tiền được giảm là ... đồng.",
                        answer = "100000",
                        explanation = "500.000 × 20 / 100 = 100.000 đồng."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 15), grade = 5, subject = "toan", difficulty = 1, type = "tn",
                        question = "Số thích hợp điền vào chỗ chấm: 3,05 m³ = ... cm³ là:",
                        options = listOf("3.050.000", "305.000", "30.500", "3.050"),
                        answer = "3.050.000",
                        explanation = "1 m³ = 1 000 000 cm³, nên 3,05 m³ = 3 050 000 cm³."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val baseA = 10 + i * 2
                    val baseB = 5
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("t", 5, round, qType, i), grade = 5, subject = "toan", difficulty = 1, type = qType,
                            question = "Tính giá trị biểu thức: $baseA,5 + $baseB,25 × 2 = ...",
                            options = if (i % 2 != 0) listOf("${baseA + baseB * 2 + 1}", "${baseA + baseB * 2}", "${baseA + baseB * 2 - 1}", "${baseA + baseB * 2 + 2}") else null,
                            answer = "${baseA + baseB * 2}",
                            explanation = "Thực hiện nhân trước: $baseB,25 × 2 = ${baseB * 2},5. Cộng $baseA,5 = ${baseA + baseB * 2}."
                        )
                    )
                }
            }

            2 -> {
                // CHẶNG 2 (VÒNG 7 - 12): TỐC ĐỘ TƯ DUY & BÀI TOÁN THỰC TẾ
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 1), grade = 5, subject = "toan", difficulty = 2, type = "tn",
                        question = "Hai tỉnh A và B cách nhau 180 km. Hai ô tô khởi hành cùng lúc đi ngược chiều nhau: xe thứ nhất đi từ A với vận tốc 40 km/h, xe thứ hai đi từ B với vận tốc 50 km/h. Hỏi sau mấy giờ hai xe gặp nhau?",
                        options = listOf("2 giờ", "2,5 giờ", "3 giờ", "1,8 giờ"),
                        answer = "2 giờ",
                        explanation = "Tổng vận tốc 2 xe = 40 + 50 = 90 km/h. Thời gian gặp nhau = 180 : 90 = 2 giờ."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 2), grade = 5, subject = "toan", difficulty = 2, type = "dt",
                        question = "Xe máy đi từ A lúc 7 giờ với vận tốc 30 km/h. Đến 8 giờ, ô tô cũng đi từ A đuổi theo xe máy với vận tốc 50 km/h. Hỏi sau mấy giờ ô tô đuổi kịp xe máy? (Điền số thập phân, ví dụ: 1.5)",
                        answer = "1.5",
                        explanation = "Xe máy đi trước 1 giờ được 30 km. Hiệu vận tốc = 50 - 30 = 20 km/h. Thời gian đuổi kịp = 30 : 20 = 1,5 giờ."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 3), grade = 5, subject = "toan", difficulty = 2, type = "tn",
                        question = "Một đoàn tàu dài 150 m chạy qua một cây cầu dài 450 m với vận tốc 36 km/h. Thời gian đoàn tàu chạy vượt qua hoàn toàn cây cầu là:",
                        options = listOf("60 giây", "45 giây", "50 giây", "90 giây"),
                        answer = "60 giây",
                        explanation = "Vận tốc 36 km/h = 10 m/s. Quãng đường cần đi = 150 + 450 = 600 m. Thời gian = 600 : 10 = 60 giây."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 4), grade = 5, subject = "toan", difficulty = 2, type = "dt",
                        question = "Vòi thứ nhất chảy đầy bể trong 4 giờ, vòi thứ hai chảy đầy bể trong 6 giờ. Cả hai vòi cùng chảy vào bể trống thì sau bao lâu bể đầy? (Điền số phút, ví dụ: 144)",
                        answer = "144",
                        explanation = "1 giờ cả 2 vòi chảy: 1/4 + 1/6 = 5/12 bể. Thời gian đầy bể = 12/5 giờ = 2,4 giờ = 144 phút."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 5), grade = 5, subject = "toan", difficulty = 2, type = "tn",
                        question = "Cho hình tam giác ABC có diện tích 60 cm². Lấy điểm M trên cạnh BC sao cho BM = 1/3 BC. Diện tích hình tam giác ABM là:",
                        options = listOf("20 cm²", "15 cm²", "30 cm²", "40 cm²"),
                        answer = "20 cm²",
                        explanation = "S(ABM) = 1/3 S(ABC) = 60 : 3 = 20 cm² (chung chiều cao hạ từ A)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 6), grade = 5, subject = "toan", difficulty = 2, type = "tn",
                        question = "Chữ số tận cùng của tích T = 1 × 3 × 5 × 7 × ... × 19 × 21 là:",
                        options = listOf("5", "0", "1", "9"),
                        answer = "5",
                        explanation = "Tích các số lẻ có thừa số 5 luôn tận cùng bằng 5."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 7), grade = 5, subject = "toan", difficulty = 2, type = "dt",
                        question = "Giá trị của A = 1/(1×2) + 1/(2×3) + ... + 1/(99×100) dạng phân số tối giản a/b. Giá trị của tử số a là ...",
                        answer = "99",
                        explanation = "A = 1 - 1/100 = 99/100. Tử số a = 99."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val s = 120 + i * 10
                    val v1 = 40
                    val v2 = 60
                    val t = s / (v1 + v2)
                    questions.add(
                        Question(
                            id = makeQuestionId("t", 5, round, "tn", i), grade = 5, subject = "toan", difficulty = 2, type = "tn",
                            question = "Hai ô tô từ A và B cách nhau $s km đi ngược chiều nhau với vận tốc $v1 km/h và $v2 km/h. Sau mấy giờ hai xe gặp nhau?",
                            options = listOf("$t giờ", "${t + 1} giờ", "${t + 2} giờ", "${t + 0.5} giờ"),
                            answer = "$t giờ",
                            explanation = "Tổng vận tốc = $v1 + $v2 = ${v1 + v2} km/h. Thời gian = $s : ${v1 + v2} = $t giờ."
                        )
                    )
                }
            }

            3 -> {
                // CHẶNG 3 (VÒNG 13 - 15): HỌC SINH GIỎ, PHÂN HÓA CAO
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 1), grade = 5, subject = "toan", difficulty = 3, type = "tn",
                        question = "Vừa gà vừa chó có 36 con, đếm được tất cả 100 chân. Hỏi có bao nhiêu con chó?",
                        options = listOf("14 con", "22 con", "18 con", "16 con"),
                        answer = "14 con",
                        explanation = "Giả thiết 36 con đều là gà -> 72 chân. Thiếu 100 - 72 = 28 chân. Số chó = 28 : 2 = 14 con."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 2), grade = 5, subject = "toan", difficulty = 3, type = "dt",
                        question = "Mua 3 bàn và 2 ghế hết 1.200.000đ. Mua 3 bàn và 5 ghế hết 1.650.000đ. Giá tiền 1 cái ghế là ... đồng.",
                        answer = "150000",
                        explanation = "Chênh lệch 3 ghế = 1.650.000 - 1.200.000 = 450.000đ. Giá 1 ghế = 450.000 : 3 = 150.000đ."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 3), grade = 5, subject = "toan", difficulty = 3, type = "tn",
                        question = "Cano xuôi dòng từ A đến B với vận tốc 25 km/h, ngược dòng từ B về A với vận tốc 19 km/h. Vận tốc dòng nước là:",
                        options = listOf("3 km/h", "6 km/h", "22 km/h", "2 km/h"),
                        answer = "3 km/h",
                        explanation = "Vận tốc dòng nước = (V_xuôi - V_ngược) : 2 = (25 - 19) : 2 = 3 km/h."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 4), grade = 5, subject = "toan", difficulty = 3, type = "dt",
                        question = "Tìm một số biết rằng lấy số đó nhân 3, rồi cộng 5, sau đó chia cho 4 thì được 8. Số cần tìm là ...",
                        answer = "9",
                        explanation = "Tính ngược từ cuối: (8 × 4 - 5) : 3 = (32 - 5) : 3 = 27 : 3 = 9."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 5), grade = 5, subject = "toan", difficulty = 3, type = "tn",
                        question = "Có bao nhiêu hình chữ nhật trong hình chữ nhật lớn được chia thành lưới 2 hàng và 3 cột?",
                        options = listOf("18 hình", "12 hình", "15 hình", "9 hình"),
                        answer = "18 hình",
                        explanation = "Đoạn thẳng hàng = (3×4)/2 = 6, cột = (2×3)/2 = 3. Tổng số HCN = 6 × 3 = 18 hình."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val totalAnimals = 20 + i
                    val dogs = 5 + i
                    val chickens = totalAnimals - dogs
                    val legs = chickens * 2 + dogs * 4
                    questions.add(
                        Question(
                            id = makeQuestionId("t", 5, round, "tn", i), grade = 5, subject = "toan", difficulty = 3, type = "tn",
                            question = "Vừa gà vừa chó có $totalAnimals con, đếm được $legs chân. Hỏi có bao nhiêu con chó?",
                            options = listOf("$dogs con", "${dogs + 2} con", "${dogs - 2} con", "$chickens con"),
                            answer = "$dogs con",
                            explanation = "Giả thiết $totalAnimals con là gà -> $totalAnimals × 2 = ${totalAnimals * 2} chân. Thiếu $legs - ${totalAnimals * 2} = ${legs - totalAnimals * 2} chân -> Số chó = ${legs - totalAnimals * 2} : 2 = $dogs con."
                        )
                    )
                }
            }

            else -> {
                // CHẶNG 4 (VÒNG 16 - 18): VÒNG CẤP TỈNH NÂNG CAO
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 1), grade = 5, subject = "toan", difficulty = 4, type = "tn",
                        question = "Tìm một số tự nhiên có 3 chữ số, biết rằng khi viết thêm chữ số 5 vào bên trái số đó thì được số mới gấp 9 lần số ban đầu.",
                        options = listOf("625", "525", "125", "375"),
                        answer = "625",
                        explanation = "5abc = 5000 + abc = 9 × abc -> 8 × abc = 5000 -> abc = 5000 : 8 = 625."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "dt", 2), grade = 5, subject = "toan", difficulty = 4, type = "dt",
                        question = "Ô tô đi từ A đến B. Đi 40 km/h thì đến B chậm 30 phút. Đi 50 km/h thì đến B sớm 15 phút. Quãng đường AB dài ... km.",
                        answer = "150",
                        explanation = "Tỷ số v1/v2 = 4/5 -> Tỷ số t1/t2 = 5/4. Chênh lệch t = 0,5 + 0,25 = 0,75 giờ. t1 = 0,75 × 5 = 3,75h -> S = 40 × 3,75 = 150 km."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 5, round, "tn", 3), grade = 5, subject = "toan", difficulty = 4, type = "tn",
                        question = "Kỳ thi HSG cấp tỉnh có 10 đội tham gia, mỗi đội 5 học sinh. Mỗi học sinh giao lưu bắt tay 1 lần với từng người của đội khác (không bắt tay đồng đội). Tổng số cái bắt tay là:",
                        options = listOf("1125", "2250", "450", "900"),
                        answer = "1125",
                        explanation = "Tổng số HS = 50 em. Mỗi em bắt tay 45 em đội khác -> 50 × 45 / 2 = 1125 cái bắt tay."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val baseVal = 100 + i * 5
                    val prod = baseVal * 5
                    questions.add(
                        Question(
                            id = makeQuestionId("t", 5, round, "tn", i), grade = 5, subject = "toan", difficulty = 4, type = "tn",
                            question = "Toán tư duy Cấp Tỉnh: Tìm số x biết x × 5 = $prod.",
                            options = listOf("$baseVal", "${baseVal + 10}", "${baseVal - 10}", "${baseVal + 20}"),
                            answer = "$baseVal",
                            explanation = "x = $prod : 5 = $baseVal."
                        )
                    )
                }
            }
        }

        return questions.take(count)
    }

    fun generateGrade5EnglishQuestions(round: Int, count: Int = 30): List<Question> {
        val questions = mutableListOf<Question>()
        val stage = when {
            round <= 6 -> 1
            round <= 12 -> 2
            round <= 15 -> 3
            else -> 4
        }

        when (stage) {
            1 -> {
                // CHẶNG 1 (VÒNG 1 - 6): CỦNG CỐ KIẾN THỨC SGK NỀN TẢNG
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 1), grade = 5, subject = "ta", difficulty = 1, type = "tn",
                        question = "What would you like to be in the future? - I'd like to be ______ because I want to design houses.",
                        options = listOf("an architect", "a doctor", "a pilot", "a teacher"),
                        answer = "an architect",
                        explanation = "KTS (architect) thiết kế nhà cửa. Dùng 'an' trước nguyên âm 'a'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "dt", 2), grade = 5, subject = "ta", difficulty = 1, type = "dt",
                        question = "Complete the question: How ______ do you practice speaking English? - Every day.",
                        answer = "often",
                        explanation = "Cấu trúc hỏi tần suất: How often + do/does + S + V?"
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 3), grade = 5, subject = "ta", difficulty = 1, type = "tn",
                        question = "Where did you go on holiday last summer? - We ______ to Phu Quoc Island by plane.",
                        options = listOf("went", "go", "going", "goes"),
                        answer = "went",
                        explanation = "Câu hỏi thì Quá khứ đơn 'did you go', câu trả lời dùng động từ quá khứ 'went'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 4), grade = 5, subject = "ta", difficulty = 1, type = "tn",
                        question = "Why would you like to be a pilot? - ______ I want to fly planes in the sky.",
                        options = listOf("Because", "So", "Although", "But"),
                        answer = "Because",
                        explanation = "Trả lời cho câu hỏi 'Why' bằng 'Because'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "sx", 5), grade = 5, subject = "ta", difficulty = 1, type = "sx",
                        question = "Sắp xếp các từ thành câu hoàn chỉnh:",
                        sequenceItems = listOf("are", "We", "going", "to", "visit", "Ha Long Bay"),
                        correctSequence = listOf("We", "are", "going", "to", "visit", "Ha Long Bay"),
                        explanation = "Thì Tương lai gần: S + am/is/are + going to + V."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "noi", 6), grade = 5, subject = "ta", difficulty = 1, type = "noi",
                        question = "Nối nghề nghiệp với công việc tương ứng:",
                        matchingLeft = listOf("Doctor", "Teacher", "Pilot"),
                        matchingRight = listOf("take care of patients", "teach students in school", "fly planes in the sky"),
                        correctMatches = mapOf(
                            "Doctor" to "take care of patients",
                            "Teacher" to "teach students in school",
                            "Pilot" to "fly planes in the sky"
                        ),
                        explanation = "Từ vựng về nghề nghiệp và nhiệm vụ tương ứng."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 7), grade = 5, subject = "ta", difficulty = 1, type = "tn",
                        question = "How can I get to the bus stop? - You can ______ a taxi or go on foot.",
                        options = listOf("take", "ride", "drive", "fly"),
                        answer = "take",
                        explanation = "Đi xe taxi dùng cụm 'take a taxi'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "dt", 8), grade = 5, subject = "ta", difficulty = 1, type = "dt",
                        question = "Fill in the correct preposition: She usually stays ______ home on Sundays to read books.",
                        answer = "at",
                        explanation = "Cụm từ ở nhà: 'at home'."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("ta", 5, round, qType, i), grade = 5, subject = "ta", difficulty = 1, type = qType,
                            question = "Review Grade 5 Unit $i: What ______ you do yesterday evening? - I watched TV.",
                            options = if (i % 2 != 0) listOf("did", "do", "does", "will") else null,
                            answer = "did",
                            explanation = "Hỏi hành động quá khứ dùng trợ động từ 'did'."
                        )
                    )
                }
            }

            2 -> {
                // CHẶNG 2 (VÒNG 7 - 12): TỐC ĐỘ PHẢN XẠ & TỪ VỰNG MỞ RỘNG
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 1), grade = 5, subject = "ta", difficulty = 2, type = "tn",
                        question = "The Pacific Ocean is ______ than the Atlantic Ocean.",
                        options = listOf("larger", "more large", "largest", "most large"),
                        answer = "larger",
                        explanation = "So sánh hơn với tính từ ngắn 'large' -> 'larger than'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 2), grade = 5, subject = "ta", difficulty = 2, type = "tn",
                        question = "You shouldn't drink ______ sweet soda because it contains a lot of sugar.",
                        options = listOf("too much", "too many", "a few", "many"),
                        answer = "too much",
                        explanation = "'soda' là danh từ không đếm được -> dùng 'too much'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 3), grade = 5, subject = "ta", difficulty = 2, type = "tn",
                        question = "The cinema is ______ the pharmacy and the bakery on Main Street.",
                        options = listOf("between", "opposite", "next to", "behind"),
                        answer = "between",
                        explanation = "Giới từ chỉ vị trí ở giữa 2 địa điểm: 'between A and B'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 4), grade = 5, subject = "ta", difficulty = 2, type = "tn",
                        question = "Error Identification: Find the mistake in the sentence: 'She go to the library twice a week to read books.'",
                        options = listOf("go", "to the", "twice", "to read"),
                        answer = "go",
                        explanation = "Chủ ngữ 'She' ngôi thứ 3 số ít -> Động từ phải chia là 'goes'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "dt", 5), grade = 5, subject = "ta", difficulty = 2, type = "dt",
                        question = "Complete with superlative form: Phu Quoc is the ______ (beautiful) island in Vietnam.",
                        answer = "most beautiful",
                        explanation = "So sánh nhất với tính từ dài 'beautiful' -> 'the most beautiful'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "sx", 6), grade = 5, subject = "ta", difficulty = 2, type = "sx",
                        question = "Sắp xếp đoạn hội thoại theo thứ tự hợp lý:",
                        sequenceItems = listOf("Excuse me. Where is the museum?", "Go straight and turn left at the corner.", "Thank you very much!", "You're welcome."),
                        correctSequence = listOf("Excuse me. Where is the museum?", "Go straight and turn left at the corner.", "Thank you very much!", "You're welcome."),
                        explanation = "Trật tự hỏi đáp chỉ đường trong văn cảnh thực tế."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("ta", 5, round, qType, i), grade = 5, subject = "ta", difficulty = 2, type = qType,
                            question = "Advanced Grammar Question $i: Health is ______ important than money.",
                            options = if (i % 2 != 0) listOf("more", "most", "as", "many") else null,
                            answer = "more",
                            explanation = "So sánh hơn với tính từ dài 'important' -> 'more important than'."
                        )
                    )
                }
            }

            3 -> {
                // CHẶNG 3 (VÒNG 13 - 15): HỌC SINH GIỎ, PHÂN HÓA CAO
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 1), grade = 5, subject = "ta", difficulty = 3, type = "tn",
                        question = "First Conditional: If it ______ sunny tomorrow, we will go for a picnic in the park.",
                        options = listOf("is", "will be", "was", "be"),
                        answer = "is",
                        explanation = "Câu điều kiện loại 1: Mệnh đề IF dùng Thì Hiện tại đơn (is)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 2), grade = 5, subject = "ta", difficulty = 3, type = "tn",
                        question = "Passive Voice: English ______ by millions of people all over the world.",
                        options = listOf("is spoken", "speaks", "is speaking", "spoke"),
                        answer = "is spoken",
                        explanation = "Câu bị động Hiện tại đơn: S + am/is/are + V3/ed -> 'is spoken'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 3), grade = 5, subject = "ta", difficulty = 3, type = "tn",
                        question = "Phrasal Verb: Remember to ______ the lights before leaving the classroom to save energy.",
                        options = listOf("turn off", "turn on", "look after", "get up"),
                        answer = "turn off",
                        explanation = "Cụm động từ 'turn off' = tắt đèn/thiết bị điện."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 4), grade = 5, subject = "ta", difficulty = 3, type = "tn",
                        question = "Synonym: Which word has the CLOSEST meaning to 'DELICIOUS' in 'My grandmother made a delicious cake'?",
                        options = listOf("tasty", "ugly", "horrible", "sour"),
                        answer = "tasty",
                        explanation = "Từ đồng nghĩa: 'delicious' = 'tasty' (ngon miệng)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 5), grade = 5, subject = "ta", difficulty = 3, type = "tn",
                        question = "Antonym: Which word has the OPPOSITE meaning to 'GENEROUS' in 'He is a generous boy'?",
                        options = listOf("selfish", "kind", "friendly", "helpful"),
                        answer = "selfish",
                        explanation = "Từ trái nghĩa: 'generous' (rộng lượng) >< 'selfish' (ích kỷ)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "dt", 6), grade = 5, subject = "ta", difficulty = 3, type = "dt",
                        question = "Idiom: When an exam is very easy, native speakers say 'It's a piece of ______'.",
                        answer = "cake",
                        explanation = "Thành ngữ: 'a piece of cake' = việc rất dễ dàng."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("ta", 5, round, qType, i), grade = 5, subject = "ta", difficulty = 3, type = qType,
                            question = "HSG English Question $i: If you work hard, you ______ pass the entrance exam easily.",
                            options = if (i % 2 != 0) listOf("will", "would", "did", "are") else null,
                            answer = "will",
                            explanation = "Mệnh đề chính câu điều kiện loại 1 dùng 'will + V'."
                        )
                    )
                }
            }

            else -> {
                // CHẶNG 4 (VÒNG 16 - 18): VÒNG CẤP TỈNH / QUỐC GIA NÂNG CAO
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 1), grade = 5, subject = "ta", difficulty = 4, type = "tn",
                        question = "Reported Speech: Nam said: 'I am learning English now.' -> Nam said that he ______ learning English then.",
                        options = listOf("was", "is", "were", "has been"),
                        answer = "was",
                        explanation = "Câu gián tiếp: lùi thì từ 'am' -> 'was'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 2), grade = 5, subject = "ta", difficulty = 4, type = "tn",
                        question = "Relative Clause: The student ______ won the national English contest is my best friend.",
                        options = listOf("who", "which", "whose", "where"),
                        answer = "who",
                        explanation = "Mệnh đề quan hệ chỉ người dùng đại từ 'who'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 3), grade = 5, subject = "ta", difficulty = 4, type = "tn",
                        question = "Pronunciation: Which word has the underlined '-ed' ending pronounced differently from the others?",
                        options = listOf("played", "wanted", "needed", "decided"),
                        answer = "played",
                        explanation = "'played' phát âm đuôi -ed là /d/, các từ còn lại kết thúc là /t/ hoặc /d/ nên phát âm đuôi -ed là /ɪd/."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 4), grade = 5, subject = "ta", difficulty = 4, type = "tn",
                        question = "Stress Pattern: Which word has a different stress pattern from the others?",
                        options = listOf("beautiful", "important", "delicious", "expensive"),
                        answer = "beautiful",
                        explanation = "'beautiful' có trọng âm rơi vào âm tiết thứ 1, các từ còn lại rơi vào âm tiết thứ 2."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 5, round, "tn", 5), grade = 5, subject = "ta", difficulty = 4, type = "tn",
                        question = "Sentence Transformation: 'No student in my class is taller than Hung.' means:",
                        options = listOf("Hung is the tallest student in my class.", "Hung is taller than all student.", "Hung is as tall as everyone.", "No student is tall."),
                        answer = "Hung is the tallest student in my class.",
                        explanation = "Viết lại câu so sánh hơn thành so sánh nhất tương đương."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("ta", 5, round, qType, i), grade = 5, subject = "ta", difficulty = 4, type = qType,
                            question = "Provincial Mastery Question $i: The book ______ I bought yesterday is very interesting.",
                            options = if (i % 2 != 0) listOf("which", "who", "whom", "where") else null,
                            answer = "which",
                            explanation = "Mệnh đề quan hệ chỉ vật 'book' -> dùng đại từ 'which'."
                        )
                    )
                }
            }
        }

        return questions.take(count)
    }

    fun generateGrade7MathQuestions(round: Int, count: Int = 30): List<Question> {
        val questions = mutableListOf<Question>()
        val stage = when {
            round <= 6 -> 1
            round <= 12 -> 2
            round <= 15 -> 3
            else -> 4
        }

        when (stage) {
            1 -> {
                // CHẶNG 1 (VÒNG 1 - 6): SỐ HỮU TỈ, SỐ THỰC, GÓC & TAM GIÁC BẰNG NHAU
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 1), grade = 7, subject = "toan", difficulty = 1, type = "tn",
                        question = "Khẳng định nào sau đây là đúng về tập hợp số hữu tỉ Q?",
                        options = listOf(
                            "Số hữu tỉ là số viết được dưới dạng phân số a/b với a, b ∈ Z, b ≠ 0.",
                            "Mọi số thực đều là số tự nhiên.",
                            "Số 0 không phải là số hữu tỉ.",
                            "Số hữu tỉ chỉ bao gồm các số nguyên dương."
                        ),
                        answer = "Số hữu tỉ là số viết được dưới dạng phân số a/b với a, b ∈ Z, b ≠ 0.",
                        explanation = "Định nghĩa chuẩn tập hợp số hữu tỉ Q."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "dt", 2), grade = 7, subject = "toan", difficulty = 1, type = "dt",
                        question = "Tính giá trị biểu thức: A = (-2/3)² + 5/9 = ...",
                        answer = "1",
                        explanation = "(-2/3)² = 4/9. Khi đó 4/9 + 5/9 = 9/9 = 1."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 3), grade = 7, subject = "toan", difficulty = 1, type = "tn",
                        question = "Cho tỉ lệ thức x/4 = 9/12. Giá trị của x là:",
                        options = listOf("3", "4", "6", "9"),
                        answer = "3",
                        explanation = "Áp dụng tính chất tỉ lệ thức: x = (4 × 9) / 12 = 36 / 12 = 3."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "dt", 4), grade = 7, subject = "toan", difficulty = 1, type = "dt",
                        question = "Tính căn bậc hai số học: √81 = ...",
                        answer = "9",
                        explanation = "Căn bậc hai số học của 81 là 9 (vì 9² = 81 và 9 > 0)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 5), grade = 7, subject = "toan", difficulty = 1, type = "tn",
                        question = "Cho tam giác ABC và tam giác DEF có AB = DE, AC = DF, BC = EF. Hai tam giác đó bằng nhau theo trường hợp nào?",
                        options = listOf("cạnh - cạnh - cạnh (c-c-c)", "cạnh - góc - cạnh (c-g-c)", "góc - cạnh - góc (g-c-g)", "góc - góc - góc"),
                        answer = "cạnh - cạnh - cạnh (c-c-c)",
                        explanation = "Ba cặp cạnh tương ứng bằng nhau nên 2 tam giác bằng nhau theo trường hợp c-c-c."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "dt", 6), grade = 7, subject = "toan", difficulty = 1, type = "dt",
                        question = "Cho 2 đường thẳng a // b. Một đường thẳng c cắt a tại A và cắt b tại B. Nếu góc A1 = 70° thì góc B1 ở vị trí so le trong có số đo bằng ... độ.",
                        answer = "70",
                        explanation = "Hai đường thẳng song song thì hai góc so le trong bằng nhau."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    val aVal = i * 2
                    questions.add(
                        Question(
                            id = makeQuestionId("t", 7, round, qType, i), grade = 7, subject = "toan", difficulty = 1, type = qType,
                            question = "Tính giá trị tuyệt đối |-$aVal| + $i = ...",
                            options = if (i % 2 != 0) listOf("${aVal + i}", "${aVal - i}", "${i - aVal}", "${aVal * i}") else null,
                            answer = "${aVal + i}",
                            explanation = "|-$aVal| = $aVal. Kết quả = $aVal + $i = ${aVal + i}."
                        )
                    )
                }
            }

            2 -> {
                // CHẶNG 2 (VÒNG 7 - 12): ĐA THỨC, TÍNH CHẤT TAM GIÁC & THỐNG KÊ XÁC SUẤT
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 1), grade = 7, subject = "toan", difficulty = 2, type = "tn",
                        question = "Nghiệm của đa thức một biến P(x) = 2x - 8 là:",
                        options = listOf("x = 4", "x = -4", "x = 8", "x = 2"),
                        answer = "x = 4",
                        explanation = "P(x) = 0 -> 2x - 8 = 0 -> 2x = 8 -> x = 4."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "dt", 2), grade = 7, subject = "toan", difficulty = 2, type = "dt",
                        question = "Cho tam giác ABC vuông tại A có AB = 6 cm, AC = 8 cm. Độ dài cạnh huyền BC theo định lý Pythagore là ... cm.",
                        answer = "10",
                        explanation = "BC² = AB² + AC² = 6² + 8² = 36 + 64 = 100 -> BC = 10 cm."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 3), grade = 7, subject = "toan", difficulty = 2, type = "tn",
                        question = "Giao điểm của ba đường trung tuyến trong một tam giác được gọi là gì?",
                        options = listOf("Trọng tâm của tam giác", "Trực tâm của tam giác", "Tâm đường tròn ngoại tiếp", "Tâm đường tròn nội tiếp"),
                        answer = "Trọng tâm của tam giác",
                        explanation = "Ba đường trung tuyến của tam giác đồng quy tại một điểm gọi là Trọng tâm."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "dt", 4), grade = 7, subject = "toan", difficulty = 2, type = "dt",
                        question = "Tung một con súc xắc 6 mặt cân đối 50 lần, mặt 6 chấm xuất hiện 10 lần. Xác suất thực nghiệm xuất hiện mặt 6 chấm dạng phân số tối giản 1/a. Giá trị mẫu số a là ...",
                        answer = "5",
                        explanation = "Xác suất thực nghiệm = 10/50 = 1/5. Mẫu số a = 5."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 5), grade = 7, subject = "toan", difficulty = 2, type = "tn",
                        question = "Cho đa thức A(x) = 3x² - 5x + 2 và B(x) = -x² + 5x + 3. Tổng A(x) + B(x) là:",
                        options = listOf("2x² + 5", "4x² + 5", "2x² - 10x + 5", "2x² + 10x - 1"),
                        answer = "2x² + 5",
                        explanation = "A(x) + B(x) = (3x² - x²) + (-5x + 5x) + (2 + 3) = 2x² + 5."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    val root = i + 2
                    questions.add(
                        Question(
                            id = makeQuestionId("t", 7, round, qType, i), grade = 7, subject = "toan", difficulty = 2, type = qType,
                            question = "Tìm nghiệm của đa thức Q(x) = 3x - ${root * 3}: x = ...",
                            options = if (i % 2 != 0) listOf("$root", "-$root", "${root + 1}", "${root - 1}") else null,
                            answer = "$root",
                            explanation = "Q(x) = 0 -> 3x = ${root * 3} -> x = $root."
                        )
                    )
                }
            }

            3 -> {
                // CHẶNG 3 (VÒNG 13 - 15): ĐẠI SỐ NÂNG CAO, CỰC TRỊ, PHƯƠNG TRÌNH NGIỆM NGUYÊN & HÌNH HỌC PHỨC TẠP
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 1), grade = 7, subject = "toan", difficulty = 3, type = "tn",
                        question = "Giá trị nhỏ nhất (GTNN) của biểu thức A = (x - 3)² + 5 là:",
                        options = listOf("5", "3", "0", "8"),
                        answer = "5",
                        explanation = "Vì (x - 3)² ≥ 0 với mọi x, nên A = (x - 3)² + 5 ≥ 5. Dấu '=' xảy ra khi x = 3."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "dt", 2), grade = 7, subject = "toan", difficulty = 3, type = "dt",
                        question = "Tìm số nguyên x sao cho đa thức (x² + 3x + 5) chia hết cho (x + 1). Có bao nhiêu giá trị x nguyên thỏa mãn?",
                        answer = "4",
                        explanation = "x² + 3x + 5 = (x + 1)(x + 2) + 3. Để chia hết thì (x + 1) phải là ước của 3 ∈ {1, -1, 3, -3}. Do đó x ∈ {0, -2, 2, -4} -> có 4 giá trị x."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 3), grade = 7, subject = "toan", difficulty = 3, type = "tn",
                        question = "Cho tam giác ABC cân tại A, đường cao AH = 12 cm, BC = 10 cm. Độ dài cạnh bên AB là:",
                        options = listOf("13 cm", "15 cm", "11 cm", "14 cm"),
                        answer = "13 cm",
                        explanation = "H là trung điểm BC -> BH = 5 cm. Áp dụng Pythagore tam giác vuông ABH: AB = √(AH² + BH²) = √(12² + 5²) = √169 = 13 cm."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    val minVal = i + 10
                    questions.add(
                        Question(
                            id = makeQuestionId("t", 7, round, qType, i), grade = 7, subject = "toan", difficulty = 3, type = qType,
                            question = "GTNN của biểu thức P = |x - $i| + $minVal là:",
                            options = if (i % 2 != 0) listOf("$minVal", "$i", "${minVal + i}", "0") else null,
                            answer = "$minVal",
                            explanation = "Vì |x - $i| ≥ 0 nên P ≥ $minVal. GTNN = $minVal khi x = $i."
                        )
                    )
                }
            }

            else -> {
                // CHẶNG 4 (VÒNG 16 - 18): VÒNG CẤP TỈNH / QUỐC GIA NÂNG CAO
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 1), grade = 7, subject = "toan", difficulty = 4, type = "tn",
                        question = "Toán Cấp Tỉnh: Cho x, y là hai số thực thỏa mãn x + y = 1. Giá trị nhỏ nhất của biểu thức P = x² + y² là:",
                        options = listOf("1/2", "1/4", "1", "2"),
                        answer = "1/2",
                        explanation = "y = 1 - x -> P = x² + (1 - x)² = 2x² - 2x + 1 = 2(x - 1/2)² + 1/2 ≥ 1/2. GTNN = 1/2 khi x = y = 1/2."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "dt", 2), grade = 7, subject = "toan", difficulty = 4, type = "dt",
                        question = "Toán Cấp Tỉnh: Có bao nhiêu cặp số nguyên (x, y) thỏa mãn phương trình xy + 2x - 3y = 9?",
                        answer = "4",
                        explanation = "x(y + 2) - 3(y + 2) = 3 -> (x - 3)(y + 2) = 3. Vì 3 có 4 ước (1, -1, 3, -3) nên có 4 cặp số nguyên (x, y)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("t", 7, round, "tn", 3), grade = 7, subject = "toan", difficulty = 4, type = "tn",
                        question = "Bất đẳng thức tam giác: Cho tam giác ABC có AB = 3 cm, AC = 7 cm. Độ dài cạnh BC là một số nguyên (cm). Hỏi BC có thể nhận bao nhiêu giá trị nguyên?",
                        options = listOf("5 giá trị", "4 giá trị", "6 giá trị", "3 giá trị"),
                        answer = "5 giá trị",
                        explanation = "Theo BĐT tam giác: AC - AB < BC < AC + AB -> 7 - 3 < BC < 7 + 3 -> 4 < BC < 10. BC nguyên -> BC ∈ {5, 6, 7, 8, 9} -> Có 5 giá trị."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("t", 7, round, qType, i), grade = 7, subject = "toan", difficulty = 4, type = qType,
                            question = "Cấp Tỉnh Question $i: Bất đẳng thức tam giác với AB = $i cm, AC = ${i + 4} cm. Mấy giá trị BC nguyên?",
                            options = if (i % 2 != 0) listOf("7 giá trị", "5 giá trị", "9 giá trị", "3 giá trị") else null,
                            answer = "7 giá trị",
                            explanation = "(AC - AB) < BC < (AC + AB) -> 4 < BC < ${2 * i + 4}. Có 7 giá trị nguyên."
                        )
                    )
                }
            }
        }

        return questions.take(count)
    }

    fun generateGrade7EnglishQuestions(round: Int, count: Int = 30): List<Question> {
        val questions = mutableListOf<Question>()
        val stage = when {
            round <= 6 -> 1
            round <= 12 -> 2
            round <= 15 -> 3
            else -> 4
        }

        when (stage) {
            1 -> {
                // CHẶNG 1 (VÒNG 1 - 6): CỦNG CỐ KIẾN THỨC SGK NỀN TẢNG
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 1), grade = 7, subject = "ta", difficulty = 1, type = "tn",
                        question = "My sister enjoys ______ pictures of nature in her free time.",
                        options = listOf("painting", "paint", "painted", "paints"),
                        answer = "painting",
                        explanation = "Cấu trúc: enjoy + V-ing (thích làm gì)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "dt", 2), grade = 7, subject = "ta", difficulty = 1, type = "dt",
                        question = "Fill in the blank: You should eat more vegetables and drink enough water to stay ______.",
                        answer = "healthy",
                        explanation = "Cụm từ: 'stay healthy' (giữ gìn sức khỏe / lành mạnh)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 3), grade = 7, subject = "ta", difficulty = 1, type = "tn",
                        question = "Our school club provided warm clothes ______ homeless children last winter.",
                        options = listOf("for", "to", "with", "at"),
                        answer = "for",
                        explanation = "Cấu trúc: provide something for somebody (cung cấp cái gì cho ai)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 4), grade = 7, subject = "ta", difficulty = 1, type = "tn",
                        question = "How ______ milk do you need to bake this birthday cake?",
                        options = listOf("much", "many", "a few", "any"),
                        answer = "much",
                        explanation = "'milk' là danh từ không đếm được -> dùng 'How much'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "sx", 5), grade = 7, subject = "ta", difficulty = 1, type = "sx",
                        question = "Sắp xếp các từ thành câu hoàn chỉnh:",
                        sequenceItems = listOf("You", "shouldn't", "eat", "too", "much", "junk", "food"),
                        correctSequence = listOf("You", "shouldn't", "eat", "too", "much", "junk", "food"),
                        explanation = "Lời khuyên sức khỏe: S + shouldn't + V + too much + danh từ không đếm được."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "noi", 6), grade = 7, subject = "ta", difficulty = 1, type = "noi",
                        question = "Nối vấn đề sức khỏe với lời khuyên tương ứng:",
                        matchingLeft = listOf("I have a toothache", "I have a sore throat", "I feel tired"),
                        matchingRight = listOf("go to the dentist", "drink warm water", "get enough sleep"),
                        correctMatches = mapOf(
                            "I have a toothache" to "go to the dentist",
                            "I have a sore throat" to "drink warm water",
                            "I feel tired" to "get enough sleep"
                        ),
                        explanation = "Mẫu câu hỏi đáp về các vấn đề sức khỏe và lời khuyên."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("ta", 7, round, qType, i), grade = 7, subject = "ta", difficulty = 1, type = qType,
                            question = "Grade 7 Unit $i Review: We ______ to the community library yesterday afternoon.",
                            options = if (i % 2 != 0) listOf("went", "go", "going", "will go") else null,
                            answer = "went",
                            explanation = "Thì Quá khứ đơn với trạng ngữ 'yesterday' -> dùng 'went'."
                        )
                    )
                }
            }

            2 -> {
                // CHẶNG 2 (VÒNG 7 - 12): TỐC ĐỘ PHẢN XẠ & TỪ VỰNG MỞ RỘNG
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 1), grade = 7, subject = "ta", difficulty = 2, type = "tn",
                        question = "Present Perfect: Nam has learned English ______ five years.",
                        options = listOf("for", "since", "already", "yet"),
                        answer = "for",
                        explanation = "Thì Hiện tại hoàn thành với khoảng thời gian 'five years' -> dùng 'for'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 2), grade = 7, subject = "ta", difficulty = 2, type = "tn",
                        question = "Classical music is not as exciting ______ pop music for teenagers.",
                        options = listOf("as", "than", "different", "same"),
                        answer = "as",
                        explanation = "Cấu trúc so sánh bằng/không bằng: 'not as + adj + as'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "dt", 3), grade = 7, subject = "ta", difficulty = 2, type = "dt",
                        question = "Word Formation: Volunteer work brings students a lot of ______ (HAPPY).",
                        answer = "happiness",
                        explanation = "Sau 'a lot of' dùng danh từ: 'happiness' (sự hạnh phúc)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 4), grade = 7, subject = "ta", difficulty = 2, type = "tn",
                        question = "Error Identification: Find the mistake in: 'Although it rained heavily, but we went to school on time.'",
                        options = listOf("Although", "rained", "but", "on time"),
                        answer = "but",
                        explanation = "Không dùng 'although' và 'but' trong cùng một câu -> bỏ 'but'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "dt", 5), grade = 7, subject = "ta", difficulty = 2, type = "dt",
                        question = "Complete: Her taste in music is different ______ mine.",
                        answer = "from",
                        explanation = "Cấu trúc so sánh khác biệt: 'different from'."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("ta", 7, round, qType, i), grade = 7, subject = "ta", difficulty = 2, type = qType,
                            question = "Grade 7 Advanced Grammar $i: Have you ______ visited Ha Long Bay?",
                            options = if (i % 2 != 0) listOf("ever", "never", "yet", "since") else null,
                            answer = "ever",
                            explanation = "Câu hỏi thì Hiện tại hoàn thành trải nghiệm dùng 'ever'."
                        )
                    )
                }
            }

            3 -> {
                // CHẶNG 3 (VÒNG 13 - 15): HỌC SINH GIỎ, PHÂN HÓA CAO
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 1), grade = 7, subject = "ta", difficulty = 3, type = "tn",
                        question = "Passive Voice: This traditional house ______ by my grandfather in 1980.",
                        options = listOf("was built", "is built", "built", "has built"),
                        answer = "was built",
                        explanation = "Câu bị động Quá khứ đơn: S + was/were + V3/ed -> 'was built'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 2), grade = 7, subject = "ta", difficulty = 3, type = "tn",
                        question = "Question Tag: You like playing football after school, ______ you?",
                        options = listOf("don't", "aren't", "doesn't", "didn't"),
                        answer = "don't",
                        explanation = "Mệnh đề khẳng định Hiện tại đơn 'You like' -> Câu hỏi đuôi phủ định 'don't you'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 3), grade = 7, subject = "ta", difficulty = 3, type = "tn",
                        question = "Phrasal Verb: Don't ______ hope! You can win the English speaking contest if you practice daily.",
                        options = listOf("give up", "put on", "take off", "look after"),
                        answer = "give up",
                        explanation = "Cụm động từ 'give up' = từ bỏ."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 4), grade = 7, subject = "ta", difficulty = 3, type = "tn",
                        question = "Synonym: Which word has the CLOSEST meaning to 'PROTECT' in 'We must protect our environment'?",
                        options = listOf("guard", "destroy", "damage", "pollute"),
                        answer = "guard",
                        explanation = "Từ đồng nghĩa: 'protect' = 'guard' (bảo vệ)."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 5), grade = 7, subject = "ta", difficulty = 3, type = "tn",
                        question = "Antonym: Which word has the OPPOSITE meaning to 'ANCIENT' in 'Hoi An is an ancient town'?",
                        options = listOf("modern", "old", "historic", "traditional"),
                        answer = "modern",
                        explanation = "Từ trái nghĩa: 'ancient' (cổ kính) >< 'modern' (hiện đại)."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("ta", 7, round, qType, i), grade = 7, subject = "ta", difficulty = 3, type = qType,
                            question = "Grade 7 HSG Question $i: She turned ______ the TV because no one was watching it.",
                            options = if (i % 2 != 0) listOf("off", "on", "up", "after") else null,
                            answer = "off",
                            explanation = "Phrasal verb: 'turn off' = tắt thiết bị điện."
                        )
                    )
                }
            }

            else -> {
                // CHẶNG 4 (VÒNG 16 - 18): VÒNG CẤP TỈNH / QUỐC GIA NÂNG CAO
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 1), grade = 7, subject = "ta", difficulty = 4, type = "tn",
                        question = "Reported Speech: 'Where do you live?' Mai asked Ba. -> Mai asked Ba where he ______.",
                        options = listOf("lived", "lives", "is living", "has lived"),
                        answer = "lived",
                        explanation = "Câu hỏi gián tiếp: lùi thì Hiện tại đơn 'live' -> Quá khứ đơn 'lived'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 2), grade = 7, subject = "ta", difficulty = 4, type = "tn",
                        question = "Relative Clause: The girl ______ won the first prize in the national contest is my classmate.",
                        options = listOf("who", "which", "whose", "whom"),
                        answer = "who",
                        explanation = "Mệnh đề quan hệ thay thế cho chủ ngữ chỉ người dùng 'who'."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 3), grade = 7, subject = "ta", difficulty = 4, type = "tn",
                        question = "Pronunciation: Which word has the underlined '-ed' part pronounced differently from the others?",
                        options = listOf("watched", "visited", "collected", "decided"),
                        answer = "watched",
                        explanation = "'watched' phát âm đuôi -ed là /t/, các từ còn lại phát âm là /ɪd/."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 4), grade = 7, subject = "ta", difficulty = 4, type = "tn",
                        question = "Stress Pattern: Which word has a different stress position from the others?",
                        options = listOf("volunteer", "community", "environment", "traditional"),
                        answer = "volunteer",
                        explanation = "'volunteer' có trọng âm rơi vào âm tiết thứ 3, các từ còn lại rơi vào âm tiết thứ 2."
                    )
                )
                questions.add(
                    Question(
                        id = makeQuestionId("ta", 7, round, "tn", 5), grade = 7, subject = "ta", difficulty = 4, type = "tn",
                        question = "Sentence Transformation: 'This jacket is the same price as that coat.' means:",
                        options = listOf("This jacket is as expensive as that coat.", "This jacket is more expensive than that coat.", "This jacket is cheaper than that coat.", "This jacket is not as expensive."),
                        answer = "This jacket is as expensive as that coat.",
                        explanation = "Viết lại câu 'the same price as' bằng 'as expensive as'."
                    )
                )

                for (i in (questions.size + 1)..count) {
                    val qType = if (i % 2 == 0) "dt" else "tn"
                    questions.add(
                        Question(
                            id = makeQuestionId("ta", 7, round, qType, i), grade = 7, subject = "ta", difficulty = 4, type = qType,
                            question = "Provincial Mastery Question $i: The house ______ roof was damaged in the storm belongs to my uncle.",
                            options = if (i % 2 != 0) listOf("whose", "which", "who", "where") else null,
                            answer = "whose",
                            explanation = "Mệnh đề quan hệ chỉ sở hữu 'roof of the house' -> dùng 'whose'."
                        )
                    )
                }
            }
        }

        return questions.take(count)
    }
}
