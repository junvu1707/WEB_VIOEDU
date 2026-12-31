package com.vttd.onluyenvio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.vttd.onluyenvio.data.model.UserProfile

@Composable
fun LoginActivationModal(
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    onActivateCode: (code: String, email: String, password: String) -> Pair<Boolean, String>
) {
    var activationCode by remember { mutableStateOf("") }
    var parentEmail by remember { mutableStateOf("") }
    var emailPassword by remember { mutableStateOf("") }
    var rememberLogin by remember { mutableStateOf(true) }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isSuccessFeedback by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color.White,
            border = BorderStroke(3.dp, Color(0xFF0284C7)),
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFE0F2FE)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.VpnKey,
                                contentDescription = null,
                                tint = Color(0xFF0284C7),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "ĐĂNG NHẬP MÃ KÍCH HOẠT VIP",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0369A1)
                            )
                            Text(
                                text = "Mở khóa 18 vòng thi • Tự động ghi nhớ lần sau",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0284C7)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Đóng", tint = Color(0xFF94A3B8))
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Color(0xFFE2E8F0))

                // CONTACT INFO BOX
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF)),
                    border = BorderStroke(1.dp, Color(0xFFBAE6FD))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("📞", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Liên hệ Đăng Ký Mã VIP (Junvu):",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "• Email: junvu1707@gmail.com\n• Zalo / Hotline: 0972.17.07.86 (Junvu)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF0C4A6E),
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // VIP PACKAGES OVERVIEW
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
                    border = BorderStroke(1.dp, Color(0xFFFDE047))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "👑 Các Gói VIP Chính Thức:",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF78350F)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "1. VIP 1 (1 Năm): Học full 1 lớp trong 1 năm\n2. VIP 2 (3 Năm - 1 Cấp Học): Full 1 cấp (Tiểu học/THCS) 3 năm\n3. SIÊU VIP (9 Lớp - 5 Năm): Full 9 lớp (Lớp 1-9) trong 5 năm",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E),
                            lineHeight = 17.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3 INPUT FIELDS FORM
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // FIELD 1: MÃ KÍCH HOẠT
                    OutlinedTextField(
                        value = activationCode,
                        onValueChange = {
                            activationCode = it.uppercase()
                            feedbackMessage = null
                        },
                        label = { Text("1. Mã kích hoạt (Ví dụ: V14_X7K92_001)") },
                        placeholder = { Text("V14_X7K92_001") },
                        singleLine = true,
                        leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = Color(0xFF0284C7)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // FIELD 2: EMAIL PHỤ HUYNH
                    OutlinedTextField(
                        value = parentEmail,
                        onValueChange = {
                            parentEmail = it
                            feedbackMessage = null
                        },
                        label = { Text("2. Email phụ huynh") },
                        placeholder = { Text("phuhuynh@gmail.com") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFF0284C7)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // FIELD 3: MẤT KHẨU EMAIL
                    OutlinedTextField(
                        value = emailPassword,
                        onValueChange = {
                            emailPassword = it
                            feedbackMessage = null
                        },
                        label = { Text("3. Mật khẩu email") },
                        placeholder = { Text("Mật khẩu xác nhận") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF0284C7)) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // WARNING BOX (Nội dung cảnh báo không dùng 1 tài khoản cho nhiều thiết bị)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                    border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚠️", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "CẢNH BÁO QUAN TRỌNG: Không được dùng 1 tài khoản cho nhiều thiết bị đồng thời! Hệ thống sẽ tự động phát hiện và khóa tài khoản vi phạm vĩnh viễn!",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF991B1B),
                            lineHeight = 15.sp
                        )
                    }
                }

                feedbackMessage?.let { msg ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = msg,
                        color = if (isSuccessFeedback) Color(0xFF166534) else Color(0xFFDC2626),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Checkbox: Ghi nhớ đăng nhập
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = rememberLogin,
                        onCheckedChange = { rememberLogin = it }
                    )
                    Text(
                        text = "Ghi nhớ đăng nhập (Lần sau tự động vào học)",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF334155)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ACTION BUTTON
                Button(
                    onClick = {
                        if (activationCode.isBlank()) {
                            feedbackMessage = "Vui lòng nhập Mã kích hoạt!"
                            isSuccessFeedback = false
                            return@Button
                        }
                        if (parentEmail.isBlank() || !parentEmail.contains("@")) {
                            feedbackMessage = "Vui lòng nhập đúng Email phụ huynh!"
                            isSuccessFeedback = false
                            return@Button
                        }
                        if (emailPassword.isBlank()) {
                            feedbackMessage = "Vui lòng nhập Mật khẩu email!"
                            isSuccessFeedback = false
                            return@Button
                        }

                        val (success, msg) = onActivateCode(
                            activationCode.trim(),
                            parentEmail.trim(),
                            emailPassword.trim()
                        )
                        feedbackMessage = msg
                        isSuccessFeedback = success
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "🚀 Đăng Nhập Ngay",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Chưa có Mã Kích Hoạt? Đăng ký mua VIP tại đây →",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onDismiss() }
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}
