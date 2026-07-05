package com.flowapproval.app.ui.screens.workflowdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flowapproval.app.data.model.Workflow
import com.flowapproval.app.data.model.WorkflowStatus
import com.flowapproval.app.data.repository.AuthRepository
import com.flowapproval.app.data.repository.WorkflowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WorkflowDetailUiState(
    val workflow: Workflow? = null,
    val isLoading: Boolean = true,
    val isActionLoading: Boolean = false,
    val error: String? = null,
    val showRejectDialog: Boolean = false,
    val actionSuccess: Boolean = false,
    val isApprover: Boolean = false,
    val canAct: Boolean = false
)

class WorkflowDetailViewModel(
    private val workflowId: String,
    private val workflowRepository: WorkflowRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorkflowDetailUiState())
    val uiState: StateFlow<WorkflowDetailUiState> = _uiState.asStateFlow()

    init {
        loadWorkflow()
    }

    private fun loadWorkflow() {
        viewModelScope.launch {
            val workflow = workflowRepository.getWorkflowById(workflowId)
            val currentUserId = authRepository.currentUser?.uid
            val isApprover = workflow?.approverId == currentUserId
            val canAct = isApprover && workflow?.status == WorkflowStatus.PENDING
            _uiState.update {
                it.copy(
                    workflow = workflow,
                    isLoading = false,
                    isApprover = isApprover,
                    canAct = canAct
                )
            }
        }
    }

    fun showRejectDialog() {
        _uiState.update { it.copy(showRejectDialog = true) }
    }

    fun dismissRejectDialog() {
        _uiState.update { it.copy(showRejectDialog = false) }
    }

    fun approve() {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true) }
            workflowRepository.approveWorkflow(workflowId)
                .onSuccess {
                    _uiState.update { it.copy(isActionLoading = false, actionSuccess = true) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isActionLoading = false,
                            error = e.localizedMessage ?: "操作失败"
                        )
                    }
                }
        }
    }

    fun reject(reason: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isActionLoading = true, showRejectDialog = false) }
            workflowRepository.rejectWorkflow(workflowId, reason)
                .onSuccess {
                    _uiState.update { it.copy(isActionLoading = false, actionSuccess = true) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isActionLoading = false,
                            error = e.localizedMessage ?: "操作失败"
                        )
                    }
                }
        }
    }

    class Factory(
        private val workflowId: String,
        private val workflowRepository: WorkflowRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WorkflowDetailViewModel(workflowId, workflowRepository, authRepository) as T
        }
    }
}
