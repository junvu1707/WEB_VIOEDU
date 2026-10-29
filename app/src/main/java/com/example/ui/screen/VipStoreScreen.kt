package com.example.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import com.example.data.model.UserProfile
import com.example.data.model.VipTier
import com.example.ui.theme.*

@Composable
fun VipStoreScreen(
    userProfile: UserProfile,
    onBackClick: () -> Unit,
    onBuyVipPackage: (VipTier) -> Unit
) {
    var showSuccessDialog by remember { mutableStateOf(false) }
    var purchasedTierName by remember { mutableStateOf("") }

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
                text = "Cửa Hàng Nâng Cấp VIP",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Text(
            text = "Mở khóa toàn bộ ngân hàng câu hỏi, không giới hạn lượt thi và tắt quảng cáo.",
            fontSize = 13.sp,
            color = TextSecondary
        )

        // VIP Tier 1 Package Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(2.dp, if (userProfile.vipTier == VipTier.VIP_LEVEL_1) EmeraldGreen else BorderLight)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GÓI VIP 1 (1 CẤP HỌC)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = IndigoPrimary
                    )
                    Text(
                        text = "49.000 đ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberGold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mở khóa trọn bộ kiến thức 1 Cấp học (Ví dụ Cấp Tiểu học Lớp 1-5 HOẶC Cấp THCS Lớp 6-9).",
                    fontSize = 12.sp,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VipFeatureItem("Mở khóa toàn bộ khối lớp trong 1 cấp học")
                    VipFeatureItem("Đồng bộ đề thi mới nhất từ GitHub")
                    VipFeatureItem("Tải đề offline làm bài không cần internet")
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (userProfile.vipTier == VipTier.VIP_LEVEL_1) {
                    Button(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text("ĐÃ KÍCH HOẠT", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            onBuyVipPackage(VipTier.VIP_LEVEL_1)
                            purchasedTierName = "VIP 1 (1 Cấp Học)"
                            showSuccessDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("MUA NGAY CHỈ 49.000đ", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // VIP Tier 2 Package Card (Toàn diện 9 lớp)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = IndigoContainer),
            border = BorderStroke(2.dp, AmberGold)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GÓI VIP 2 (TOÀN DIỆN 9 LỚP)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = OnIndigoContainer
                    )
                    Text(
                        text = "99.000 đ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = AmberGold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mở khóa TOÀN BỘ 9 KHỐI LỚP (Từ Lớp 1 đến Lớp 9) cho cả gia đình.",
                    fontSize = 12.sp,
                    color = OnIndigoContainer.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    VipFeatureItem("Mở khóa TOÀN BỘ 9 Khối Lớp (Lớp 1 -> Lớp 9)")
                    VipFeatureItem("Không giới hạn tạo bài thi Đa Môn")
                    VipFeatureItem("Tắt hoàn toàn quảng cáo")
                    VipFeatureItem("Cập nhật kho đề thi nâng cao VioEdu liên tục")
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (userProfile.vipTier == VipTier.VIP_LEVEL_2) {
                    Button(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen)
                    ) {
                        Text("ĐÃ KÍCH HOẠT TOÀN BỘ", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            onBuyVipPackage(VipTier.VIP_LEVEL_2)
                            purchasedTierName = "VIP 2 (Toàn Diện 9 Lớp)"
                            showSuccessDialog = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberGold),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("MUA TOÀN DIỆN CHỈ 99.000đ", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            title = { Text("Thanh Toán Thành Công!") },
            text = { Text("Chúc mừng bạn đã nâng cấp thành công $purchasedTierName qua Google Play Billing. Toàn bộ tính năng nâng cấp đã được kích hoạt!") },
            confirmButton = {
                TextButton(onClick = { showSuccessDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }
}

@Composable
private fun VipFeatureItem(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGreen, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = text, fontSize = 12.sp, color = TextPrimary)
    }
}
