package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.UserProfile
import com.example.data.model.VipTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PreferencesRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("vio_app_prefs", Context.MODE_PRIVATE)

    private val _userProfile = MutableStateFlow(loadUserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private fun loadUserProfile(): UserProfile {
        val studentName = prefs.getString("student_name", "Cô bé dễ thương") ?: "Cô bé dễ thương"
        val selectedGrade = prefs.getInt("selected_grade", 4)
        val vipTierStr = prefs.getString("vip_tier", VipTier.FREE.name) ?: VipTier.FREE.name
        val vipTier = try { VipTier.valueOf(vipTierStr) } catch (e: Exception) { VipTier.FREE }
        val unlockedRound = prefs.getInt("unlocked_round", 3)
        val coins = prefs.getInt("coins", 180)
        val totalStars = prefs.getInt("total_stars", 180)
        val completedExams = prefs.getInt("completed_exams", 3)
        val highestScore = prefs.getInt("highest_score", 300)
        val currentAvatarId = prefs.getString("current_avatar", "chibi_f1") ?: "chibi_f1"
        val equippedHairId = prefs.getString("equipped_hair", "hair_none") ?: "hair_none"
        val equippedClothesId = prefs.getString("equipped_clothes", "cloth_aodai") ?: "cloth_aodai"
        val equippedAccessoryId = prefs.getString("equipped_accessory", "acc_no_do") ?: "acc_no_do"
        val unlockedAvatarIds = prefs.getStringSet("unlocked_avatars", setOf(
            "chibi_f1", "chibi_f2", "chibi_f3", "chibi_f4", "chibi_f5",
            "chibi_m1", "chibi_m2", "chibi_m3", "chibi_m4", "chibi_m5",
            "hair_none", "hair_short", "hair_long", "hair_curly", "hair_spiky", "hair_braid",
            "cloth_gam", "cloth_aodai_hong", "cloth_aodai", "cloth_sen", "cloth_dam",
            "acc_none", "acc_no_do", "acc_bom_hoa", "acc_vuong_mien"
        )) ?: setOf("chibi_f1")
        val soundEnabled = prefs.getBoolean("sound_enabled", true)

        return UserProfile(
            studentName = studentName,
            selectedGrade = selectedGrade,
            vipTier = vipTier,
            unlockedRound = unlockedRound,
            coins = coins,
            totalStars = totalStars,
            completedExamsCount = completedExams,
            highestScore = highestScore,
            currentAvatarId = currentAvatarId,
            equippedHairId = equippedHairId,
            equippedClothesId = equippedClothesId,
            equippedAccessoryId = equippedAccessoryId,
            unlockedAvatarIds = unlockedAvatarIds,
            soundEnabled = soundEnabled
        )
    }

    fun updateStudentName(name: String) {
        prefs.edit().putString("student_name", name).apply()
        _userProfile.value = _userProfile.value.copy(studentName = name)
    }

    fun updateGrade(grade: Int) {
        prefs.edit().putInt("selected_grade", grade).apply()
        _userProfile.value = _userProfile.value.copy(selectedGrade = grade)
    }

    fun purchaseVip(tier: VipTier) {
        prefs.edit().putString("vip_tier", tier.name).apply()
        _userProfile.value = _userProfile.value.copy(vipTier = tier)
    }

    fun selectAvatar(avatarId: String) {
        val activeAvatar = com.example.data.model.ChibiAvatarItem.SAMPLE_AVATARS.find { it.id == avatarId }
        val newName = activeAvatar?.name ?: _userProfile.value.studentName
        prefs.edit()
            .putString("current_avatar", avatarId)
            .putString("student_name", newName)
            .apply()
        _userProfile.value = _userProfile.value.copy(currentAvatarId = avatarId, studentName = newName)
    }

    fun equipHair(hairId: String) {
        prefs.edit().putString("equipped_hair", hairId).apply()
        _userProfile.value = _userProfile.value.copy(equippedHairId = hairId)
    }

    fun equipClothes(clothesId: String) {
        prefs.edit().putString("equipped_clothes", clothesId).apply()
        _userProfile.value = _userProfile.value.copy(equippedClothesId = clothesId)
    }

    fun equipAccessory(accessoryId: String) {
        prefs.edit().putString("equipped_accessory", accessoryId).apply()
        _userProfile.value = _userProfile.value.copy(equippedAccessoryId = accessoryId)
    }

    fun unlockAvatarWithStars(avatarId: String, priceStars: Int): Boolean {
        if (_userProfile.value.totalStars >= priceStars) {
            val newStars = _userProfile.value.totalStars - priceStars
            val newSet = _userProfile.value.unlockedAvatarIds + avatarId

            prefs.edit()
                .putInt("total_stars", newStars)
                .putStringSet("unlocked_avatars", newSet)
                .apply()

            _userProfile.value = _userProfile.value.copy(
                totalStars = newStars,
                unlockedAvatarIds = newSet
            )
            return true
        }
        return false
    }

    fun toggleSound() {
        val newSound = !_userProfile.value.soundEnabled
        prefs.edit().putBoolean("sound_enabled", newSound).apply()
        _userProfile.value = _userProfile.value.copy(soundEnabled = newSound)
    }

    fun addRewards(earnedCoins: Int, earnedStars: Int) {
        val newCoins = _userProfile.value.coins + earnedCoins
        val newStars = _userProfile.value.totalStars + earnedStars
        val newCount = _userProfile.value.completedExamsCount + 1

        prefs.edit()
            .putInt("coins", newCoins)
            .putInt("total_stars", newStars)
            .putInt("completed_exams", newCount)
            .apply()

        _userProfile.value = _userProfile.value.copy(
            coins = newCoins,
            totalStars = newStars,
            completedExamsCount = newCount
        )
    }

    fun unlockNextRound(currentRound: Int) {
        if (currentRound >= _userProfile.value.unlockedRound && currentRound < 20) {
            val next = currentRound + 1
            prefs.edit().putInt("unlocked_round", next).apply()
            _userProfile.value = _userProfile.value.copy(unlockedRound = next)
        }
    }

    fun getDeviceId(context: Context): String {
        val androidId = try {
            android.provider.Settings.Secure.getString(context.contentResolver, android.provider.Settings.Secure.ANDROID_ID)
        } catch (e: Exception) { null }

        if (!androidId.isNullOrEmpty() && androidId != "9774d56d682e549c") {
            return androidId
        }
        var savedId = prefs.getString("device_id", null)
        if (savedId.isNullOrBlank()) {
            savedId = "DEV-" + java.util.UUID.randomUUID().toString().take(8).uppercase()
            prefs.edit().putString("device_id", savedId).apply()
        }
        return savedId
    }

    fun saveVipRegistration(accountName: String, parentEmail: String, deviceId: String, tier: VipTier) {
        val cleanAccount = accountName.trim()
        val cleanEmail = parentEmail.trim()
        val cleanDevice = deviceId.trim()

        prefs.edit()
            .putString("reg_account_$cleanAccount", cleanAccount)
            .putString("reg_email_$cleanAccount", cleanEmail)
            .putString("reg_device_$cleanAccount", cleanDevice)
            .putString("reg_tier_$cleanAccount", tier.name)
            .putString("last_reg_account", cleanAccount)
            .putString("last_reg_email", cleanEmail)
            .putString("last_reg_device", cleanDevice)
            .putString("last_reg_tier", tier.name)
            .putString("vip_tier", tier.name)
            .putString("student_name", cleanAccount)
            .apply()

        _userProfile.value = _userProfile.value.copy(
            studentName = cleanAccount,
            vipTier = tier
        )

        // Send email notification to admin email: junvu.dev@gmail.com
        val tierName = when (tier) {
            VipTier.SIEU_VIP -> "SIÊU VIP (Toàn Diện 9 Lớp - 149.000đ)"
            VipTier.VIP_LEVEL_2 -> "VIP 2 (Trọn Đời - 99.000đ)"
            VipTier.VIP_LEVEL_1 -> "VIP 1 (Học Kỳ - 49.000đ)"
            VipTier.FREE -> "Thường"
        }
        sendVipRegistrationEmail(cleanAccount, cleanEmail, cleanDevice, tierName)
    }

    fun restoreVipRegistration(accountName: String, parentEmail: String, currentDeviceId: String): Pair<Boolean, String> {
        val cleanAccount = accountName.trim()
        val cleanEmail = parentEmail.trim()
        val cleanDevice = currentDeviceId.trim()

        // Admin accounts automatically restore SIEU_VIP
        if (cleanAccount.lowercase() in listOf("testapp", "uyenlp1310")) {
            purchaseVip(VipTier.SIEU_VIP)
            updateStudentName(cleanAccount)
            return Pair(true, "SIÊU VIP (Toàn Diện Admin)")
        }

        val savedEmail = prefs.getString("reg_email_$cleanAccount", null)
        val savedDevice = prefs.getString("reg_device_$cleanAccount", null)
        val savedTierStr = prefs.getString("reg_tier_$cleanAccount", null)

        val lastAccount = prefs.getString("last_reg_account", null)
        val lastEmail = prefs.getString("last_reg_email", null)
        val lastDevice = prefs.getString("last_reg_device", null)
        val lastTierStr = prefs.getString("last_reg_tier", null)

        val matchedTierStr = when {
            savedEmail != null && savedEmail.equals(cleanEmail, ignoreCase = true) &&
                    (savedDevice.isNullOrBlank() || savedDevice.equals(cleanDevice, ignoreCase = true)) -> savedTierStr

            lastAccount != null && lastAccount.equals(cleanAccount, ignoreCase = true) &&
                    lastEmail != null && lastEmail.equals(cleanEmail, ignoreCase = true) &&
                    (lastDevice.isNullOrBlank() || lastDevice.equals(cleanDevice, ignoreCase = true)) -> lastTierStr

            lastEmail != null && lastEmail.equals(cleanEmail, ignoreCase = true) &&
                    lastDevice != null && lastDevice.equals(cleanDevice, ignoreCase = true) -> lastTierStr

            else -> null
        }

        if (matchedTierStr != null) {
            val tier = try { VipTier.valueOf(matchedTierStr) } catch (e: Exception) { VipTier.VIP_LEVEL_1 }
            purchaseVip(tier)
            updateStudentName(cleanAccount)
            val tierName = when (tier) {
                VipTier.SIEU_VIP -> "SIÊU VIP (Toàn Diện 9 Lớp - 149k)"
                VipTier.VIP_LEVEL_2 -> "VIP 2 (Trọn Đời - 99k)"
                VipTier.VIP_LEVEL_1 -> "VIP 1 (Học Kỳ - 49k)"
                VipTier.FREE -> "Thường"
            }
            return Pair(true, tierName)
        }

        return Pair(false, "Không tìm thấy thông tin đăng ký VIP khớp với Tài khoản '$cleanAccount', Email '$cleanEmail' và ID thiết bị này.")
    }

    private fun sendVipRegistrationEmail(
        accountName: String,
        parentEmail: String,
        deviceId: String,
        vipTierName: String
    ) {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val url = java.net.URL("https://formsubmit.co/ajax/junvu.dev@gmail.com")
                val conn = url.openConnection() as java.net.HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Accept", "application/json")
                conn.doOutput = true

                val jsonBody = """
                    {
                        "subject": "ĐĂNG KÝ TÀI KHOẢN VIP VIOEDU - $accountName",
                        "Tài_khoản": "$accountName",
                        "Email_phụ_huynh": "$parentEmail",
                        "ID_thiết_bị": "$deviceId",
                        "Gói_VIP_đăng_ký": "$vipTierName",
                        "_replyto": "$parentEmail"
                    }
                """.trimIndent()

                conn.outputStream.use { os ->
                    os.write(jsonBody.toByteArray(Charsets.UTF_8))
                }
                val code = conn.responseCode
                android.util.Log.d("VipEmail", "Sent VIP Email to junvu.dev@gmail.com, Response: $code")
            } catch (e: Exception) {
                android.util.Log.e("VipEmail", "Failed to send VIP email notification", e)
            }
        }
    }
}
