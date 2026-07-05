package com.flowapproval.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.flowapproval.app.data.repository.AuthRepository
import com.flowapproval.app.data.repository.WorkflowRepository
import com.flowapproval.app.ui.screens.createworkflow.CreateWorkflowScreen
import com.flowapproval.app.ui.screens.home.HomeScreen
import com.flowapproval.app.ui.screens.login.LoginScreen
import com.flowapproval.app.ui.screens.register.RegisterScreen
import com.flowapproval.app.ui.screens.workflowdetail.WorkflowDetailScreen

@Composable
fun NavGraph(
    authRepository: AuthRepository,
    workflowRepository: WorkflowRepository
) {
    val navController = rememberNavController()
    val startDestination = remember {
        if (authRepository.currentUser != null) Screen.Home.route else Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                authRepository = authRepository,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                authRepository = authRepository,
                onRegisterSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                workflowRepository = workflowRepository,
                authRepository = authRepository,
                onNavigateToCreate = {
                    navController.navigate(Screen.CreateWorkflow.route)
                },
                onNavigateToDetail = { workflowId ->
                    navController.navigate(Screen.WorkflowDetail.createRoute(workflowId))
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.CreateWorkflow.route) {
            CreateWorkflowScreen(
                workflowRepository = workflowRepository,
                authRepository = authRepository,
                onNavigateBack = { navController.popBackStack() },
                onSubmitSuccess = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.WorkflowDetail.route,
            arguments = listOf(navArgument("workflowId") { type = NavType.StringType })
        ) { backStackEntry ->
            val workflowId = backStackEntry.arguments?.getString("workflowId") ?: return@composable
            WorkflowDetailScreen(
                workflowId = workflowId,
                workflowRepository = workflowRepository,
                authRepository = authRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
