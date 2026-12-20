package com.vttd.onluyenvio.ui.screen

import androidx.activity.compose.BackHandler

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.data.model.ChallengeStage
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.ui.theme.*

@Composable
fun ChallengeMapScreen(
    userProfile: UserProfile,
    onBackClick: () -> Unit,
    onSelectRound: (round: Int) -> Unit
) {
    BackHandler { onBackClick() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .padding(16.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại")
            }
            Text(
                text = "Bản Đồ 18 Vòng Thử Thách",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(ChallengeStage.ALL_STAGES) { stage ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, BorderLight)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${stage.id}. ${stage.name}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Grid of rounds inside this stage (3 per row)
                        val roundsList = stage.roundsRange.toList()
                        val itemsPerRow = 3
                        val rowCount = (roundsList.size + itemsPerRow - 1) / itemsPerRow

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (row in 0 until rowCount) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    for (col in 0 until itemsPerRow) {
                                        val idx = row * itemsPerRow + col
                                        if (idx < roundsList.size) {
                                            val roundNum = roundsList[idx]
                                            val isUnlocked = userProfile.isAdmin || roundNum <= userProfile.unlockedRound

                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(top = 8.dp)
                                            ) {
                                                Card(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .aspectRatio(if (isUnlocked) 1f else 1.11f)
                                                        .clip(RoundedCornerShape(16.dp))
                                                        .clickable { onSelectRound(roundNum) },
                                                    colors = CardDefaults.cardColors(
                                                        containerColor = if (isUnlocked) Color.White else Color(0xFFFEF3C7)
                                                    ),
                                                    border = BorderStroke(
                                                        width = 1.5.dp,
                                                        color = if (isUnlocked) Color(0xFF4ADE80) else Color(0xFFF59E0B)
                                                    )
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(top = 8.dp, bottom = 6.dp, start = 4.dp, end = 4.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        // Center Icon (Stage themed icon - 80% size) placed in center box
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .fillMaxWidth(),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Box(
                                                                modifier = Modifier
                                                                    .size(34.dp)
                                                                    .clip(CircleShape)
                                                                    .background(Color.White)
                                                                    .border(1.dp, Color(0xFFFDE68A), CircleShape),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                if (stage.imageRes != 0) {
                                                                    Image(
                                                                        painter = painterResource(id = stage.imageRes),
                                                                        contentDescription = null,
                                                                        modifier = Modifier
                                                                            .fillMaxSize()
                                                                            .clip(CircleShape),
                                                                        contentScale = ContentScale.Crop
                                                                    )
                                                                } else {
                                                                    Text(
                                                                        text = stage.emojiIcon,
                                                                        fontSize = 18.sp
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        // Title "Thử thách $roundNum" shifted down lower
                                                        Text(
                                                            text = "Thử thách $roundNum",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF1E293B)
                                                        )

                                                        Spacer(modifier = Modifier.height(3.dp))

                                                        // Bottom Button ("Khám Phá" if unlocked, "Mở Khóa >" if locked)
                                                        Box(
                                                            modifier = Modifier
                                                                .height(22.dp)
                                                                .padding(horizontal = 4.dp)
                                                                .fillMaxWidth()
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .background(if (isUnlocked) Color(0xFFF59E0B) else Color(0xFFD97706)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Text(
                                                                text = if (isUnlocked) "Khám Phá" else "Mở Khóa >",
                                                                fontSize = 8.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = Color.White
                                                            )
                                                        }
                                                    }
                                                }

                                                // Floating Top Badge
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopCenter)
                                                        .offset(y = (-7).dp)
                                                        .height(24.dp)
                                                        .aspectRatio(2.4f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(if (isUnlocked) Color(0xFF10B981) else Color(0xFF94A3B8)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isUnlocked) "Đã Mở" else "Khóa",
                                                            fontSize = 8.5.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color.White
                                                        )
                                                        Text(
                                                            text = if (isUnlocked) "✔" else "🔒",
                                                            fontSize = 8.sp,
                                                            color = Color.White
                                                        )
                                                    }
                                                }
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
        }
    }
}
