package com.vttd.onluyenvio.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vttd.onluyenvio.data.model.Question
import com.vttd.onluyenvio.data.model.UserProfile
import com.vttd.onluyenvio.data.model.VipTier
import com.vttd.onluyenvio.data.repository.PreferencesRepository
import com.vttd.onluyenvio.data.repository.QuestionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class ExamState {
    object Idle : ExamState()
    object Loading : ExamState()
    data class Active(
        val questions: List<Question>,
        val currentIndex: Int = 0,
        val userAnswers: Map<String, Any> = emptyMap(), // Question ID -> Answer
        val timeRemainingSeconds: Int = 1200, // 20 mins default
        val selectedSubjects: List<String>,
        val round: Int = 1
    ) : ExamState()
    data class Finished(
        val totalQuestions: Int,
        val correctCount: Int,
        val totalScore: Int,
        val coinsEarned: Int,
        val starsEarned: Int,
        val timeTakenSeconds: Int,
        val questionResults: List<QuestionResult>
    ) : ExamState()
}

data class QuestionResult(
    val question: Question,
    val userAnswerStr: String,
    val isCorrect: Boolean
)

class ExamViewModel(application: Application) : AndroidViewModel(application) {

    private val questionRepo = QuestionRepository(application)
    val preferencesRepo = PreferencesRepository(application)

    private val _examState = MutableStateFlow<ExamState>(ExamState.Idle)
    val examState: StateFlow<ExamState> = _examState.asStateFlow()

    val userProfile: StateFlow<UserProfile> = preferencesRepo.userProfile
    val examHistory = preferencesRepo.examHistory

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    init {
        viewModelScope.launch {
            userProfile.collect { profile ->
                val updatedCount = questionRepo.checkAndSyncQuestions(profile)
                if (updatedCount > 0) {
                    _syncMessage.value = "🎉 Ngân hàng câu hỏi đã được cập nhật mới!"
                }
            }
        }
    }

    fun clearSyncMessage() {
        _syncMessage.value = null
    }

    private var timerJob: Job? = null

    var lastGrade: Int = 4
        private set
    var lastSelectedSubjects: List<String> = listOf("toan", "tv", "tta", "ta")
        private set
    var lastRound: Int = 1
        private set
    var lastQuestionCount: Int = 30
        private set

    fun startExam(
        grade: Int,
        selectedSubjects: List<String>,
        round: Int = 1,
        questionCount: Int = 30
    ) {
        lastGrade = grade
        lastSelectedSubjects = selectedSubjects
        lastRound = round
        lastQuestionCount = questionCount

        viewModelScope.launch {
            _examState.value = ExamState.Loading

            val questions = questionRepo.getQuestions(
                grade = grade,
                selectedSubjects = selectedSubjects,
                round = round,
                questionCount = questionCount,
                isAdmin = preferencesRepo.userProfile.value.isAdmin
            )

            val durationSecs = preferencesRepo.userProfile.value.freeExamDurationMins * 60

            _examState.value = ExamState.Active(
                questions = questions,
                currentIndex = 0,
                userAnswers = emptyMap(),
                timeRemainingSeconds = if (durationSecs > 0) durationSecs else questionCount * 45,
                selectedSubjects = selectedSubjects,
                round = round
            )

            startTimer()
        }
    }

    fun retryExam() {
        startExam(lastGrade, lastSelectedSubjects, lastRound, lastQuestionCount)
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                val current = _examState.value
                if (current is ExamState.Active) {
                    if (current.timeRemainingSeconds <= 1) {
                        submitExam()
                        break
                    } else {
                        _examState.value = current.copy(timeRemainingSeconds = current.timeRemainingSeconds - 1)
                    }
                } else {
                    break
                }
            }
        }
    }

    fun submitAnswer(questionId: String, answer: Any) {
        val current = _examState.value
        if (current is ExamState.Active) {
            val updatedAnswers = current.userAnswers.toMutableMap()
            updatedAnswers[questionId] = answer
            _examState.value = current.copy(userAnswers = updatedAnswers)
        }
    }

    fun goToNextQuestion() {
        val current = _examState.value
        if (current is ExamState.Active && current.currentIndex < current.questions.size - 1) {
            _examState.value = current.copy(currentIndex = current.currentIndex + 1)
        }
    }

    fun goToPreviousQuestion() {
        val current = _examState.value
        if (current is ExamState.Active && current.currentIndex > 0) {
            _examState.value = current.copy(currentIndex = current.currentIndex - 1)
        }
    }

    fun jumpToQuestion(index: Int) {
        val current = _examState.value
        if (current is ExamState.Active && index in current.questions.indices) {
            _examState.value = current.copy(currentIndex = index)
        }
    }

    fun submitExam() {
        timerJob?.cancel()
        val current = _examState.value
        if (current is ExamState.Active) {
            var correctCount = 0
            val questionResults = mutableListOf<QuestionResult>()

            for (q in current.questions) {
                val ans = current.userAnswers[q.id]
                val isCorrect = checkAnswerCorrectness(q, ans)
                if (isCorrect) correctCount++

                val userStr = formatUserAnswerString(q, ans)
                questionResults.add(QuestionResult(q, userStr, isCorrect))
            }

            val totalQuestions = current.questions.size
            val totalScore = correctCount * 10
            val stars = when {
                correctCount >= (totalQuestions * 0.9) -> 3
                correctCount >= (totalQuestions * 0.7) -> 2
                correctCount >= (totalQuestions * 0.5) -> 1
                else -> 0
            }
            val coins = correctCount * 5 + (stars * 20)
            val timeTaken = (current.questions.size * 45) - current.timeRemainingSeconds

            // Update user persistent state
            preferencesRepo.addRewards(coins, stars)

            // Save exam history record
            val historyRecord = com.vttd.onluyenvio.data.model.ExamHistoryRecord(
                grade = lastGrade,
                round = lastRound,
                subjects = lastSelectedSubjects,
                score = totalScore,
                maxScore = totalQuestions * 10,
                correctAnswersCount = correctCount,
                totalQuestionsCount = totalQuestions,
                timeTakenSeconds = maxOf(1, timeTaken)
            )
            preferencesRepo.saveExamHistoryRecord(historyRecord)

            _examState.value = ExamState.Finished(
                totalQuestions = totalQuestions,
                correctCount = correctCount,
                totalScore = totalScore,
                coinsEarned = coins,
                starsEarned = stars,
                timeTakenSeconds = timeTaken,
                questionResults = questionResults
            )
        }
    }

    private fun checkAnswerCorrectness(q: Question, userAns: Any?): Boolean {
        if (userAns == null) return false
        return when (q.type) {
            "tn", "dt" -> userAns.toString().trim().equals(q.answer.trim(), ignoreCase = true)
            "chon" -> {
                val userList = (userAns as? List<*>)?.map { it.toString() } ?: emptyList()
                val correctList = q.correctAnswersList ?: emptyList()
                userList.toSet() == correctList.toSet()
            }
            "sx" -> {
                val userSeq = (userAns as? List<*>)?.map { it.toString() } ?: emptyList()
                val correctSeq = q.correctSequence ?: emptyList()
                userSeq == correctSeq
            }
            "noi" -> {
                val userMap = (userAns as? Map<*, *>)?.mapKeys { it.key.toString() }?.mapValues { it.value.toString() } ?: emptyMap()
                val correctMap = q.correctMatches ?: emptyMap()
                userMap == correctMap
            }
            else -> false
        }
    }

    private fun formatUserAnswerString(q: Question, userAns: Any?): String {
        if (userAns == null) return "Chưa trả lời"
        return when (q.type) {
            "tn", "dt" -> userAns.toString()
            "chon" -> (userAns as? List<*>)?.joinToString(", ") ?: "Chưa chọn"
            "sx" -> (userAns as? List<*>)?.joinToString(" ➞ ") ?: "Chưa xếp"
            "noi" -> (userAns as? Map<*, *>)?.entries?.joinToString("; ") { "${it.key} ➞ ${it.value}" } ?: "Chưa nối"
            else -> userAns.toString()
        }
    }

    fun updateStudentName(name: String) {
        preferencesRepo.updateStudentName(name)
    }

    fun updateAdminSettings(freeRounds: Int, durationMins: Int) {
        preferencesRepo.updateAdminSettings(freeRounds, durationMins)
    }

    fun selectGrade(grade: Int) {
        preferencesRepo.updateGrade(grade)
    }

    fun buyVipPackage(tier: VipTier) {
        preferencesRepo.purchaseVip(tier)
    }

    fun resetToIdle() {
        _examState.value = ExamState.Idle
    }
}
