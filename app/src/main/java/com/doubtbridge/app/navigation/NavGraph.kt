package com.doubtbridge.app.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.doubtbridge.app.ui.chat.ChatRoute
import com.doubtbridge.app.ui.login.LoginScreen
import com.doubtbridge.app.ui.main.MainLayout
import com.doubtbridge.app.ui.theme.DoubtBridgeTheme
import com.doubtbridge.app.ui.theme.OrangePrimary
import com.doubtbridge.app.viewmodel.AuthViewModel
import com.doubtbridge.app.viewmodel.ChatListViewModel
import com.doubtbridge.app.viewmodel.ChatbotViewModel
import com.doubtbridge.app.viewmodel.DocumentViewModel
import com.doubtbridge.app.viewmodel.FacultyCrudViewModel
import com.doubtbridge.app.viewmodel.RoleDashboardViewModel
import com.doubtbridge.app.viewmodel.DoubtBridgeViewModelFactory
import com.doubtbridge.app.viewmodel.SettingsViewModel

/**
 * Root navigation host.
 *
 * Routes: `login` -> `main_layout` -> `chat_screen`.
 * The drawer destinations (home, query, about, settings, profile, notifications) live inside
 * [MainLayout]; the chat screen is pushed on top of everything so it can be opened from
 * anywhere (dashboard action card, chat list, notifications).
 */
@Composable
fun AppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    val authViewModel: AuthViewModel = viewModel(factory = DoubtBridgeViewModelFactory)
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    // Wait until the saved session is known, otherwise the login screen would flash.
    if (authState.isRestoringSession) {
        SplashScreen()
        return
    }

    // NOTE: the start destination never changes, so the graph is never rebuilt. Session
    // transitions are handled locally by the two LaunchedEffect blocks below.
    NavHost(
        navController = navController,
        startDestination = NavRoutes.LOGIN
    ) {

        composable(NavRoutes.LOGIN) {
            val form by authViewModel.loginForm.collectAsStateWithLifecycle()

            LaunchedEffect(authState.isLoggedIn) {
                if (authState.isLoggedIn) {
                    navController.navigate(NavRoutes.MAIN) {
                        popUpTo(NavRoutes.LOGIN) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            LoginScreen(
                form = form,
                isLoggingIn = authState.isLoggingIn,
                errorMessage = authState.errorMessage,
                onNameChange = authViewModel::onNameChange,
                onRoleChange = authViewModel::onRoleChange,
                onDepartmentChange = authViewModel::onDepartmentChange,
                onEmailChange = authViewModel::onEmailChange,
                onYearChange = authViewModel::onYearChange,
                onSectionChange = authViewModel::onSectionChange,
                onRollNumberChange = authViewModel::onRollNumberChange,
                onLogin = authViewModel::login,
                onDismissError = authViewModel::clearError
            )
        }

        composable(NavRoutes.MAIN) {
            LaunchedEffect(authState.isLoggedIn) {
                if (!authState.isLoggedIn) {
                    navController.navigate(NavRoutes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            val chatListViewModel: ChatListViewModel = viewModel(factory = DoubtBridgeViewModelFactory)
            val documentViewModel: DocumentViewModel = viewModel(factory = DoubtBridgeViewModelFactory)
            val settingsViewModel: SettingsViewModel = viewModel(factory = DoubtBridgeViewModelFactory)
            val facultyCrudViewModel: FacultyCrudViewModel = viewModel(factory = DoubtBridgeViewModelFactory)
            val roleDashboardViewModel: RoleDashboardViewModel = viewModel(factory = DoubtBridgeViewModelFactory)

            MainLayout(
                authViewModel = authViewModel,
                chatListViewModel = chatListViewModel,
                documentViewModel = documentViewModel,
                settingsViewModel = settingsViewModel,
                facultyCrudViewModel = facultyCrudViewModel,
                roleDashboardViewModel = roleDashboardViewModel,
                onOpenChat = { partnerId, partnerName ->
                    navController.navigate(NavRoutes.chat(partnerId, partnerName))
                }
            )
        }

        composable(
            route = NavRoutes.CHAT_PATTERN,
            arguments = listOf(
                navArgument(NavArgs.PARTNER_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument(NavArgs.PARTNER_NAME) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            ChatRoute(onBack = { navController.popBackStack() })
        }
    }
}

/**
 * Shown while the persisted session is being restored from Room/preferences.
 */
@Composable
private fun SplashScreen(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "DoubtBridge",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = OrangePrimary
            )
            Spacer(modifier = Modifier.height(10.dp))
            CircularProgressIndicator(color = OrangePrimary)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Restoring your session…",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF14151A)
@Composable
private fun SplashPreview() {
    DoubtBridgeTheme(darkTheme = true) { SplashScreen() }
}
