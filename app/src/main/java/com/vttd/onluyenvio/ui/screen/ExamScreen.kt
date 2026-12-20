package com.vttd.onluyenvio.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.vttd.onluyenvio.data.model.ChallengeStage
import com.vttd.onluyenvio.data.model.Question
import com.vttd.onluyenvio.ui.components.*
import com.vttd.onluyenvio.viewmodel.ExamState

@Composable
fun ExamScreen(
    activeState: ExamState.Active,
    onAnswerSubmitted: (questionId: String, answer: Any) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onJumpToQuestion: (index: Int) -> Unit,
    onSubmitExamClick: () -> Unit,
    onExitClick: () -> Unit
) {
    val currentQuestion = activeState.questions[activeState.currentIndex]
    val currentAnswer = activeState.userAnswers[currentQuestion.id]

    // Mặc định ẩn danh sách 30 câu hỏi (showQuestionGrid = false)
    var showQuestionGrid by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    // Immersive Fullscreen Mode (Tràn màn hình, ẩn thanh hệ thống Home, Back, Menu - Vuốt để hiện lại)
    val view = androidx.compose.ui.platform.LocalView.current
    DisposableEffect(Unit) {
        val window = (view.context as? android.app.Activity)?.window
        val controller = window?.let { androidx.core.view.WindowInsetsControllerCompat(it, view) }
        controller?.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        controller?.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        onDispose {
            controller?.show(androidx.core.view.WindowInsetsCompat.Type.systemBars())
        }
    }

    // Intercept system Back button & back gesture
    BackHandler {
        showExitDialog = true
    }

    val stage = ChallengeStage.getStageForRound(activeState.round)
    val mins = activeState.timeRemainingSeconds / 60
    val secs = activeState.timeRemainingSeconds % 60
    val timeFormatted = String.format("%02d:%02d", mins, secs)

    val subjectsText = remember(activeState.selectedSubjects) {
        val firstSubj = activeState.selectedSubjects.firstOrNull()?.lowercase() ?: "kethop"
        val singleName = when (firstSubj) {
            "kethop" -> "Kết hợp"
            "t", "toan" -> "Toán"
            "v", "tv" -> "Tiếng Việt"
            "tta" -> "Toán Tiếng Anh"
            "a", "ta", "tieng_anh" -> "Tiếng Anh"
            else -> "Kết hợp"
        }
        "Môn: $singleName"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFECFDF5)) // Very pale pastel green background
    ) {
        // TOP RED-ORANGE PASTEL GRADIENT HEADER BAR (Matching Home Screen Banner Theme)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.horizontalGradient(
                        colors = listOf(Color(0xFFF87171), Color(0xFFFB923C))
                    )
                )
                .border(2.dp, Color(0xFFFDE047), RoundedCornerShape(18.dp))
                .padding(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Top Row: Lớp _ Thử thách & Môn thi
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🏛️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Lớp ${currentQuestion.grade} • Thử thách ${activeState.round}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEF3C7))
                            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                            .padding(horizontal = 9.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = subjectsText,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Bottom Sub-bar Row: Timer, Answered Count, Submit, Exit
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Timer Pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEF3C7))
                            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("⏱️", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(timeFormatted, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF92400E))
                        }
                    }

                    // Answered Count Pill (Click to toggle 30-question grid list)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFEF3C7))
                            .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                            .clickable { showQuestionGrid = !showQuestionGrid }
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📝", fontSize = 11.sp)
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${activeState.userAnswers.size}/${activeState.questions.size} câu",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = if (showQuestionGrid) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "Mở danh sách câu hỏi",
                                tint = Color(0xFF92400E),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // Nộp Bài Button
                    Button(
                        onClick = onSubmitExamClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Nộp Bài", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }

                    // Thoát Button
                    Button(
                        onClick = { showExitDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Thoát", fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // QUESTION JUMP MATRIX (Matching Screenshots 6 & 7)
            AnimatedVisibility(visible = showQuestionGrid) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.5.dp, Color(0xFFFDE047))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DANH SÁCH 30 CÂU HỎI (Bấm số để nhảy câu):",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E293B)
                            )
                            IconButton(
                                onClick = { showQuestionGrid = false },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(Icons.Default.ExpandLess, contentDescription = null)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Grid of 30 buttons (10 items per row x 3 rows)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (row in 0 until 3) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    for (col in 0 until 10) {
                                        val qIdx = row * 10 + col
                                        if (qIdx < activeState.questions.size) {
                                            val qId = activeState.questions[qIdx].id
                                            val isAnswered = activeState.userAnswers.containsKey(qId)
                                            val isCurrent = qIdx == activeState.currentIndex

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .aspectRatio(1f)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        if (isCurrent) Color(0xFFEA580C)
                                                        else if (isAnswered) Color(0xFF059669)
                                                        else Color(0xFFF8FAFC)
                                                    )
                                                    .border(
                                                        1.dp,
                                                        if (isCurrent) Color(0xFF9A3412) else Color(0xFFCBD5E1),
                                                        RoundedCornerShape(6.dp)
                                                    )
                                                    .clickable { onJumpToQuestion(qIdx) },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${qIdx + 1}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isCurrent || isAnswered) Color.White else Color(0xFF334155)
                                                )
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // QUESTION CARD CONTAINER
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.5.dp, Color(0xFFFDE047))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Question Header Tag
                    val typeLabel = when (currentQuestion.type) {
                        "tn" -> "Trắc nghiệm 1 đáp án"
                        "chon" -> "Chọn nhiều đáp án đúng"
                        "noi" -> "Bé tinh mắt: Nối cặp từ"
                        "sx" -> if (com.vttd.onluyenvio.data.local.QuestionBank.normalizeSubject(currentQuestion.subject) in listOf("t", "tta")) "Bé nhanh trí: Sắp xếp thứ tự" else "Bé nhanh tay: Sắp xếp câu"
                        "dt" -> "Điền từ / Điền số còn thiếu"
                        else -> "Bé thông minh: Phân loại"
                    }

                    Text(
                        text = "Câu ${activeState.currentIndex + 1} / ${activeState.questions.size} • $typeLabel (+10 ⭐)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB45309)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Render Question Prompt Text for ALL question types
                    if (currentQuestion.question.isNotBlank()) {
                        Text(
                            text = currentQuestion.question,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            lineHeight = 22.sp
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Render dynamic item
                    when (currentQuestion.type) {
                        "tn" -> MultipleChoiceQuestionItem(
                            question = currentQuestion,
                            userAnswer = currentAnswer as? String,
                            onAnswerSelected = { ans -> onAnswerSubmitted(currentQuestion.id, ans) }
                        )
                        "chon" -> MultiSelectQuestionItem(
                            question = currentQuestion,
                            selectedList = currentAnswer as? List<String>,
                            onSelectionChanged = { list -> onAnswerSubmitted(currentQuestion.id, list) }
                        )
                        "dt" -> FillInBlankQuestionItem(
                            question = currentQuestion,
                            userAnswer = currentAnswer as? String,
                            onAnswerEntered = { ans -> onAnswerSubmitted(currentQuestion.id, ans) }
                        )
                        "sx" -> SentenceAssemblyQuestionItem(
                            question = currentQuestion,
                            userSequence = currentAnswer as? List<String>,
                            onSequenceChanged = { seq -> onAnswerSubmitted(currentQuestion.id, seq) }
                        )
                        "noi" -> MatchingQuestionItem(
                            question = currentQuestion,
                            userMatches = currentAnswer as? Map<String, String>,
                            onMatchesUpdated = { map -> onAnswerSubmitted(currentQuestion.id, map) }
                        )
                        else -> CategoryBasketQuestionItem(
                            question = currentQuestion,
                            userAnswer = currentAnswer as? Map<String, List<String>>,
                            onAnswerChanged = { map -> onAnswerSubmitted(currentQuestion.id, map) }
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Previous / Next Question Buttons (Matching Screenshots)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onPreviousClick,
                            enabled = activeState.currentIndex > 0,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("◄ Câu trước", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
                        }

                        Button(
                            onClick = onNextClick,
                            enabled = activeState.currentIndex < activeState.questions.size - 1,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Câu sau ►", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }

    // Custom Exit Confirmation Dialog matching User's Screenshot
    if (showExitDialog) {
        Dialog(onDismissRequest = { showExitDialog = false }) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(2.dp, Color(0xFFFBBF24)) // Yellow/Gold border
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Icon: Blue Kitten Logo of the App (Replacing the scroll icon)
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(1.5.dp, Color(0xFFF59E0B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = com.vttd.onluyenvio.R.drawable.app_logo),
                            contentDescription = "Logo Mèo Con",
                            modifier = Modifier
                                .fillMaxSize()
                                .scale(1.25f),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title: XÁC NHẬN
                    Text(
                        text = "XÁC NHẬN",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF881337)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Message: Bạn muốn thoát bài thi?
                    Text(
                        text = "Bạn muốn thoát bài thi?",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    // Buttons Row: [ Có ] [ Không ]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // "Có" Button - Red Pill Button
                        Button(
                            onClick = {
                                showExitDialog = false
                                onExitClick()
                            },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "Có",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // "Không" Button - Light Grey Rounded Button
                        Button(
                            onClick = { showExitDialog = false },
                            modifier = Modifier
                                .weight(0.8f)
                                .height(46.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE2E8F0)),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Text(
                                text = "Không",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF334155)
                            )
                        }
                    }
                }
            }
        }
    }
}
