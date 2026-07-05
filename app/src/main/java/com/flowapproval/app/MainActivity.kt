package com.flowapproval.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.flowapproval.app.data.repository.AuthRepository
import com.flowapproval.app.data.repository.WorkflowRepository
import com.flowapproval.app.ui.navigation.NavGraph
import com.flowapproval.app.ui.theme.FlowApprovalTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val authRepository = AuthRepository()
        val workflowRepository = WorkflowRepository()

        setContent {
            FlowApprovalTheme {
                NavGraph(
                    authRepository = authRepository,
                    workflowRepository = workflowRepository
                )
            }
        }
    }
}
