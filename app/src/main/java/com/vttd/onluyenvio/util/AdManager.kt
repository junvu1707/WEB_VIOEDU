package com.vttd.onluyenvio.util

import android.content.Context
import com.vttd.onluyenvio.data.model.UserProfile

/**
 * AdManager xử lý trải nghiệm ứng dụng hoàn toàn không có quảng cáo (Ad-Free).
 * Tất cả các lượt yêu cầu phần thưởng hoặc xem ad được kích hoạt nhận thưởng miễn phí ngay lập tức.
 */
object AdManager {
    const val BANNER_AD_UNIT_ID = ""
    const val REWARDED_AD_UNIT_ID = ""

    fun initAdMobSettings(context: Context) {
        // Không khởi tạo AdMob để đảm bảo không có quảng cáo
    }

    fun triggerRewardedAction(context: Context, userProfile: UserProfile, onRewardGranted: () -> Unit) {
        // Nhận phần thưởng trực tiếp không cần xem quảng cáo
        onRewardGranted()
    }

    fun triggerRewardedAction(userProfile: UserProfile, onRewardGranted: () -> Unit) {
        // Nhận phần thưởng trực tiếp không cần xem quảng cáo
        onRewardGranted()
    }
}
