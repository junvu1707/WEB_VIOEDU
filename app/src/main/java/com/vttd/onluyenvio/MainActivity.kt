package com.vttd.onluyenvio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vttd.onluyenvio.ui.components.BottomAdBanner
import com.vttd.onluyenvio.ui.screen.ChallengeMapScreen
import com.vttd.onluyenvio.ui.screen.ExamScreen
import com.vttd.onluyenvio.ui.screen.HomeScreen
import com.vttd.onluyenvio.ui.screen.ResultScreen
import com.vttd.onluyenvio.ui.screen.SubjectSelectionScreen
import com.vttd.onluyenvio.ui.screen.SyncScreen
import com.vttd.onluyenvio.ui.screen.VipStoreScreen
import com.vttd.onluyenvio.ui.theme.MyApplicationTheme
import com.vttd.onluyenvio.viewmodel.ExamState
import com.vttd.onluyenvio.viewmodel.ExamViewModel
import kotlinx.coroutines.delay

enum class ScreenRoute {
    SPLASH,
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
        // Initialize AdMob & SoundManager
        com.vttd.onluyenvio.util.AdManager.initAdMobSettings(this)
        com.vttd.onluyenvio.util.SoundManager.init(this)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ExamViewModel = viewModel()
                val userProfile by viewModel.userProfile.collectAsState()
                var currentRoute by remember { mutableStateOf(ScreenRoute.SPLASH) }

                com.vttd.onluyenvio.ui.components.WebDesktopLayout(
                    currentRoute = currentRoute,
                    userProfile = userProfile,
                    onNavigate = { route -> currentRoute = route },
                    onToggleSound = { viewModel.preferencesRepo.toggleSound() },
                    onSaveAdminSettings = { freeRounds, durationMins -> viewModel.updateAdminSettings(freeRounds, durationMins) }
                ) {
                    AppNavigation(
                        viewModel = viewModel,
                        currentRoute = currentRoute,
                        onRouteChange = { route -> currentRoute = route }
                    )
                }
            }
        }
    }
}

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    viewModel: ExamViewModel,
    currentRoute: ScreenRoute,
    onRouteChange: (ScreenRoute) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val historyList by viewModel.examHistory.collectAsState()
    val examState by viewModel.examState.collectAsState()
    val syncMessage by viewModel.syncMessage.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Show sync message Toast when new questions are updated
    LaunchedEffect(syncMessage) {
        syncMessage?.let { msg ->
            android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_LONG).show()
            viewModel.clearSyncMessage()
        }
    }

    // Automatically transition to RESULT when exam finishes
    LaunchedEffect(examState) {
        if (examState is ExamState.Finished) {
            onRouteChange(ScreenRoute.RESULT)
        } else if (examState is ExamState.Active && currentRoute != ScreenRoute.EXAM && currentRoute != ScreenRoute.SPLASH) {
            onRouteChange(ScreenRoute.EXAM)
        }
    }

    when (currentRoute) {
        ScreenRoute.SPLASH -> SplashScreen(
            onSplashFinished = { onRouteChange(ScreenRoute.HOME) }
        )

        ScreenRoute.HOME -> HomeScreen(
            userProfile = userProfile,
            onGradeSelected = { grade -> viewModel.selectGrade(grade) },
            onStartExamClick = { grade, subjects, round ->
                viewModel.startExam(grade, subjects, round, 30)
                onRouteChange(ScreenRoute.EXAM)
            },
            onVipStoreClick = { onRouteChange(ScreenRoute.VIP_STORE) },
            onSelectAvatar = { avatarId -> viewModel.preferencesRepo.selectAvatar(avatarId) },
            onEquipHair = { id -> viewModel.preferencesRepo.equipHair(id) },
            onEquipClothes = { id -> viewModel.preferencesRepo.equipClothes(id) },
            onEquipAccessory = { id -> viewModel.preferencesRepo.equipAccessory(id) },
            onBuyAvatarWithStars = { avatarId, stars -> viewModel.preferencesRepo.unlockAvatarWithStars(avatarId, stars) },
            onToggleSound = { viewModel.preferencesRepo.toggleSound() },
            onUpdateStudentName = { name -> viewModel.updateStudentName(name) },
            onSaveAdminSettings = { freeRounds, durationMins -> viewModel.updateAdminSettings(freeRounds, durationMins) },
            historyList = historyList,
            onActivateCode = { code, email, pass -> viewModel.preferencesRepo.activateVipWithCode(code, email, pass) }
        )

        ScreenRoute.SUBJECT_SELECTION -> SubjectSelectionScreen(
            userProfile = userProfile,
            onBackClick = { onRouteChange(ScreenRoute.HOME) },
            onStartExam = { grade, subjects, round, count ->
                viewModel.startExam(grade, subjects, round, count)
                onRouteChange(ScreenRoute.EXAM)
            }
        )

        ScreenRoute.CHALLENGE_MAP -> ChallengeMapScreen(
            userProfile = userProfile,
            onBackClick = { onRouteChange(ScreenRoute.HOME) },
            onSelectRound = { round ->
                viewModel.startExam(
                    grade = userProfile.selectedGrade,
                    selectedSubjects = listOf("toan", "tv", "tta", "ta"),
                    round = round,
                    questionCount = 30
                )
                onRouteChange(ScreenRoute.EXAM)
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
                    onSubmitExamClick = {
                        viewModel.submitExam()
                        onRouteChange(ScreenRoute.RESULT)
                    },
                    onExitClick = {
                        viewModel.resetToIdle()
                        onRouteChange(ScreenRoute.HOME)
                    }
                )
                is ExamState.Finished -> {
                    LaunchedEffect(Unit) {
                        onRouteChange(ScreenRoute.RESULT)
                    }
                }
                is ExamState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFFBEB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color(0xFFDC2626))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Đang tải đề thi & chuẩn bị phòng thi...",
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = Color(0xFF78350F),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFFFFBEB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Đang chuẩn bị vào phòng thi...", color = Color(0xFF78350F), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onRouteChange(ScreenRoute.HOME) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                            ) {
                                Text("Quay về Trang Chủ", color = Color.White, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            }
                        }
                    }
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
                        viewModel.retryExam()
                        onRouteChange(ScreenRoute.EXAM)
                    },
                    onHomeClick = {
                        viewModel.resetToIdle()
                        onRouteChange(ScreenRoute.HOME)
                    },
                    onSelectOtherExamClick = {
                        viewModel.resetToIdle()
                        onRouteChange(ScreenRoute.HOME)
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
                onRouteChange(ScreenRoute.HOME)
            }
        }

        ScreenRoute.VIP_STORE -> VipStoreScreen(
            userProfile = userProfile,
            onBackClick = { onRouteChange(ScreenRoute.HOME) },
            onBuyVipPackage = { tier -> viewModel.buyVipPackage(tier) }
        )

        ScreenRoute.SYNC -> SyncScreen(
            onBackClick = { onRouteChange(ScreenRoute.HOME) }
        )
    }
}

@Composable
fun SplashScreen(
    onSplashFinished: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1600)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFFBEB),
                        Color(0xFFFEF08A),
                        Color(0xFFFDE047)
                    )
                )
            )
            .clickable { onSplashFinished() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Cute Kitten Logo Badge (Tràn to toàn bộ hình tròn)
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(5.dp, Color(0xFFF59E0B), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Logo Mèo Con Vioedu",
                    modifier = Modifier
                        .fillMaxSize()
                        .scale(1.35f),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Ôn Luyện Vio",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF991B1B)
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Cùng Mèo Con Học Giỏi Mỗi Ngày 🐱✨",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB45309)
            )

            Spacer(modifier = Modifier.height(28.dp))

            CircularProgressIndicator(
                color = Color(0xFFEA580C),
                modifier = Modifier.size(32.dp)
            )
        }
    }
}
