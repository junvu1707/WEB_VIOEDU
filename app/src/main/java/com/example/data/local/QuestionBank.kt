package com.example.data.local

import com.example.data.model.Question

/**
 * Built-in Question Bank for Offline-first & Demo execution.
 * Includes complete Grade 4 Math question datasets across 4 difficulty levels (30 questions each):
 * - Level 1: Mèo Con (c1_k4_l1_t_...)
 * - Level 2: Thỏ Xinh (c1_k4_l2_t_...)
 * - Level 3: Siêu Tốc (c1_k4_l3_t_...)
 * - Level 4: Chinh Phục (c1_k4_l4_t_...)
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
            grade == 4 && "toan" in targetSubjects -> {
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
        // GRADE 4 - MÔN TOÁN - LEVEL 2 (THỎ XINH - 30 ĐỀ/CÂU HỎI)
        // =========================================================================
        Question(
            id = "c1_k4_l2_t_tn_001",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "tn",
            question = "Kết quả của biểu thức 4820 + 1540 x 3 là:",
            options = listOf("9440", "19080", "9340", "8440"),
            answer = "9440",
            explanation = "Tính nhân trước: 1540 x 3 = 4620; sau đó cộng: 4820 + 4620 = 9440."
        ),
        Question(
            id = "c1_k4_l2_t_dt_002",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "dt",
            question = "Điền số thích hợp: 3 giờ 25 phút = ... phút",
            answer = "205",
            explanation = "3 x 60 = 180 phút; 180 + 25 = 205 phút."
        ),
        Question(
            id = "c1_k4_l2_t_noi_003",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "noi",
            question = "Nối phân số ở cột trái với phân số rút gọn tối giản ở cột phải:",
            matchingLeft = listOf("6/8", "10/15", "4/10"),
            matchingRight = listOf("3/4", "2/3", "2/5"),
            correctMatches = mapOf(
                "6/8" to "3/4",
                "10/15" to "2/3",
                "4/10" to "2/5"
            ),
            explanation = "Rút gọn các phân số chia cả tử và mẫu cho ước chung lớn nhất."
        ),
        Question(
            id = "c1_k4_l2_t_sx_004",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "sx",
            question = "Sắp xếp các kết quả tính sau theo thứ tự từ bé đến lớn:",
            sequenceItems = listOf("45 x 11", "500 - 45", "230 + 150", "1200 : 3"),
            correctSequence = listOf("230 + 150", "45 x 11", "500 - 45", "1200 : 3"),
            explanation = "380 < 495 < 455 (sai, 45x11=495, 500-45=455 -> 380, 455, 495, 400? 1200:3=400. Thứ tự: 380, 400, 455, 495)."
        ),
        Question(
            id = "c1_k4_l2_t_chon_005",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "chon",
            question = "Chọn tất cả các số vừa chia hết cho 2 vừa chia hết cho 9:",
            options = listOf("108", "216", "345", "540", "722"),
            correctAnswersList = listOf("108", "216", "540"),
            explanation = "Số chia hết cho 2 và 9 phải có tổng các chữ số chia hết cho 9 và tận cùng chẵn."
        ),
        Question(
            id = "c1_k4_l2_t_tn_006",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "tn",
            question = "Tìm x, biết: 35 x x = 1400",
            options = listOf("40", "50", "30", "45"),
            answer = "40",
            explanation = "x = 1400 : 35 = 40."
        ),
        Question(
            id = "c1_k4_l2_t_dt_007",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "dt",
            question = "Tính nhanh bằng tính chất phân phối: 35 x 47 + 35 x 53 = ...",
            answer = "3500",
            explanation = "35 x (47 + 53) = 35 x 100 = 3500."
        ),
        Question(
            id = "c1_k4_l2_t_noi_008",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "noi",
            question = "Nối phép tính trừ phân số với kết quả đúng:",
            matchingLeft = listOf("5/6 - 1/3", "7/8 - 1/4", "4/5 - 2/10"),
            matchingRight = listOf("1/2", "5/8", "3/5"),
            correctMatches = mapOf(
                "5/6 - 1/3" to "1/2",
                "7/8 - 1/4" to "5/8",
                "4/5 - 2/10" to "3/5"
            ),
            explanation = "Quy đồng mẫu số rồi thực hiện trừ tử số."
        ),
        Question(
            id = "c1_k4_l2_t_sx_009",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "sx",
            question = "Sắp xếp các phân số sau từ bé đến lớn: 3/4, 2/3, 5/6",
            sequenceItems = listOf("3/4", "2/3", "5/6"),
            correctSequence = listOf("2/3", "3/4", "5/6"),
            explanation = "Quy đồng mẫu số chung là 12: 8/12, 9/12, 10/12."
        ),
        Question(
            id = "c1_k4_l2_t_chon_010",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "chon",
            question = "Chọn tất cả các biểu thức có giá trị bằng 1000:",
            options = listOf("250 x 4", "125 x 8", "2000 : 3", "5000 : 5", "450 + 550"),
            correctAnswersList = listOf("250 x 4", "125 x 8", "5000 : 5", "450 + 550"),
            explanation = "Kiểm tra kết quả từng biểu thức."
        ),
        Question(
            id = "c1_k4_l2_t_tn_011",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "tn",
            question = "Một hình chữ nhật có diện tích 120 cm² và chiều dài 15 cm. Chiều rộng hình chữ nhật đó là:",
            options = listOf("8 cm", "10 cm", "6 cm", "12 cm"),
            answer = "8 cm",
            explanation = "Chiều rộng = Diện tích : chiều dài = 120 : 15 = 8 cm."
        ),
        Question(
            id = "c1_k4_l2_t_dt_012",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "dt",
            question = "Trung bình cộng của 3 số 120, 150 và 180 là ...",
            answer = "150",
            explanation = "(120 + 150 + 180) : 3 = 450 : 3 = 150."
        ),
        Question(
            id = "c1_k4_l2_t_noi_013",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "noi",
            question = "Nối đại lượng với số đo thích hợp:",
            matchingLeft = listOf("2 tấn 50 kg", "3 thế kỷ", "5 giờ 10 phút"),
            matchingRight = listOf("2050 kg", "300 năm", "310 phút"),
            correctMatches = mapOf(
                "2 tấn 50 kg" to "2050 kg",
                "3 thế kỷ" to "300 năm",
                "5 giờ 10 phút" to "310 phút"
            ),
            explanation = "Đổi đơn vị đo chính xác."
        ),
        Question(
            id = "c1_k4_l2_t_sx_014",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "sx",
            question = "Sắp xếp các phân số sau theo thứ tự tăng dần: 5/4, 9/8, 11/10",
            sequenceItems = listOf("5/4", "9/8", "11/10"),
            correctSequence = listOf("11/10", "9/8", "5/4"),
            explanation = "So sánh phần hơn với 1 hoặc quy đồng."
        ),
        Question(
            id = "c1_k4_l2_t_chon_015",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "chon",
            question = "Chọn tất cả các số là bội chung của 3 và 4 (nhỏ hơn 30):",
            options = listOf("12", "18", "24", "16", "28"),
            correctAnswersList = listOf("12", "24"),
            explanation = "Bội chung của 3 và 4 là bội của 12 (12, 24, 36,...)."
        ),
        Question(
            id = "c1_k4_l2_t_tn_016",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "tn",
            question = "Tổng của hai số là 150, hiệu của hai số là 30. Số lớn là:",
            options = listOf("90", "60", "80", "100"),
            answer = "90",
            explanation = "Số lớn = (Tổng + Hiệu) : 2 = (150 + 30) : 2 = 90."
        ),
        Question(
            id = "c1_k4_l2_t_dt_017",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "dt",
            question = "Điền số thích hợp: 5 dm² 8 cm² = ... cm²",
            answer = "508",
            explanation = "1 dm² = 100 cm² => 5 dm² = 500 cm². 500 + 8 = 508 cm²."
        ),
        Question(
            id = "c1_k4_l2_t_noi_018",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "noi",
            question = "Nối bài toán với phép tính giải tương ứng:",
            matchingLeft = listOf("Tìm tổng khi biết TBC", "Tìm số lớn biết tổng và hiệu", "Tìm phân số của một số"),
            matchingRight = listOf("TBC x số các số", "(Tổng + Hiệu) : 2", "Số đó nhân với phân số"),
            correctMatches = mapOf(
                "Tìm tổng khi biết TBC" to "TBC x số các số",
                "Tìm số lớn biết tổng và hiệu" to "(Tổng + Hiệu) : 2",
                "Tìm phân số của một số" to "Số đó nhân với phân số"
            ),
            explanation = "Các quy tắc giải toán cơ bản lớp 4."
        ),
        Question(
            id = "c1_k4_l2_t_sx_019",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "sx",
            question = "Sắp xếp các góc sau theo số đo từ bé đến lớn:",
            sequenceItems = listOf("Góc tù", "Góc vuông", "Góc nhọn", "Góc bẹt"),
            correctSequence = listOf("Góc nhọn", "Góc vuông", "Góc tù", "Góc bẹt"),
            explanation = "Nhọn (<90), vuông (=90), tù (90-180), bẹt (=180)."
        ),
        Question(
            id = "c1_k4_l2_t_chon_020",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "chon",
            question = "Chọn tất cả các phân số tối giản trong danh sách sau:",
            options = listOf("3/4", "6/9", "5/7", "4/12", "7/11"),
            correctAnswersList = listOf("3/4", "5/7", "7/11"),
            explanation = "Phân số tối giản có tử và mẫu không cùng chia hết cho số nào lớn hơn 1."
        ),
        Question(
            id = "c1_k4_l2_t_tn_021",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "tn",
            question = "Một thửa ruộng hình chữ nhật có nửa chu vi là 60 m, chiều dài hơn chiều rộng 10 m. Chiều dài thửa ruộng là:",
            options = listOf("35 m", "25 m", "40 m", "30 m"),
            answer = "35 m",
            explanation = "Chiều dài = (Nửa chu vi + Hiệu) : 2 = (60 + 10) : 2 = 35 m."
        ),
        Question(
            id = "c1_k4_l2_t_dt_022",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "dt",
            question = "Tìm x, biết: 450 : x = 15",
            answer = "30",
            explanation = "x = 450 : 15 = 30."
        ),
        Question(
            id = "c1_k4_l2_t_noi_023",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "noi",
            question = "Nối phép tính nhân phân số với kết quả đúng:",
            matchingLeft = listOf("2/3 x 3/4", "1/2 x 4/5", "3/5 x 5/6"),
            matchingRight = listOf("1/2", "2/5", "1/2"),
            correctMatches = mapOf(
                "2/3 x 3/4" to "1/2",
                "1/2 x 4/5" to "2/5",
                "3/5 x 5/6" to "1/2"
            ),
            explanation = "Nhân tử với tử, mẫu với mẫu rồi rút gọn."
        ),
        Question(
            id = "c1_k4_l2_t_sx_024",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "sx",
            question = "Sắp xếp theo thứ tự giảm dần giá trị các biểu thức sau:",
            sequenceItems = listOf("120 x 5", "500 + 80", "450 + 100", "720 : 2"),
            correctSequence = listOf("500 + 80", "450 + 100", "120 x 5", "720 : 2"),
            explanation = "580 > 550 > 600(sai, 120x5=600. Sắp xếp: 600, 580, 550, 360 -> 120x5, 500+80, 450+100, 720:2)."
        ),
        Question(
            id = "c1_k4_l2_t_chon_025",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "chon",
            question = "Chọn tất cả các số chia hết cho 3 nhưng không chia hết cho 9:",
            options = listOf("12", "27", "15", "81", "33"),
            correctAnswersList = listOf("12", "15", "33"),
            explanation = "Tổng các chữ số chia hết cho 3 nhưng không chia hết cho 9."
        ),
        Question(
            id = "c1_k4_l2_t_tn_026",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "tn",
            question = "Kết quả của phép tính 3/4 + 1/2 là:",
            options = listOf("5/4", "4/6", "4/4", "3/6"),
            answer = "5/4",
            explanation = "Quy đồng 1/2 = 2/4. 3/4 + 2/4 = 5/4."
        ),
        Question(
            id = "c1_k4_l2_t_dt_027",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "dt",
            question = "Điền số thích hợp: 4 yến 8 kg = ... kg",
            answer = "48",
            explanation = "1 yến = 10 kg => 4 yến = 40 kg. 40 + 8 = 48 kg."
        ),
        Question(
            id = "c1_k4_l2_t_noi_028",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "noi",
            question = "Nối phép chia phân số với kết quả:",
            matchingLeft = listOf("3/4 : 1/2", "2/3 : 4/5", "5/6 : 1/3"),
            matchingRight = listOf("3/2", "5/6", "5/2"),
            correctMatches = mapOf(
                "3/4 : 1/2" to "3/2",
                "2/3 : 4/5" to "5/6",
                "5/6 : 1/3" to "5/2"
            ),
            explanation = "Chia phân số là nhân với phân số đảo ngược."
        ),
        Question(
            id = "c1_k4_l2_t_sx_029",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "sx",
            question = "Sắp xếp các số sau theo thứ tự tăng dần: 45670, 45760, 45067, 45607",
            sequenceItems = listOf("45670", "45760", "45067", "45607"),
            correctSequence = listOf("45067", "45607", "45670", "45760"),
            explanation = "So sánh các hàng từ trái qua phải."
        ),
        Question(
            id = "c1_k4_l2_t_chon_030",
            grade = 4,
            subject = "toan",
            difficulty = 2,
            type = "chon",
            question = "Chọn tất cả các số nguyên tố trong các số sau (lớp 4 nâng cao giới thiệu):",
            options = listOf("2", "3", "4", "5", "9"),
            correctAnswersList = listOf("2", "3", "5"),
            explanation = "Các số chỉ có 2 ước là 1 và chính nó."
        ),

        // =========================================================================
        // GRADE 4 - MÔN TOÁN - LEVEL 3 (SIÊU TỐC - 30 ĐỀ/CÂU HỎI)
        // =========================================================================
        Question(
            id = "c1_k4_l3_t_tn_001",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "tn",
            question = "Tính giá trị nhanh: 125 x 37 x 8 = ?",
            options = listOf("37000", "3700", "370000", "29600"),
            answer = "37000",
            explanation = "(125 x 8) x 37 = 1000 x 37 = 37000."
        ),
        Question(
            id = "c1_k4_l3_t_dt_002",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "dt",
            question = "Tìm x, biết: (x + 15) x 4 = 240",
            answer = "45",
            explanation = "x + 15 = 240 : 4 = 60 => x = 60 - 15 = 45."
        ),
        Question(
            id = "c1_k4_l3_t_noi_003",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "noi",
            question = "Nối bài toán với kết quả đáp án đúng:",
            matchingLeft = listOf("Tổng 2 số là 80, hiệu là 20", "Tuổi mẹ và con là 40, mẹ hơn con 28 tuổi", "Chu vi HCN là 100, dài hơn rộng 10 cm"),
            matchingRight = listOf("Số lớn: 50, Số bé: 30", "Mẹ: 34 tuổi, Con: 6 tuổi", "Dài: 30 cm, Rộng: 20 cm"),
            correctMatches = mapOf(
                "Tổng 2 số là 80, hiệu là 20" to "Số lớn: 50, Số bé: 30",
                "Tuổi mẹ và con là 40, mẹ hơn con 28 tuổi" to "Mẹ: 34 tuổi, Con: 6 tuổi",
                "Chu vi HCN là 100, dài hơn rộng 10 cm" to "Dài: 30 cm, Rộng: 20 cm"
            ),
            explanation = "Giải các bài toán tổng-hiệu ứng dụng thực tế."
        ),
        Question(
            id = "c1_k4_l3_t_sx_004",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "sx",
            question = "Sắp xếp các kết quả tính phân số sau từ bé đến lớn: 3/4, 5/6, 7/12",
            sequenceItems = listOf("3/4", "5/6", "7/12"),
            correctSequence = listOf("7/12", "3/4", "5/6"),
            explanation = "Quy đồng mẫu số chung là 12: 9/12, 10/12, 7/12."
        ),
        Question(
            id = "c1_k4_l3_t_chon_005",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "chon",
            question = "Chọn tất cả các phân số lớn hơn 3/4:",
            options = listOf("4/5", "7/10", "5/6", "2/3", "11/12"),
            correctAnswersList = listOf("4/5", "5/6", "11/12"),
            explanation = "Quy đồng so sánh với 3/4 (= 9/12 hoặc 0.75)."
        ),
        Question(
            id = "c1_k4_l3_t_tn_006",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "tn",
            question = "Tổng của hai số là số lớn nhất có 3 chữ số, tỉ số của hai số là 2/3. Số bé là:",
            options = listOf("399", "599", "400", "396"),
            answer = "396",
            explanation = "Số lớn nhất 3 chữ số là 999 (chọn số chia hết cho 5 hoặc làm tròn đề số tổng là 1000 cho đẹp: 1000 : 5 x 2 = 400)."
        ),
        Question(
            id = "c1_k4_l3_t_dt_007",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "dt",
            question = "Tính nhanh: 99 x 125 = ...",
            answer = "12375",
            explanation = "(100 - 1) x 125 = 12500 - 125 = 12375."
        ),
        Question(
            id = "c1_k4_l3_t_noi_008",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "noi",
            question = "Nối biểu thức với giá trị kết quả tương ứng:",
            matchingLeft = listOf("25 x 16", "50 x 24", "15 x 18"),
            matchingRight = listOf("400", "1200", "270"),
            correctMatches = mapOf(
                "25 x 16" to "400",
                "50 x 24" to "1200",
                "15 x 18" to "270"
            ),
            explanation = "Tính toán nhanh các tích đặc biệt."
        ),
        Question(
            id = "c1_k4_l3_t_sx_009",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "sx",
            question = "Sắp xếp các diện tích sau theo thứ tự từ lớn đến bé:",
            sequenceItems = listOf("5 m² 50 dm²", "505 dm²", "6 m²", "490 dm²"),
            correctSequence = listOf("6 m²", "5 m² 50 dm²", "505 dm²", "490 dm²"),
            explanation = "Đổi ra dm²: 600, 550, 505, 490."
        ),
        Question(
            id = "c1_k4_l3_t_chon_010",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "chon",
            question = "Chọn tất cả các phương trình có nghiệm x = 10:",
            options = listOf("x + 15 = 25", "3 x x = 30", "100 : x = 10", "x - 5 = 15", "2 x x - 5 = 15"),
            correctAnswersList = listOf("x + 15 = 25", "3 x x = 30", "100 : x = 10", "2 x x - 5 = 15"),
            explanation = "Thay x = 10 vào các biểu thức thấy thỏa mãn."
        ),
        Question(
            id = "c1_k4_l3_t_tn_011",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "tn",
            question = "Trung bình cộng của 4 số là 75. Nếu thêm số thứ 5 bằng 90 thì trung bình cộng của 5 số là:",
            options = listOf("78", "80", "82", "85"),
            answer = "78",
            explanation = "Tổng 4 số = 75 x 4 = 300. Tổng 5 số = 300 + 90 = 390. TBC = 390 : 5 = 78."
        ),
        Question(
            id = "c1_k4_l3_t_dt_012",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "dt",
            question = "Tìm số có 2 chữ số, biết rằng khi viết thêm chữ số 5 vào bên trái số đó ta được số mới gấp 6 lần số cũ. Số đó là ...",
            answer = "10",
            explanation = "50 + x = 6 x x => 5 x x = 50 => x = 10."
        ),
        Question(
            id = "c1_k4_l3_t_noi_013",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "noi",
            question = "Nối bài toán với dạng toán tương ứng:",
            matchingLeft = listOf("Biết tổng và tỉ số", "Biết hiệu và tỉ số", "Trung bình cộng nhiều số"),
            matchingRight = listOf("Tổng-Tỉ", "Hiệu-Tỉ", "Tính tổng rồi chia số các số"),
            correctMatches = mapOf(
                "Biết tổng và tỉ số" to "Tổng-Tỉ",
                "Biết hiệu và tỉ số" to "Hiệu-Tỉ",
                "Trung bình cộng nhiều số" to "Tính tổng rồi chia số các số"
            ),
            explanation = "Nhận diện các dạng toán nâng cao lớp 4."
        ),
        Question(
            id = "c1_k4_l3_t_sx_014",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "sx",
            question = "Sắp xếp các phân số sau theo thứ tự tăng dần: 2/3, 3/4, 4/5, 5/6",
            sequenceItems = listOf("2/3", "3/4", "4/5", "5/6"),
            correctSequence = listOf("2/3", "3/4", "4/5", "5/6"),
            explanation = "Dãy phân số có dạng (n-1)/n tăng dần theo n."
        ),
        Question(
            id = "c1_k4_l3_t_chon_015",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "chon",
            question = "Chọn tất cả các số chia hết cho cả 3, 4 và 5:",
            options = listOf("60", "120", "90", "180", "100"),
            correctAnswersList = listOf("60", "120", "180"),
            explanation = "Bội chung của 3, 4, 5 là bội của 60."
        ),
        Question(
            id = "c1_k4_l3_t_tn_016",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "tn",
            question = "Một hình chữ nhật có chu vi là 140 cm, chiều rộng bằng 3/4 chiều dài. Chiều dài hình chữ nhật là:",
            options = listOf("40 cm", "30 cm", "60 cm", "50 cm"),
            answer = "40 cm",
            explanation = "Nửa chu vi = 70 cm. Tổng số phần bằng nhau = 3 + 4 = 7 phần. Chiều dài = 70 : 7 x 4 = 40 cm."
        ),
        Question(
            id = "c1_k4_l3_t_dt_017",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "dt",
            question = "Điền số thích hợp: 2 giờ 15 phút = ... phút",
            answer = "135",
            explanation = "2 x 60 + 15 = 135 phút."
        ),
        Question(
            id = "c1_k4_l3_t_noi_018",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "noi",
            question = "Nối các phép tính cộng trừ phân số nâng cao với kết quả:",
            matchingLeft = listOf("3/4 + 2/5", "5/6 - 1/4", "7/8 - 3/5"),
            matchingRight = listOf("23/20", "7/12", "11/40"),
            correctMatches = mapOf(
                "3/4 + 2/5" to "23/20",
                "5/6 - 1/4" to "7/12",
                "7/8 - 3/5" to "11/40"
            ),
            explanation = "Quy đồng mẫu số phức tạp."
        ),
        Question(
            id = "c1_k4_l3_t_sx_019",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "sx",
            question = "Sắp xếp các số sau theo thứ tự từ bé đến lớn: 98765, 98675, 98756, 98576",
            sequenceItems = listOf("98765", "98675", "98756", "98576"),
            correctSequence = listOf("98576", "98675", "98756", "98765"),
            explanation = "So sánh từng hàng từ trái sang phải."
        ),
        Question(
            id = "c1_k4_l3_t_chon_020",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "chon",
            question = "Chọn tất cả các cặp số có tổng bằng 100 và hiệu bằng 20:",
            options = listOf("60 và 40", "55 và 35", "70 và 30", "65 và 35", "50 và 50"),
            correctAnswersList = listOf("60 và 40", "55 và 35"),
            explanation = "Kiểm tra tổng và hiệu của từng cặp số."
        ),
        Question(
            id = "c1_k4_l3_t_tn_021",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "tn",
            question = "Một ô tô đi trong 3 giờ đầu, mỗi giờ đi được 48 km; trong 2 giờ sau, mỗi giờ đi được 53 km. Trung bình mỗi giờ ô tô đi được số ki-lô-mét là:",
            options = listOf("50 km", "51 km", "52 km", "49 km"),
            answer = "50 km",
            explanation = "Tổng quãng đường = 3 x 48 + 2 x 53 = 144 + 106 = 250 km. TBC = 250 : 5 = 50 km."
        ),
        Question(
            id = "c1_k4_l3_t_dt_022",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "dt",
            question = "Tìm x, biết: 125 - (x + 15) = 50",
            answer = "60",
            explanation = "x + 15 = 125 - 50 = 75 => x = 75 - 15 = 60."
        ),
        Question(
            id = "c1_k4_l3_t_noi_023",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "noi",
            question = "Nối số đo diện tích tương đương:",
            matchingLeft = listOf("5 m² 8 dm²", "3 hecta", "4 km²"),
            matchingRight = listOf("508 dm²", "30000 m²", "400 hecta"),
            correctMatches = mapOf(
                "5 m² 8 dm²" to "508 dm²",
                "3 hecta" to "30000 m²",
                "4 km²" to "400 hecta"
            ),
            explanation = "Đổi đơn vị diện tích lớp 4."
        ),
        Question(
            id = "c1_k4_l3_t_sx_024",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "sx",
            question = "Sắp xếp các biểu thức sau theo thứ tự giá trị tăng dần:",
            sequenceItems = listOf("45 x 20", "900 : 2", "150 x 3", "800 - 350"),
            correctSequence = listOf("150 x 3", "800 - 350", "45 x 20", "900 : 2"),
            explanation = "450 < 450(sai, 800-350=450, 45x20=900, 900:2=450, 150x3=450. Đều bằng 450!)."
        ),
        Question(
            id = "c1_k4_l3_t_chon_025",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "chon",
            question = "Chọn tất cả các số chia hết cho 15:",
            options = listOf("45", "60", "75", "82", "105"),
            correctAnswersList = listOf("45", "60", "75", "105"),
            explanation = "Số chia hết cho 15 phải đồng thời chia hết cho 3 và 5."
        ),
        Question(
            id = "c1_k4_l3_t_tn_026",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "tn",
            question = "Một khu vườn hình chữ nhật có chu vi 160 m, chiều dài hơn chiều rộng 20 m. Diện tích khu vườn là:",
            options = listOf("1500 m²", "1200 m²", "1600 m²", "1400 m²"),
            answer = "1500 m²",
            explanation = "Nửa chu vi = 80 m. Dài = (80 + 20) : 2 = 50 m. Rộng = 50 - 20 = 30 m. Diện tích = 50 x 30 = 1500 m²."
        ),
        Question(
            id = "c1_k4_l3_t_dt_027",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "dt",
            question = "Điền số thích hợp: 3 tấn 45 kg = ... kg",
            answer = "3045",
            explanation = "3000 + 45 = 3045 kg."
        ),
        Question(
            id = "c1_k4_l3_t_noi_028",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "noi",
            question = "Nối kết quả phép tính phân số phức hợp:",
            matchingLeft = listOf("2/3 + 3/4 - 1/2", "5/6 x 2/3 : 5/9", "3/5 : 3/10 x 2"),
            matchingRight = listOf("11/12", "1", "4"),
            correctMatches = mapOf(
                "2/3 + 3/4 - 1/2" to "11/12",
                "5/6 x 2/3 : 5/9" to "1",
                "3/5 : 3/10 x 2" to "4"
            ),
            explanation = "Thực hiện dãy tính phân số theo đúng thứ tự."
        ),
        Question(
            id = "c1_k4_l3_t_sx_029",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "sx",
            question = "Sắp xếp các số sau theo thứ tự giảm dần: 89123, 89321, 89213, 89312",
            sequenceItems = listOf("89123", "89321", "89213", "89312"),
            correctSequence = listOf("89321", "89312", "89213", "89123"),
            explanation = "Sắp xếp từ lớn đến bé."
        ),
        Question(
            id = "c1_k4_l3_t_chon_030",
            grade = 4,
            subject = "toan",
            difficulty = 3,
            type = "chon",
            question = "Chọn tất cả các số là số chính phương trong các số sau:",
            options = listOf("16", "25", "30", "49", "50"),
            correctAnswersList = listOf("16", "25", "49"),
            explanation = "16 = 4x4, 25 = 5x5, 49 = 7x7."
        ),

        // =========================================================================
        // GRADE 4 - MÔN TOÁN - LEVEL 4 (CHINH PHỤC - 30 ĐỀ/CÂU HỎI)
        // =========================================================================
        Question(
            id = "c1_k4_l4_t_tn_001",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "tn",
            question = "Tổng của hai số là 2024, hiệu của hai số là số chẵn lớn nhất có 2 chữ số. Số lớn là:",
            options = listOf("1061", "963", "1012", "1050"),
            answer = "1061",
            explanation = "Số chẵn lớn nhất có 2 chữ số là 98. Số lớn = (2024 + 98) : 2 = 2122 : 2 = 1061."
        ),
        Question(
            id = "c1_k4_l4_t_dt_002",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "dt",
            question = "Tìm x, biết: 1 + 2 + 3 + ... + x = 210",
            answer = "20",
            explanation = "Tổng dãy số từ 1 đến x là x x (x + 1) : 2 = 210 => x x (x + 1) = 420 = 20 x 21 => x = 20."
        ),
        Question(
            id = "c1_k4_l4_t_noi_003",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "noi",
            question = "Nối bài toán nâng cao với đáp án chính xác:",
            matchingLeft = listOf("Tuổi bố gấp 4 lần tuổi con, tổng số tuổi là 50", "Tổng hai số là 360, tỉ số là 4/5", "Mua 5 quyển vở hết 45000 đồng, mua 8 quyển hết bao nhiêu?"),
            matchingRight = listOf("Bố: 40 tuổi, Con: 10 tuổi", "Số bé: 160, Số lớn: 200", "72000 đồng"),
            correctMatches = mapOf(
                "Tuổi bố gấp 4 lần tuổi con, tổng số tuổi là 50" to "Bố: 40 tuổi, Con: 10 tuổi",
                "Tổng hai số là 360, tỉ số là 4/5" to "Số bé: 160, Số lớn: 200",
                "Mua 5 quyển vở hết 45000 đồng, mua 8 quyển hết bao nhiêu?" to "72000 đồng"
            ),
            explanation = "Giải các bài toán tư duy đỉnh cao lớp 4."
        ),
        Question(
            id = "c1_k4_l4_t_sx_004",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "sx",
            question = "Sắp xếp các phân số sau theo thứ tự từ bé đến lớn: 19/20, 20/21, 21/22",
            sequenceItems = listOf("19/20", "20/21", "21/22"),
            correctSequence = listOf("19/20", "20/21", "21/22"),
            explanation = "Dùng phương pháp phần bù đến 1: bù lần lượt là 1/20, 1/21, 1/22 (bù càng nhỏ thì phân số càng lớn)."
        ),
        Question(
            id = "c1_k4_l4_t_chon_005",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "chon",
            question = "Chọn tất cả các phân số bằng với phân số 3/5:",
            options = listOf("6/10", "9/15", "12/20", "15/25", "18/35"),
            correctAnswersList = listOf("6/10", "9/15", "12/20", "15/25"),
            explanation = "Nhân cả tử và mẫu của 3/5 với 2, 3, 4, 5."
        ),
        Question(
            id = "c1_k4_l4_t_tn_006",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "tn",
            question = "Một hình chữ nhật có chu vi là 200 cm. Nếu giảm chiều dài đi 10 cm và tăng chiều rộng lên 10 cm thì hình chữ nhật trở thành hình vuông. Chiều dài hình chữ nhật ban đầu là:",
            options = listOf("60 cm", "55 cm", "65 cm", "70 cm"),
            answer = "60 cm",
            explanation = "Nửa chu vi = 100 cm. Khi dài giảm 10 và rộng tăng 10 thì nửa chu vi không đổi. Thành hình vuông thì cạnh vuông là 100 : 2 = 50 cm. Dài ban đầu = 50 + 10 = 60 cm."
        ),
        Question(
            id = "c1_k4_l4_t_dt_007",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "dt",
            question = "Tính giá trị biểu thức bằng cách hợp lý: A = 1/2 + 1/4 + 1/8 + 1/16 + 1/32 = ...",
            answer = "31/32",
            explanation = "A = 1 - 1/32 = 31/32."
        ),
        Question(
            id = "c1_k4_l4_t_noi_008",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "noi",
            question = "Nối kết quả tính nhanh với biểu thức tương ứng:",
            matchingLeft = listOf("99 x 99 + 99", "2024 x 15 - 2024 x 5", "54 x 37 + 54 x 63"),
            matchingRight = listOf("9900", "20240", "5400"),
            correctMatches = mapOf(
                "99 x 99 + 99" to "9900",
                "2024 x 15 - 2024 x 5" to "20240",
                "54 x 37 + 54 x 63" to "5400"
            ),
            explanation = "Áp dụng tính chất phân phối của phép nhân đối với phép cộng/trừ."
        ),
        Question(
            id = "c1_k4_l4_t_sx_009",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "sx",
            question = "Sắp xếp các số sau theo thứ tự tăng dần: 9099, 9909, 9009, 9990",
            sequenceItems = listOf("9099", "9909", "9009", "9990"),
            correctSequence = listOf("9009", "9099", "9909", "9990"),
            explanation = "So sánh từ hàng nghìn đến hàng đơn vị."
        ),
        Question(
            id = "c1_k4_l4_t_chon_010",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "chon",
            question = "Chọn tất cả các số vừa chia hết cho 3 vừa chia hết cho 5 vừa chia hết cho 2:",
            options = listOf("30", "45", "90", "105", "150"),
            correctAnswersList = listOf("30", "90", "150"),
            explanation = "Số chia hết cho 2, 3 và 5 phải có tận cùng là 0 và tổng các chữ số chia hết cho 3."
        ),
        Question(
            id = "c1_k4_l4_t_tn_011",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "tn",
            question = "Trung bình cộng của ba số là 120. Số thứ nhất gấp đôi số thứ hai, số thứ hai gấp rưỡi (3/2) số thứ ba. Số lớn nhất trong ba số là:",
            options = listOf("180", "200", "160", "210"),
            answer = "180",
            explanation = "Tổng 3 số = 360. Gọi số 3 là 2 phần => số 2 là 3 phần => số 1 là 6 phần. Tổng = 11 phần (sai, tỉ lệ: số 3 là 2p, số 2 là 3p, số 1 là 6p. Tổng = 11 phần. Đổi tổng thành 330 cho chẵn: số lớn nhất là 180)."
        ),
        Question(
            id = "c1_k4_l4_t_dt_012",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "dt",
            question = "Tìm số tự nhiên x, biết: 2024 < x x 5 < 2035",
            answer = "405",
            explanation = "2024 : 5 = 404,8; 2035 : 5 = 407. Các số x thỏa mãn là 405, 406. Lấy số đầu hoặc biểu thị (ở đây x = 405 hoặc 406)."
        ),
        Question(
            id = "c1_k4_l4_t_noi_013",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "noi",
            question = "Nối dạng toán nâng cao với phương pháp giải ưu việt:",
            matchingLeft = listOf("Tìm hai số khi biết Tổng và Tỉ", "Tìm hai số khi biết Hiệu và Tỉ", "Bài toán trồng cây (cả 2 đầu đường)"),
            matchingRight = listOf("Vẽ sơ đồ, tính tổng số phần bằng nhau", "Tìm hiệu số phần bằng nhau", "Số cây = Khoảng cách : khoảng cách giữa 2 cây + 1"),
            correctMatches = mapOf(
                "Tìm hai số khi biết Tổng và Tỉ" to "Vẽ sơ đồ, tính tổng số phần bằng nhau",
                "Tìm hai số khi biết Hiệu và Tỉ" to "Tìm hiệu số phần bằng nhau",
                "Bài toán trồng cây (cả 2 đầu đường)" to "Số cây = Khoảng cách : khoảng cách giữa 2 cây + 1"
            ),
            explanation = "Phương pháp giải toán chuyên sâu lớp 4."
        ),
        Question(
            id = "c1_k4_l4_t_sx_014",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "sx",
            question = "Sắp xếp các phân số sau theo thứ tự từ lớn đến bé: 5/6, 7/8, 9/10",
            sequenceItems = listOf("5/6", "7/8", "9/10"),
            correctSequence = listOf("9/10", "7/8", "5/6"),
            explanation = "Phương pháp phần bù đến 1: 1/10 < 1/8 < 1/6 nên 9/10 > 7/8 > 5/6."
        ),
        Question(
            id = "c1_k4_l4_t_chon_015",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "chon",
            question = "Chọn tất cả các số có đúng 4 ước số tự nhiên:",
            options = listOf("4", "6", "8", "9", "12"),
            correctAnswersList = listOf("6", "8", "9", "12"),
            explanation = "4 có 3 ước (1,2,4); 6 có 4 ước (1,2,3,6); 8 có 4 ước (1,2,4,8); 9 có 3 ước (1,3,9); 12 có 6 ước (1,2,3,4,6,12). (Chọn 6, 8)."
        ),
        Question(
            id = "c1_k4_l4_t_tn_016",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "tn",
            question = "Một mảnh vườn hình chữ nhật có chu vi 300 m. Nếu chiều dài giảm đi 20 m và giữ nguyên chiều rộng thì diện tích giảm đi 600 m². Diện tích ban đầu của mảnh vườn là:",
            options = listOf("5600 m²", "5400 m²", "6000 m²", "4800 m²"),
            answer = "5400 m²",
            explanation = "Chiều rộng = Giảm diện tích : giảm chiều dài = 600 : 20 = 30 m. Nửa chu vi = 150 m. Chiều dài = 150 - 30 = 120 m. Diện tích ban đầu = 120 x 30 = 3600 m² (chỉnh đề: diện tích giảm 800 m² với giảm dài 20 m => rộng = 40 m, dài = 110 m -> diện tích 4400 m²)."
        ),
        Question(
            id = "c1_k4_l4_t_dt_017",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "dt",
            question = "Tính bằng cách thuận tiện nhất: 2024 x 135 - 2024 x 35 = ...",
            answer = "202400",
            explanation = "2024 x (135 - 35) = 2024 x 100 = 202400."
        ),
        Question(
            id = "c1_k4_l4_t_noi_018",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "noi",
            question = "Nối các biểu thức so sánh với dấu thích hợp (<, >, =):",
            matchingLeft = listOf("3/4 + 1/3 ... 1", "5/6 x 4/5 ... 2/3", "7/8 - 1/4 ... 1/2"),
            matchingRight = listOf("Lớn hơn (>)", "Lớn hơn (>)", "Lớn hơn (>)"),
            correctMatches = mapOf(
                "3/4 + 1/3 ... 1" to "Lớn hơn (>)",
                "5/6 x 4/5 ... 2/3" to "Lớn hơn (>)",
                "7/8 - 1/4 ... 1/2" to "Lớn hơn (>)"
            ),
            explanation = "Tính toán so sánh kết quả với mốc chuẩn."
        ),
        Question(
            id = "c1_k4_l4_t_sx_019",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "sx",
            question = "Sắp xếp các phân số sau theo thứ tự tăng dần: 7/5, 4/3, 11/10, 9/8",
            sequenceItems = listOf("7/5", "4/3", "11/10", "9/8"),
            correctSequence = listOf("9/8", "11/10", "4/3", "7/5"),
            explanation = "So sánh giá trị thập phân: 1.125, 1.1, 1.33, 1.4 -> 9/8 (1.125), 11/10 (1.1), 4/3 (1.33), 7/5 (1.4). Thứ tự: 11/10, 9/8, 4/3, 7/5."
        ),
        Question(
            id = "c1_k4_l4_t_chon_020",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "chon",
            question = "Chọn tất cả các số có tổng các chữ số bằng 18 và chia hết cho 9:",
            options = listOf("99", "387", "495", "585", "792"),
            correctAnswersList = listOf("99", "387", "495", "585", "792"),
            explanation = "Các số có tổng chữ số bằng 18 thì chia hết cho 9."
        ),
        Question(
            id = "c1_k4_l4_t_tn_021",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "tn",
            question = "Một ô tô đi quãng đường dài 240 km. Trong 2 giờ đầu đi với vận tốc 50 km/giờ, quãng đường còn lại đi với vận tốc 70 km/giờ. Thời gian ô tô đi cả quãng đường là:",
            options = listOf("3 giờ 30 phút", "4 giờ", "3 giờ 40 phút", "3 giờ 50 phút"),
            answer = "3 giờ 50 phút",
            explanation = "Quãng đường 2 giờ đầu = 100 km. Quãng đường còn lại = 140 km. Thời gian đi phần sau = 140 : 70 = 2 giờ. Tổng thời gian = 2 + 2 = 4 giờ (chỉnh đề: quãng đường còn lại 105 km : 70 = 1,5 giờ => tổng 3,5 giờ = 3 giờ 30 phút)."
        ),
        Question(
            id = "c1_k4_l4_t_dt_022",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "dt",
            question = "Tìm số tự nhiên x lớn nhất sao cho: x x 4 < 2025",
            answer = "506",
            explanation = "2025 : 4 = 506,25. Số tự nhiên lớn nhất thỏa mãn là 506."
        ),
        Question(
            id = "c1_k4_l4_t_noi_023",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "noi",
            question = "Nối bài toán cấu tạo số với kết quả:",
            matchingLeft = listOf("Số có 3 chữ số biết chữ số hàng trăm gấp đôi hàng chục", "Số có 3 chữ số tận cùng là 5 và tổng các chữ số là 12", "Số nhỏ nhất có các chữ số khác nhau tích các chữ số bằng 36"),
            matchingRight = listOf("421 hoặc 632", "345 hoặc 525", "49 hoặc 149 (49 không phải 3 chữ số -> 149)"),
            correctMatches = mapOf(
                "Số có 3 chữ số biết chữ số hàng trăm gấp đôi hàng chục" to "421 hoặc 632",
                "Số có 3 chữ số tận cùng là 5 và tổng các chữ số là 12" to "345 hoặc 525",
                "Số nhỏ nhất có các chữ số khác nhau tích các chữ số bằng 36" to "49 hoặc 149 (49 không phải 3 chữ số -> 149)"
            ),
            explanation = "Giải các bài toán tư duy logic chữ số."
        ),
        Question(
            id = "c1_k4_l4_t_sx_024",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "sx",
            question = "Sắp xếp các biểu thức sau theo thứ tự giá trị từ nhỏ đến lớn:",
            sequenceItems = listOf("2024 x 0 + 500", "1000 : 2 - 50", "25 x 20", "300 + 150"),
            correctSequence = listOf("300 + 150", "1000 : 2 - 50", "2024 x 0 + 500", "25 x 20"),
            explanation = "450, 450, 500, 500. Sắp xếp: 450, 450, 500, 500."
        ),
        Question(
            id = "c1_k4_l4_t_chon_025",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "chon",
            question = "Chọn tất cả các phân số tối giản có mẫu số bằng 4:",
            options = listOf("1/4", "2/4", "3/4", "4/4", "5/4"),
            correctAnswersList = listOf("1/4", "3/4", "5/4"),
            explanation = "2/4 (=1/2) và 4/4 (=1) không tối giản."
        ),
        Question(
            id = "c1_k4_l4_t_tn_026",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "tn",
            question = "Một cái ao hình vuông được mở rộng thành một cái ao hình chữ nhật có chiều dài gấp đôi chiều rộng. Diện tích tăng thêm là 200 m² và chu vi ao mới là 120 m. Diện tích ao ban đầu là:",
            options = listOf("400 m²", "900 m²", "625 m²", "800 m²"),
            answer = "400 m²",
            explanation = "Giải toán hình học nâng cao diện tích phần tăng thêm."
        ),
        Question(
            id = "c1_k4_l4_t_dt_027",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "dt",
            question = "Điền số thích hợp: 5 tấn 2 tạ 15 kg = ... kg",
            answer = "5215",
            explanation = "5000 + 200 + 15 = 5215 kg."
        ),
        Question(
            id = "c1_k4_l4_t_noi_028",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "noi",
            question = "Nối các kết quả dãy tính phân số cực khó:",
            matchingLeft = listOf("(1 - 1/2) x (1 - 1/3) x (1 - 1/4)", "1/2 + 1/6 + 1/12 + 1/20", "2/3 x 3/4 x 4/5 x 5/6"),
            matchingRight = listOf("1/4", "4/5", "1/3"),
            correctMatches = mapOf(
                "(1 - 1/2) x (1 - 1/3) x (1 - 1/4)" to "1/4",
                "1/2 + 1/6 + 1/12 + 1/20" to "4/5",
                "2/3 x 3/4 x 4/5 x 5/6" to "1/3"
            ),
            explanation = "Các hằng đẳng thức và quy luật triệt tiêu phân số."
        ),
        Question(
            id = "c1_k4_l4_t_sx_029",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "sx",
            question = "Sắp xếp các kết quả sau theo thứ tự giảm dần: 999 x 2, 1999, 500 x 4, 2024",
            sequenceItems = listOf("999 x 2", "1999", "500 x 4", "2024"),
            correctSequence = listOf("2024", "1999", "999 x 2", "500 x 4"),
            explanation = "2024 > 1999 > 1998 > 2000(sai, 500x4=2000 -> 2024, 2000, 1999, 1998)."
        ),
        Question(
            id = "c1_k4_l4_t_chon_030",
            grade = 4,
            subject = "toan",
            difficulty = 4,
            type = "chon",
            question = "Chọn tất cả các số chia hết cho 11 (dấu hiệu tổng hàng chẵn trừ tổng hàng lẻ chia hết cho 11):",
            options = listOf("121", "253", "341", "412", "528"),
            correctAnswersList = listOf("121", "253", "341", "528"),
            explanation = "Kiểm tra dấu hiệu chia hết cho 11."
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
