package com.vttd.onluyenvio.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.content.SharedPreferences
import android.provider.Settings
import android.util.Log
import androidx.core.content.edit
import com.vttd.onluyenvio.data.model.ChibiAvatarItem
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.UUID

class PreferencesRepository(context: Context) {

    private val appContext: Context = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences("vio_app_prefs", Context.MODE_PRIVATE)

    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _userProfile = MutableStateFlow(loadUserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private fun loadUserProfile(): UserProfile {
        val rawStudentName = prefs.getString("student_name", "") ?: ""
        // If the saved name matches an avatar name, treat as not custom so character name can adapt dynamically until user enters custom account name
        val isAvatarName = ChibiAvatarItem.SAMPLE_AVATARS.any { (name) -> name.equals(rawStudentName, ignoreCase = true) }
        val studentName = if (isAvatarName) "" else rawStudentName

        val selectedGrade = prefs.getInt("selected_grade", 4)
        val vipTierStr = prefs.getString("vip_tier", VipTier.FREE.name) ?: VipTier.FREE.name
        val vipTier = try { VipTier.valueOf(vipTierStr) } catch (_: Exception) { VipTier.FREE }
        val unlockedRound = prefs.getInt("unlocked_round", 3)
        val coins = prefs.getInt("coins", 180)
        val totalStars = prefs.getInt("total_stars", 180)
        val completedExams = prefs.getInt("completed_exams", 3)
        val highestScore = prefs.getInt("highest_score", 300)
        val currentAvatarId = prefs.getString("current_avatar", "chibi_f1") ?: "chibi_f1"
        val equippedHairId = prefs.getString("equipped_hair", "hair_none") ?: "hair_none"
        val equippedClothesId = prefs.getString("equipped_clothes", "cloth_aodai") ?: "cloth_aodai"
        val equippedAccessoryId = prefs.getString("equipped_accessory", "acc_no_do") ?: "acc_no_do"
        val unlockedAvatarIds = prefs.getStringSet("unlocked_avatars", null)?.toSet()
            ?: setOf("chibi_f1", "chibi_f2", "chibi_m1", "chibi_m2", "pet_1")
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
            soundEnabled = soundEnabled,
        )
    }

    fun updateStudentName(name: String) {
        val trimmed = name.trim()
        prefs.edit { putString("student_name", trimmed) }
        _userProfile.update { it.copy(studentName = trimmed) }
    }

    fun updateGrade(grade: Int) {
        prefs.edit { putInt("selected_grade", grade) }
        _userProfile.update { it.copy(selectedGrade = grade) }
    }

    fun purchaseVip(tier: VipTier) {
        prefs.edit { putString("vip_tier", tier.name) }
        _userProfile.update { it.copy(vipTier = tier) }
    }

    fun selectAvatar(avatarId: String) {
        prefs.edit {
            putString("current_avatar", avatarId)
        }
        _userProfile.update { it.copy(currentAvatarId = avatarId) }
    }

    fun equipHair(hairId: String) {
        prefs.edit { putString("equipped_hair", hairId) }
        _userProfile.update { it.copy(equippedHairId = hairId) }
    }

    fun equipClothes(clothesId: String) {
        prefs.edit { putString("equipped_clothes", clothesId) }
        _userProfile.update { it.copy(equippedClothesId = clothesId) }
    }

    fun equipAccessory(accessoryId: String) {
        prefs.edit { putString("equipped_accessory", accessoryId) }
        _userProfile.update { it.copy(equippedAccessoryId = accessoryId) }
    }

    fun unlockAvatarWithStars(avatarId: String, priceStars: Int): Boolean {
        var success = false
        _userProfile.update { current ->
            if (current.totalStars >= priceStars) {
                val newStars = current.totalStars - priceStars
                val newSet = current.unlockedAvatarIds + avatarId

                prefs.edit {
                    putInt("total_stars", newStars)
                    putStringSet("unlocked_avatars", newSet)
                }

                success = true
                current.copy(
                    totalStars = newStars,
                    unlockedAvatarIds = newSet
                )
            } else {
                current
            }
        }
        return success
    }

    @Suppress("unused")
    fun redeemAvatarWith300Stars(avatarId: String): Boolean {
        var success = false
        _userProfile.update { current ->
            if (current.totalStars >= 300) {
                val newStars = current.totalStars - 300
                val newUnlocked = current.unlockedAvatarIds + avatarId

                prefs.edit {
                    putInt("total_stars", newStars)
                    putString("current_avatar", avatarId)
                    putStringSet("unlocked_avatars", newUnlocked)
                }

                success = true
                current.copy(
                    totalStars = newStars,
                    currentAvatarId = avatarId,
                    unlockedAvatarIds = newUnlocked
                )
            } else {
                current
            }
        }
        return success
    }

    @Suppress("unused")
    fun useAdTrialAvatar(avatarId: String) {
        prefs.edit {
            putString("current_avatar", avatarId)
        }

        _userProfile.update { current ->
            current.copy(
                currentAvatarId = avatarId
            )
        }
    }

    fun toggleSound() {
        _userProfile.update { current ->
            val newSound = !current.soundEnabled
            prefs.edit { putBoolean("sound_enabled", newSound) }
            current.copy(soundEnabled = newSound)
        }
    }

    fun addRewards(earnedCoins: Int, earnedStars: Int, score: Int = 0) {
        _userProfile.update { current ->
            val newCoins = current.coins + earnedCoins
            val newStars = current.totalStars + earnedStars
            val newCount = current.completedExamsCount + 1
            val newHighestScore = maxOf(current.highestScore, score)

            prefs.edit {
                putInt("coins", newCoins)
                putInt("total_stars", newStars)
                putInt("completed_exams", newCount)
                if (newHighestScore > current.highestScore) {
                    putInt("highest_score", newHighestScore)
                }
            }

            current.copy(
                coins = newCoins,
                totalStars = newStars,
                completedExamsCount = newCount,
                highestScore = newHighestScore
            )
        }
    }

    @Suppress("unused")
    fun unlockNextRound(currentRound: Int) {
        _userProfile.update { current ->
            if ((currentRound >= current.unlockedRound) && (currentRound < 20)) {
                val next = currentRound + 1
                prefs.edit { putInt("unlocked_round", next) }
                current.copy(unlockedRound = next)
            } else {
                current
            }
        }
    }

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context = appContext): String {
        val androidId = try {
            Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
        } catch (_: Exception) { null }

        if (!androidId.isNullOrEmpty() && androidId != "9774d56d682e549c") {
            return androidId
        }
        var savedId = prefs.getString("device_id", null)
        if (savedId.isNullOrBlank()) {
            savedId = "DEV-" + UUID.randomUUID().toString().take(8).uppercase(Locale.ROOT)
            prefs.edit { putString("device_id", savedId) }
        }
        return savedId
    }

    fun saveVipRegistration(accountName: String, parentEmail: String, deviceId: String, tier: VipTier) {
        val cleanAccount = accountName.trim()
        val cleanEmail = parentEmail.trim()
        val cleanDevice = deviceId.trim()
        val accountKey = cleanAccount.lowercase(Locale.ROOT)

        prefs.edit {
            putString("reg_account_$accountKey", cleanAccount)
            putString("reg_email_$accountKey", cleanEmail)
            putString("reg_device_$accountKey", cleanDevice)
            putString("reg_tier_$accountKey", tier.name)
            putString("reg_account_$cleanAccount", cleanAccount)
            putString("reg_email_$cleanAccount", cleanEmail)
            putString("reg_device_$cleanAccount", cleanDevice)
            putString("reg_tier_$cleanAccount", tier.name)
            putString("last_reg_account", cleanAccount)
            putString("last_reg_email", cleanEmail)
            putString("last_reg_device", cleanDevice)
            putString("last_reg_tier", tier.name)
            putString("vip_tier", tier.name)
            putString("student_name", cleanAccount)
        }

        _userProfile.update { current ->
            current.copy(
                studentName = cleanAccount,
                vipTier = tier
            )
        }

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
        val accountKey = cleanAccount.lowercase(Locale.ROOT)

        // Admin accounts automatically restore SIEU_VIP
        if (accountKey in listOf("testapp", "uyenlp1310")) {
            purchaseVip(VipTier.SIEU_VIP)
            updateStudentName(cleanAccount)
            return Pair(true, "SIÊU VIP (Toàn Diện Admin)")
        }

        val savedEmail = prefs.getString("reg_email_$accountKey", null)
            ?: prefs.getString("reg_email_$cleanAccount", null)
        val savedDevice = prefs.getString("reg_device_$accountKey", null)
            ?: prefs.getString("reg_device_$cleanAccount", null)
        val savedTierStr = prefs.getString("reg_tier_$accountKey", null)
            ?: prefs.getString("reg_tier_$cleanAccount", null)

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
            val tier = try { VipTier.valueOf(matchedTierStr) } catch (_: Exception) { VipTier.VIP_LEVEL_1 }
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
        repositoryScope.launch {
            var conn: HttpURLConnection? = null
            try {
                val url = URL("https://formsubmit.co/ajax/junvu.dev@gmail.com")
                conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("Accept", "application/json")
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                conn.doOutput = true

                val jsonBody = """
                    {
                        "subject": "ĐĂNG KÝ TÀI KHOẢN VIP ÔN LUYỆN - ${accountName.escapeJson()}",
                        "Tài_khoản": "${accountName.escapeJson()}",
                        "Email_phụ_huynh": "${parentEmail.escapeJson()}",
                        "ID_thiết_bị": "${deviceId.escapeJson()}",
                        "Gói_VIP_đăng_ký": "${vipTierName.escapeJson()}",
                        "_replyto": "${parentEmail.escapeJson()}"
                    }
                """.trimIndent()

                conn.outputStream.use { os ->
                    os.write(jsonBody.toByteArray(Charsets.UTF_8))
                }
                val code = conn.responseCode
                if (code in 200..299) {
                    conn.inputStream?.use { it.readBytes() }
                } else {
                    conn.errorStream?.use { it.readBytes() }
                }
                Log.d("VipEmail", "Sent VIP Email to junvu.dev@gmail.com, Response: $code")
            } catch (e: Exception) {
                Log.e("VipEmail", "Failed to send VIP email notification", e)
            } finally {
                conn?.disconnect()
            }
        }
    }

    private fun String.escapeJson(): String {
        return this.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
}
