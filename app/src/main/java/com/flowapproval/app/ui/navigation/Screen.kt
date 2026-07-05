package com.flowapproval.app.ui.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object CreateWorkflow : Screen("create_workflow")
    object WorkflowDetail : Screen("workflow_detail/{workflowId}") {
        fun createRoute(workflowId: String) = "workflow_detail/$workflowId"
    }
}
