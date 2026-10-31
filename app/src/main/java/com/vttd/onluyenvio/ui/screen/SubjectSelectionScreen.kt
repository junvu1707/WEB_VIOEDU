package com.vttd.onluyenvio.ui.screen

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.data.model.ChallengeStage
import com.vttd.onluyenvio.data.model.Subject
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.ui.theme.*

@Composable
fun SubjectSelectionScreen(
    userProfile: UserProfile,
    onBackClick: () -> Unit,
    onStartExam: (grade: Int, subjects: List<String>, round: Int, questionCount: Int) -> Unit
) {
    BackHandler { onBackClick() }

    var selectedGrade by remember { mutableStateOf(userProfile.selectedGrade) }
    var selectedSubjects by remember { mutableStateOf(mutableSetOf("toan", "tv", "tta", "ta")) }
    var selectedRound by remember { mutableStateOf(userProfile.unlockedRound.coerceIn(1, 20)) }
    var questionCount by remember { mutableStateOf(30) }

    val subjects = Subject.getAllSubjects(selectedGrade)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Navigation Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại")
            }
            Text(
                text = "Tùy Chỉnh Đề Thi",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        // Section 1: Choose Grade (Khối Lớp - All Open 1-9)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "1. CHỌN KHỐI LỚP HỌC",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IndigoPrimary
                )
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Cấp Tiểu Học (Lớp 1 - 5):", fontSize = 12.sp, color = TextSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..5).forEach { g ->
                            FilterChip(
                                selected = selectedGrade == g,
                                onClick = { selectedGrade = g },
                                label = { Text("Lớp $g", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = IndigoContainer)
                            )
                        }
                    }

                    Text("Cấp THCS (Lớp 6 - 9):", fontSize = 12.sp, color = TextSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (6..9).forEach { g ->
                            FilterChip(
                                selected = selectedGrade == g,
                                onClick = { selectedGrade = g },
                                label = { Text("Lớp $g", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = IndigoContainer)
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Multiple Subject Selection (Chọn Đa Môn Thi - Vibrant Orange)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "2. Chọn môn thi (có thể chọn nhiều môn)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEA580C)
                    )
                    Text(
                        text = "Đã chọn ${selectedSubjects.size}/${subjects.size}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFEA580C)
                    )
                }
                Text(
                    text = "Tổng số câu hỏi sẽ tự động chia đều cho các môn thi bạn đã chọn.",
                    fontSize = 12.sp,
                    color = TextSecondary,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                subjects.forEach { subj ->
                    val isChecked = selectedSubjects.contains(subj.id)

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable {
                                if (isChecked) {
                                    if (selectedSubjects.size > 1) {
                                        selectedSubjects = selectedSubjects.toMutableSet().apply { remove(subj.id) }
                                    }
                                } else {
                                    selectedSubjects = selectedSubjects.toMutableSet().apply { add(subj.id) }
                                }
                            },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isChecked) Color(0xFFEA580C) else Color(0xFFFFF7ED)
                        ),
                        border = BorderStroke(
                            width = if (isChecked) 2.dp else 1.dp,
                            color = if (isChecked) Color(0xFF9A3412) else Color(0xFFFED7AA)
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
                                    if (!checked && selectedSubjects.size > 1) {
                                        selectedSubjects = selectedSubjects.toMutableSet().apply { remove(subj.id) }
                                    } else if (checked) {
                                        selectedSubjects = selectedSubjects.toMutableSet().apply { add(subj.id) }
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color.White,
                                    checkmarkColor = Color(0xFFEA580C),
                                    uncheckedColor = Color(0xFFC2410C)
                                )
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = subj.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isChecked) Color.White else Color(0xFF9A3412)
                                )
                                Text(
                                    text = subj.description,
                                    fontSize = 11.sp,
                                    color = if (isChecked) Color(0xFFFFEDD5) else Color(0xFF78350F)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Question Count & Challenge Round
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, BorderLight)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "3. SỐ CÂU HỎI & VÒNG THI",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = IndigoPrimary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Số lượng câu hỏi đề thi:", fontSize = 12.sp, color = TextSecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(10, 20, 30, 50).forEach { count ->
                        FilterChip(
                            selected = questionCount == count,
                            onClick = { questionCount = count },
                            label = { Text("$count câu ${if (count == 30) "(Mặc định)" else ""}", fontWeight = FontWeight.Bold) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val stage = ChallengeStage.getStageForRound(selectedRound)
                Text(
                    text = "Vòng thi: Thử thách $selectedRound (${stage.name})",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = stage.description,
                    fontSize = 11.sp,
                    color = TextSecondary
                )

                Slider(
                    value = selectedRound.toFloat(),
                    onValueChange = { selectedRound = it.toInt() },
                    valueRange = 1f..20f,
                    steps = 18,
                    colors = SliderDefaults.colors(thumbColor = IndigoPrimary, activeTrackColor = IndigoPrimary)
                )
            }
        }

        // Start Exam Button
        Button(
            onClick = {
                onStartExam(selectedGrade, selectedSubjects.toList(), selectedRound, questionCount)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("BẮT ĐẦU THI NGAY ($questionCount CÂU)", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}
