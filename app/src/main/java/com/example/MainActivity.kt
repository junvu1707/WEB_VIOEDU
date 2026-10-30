package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.BottomAdBanner
import com.example.ui.screen.*
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.ExamState
import com.example.viewmodel.ExamViewModel

enum class ScreenRoute {
    HOME,
    SUBJECT_SELECTION,
    CHALLENGE_MAP,
    EXAM,
    RESULT,
    VIP_STORE,
    SYNC
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ExamViewModel = viewModel()
                val userProfile by viewModel.userProfile.collectAsState()

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        BottomAdBanner(userProfile = userProfile)
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AppNavigation(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: ExamViewModel
) {
    var currentRoute by remember { mutableStateOf(ScreenRoute.HOME) }
    val userProfile by viewModel.userProfile.collectAsState()
    val examState by viewModel.examState.collectAsState()

    // Automatically transition to RESULT when exam finishes
    LaunchedEffect(examState) {
        if (examState is ExamState.Finished) {
            currentRoute = ScreenRoute.RESULT
        } else if (examState is ExamState.Active && currentRoute != ScreenRoute.EXAM) {
            currentRoute = ScreenRoute.EXAM
        }
    }

    when (currentRoute) {
        ScreenRoute.HOME -> HomeScreen(
            userProfile = userProfile,
            onGradeSelected = { grade -> viewModel.selectGrade(grade) },
            onStartExamClick = { grade, subjects, round ->
                viewModel.startExam(grade, subjects, round, 30)
                currentRoute = ScreenRoute.EXAM
            },
            onVipStoreClick = { currentRoute = ScreenRoute.VIP_STORE },
            onSelectAvatar = { avatarId -> viewModel.preferencesRepo.selectAvatar(avatarId) },
            onEquipHair = { id -> viewModel.preferencesRepo.equipHair(id) },
            onEquipClothes = { id -> viewModel.preferencesRepo.equipClothes(id) },
            onEquipAccessory = { id -> viewModel.preferencesRepo.equipAccessory(id) },
            onBuyAvatarWithStars = { avatarId, stars -> viewModel.preferencesRepo.unlockAvatarWithStars(avatarId, stars) },
            onToggleSound = { viewModel.preferencesRepo.toggleSound() },
            onUpdateStudentName = { name -> viewModel.updateStudentName(name) }
        )

        ScreenRoute.SUBJECT_SELECTION -> SubjectSelectionScreen(
            userProfile = userProfile,
            onBackClick = { currentRoute = ScreenRoute.HOME },
            onStartExam = { grade, subjects, round, count ->
                viewModel.startExam(grade, subjects, round, count)
                currentRoute = ScreenRoute.EXAM
            }
        )

        ScreenRoute.CHALLENGE_MAP -> ChallengeMapScreen(
            userProfile = userProfile,
            onBackClick = { currentRoute = ScreenRoute.HOME },
            onSelectRound = { round ->
                viewModel.startExam(
                    grade = userProfile.selectedGrade,
                    selectedSubjects = listOf("toan", "tv", "tta", "ta"),
                    round = round,
                    questionCount = 30
                )
                currentRoute = ScreenRoute.EXAM
            }
        )

        ScreenRoute.EXAM -> {
            when (val state = examState) {
                is ExamState.Active -> ExamScreen(
                    activeState = state,
                    onAnswerSubmitted = { qId, ans -> viewModel.submitAnswer(qId, ans) },
                    onPreviousClick = { viewModel.goToPreviousQuestion() },
                    onNextClick = { viewModel.goToNextQuestion() },
                    onJumpToQuestion = { idx -> viewModel.jumpToQuestion(idx) },
                    onSubmitExamClick = { viewModel.submitExam() },
                    onExitClick = {
                        viewModel.resetToIdle()
                        currentRoute = ScreenRoute.HOME
                    }
                )
                else -> {
                    SubjectSelectionScreen(
                        userProfile = userProfile,
                        onBackClick = { currentRoute = ScreenRoute.HOME },
                        onStartExam = { g, s, r, c -> viewModel.startExam(g, s, r, c) }
                    )
                }
            }
        }

        ScreenRoute.RESULT -> {
            val finishedState = examState as? ExamState.Finished
            if (finishedState != null) {
                ResultScreen(
                    finishedState = finishedState,
                    userProfile = userProfile,
                    onRetryClick = {
                        viewModel.resetToIdle()
                        currentRoute = ScreenRoute.SUBJECT_SELECTION
                    },
                    onHomeClick = {
                        viewModel.resetToIdle()
                        currentRoute = ScreenRoute.HOME
                    },
                    onSelectOtherExamClick = {
                        viewModel.resetToIdle()
                        currentRoute = ScreenRoute.SUBJECT_SELECTION
                    },
                    onWatchAdRewardClick = {
                        viewModel.preferencesRepo.addRewards(30, 30)
                    },
                    onSelectAvatar = { avatarId -> viewModel.preferencesRepo.selectAvatar(avatarId) },
                    onEquipHair = { id -> viewModel.preferencesRepo.equipHair(id) },
                    onEquipClothes = { id -> viewModel.preferencesRepo.equipClothes(id) },
                    onEquipAccessory = { id -> viewModel.preferencesRepo.equipAccessory(id) },
                    onBuyAvatarWithStars = { avatarId, stars -> viewModel.preferencesRepo.unlockAvatarWithStars(avatarId, stars) }
                )
            } else {
                currentRoute = ScreenRoute.HOME
            }
        }

        ScreenRoute.VIP_STORE -> VipStoreScreen(
            userProfile = userProfile,
            onBackClick = { currentRoute = ScreenRoute.HOME },
            onBuyVipPackage = { tier -> viewModel.buyVipPackage(tier) }
        )

        ScreenRoute.SYNC -> SyncScreen(
            onBackClick = { currentRoute = ScreenRoute.HOME }
        )
    }
}
