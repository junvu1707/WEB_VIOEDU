package com.example.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.data.model.UserProfile
import com.example.data.model.VipTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("vio_app_prefs", Context.MODE_PRIVATE)

    private val _userProfile = MutableStateFlow(loadUserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private fun loadUserProfile(): UserProfile {
        val studentName = prefs.getString("student_name", "Công chúa tóc mây") ?: "Công chúa tóc mây"
        val selectedGrade = prefs.getInt("selected_grade", 4)
        val vipTierStr = prefs.getString("vip_tier", VipTier.FREE.name) ?: VipTier.FREE.name
        val vipTier = try { VipTier.valueOf(vipTierStr) } catch (e: Exception) { VipTier.FREE }
        val unlockedRound = prefs.getInt("unlocked_round", 3)
        val coins = prefs.getInt("coins", 180)
        val totalStars = prefs.getInt("total_stars", 16024)
        val completedExams = prefs.getInt("completed_exams", 3)
        val highestScore = prefs.getInt("highest_score", 300)
        val currentAvatarId = prefs.getString("current_avatar", "chibi_1") ?: "chibi_1"
        val unlockedAvatarIds = prefs.getStringSet("unlocked_avatars", setOf("chibi_1")) ?: setOf("chibi_1")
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
            unlockedAvatarIds = unlockedAvatarIds,
            soundEnabled = soundEnabled
        )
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
        prefs.edit().putString("current_avatar", avatarId).apply()
        _userProfile.value = _userProfile.value.copy(currentAvatarId = avatarId)
    }

    fun unlockAvatarWithStars(avatarId: String, priceStars: Int): Boolean {
        if (_userProfile.value.totalStars >= priceStars) {
            val newStars = _userProfile.value.totalStars - priceStars
            val newSet = _userProfile.value.unlockedAvatarIds + avatarId

            prefs.edit()
                .putInt("total_stars", newStars)
                .putStringSet("unlocked_avatars", newSet)
                .putString("current_avatar", avatarId)
                .apply()

            _userProfile.value = _userProfile.value.copy(
                totalStars = newStars,
                unlockedAvatarIds = newSet,
                currentAvatarId = avatarId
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
}
