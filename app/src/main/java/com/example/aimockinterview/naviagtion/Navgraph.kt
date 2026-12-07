package com.example.aimockinterview.naviagtion


import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aimockinterview.data.network.RetrofitClient
import com.example.aimockinterview.data.network.TokenManager
import com.example.aimockinterview.data.repository.AuthRepository
import com.example.aimockinterview.data.repository.InterviewRepository
import com.example.aimockinterview.screens.HomeScreen
import com.example.aimockinterview.screens.LoginScreen
import com.example.aimockinterview.screens.QuestionScreen
import com.example.aimockinterview.screens.ResultScreen
import com.example.aimockinterview.viewmodel.AuthViewModel
import com.example.aimockinterview.viewmodel.AuthViewModelFactory
import com.example.aimockinterview.viewmodel.InterviewViewModel
import com.example.aimockinterview.viewmodel.InterviewViewModelFactory

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val QUESTION = "question/{role}/{difficulty}"
    const val RESULT = "result"
}

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val tokenManager = TokenManager(context)

    val authApi = RetrofitClient.buildAuthApi()
    val authRepository = AuthRepository(authApi, tokenManager)
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(authRepository)
    )

    val interviewApi = RetrofitClient.buildInterviewApi(tokenManager)
    val interviewRepository = InterviewRepository(interviewApi)
    val interviewViewModel: InterviewViewModel = viewModel(
        factory = InterviewViewModelFactory(interviewRepository)
    )

    val startDestination = if (tokenManager.isLoggedIn()) Routes.HOME else Routes.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                onStartInterview = { role, difficulty ->
                    navController.navigate("question/$role/$difficulty")
                },
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }

        composable(
            Routes.QUESTION,
            arguments = listOf(
                navArgument("role") { type = NavType.StringType },
                navArgument("difficulty") { type = NavType.StringType }
            )
        ) { backStack ->
            val role = backStack.arguments?.getString("role") ?: ""
            val difficulty = backStack.arguments?.getString("difficulty") ?: "easy"

            QuestionScreen(
                interviewViewModel = interviewViewModel,
                role = role,
                difficulty = difficulty,
                onFinish = {
                    navController.navigate(Routes.RESULT) {
                        popUpTo(Routes.HOME)
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.RESULT) {
            ResultScreen(
                interviewViewModel = interviewViewModel,
                onHomeClick = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                }
            )
        }
    }
}