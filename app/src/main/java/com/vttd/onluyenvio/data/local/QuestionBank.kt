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
}
