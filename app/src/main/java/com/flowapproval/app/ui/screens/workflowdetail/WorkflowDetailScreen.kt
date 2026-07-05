package com.flowapproval.app.ui.screens.workflowdetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flowapproval.app.R
import com.flowapproval.app.data.model.WorkflowStatus
import com.flowapproval.app.data.repository.AuthRepository
import com.flowapproval.app.data.repository.WorkflowRepository
import com.flowapproval.app.ui.components.RejectDialog
import com.flowapproval.app.ui.components.StatusChip
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkflowDetailScreen(
    workflowId: String,
    workflowRepository: WorkflowRepository,
    authRepository: AuthRepository,
    onNavigateBack: () -> Unit
) {
    val viewModel: WorkflowDetailViewModel = viewModel(
        key = workflowId,
        factory = WorkflowDetailViewModel.Factory(workflowId, workflowRepository, authRepository)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.actionSuccess) {
        if (uiState.actionSuccess) onNavigateBack()
    }

    if (uiState.showRejectDialog) {
        RejectDialog(
            onDismiss = viewModel::dismissRejectDialog,
            onConfirm = viewModel::reject
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("申请详情") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                uiState.workflow == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("申请不存在")
                    }
                }
                else -> {
                    val workflow = uiState.workflow!!

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Status banner
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = when (workflow.status) {
                                WorkflowStatus.PENDING -> MaterialTheme.colorScheme.secondaryContainer
                                WorkflowStatus.APPROVED -> MaterialTheme.colorScheme.primaryContainer
                                WorkflowStatus.REJECTED -> MaterialTheme.colorScheme.errorContainer
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                StatusChip(status = workflow.status)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = when (workflow.status) {
                                        WorkflowStatus.PENDING -> "等待审批中"
                                        WorkflowStatus.APPROVED -> "已批准"
                                        WorkflowStatus.REJECTED -> "已驳回"
                                    },
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }

                        if (workflow.status == WorkflowStatus.APPROVED || workflow.status == WorkflowStatus.REJECTED) {
                            Image(
                                painter = painterResource(
                                    if (workflow.status == WorkflowStatus.APPROVED) R.drawable.approved_image
                                    else R.drawable.rejected_image
                                ),
                                contentDescription = if (workflow.status == WorkflowStatus.APPROVED) "审批通过" else "未审批通过",
                                modifier = Modifier
                                    .fillMaxWidth(0.6f)
                                    .align(Alignment.CenterHorizontally)
                                    .aspectRatio(1f),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = workflow.title,
                                style = MaterialTheme.typography.headlineMedium
                            )

                            if (workflow.description.isNotBlank()) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = workflow.description,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                            HorizontalDivider()
                            Spacer(modifier = Modifier.height(16.dp))

                            DetailRow("创建人", workflow.creatorName)
                            DetailRow("审批人", workflow.approverName)
                            DetailRow("创建时间", workflow.createdAt?.let { formatDateTime(it) } ?: "")
                            DetailRow("更新时间", workflow.updatedAt?.let { formatDateTime(it) } ?: "")

                            if (workflow.status == WorkflowStatus.APPROVED) {
                                DetailRow("批准时间", workflow.approvedAt?.let { formatDateTime(it) } ?: "")
                            }

                            if (workflow.status == WorkflowStatus.REJECTED) {
                                DetailRow("驳回时间", workflow.rejectedAt?.let { formatDateTime(it) } ?: "")
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider()
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "驳回原因",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = workflow.rejectReason ?: "",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    // Bottom action bar
                    if (uiState.canAct) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = viewModel::showRejectDialog,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            ) {
                                Text("驳回")
                            }
                            Button(
                                onClick = viewModel::approve,
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text("批准")
                            }
                        }
                    }

                    if (uiState.isActionLoading) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

private fun formatDateTime(date: Date): String {
    val sdf = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())
    return sdf.format(date)
}
