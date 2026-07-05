package com.flowapproval.app.ui.screens.createworkflow

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flowapproval.app.data.repository.AuthRepository
import com.flowapproval.app.data.repository.WorkflowRepository
import com.flowapproval.app.ui.components.ApproverPicker
import com.flowapproval.app.ui.components.LoadingOverlay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWorkflowScreen(
    workflowRepository: WorkflowRepository,
    authRepository: AuthRepository,
    onNavigateBack: () -> Unit,
    onSubmitSuccess: () -> Unit
) {
    val viewModel: CreateWorkflowViewModel = viewModel(
        factory = CreateWorkflowViewModel.Factory(workflowRepository, authRepository)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val submitSuccess by viewModel.submitSuccess.collectAsStateWithLifecycle()

    LaunchedEffect(submitSuccess) {
        if (submitSuccess) onSubmitSuccess()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("新建申请") },
                    navigationIcon = {
                        IconButton(onClick = onNavigateBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = viewModel::onTitleChange,
                    label = { Text("标题") },
                    singleLine = true,
                    isError = uiState.titleError,
                    supportingText = if (uiState.titleError) {{ Text("请填写标题") }} else null,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = uiState.description,
                    onValueChange = viewModel::onDescriptionChange,
                    label = { Text("描述") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                ApproverPicker(
                    users = uiState.users,
                    selectedUser = uiState.selectedApprover,
                    onUserSelected = viewModel::onApproverSelected,
                    isError = uiState.approverError,
                    modifier = Modifier.fillMaxWidth()
                )

                if (uiState.error != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.error!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = viewModel::submit,
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("提交申请")
                }
            }
        }

        if (uiState.isSubmitting) {
            LoadingOverlay()
        }
    }
}
