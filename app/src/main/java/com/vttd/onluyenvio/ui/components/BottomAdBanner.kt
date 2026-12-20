package com.vttd.onluyenvio.ui.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.vttd.onluyenvio.data.model.UserProfile

@Composable
fun BottomAdBanner(
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    // Quảng cáo đã được tắt hoàn toàn theo yêu cầu người dùng
    Spacer(modifier = modifier.height(0.dp))
}
