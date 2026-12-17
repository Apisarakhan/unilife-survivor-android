package com.unilife.survivor.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.unilife.survivor.ui.screens.AccountScreen
import com.unilife.survivor.ui.screens.ActivityScreen
import com.unilife.survivor.ui.screens.DashboardScreen
import com.unilife.survivor.ui.screens.HistoryLogScreen
import com.unilife.survivor.ui.screens.LoginScreen
import com.unilife.survivor.ui.viewmodel.GameViewModel

/**
 * Main Navigation Graph using NavHost, rememberNavController, navigate, and popBackStack
 * exactly as taught in Slide 3 (Standard Navigation).
 */
@Composable
fun UniLifeNavGraph(
    viewModel: GameViewModel,
    navController: NavHostController = rememberNavController()
) {
    // Collect Flow data into Compose State as taught in Slide 5 (page 16)
    val student by viewModel.studentProfile.collectAsState(initial = null)
    val activities by viewModel.activities.collectAsState(initial = emptyList())
    val logs by viewModel.activityLogs.collectAsState(initial = emptyList())

    // State from mutableStateOf in ViewModel as taught in Slide 3 (page 8)
    val feedbackMessage by viewModel.feedbackMessage

    // Real calendar days calculation
    val realDay = if (student != null) viewModel.getRealCurrentDay(student!!) else 1

    // Determine Game Over state using Kotlin condition & when (Slide 1, page 41-43)
    val isGameOver = student != null && (student!!.energy <= 0 || student!!.sanity <= 0)
    val gameOverReason = when {
        student != null && student!!.energy <= 0 ->
            "พลังงานหมด! คุณหมดสติจากความเหนื่อยล้าสะสมและถูกนำส่งโรงพยาบาล"
        student != null && student!!.sanity <= 0 ->
            "สุขภาพจิตวิกฤต! สติกระเจิงจนไม่สามารถเรียนต่อได้ ต้องพักการเรียนฉุกเฉิน"
        else -> ""
    }

    val startDestination = if (student != null) Routes.DASHBOARD else Routes.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // 1. Login Screen (Sign In & Register)
        composable(Routes.LOGIN) {
            val savedStudent by viewModel.savedProfile
            LoginScreen(
                savedStudent = savedStudent,
                onSignIn = { name, studentId, onResult ->
                    viewModel.signInUser(name, studentId) { success ->
                        if (success) {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                        onResult(success)
                    }
                },
                onCheckRegistration = { studentId, onResult ->
                    viewModel.checkStudentRegistration(studentId, onResult)
                },
                onRegister = { nickname, studentId, startingMoney, startingGpa, startingEnergy, startingSanity, maxEnergy, maxSanity, onResult ->
                    viewModel.register(
                        nickname = nickname,
                        studentId = studentId,
                        startingMoney = startingMoney,
                        startingGpa = startingGpa,
                        startingEnergy = startingEnergy,
                        startingSanity = startingSanity,
                        maxEnergy = maxEnergy,
                        maxSanity = maxSanity,
                        onResult = { success, errorMsg, existingStudent ->
                            if (success) {
                                navController.navigate(Routes.DASHBOARD) {
                                    popUpTo(Routes.LOGIN) { inclusive = true }
                                }
                            }
                            onResult(success, errorMsg, existingStudent)
                        }
                    )
                }
            )
        }

        // 2. Dashboard Screen
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                student = student,
                isGameOver = isGameOver,
                gameOverReason = gameOverReason,
                onNavigateToActivities = {
                    navController.navigate(Routes.ACTIVITIES)
                },
                onNavigateToHistory = {
                    navController.navigate(Routes.HISTORY)
                },
                onNavigateToAccount = {
                    navController.navigate(Routes.ACCOUNT)
                },
                onResetGame = {
                    viewModel.resetGame(student)
                }
            )
        }

        // 3. Activity Selection & Custom Logging Screen
        composable(Routes.ACTIVITIES) {
            ActivityScreen(
                student = student,
                activities = activities,
                feedbackMessage = feedbackMessage,
                onPerformActivity = { activity ->
                    student?.let { currentStudent ->
                        viewModel.performActivity(activity, currentStudent)
                    }
                },
                onPerformCustomActivity = { title, category, amount, isIncome ->
                    student?.let { currentStudent ->
                        viewModel.performCustomActivity(title, category, amount, isIncome, currentStudent)
                    }
                },
                onDismissFeedback = {
                    viewModel.dismissFeedback()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 4. History Log Screen
        composable(Routes.HISTORY) {
            HistoryLogScreen(
                currentStudent = student,
                logs = logs,
                onClearMyLogs = {
                    student?.let { current ->
                        viewModel.clearMyLogs(current.studentId)
                    }
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 5. Account Screen with Logout
        composable(Routes.ACCOUNT) {
            AccountScreen(
                student = student,
                totalLogs = logs.size,
                currentRealDay = realDay,
                onLogout = {
                    viewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.DASHBOARD) { inclusive = true }
                    }
                },
                onResetGame = {
                    viewModel.resetGame(student)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
