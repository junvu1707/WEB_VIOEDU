package com.vttd.onluyenvio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.data.model.Question

// TYPE 1: TRẮC NGHIỆM (Multiple Choice - Screenshots 1 & 6)
@Composable
fun MultipleChoiceQuestionItem(
    question: Question,
    userAnswer: String?,
    onAnswerSelected: (String) -> Unit
) {
    val options = question.options ?: listOf("Đáp án A", "Đáp án B", "Đáp án C", "Đáp án D")

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        options.forEachIndexed { index, option ->
            val isSelected = userAnswer == option
            val letter = ('A' + index).toString()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAnswerSelected(option) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) Color(0xFFDCFCE7) else Color.White
                ),
                border = BorderStroke(
                    width = if (isSelected) 2.5.dp else 1.5.dp,
                    color = Color(0xFFB45309) // Brownish-yellow (vàng nâu) border
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Color(0xFF10B981) else Color(0xFFFEF08A)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = letter,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = if (isSelected) Color.White else Color(0xFF78350F)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = Color(0xFF0F172A),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// TYPE 2: NỐI 2 CỘT (Matching Pairs - Screenshot 2)
@Composable
fun MatchingQuestionItem(
    question: Question,
    userMatches: Map<String, String>?,
    onMatchesUpdated: (Map<String, String>) -> Unit
) {
    val dynamicPair = remember(question.id) {
        val left = question.matchingLeft?.filter { it.isNotBlank() }
        val right = question.matchingRight?.filter { it.isNotBlank() }
        if (!left.isNullOrEmpty() && !right.isNullOrEmpty()) {
            left to right
        } else {
            when (com.vttd.onluyenvio.data.local.QuestionBank.normalizeSubject(question.subject)) {
                "v" -> listOf("Thước kẻ", "Quyển vở", "Hộp màu", "Bảng con", "Cục tẩy", "Cặp sách") to listOf("kẻ đường thẳng ngay ngắn", "trang giấy trắng viết bài", "tô bức tranh nhiều sắc màu", "viết chữ bằng phấn trắng", "xóa vết mực vết chì sai", "đựng đồ dùng đi tới trường")
                "a" -> listOf("Teacher", "Student", "School", "Library") to listOf("Giáo viên", "Học sinh", "Trường học", "Thư viện")
                "tta" -> listOf("Addition", "Subtraction", "Multiplication", "Division") to listOf("Phép cộng", "Phép trừ", "Phép nhân", "Phép chia")
                else -> listOf("12 + 18", "45 - 20", "6 × 8", "100 : 4") to listOf("30", "25", "48", "25")
            }
        }
    }

    val leftItems = dynamicPair.first
    val rightItems = dynamicPair.second

    var currentMatches by remember(question.id) { mutableStateOf(userMatches ?: emptyMap()) }
    var selectedLeft by remember(question.id) { mutableStateOf<String?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Status Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFDCFCE7))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Đã nối: ${currentMatches.size}/${leftItems.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFFEE2E2))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Chưa nối: ${leftItems.size - currentMatches.size}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB91C1C))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Column (🐾 CỘT BÊN TRÁI)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFCE7F3))
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🐾 CỘT BÊN TRÁI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9D174D))
                }

                leftItems.forEach { left ->
                    val isSelected = selectedLeft == left
                    val matchedRight = currentMatches[left]

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedLeft = left },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFFCE7F3) else if (matchedRight != null) Color(0xFFDCFCE7) else Color.White
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(0xFFEC4899) else if (matchedRight != null) Color(0xFF22C55E) else Color(0xFFFDE047)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = left, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                            if (matchedRight != null) {
                                Text(text = "➞ $matchedRight", fontSize = 10.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Right Column (🐱 CỘT BÊN PHẢI)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFEF08A))
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🐱 CỘT BÊN PHẢI", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                }

                rightItems.forEach { right ->
                    val matchedLeft = currentMatches.entries.find { it.value == right }?.key

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                selectedLeft?.let { left ->
                                    val newMap = currentMatches.toMutableMap()
                                    newMap[left] = right
                                    currentMatches = newMap
                                    onMatchesUpdated(newMap)
                                    selectedLeft = null
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (matchedLeft != null) Color(0xFFDCFCE7) else Color.White
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (matchedLeft != null) Color(0xFF22C55E) else Color(0xFFFDE047)
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = right, fontWeight = FontWeight.Medium, fontSize = 12.sp, color = Color(0xFF0F172A))
                            if (matchedLeft != null) {
                                Text(text = "⬅ $matchedLeft", fontSize = 10.sp, color = Color(0xFF15803D), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// TYPE 3: PHÂN LOẠI VÀO GIỎ (Category Baskets - Screenshot 3)
@Composable
fun CategoryBasketQuestionItem(
    question: Question,
    userAnswer: Map<String, List<String>>?,
    onAnswerChanged: (Map<String, List<String>>) -> Unit
) {
    val baskets = question.matchingLeft?.map { "🧺 $it" }
        ?: listOf("🧺 Đồ dùng học tập", "🧺 Con vật quen thuộc", "🧺 Cây cối & Trái cây")
    val wordsPool = remember(question.id) {
        question.matchingRight ?: question.options ?: listOf("bút chì", "mèo con", "quả táo", "vịt bầu", "hoa sen", "cây bàng", "cây chuối")
    }

    var allocatedMap by remember(question.id) { mutableStateOf(userAnswer ?: emptyMap()) }
    var selectedWord by remember(question.id) { mutableStateOf<String?>(null) }

    val remainingWords = wordsPool.filter { word ->
        allocatedMap.values.none { list -> list.contains(word) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "💡 Bấm chọn 1 từ bên dưới rồi bấm vào Chiếc Giỏ tương ứng để xếp:",
            fontSize = 12.sp,
            color = Color(0xFF475569)
        )

        // 3 Baskets
        baskets.forEach { basketName ->
            val wordsInBasket = allocatedMap[basketName] ?: emptyList()

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        selectedWord?.let { w ->
                            val newMap = allocatedMap.toMutableMap()
                            val currentList = newMap[basketName]?.toMutableList() ?: mutableListOf()
                            currentList.add(w)
                            newMap[basketName] = currentList
                            allocatedMap = newMap
                            onAnswerChanged(newMap)
                            selectedWord = null
                        }
                    },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                border = BorderStroke(2.dp, Color(0xFFFDE047))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = basketName, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF78350F))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFDCFCE7))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text("${wordsInBasket.size} từ", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        }
                    }

                    if (wordsInBasket.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            wordsInBasket.forEach { w ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                        .clickable {
                                            val newMap = allocatedMap.toMutableMap()
                                            val currentList = newMap[basketName]?.toMutableList()
                                            currentList?.remove(w)
                                            newMap[basketName] = currentList ?: emptyList()
                                            allocatedMap = newMap
                                            onAnswerChanged(newMap)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text("$w ✕", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Word Cards Pool Below
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF08A))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(text = "Từ cần xếp vào giỏ (${remainingWords.size} từ còn lại):", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                Spacer(modifier = Modifier.height(8.dp))

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    remainingWords.forEach { w ->
                        val isSelected = selectedWord == w
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) Color(0xFFDC2626) else Color.White)
                                .border(1.dp, Color(0xFFEAB308), RoundedCornerShape(10.dp))
                                .clickable { selectedWord = w }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = w,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }
        }
    }
}

// TYPE 4: SẮP XẾP GHÉP CÂU (Sentence Assembly - Screenshot 4)
@Composable
fun SentenceAssemblyQuestionItem(
    question: Question,
    userSequence: List<String>?,
    onSequenceChanged: (List<String>) -> Unit
) {
    val initialPool = remember(question.id) {
        question.sequenceItems?.filter { it.isNotBlank() }?.ifEmpty { null }
            ?: when (com.vttd.onluyenvio.data.local.QuestionBank.normalizeSubject(question.subject)) {
                "v" -> listOf("Thương người", "như", "thể", "thương thân")
                "a" -> listOf("We", "are", "going", "to", "visit", "Ha Long Bay")
                "tta" -> listOf("10", "20", "30", "50")
                else -> listOf("9876", "45678", "45687", "123456")
            }
    }
    var assembledList by remember(question.id) { mutableStateOf(userSequence ?: emptyList()) }
    var remainingPool by remember(question.id) {
        mutableStateOf(initialPool.filter { !assembledList.contains(it) })
    }

    val isMathOrdering = remember(question.id) {
        val subj = com.vttd.onluyenvio.data.local.QuestionBank.normalizeSubject(question.subject)
        subj in listOf("t", "tta") ||
        question.question.contains("thứ tự", ignoreCase = true) ||
        question.question.contains("giá trị", ignoreCase = true) ||
        question.question.contains("tăng dần", ignoreCase = true) ||
        question.question.contains("giảm dần", ignoreCase = true) ||
        question.question.contains("bé đến lớn", ignoreCase = true) ||
        question.question.contains("lớn đến bé", ignoreCase = true)
    }

    val instructionText = if (isMathOrdering) {
        "Hãy bấm chọn các thẻ bên dưới để sắp xếp theo thứ tự đúng:"
    } else {
        "Hãy bấm chọn các thẻ từ bên dưới để ghép thành câu hoàn chỉnh:"
    }

    val placeholderText = if (isMathOrdering) {
        "Bấm các thẻ phía dưới để xếp theo thứ tự tại đây..."
    } else {
        "Bấm các từ phía dưới để xếp câu tại đây..."
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Assembly Zone (Dashed Container)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            border = BorderStroke(2.dp, Color(0xFFFDE047))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🧩", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = instructionText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF78350F)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .border(2.dp, Color(0xFFF59E0B), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (assembledList.isEmpty()) {
                        Text(
                            text = placeholderText,
                            fontSize = 12.sp,
                            color = Color(0xFF94A3B8)
                        )
                    } else {
                        @OptIn(ExperimentalLayoutApi::class)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            assembledList.forEach { word ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFEF08A))
                                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                        .clickable {
                                            val newAssembled = assembledList.toMutableList().apply { remove(word) }
                                            val newRemaining = remainingPool.toMutableList().apply { add(word) }
                                            assembledList = newAssembled
                                            remainingPool = newRemaining
                                            onSequenceChanged(newAssembled)
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("$word ✕", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF78350F))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Remaining Words Pool
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF08A))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Thẻ từ (${remainingWordsText(remainingPool.size)}):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF78350F)
                )

                Spacer(modifier = Modifier.height(8.dp))

                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    remainingPool.forEach { word ->
                        Card(
                            modifier = Modifier.clickable {
                                val newAssembled = assembledList.toMutableList().apply { add(word) }
                                val newRemaining = remainingPool.toMutableList().apply { remove(word) }
                                assembledList = newAssembled
                                remainingPool = newRemaining
                                onSequenceChanged(newAssembled)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, Color(0xFFEAB308))
                        ) {
                            Text(
                                text = word,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun remainingWordsText(count: Int): String {
    return if (count > 0) "$count từ còn lại" else "Đã chọn hết"
}

// TYPE 5: ĐIỀN TỪ / SỐ CÒN THIẾU (Fill In Blank - Screenshots 5 & 7)
@Composable
fun FillInBlankQuestionItem(
    question: Question,
    userAnswer: String?,
    onAnswerEntered: (String) -> Unit
) {
    var textValue by remember(question.id) { mutableStateOf(userAnswer ?: "") }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "✏️ Nhập từ ngữ hoặc số thích hợp vào ô dưới đây:",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF78350F)
        )

        // Input TextField
        OutlinedTextField(
            value = textValue,
            onValueChange = {
                textValue = it
                onAnswerEntered(it)
            },
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, Color(0xFFDC2626), RoundedCornerShape(14.dp)),
            placeholder = { Text("Nhập đáp án tại đây...") },
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White
            )
        )
    }
}

// MULTI-SELECT CHECKBOXES
@Composable
fun MultiSelectQuestionItem(
    question: Question,
    selectedList: List<String>?,
    onSelectionChanged: (List<String>) -> Unit
) {
    val options = question.options ?: listOf("Lựa chọn 1", "Lựa chọn 2", "Lựa chọn 3", "Lựa chọn 4")
    val currentSelected = remember(question.id) { mutableStateListOf<String>().apply { addAll(selectedList ?: emptyList()) } }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            val isChecked = currentSelected.contains(option)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (isChecked) currentSelected.remove(option) else currentSelected.add(option)
                        onSelectionChanged(currentSelected.toList())
                    },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isChecked) Color(0xFFDCFCE7) else Color.White
                ),
                border = BorderStroke(
                    width = if (isChecked) 2.5.dp else 1.5.dp,
                    color = Color(0xFFB45309) // Brownish-yellow (vàng nâu) border
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isChecked,
                        onCheckedChange = { checked ->
                            if (checked) currentSelected.add(option) else currentSelected.remove(option)
                            onSelectionChanged(currentSelected.toList())
                        },
                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFF10B981))
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = option,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isChecked) FontWeight.Bold else FontWeight.Normal,
                        color = Color(0xFF0F172A)
                    )
                }
            }
        }
    }
}

@Composable
fun MathFormattedText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 15.sp,
    fontWeight: FontWeight = FontWeight.Bold,
    color: Color = Color(0xFF0F172A)
) {
    val formatted = remember(text) {
        text.replace("^2", "²")
            .replace("^3", "³")
            .replace("^4", "⁴")
            .replace("sqrt", "√")
            .replace("*", "×")
    }

    Text(
        text = formatted,
        modifier = modifier,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = color,
        lineHeight = (fontSize.value * 1.35).sp
    )
}
