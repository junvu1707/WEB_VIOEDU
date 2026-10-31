package com.vttd.onluyenvio.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier

@Composable
fun BottomAdBanner(
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    if (userProfile.vipTier == VipTier.VIP_LEVEL_2 || userProfile.vipTier == VipTier.SIEU_VIP || userProfile.isAdmin) {
        // VIP users have ads disabled
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .height(40.dp),
            color = Color(0xFFFEF3C7)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "👑 Tài Khoản VIP: Đã Tắt Hoàn Toàn Quảng Cáo",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB45309)
                )
            }
        }
    } else {
        // Standard Ad Banner (AdMob 468x60 Test Banner)
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            shape = RoundedCornerShape(10.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFFEF08A), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Nice job!",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF854D0E)
                    )
                }

                Text(
                    text = "Quảng cáo thử nghiệm • This is a 468x60 test ad.",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B)
                )

                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Ad Info",
                    tint = Color(0xFF0284C7),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
