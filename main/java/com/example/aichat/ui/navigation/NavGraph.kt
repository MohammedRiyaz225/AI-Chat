package com.example.aichat.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aichat.ui.screens.SplashScreen
import com.example.aichat.ui.screens.OnboardingScreen
import com.example.aichat.ui.screens.LoginScreen
import com.example.aichat.ui.screens.SignupScreen
import com.example.aichat.viewmodel.ChatViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object MainHome : Screen("main_home")
}

@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    viewModel: ChatViewModel
) {
    val isLoggedIn = viewModel.isLoggedIn.collectAsState().value

    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != Screen.Splash.route &&
                currentRoute != Screen.Onboarding.route &&
                currentRoute != Screen.Login.route &&
                currentRoute != Screen.SignUp.route) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(onNext = {
                val nextRoute = if (isLoggedIn) Screen.MainHome.route else Screen.Onboarding.route
                navController.navigate(nextRoute) {
                    popUpTo(Screen.Splash.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Onboarding.route) {
            OnboardingScreen(onFinish = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            })
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = { email ->
                    viewModel.loginUser(email.substringBefore("@"), email)
                    navController.navigate(Screen.MainHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToSignUp = {
                    navController.navigate(Screen.SignUp.route)
                }
            )
        }
        composable(Screen.SignUp.route) {
            SignupScreen(
                onSignUpSuccess = { name, email ->
                    viewModel.loginUser(name, email)
                    navController.navigate(Screen.MainHome.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        popUpTo(Screen.SignUp.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }
        composable(Screen.MainHome.route) {
            MainScaffold(viewModel = viewModel)
        }
    }
}
