package com.vttd.onluyenvio.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier
import com.vttd.onluyenvio.util.AdManager

@Composable
fun BottomAdBanner(
    userProfile: UserProfile,
    modifier: Modifier = Modifier
) {
    // Ẩn Banner hoàn toàn đối với người dùng VIP 2 (Trọn đời), SIÊU VIP và Admin
    val isAdFree = userProfile.isAdmin || userProfile.vipTier == VipTier.VIP_LEVEL_2 || userProfile.vipTier == VipTier.SIEU_VIP
    if (isAdFree) {
        Spacer(modifier = modifier.height(0.dp))
        return
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier.fillMaxWidth(),
            factory = { context ->
                AdView(context).apply {
                    setAdSize(AdSize.BANNER)
                    adUnitId = AdManager.BANNER_AD_UNIT_ID
                    loadAd(AdRequest.Builder().build())
                }
            }
        )
    }
}
