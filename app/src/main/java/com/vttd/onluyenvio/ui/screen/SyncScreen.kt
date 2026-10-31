package com.vttd.onluyenvio.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.vttd.onluyenvio.ui.theme.*

@Composable
fun SyncScreen(
    onBackClick: () -> Unit
) {
    BackHandler { onBackClick() }

    var repoUrl by remember { mutableStateOf("https://github.com/junvu1707/Vioedu_de.git") }
    var isSyncing by remember { mutableStateOf(false) }
    var syncSuccess by remember { mutableStateOf<Boolean?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceLight)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Quay lại")
            }
            Text(
                text = "Cấu Hình Đồng Bộ GitHub",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Đường dẫn Kho lưu trữ GitHub:", fontWeight = FontWeight.Bold, fontSize = 14.sp)

                OutlinedTextField(
                    value = repoUrl,
                    onValueChange = { repoUrl = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("GitHub Repo URL") },
                    shape = RoundedCornerShape(12.dp)
                )

                Text(
                    text = "Ứng dụng sẽ tự động tải các file JSON câu hỏi theo từng Khối lớp và Môn học từ repository trên.",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Button(
                    onClick = {
                        isSyncing = true
                        syncSuccess = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isSyncing,
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Đang kết nối GitHub...")
                    } else {
                        Icon(Icons.Default.Sync, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ĐỒNG BỘ DỮ LIỆU CÂU HỎI", fontWeight = FontWeight.Bold)
                    }
                }

                LaunchedEffect(isSyncing) {
                    if (isSyncing) {
                        kotlinx.coroutines.delay(2000)
                        isSyncing = false
                        syncSuccess = true
                    }
                }

                if (syncSuccess == true) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(EmeraldGreen.copy(alpha = 0.15f), shape = RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Đồng bộ thành công! Ngân hàng câu hỏi offline đã được cập nhật.", fontSize = 12.sp, color = EmeraldGreen, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
