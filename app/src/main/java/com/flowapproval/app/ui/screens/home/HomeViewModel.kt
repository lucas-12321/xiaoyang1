package com.flowapproval.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flowapproval.app.data.model.Workflow
import com.flowapproval.app.data.repository.AuthRepository
import com.flowapproval.app.data.repository.WorkflowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val myRequests: List<Workflow> = emptyList(),
    val pendingApprovals: List<Workflow> = emptyList(),
    val approvedOrRejected: List<Workflow> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null,
    val updateNameMsg: String? = null
)

class HomeViewModel(
    private val workflowRepository: WorkflowRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        val userId = authRepository.currentUser?.uid ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val requests = workflowRepository.getMyRequests(userId)
                val approvals = workflowRepository.getPendingApprovals(userId)
                val reviewed = workflowRepository.getApprovedOrRejectedByMe(userId)
                _uiState.update {
                    it.copy(
                        myRequests = requests,
                        pendingApprovals = approvals,
                        approvedOrRejected = reviewed,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = e.localizedMessage ?: "加载失败")
                }
            }
        }
    }

    fun updateDisplayName(newName: String) {
        viewModelScope.launch {
            val result = authRepository.updateDisplayName(newName)
            result.onSuccess {
                _uiState.update { it.copy(updateNameMsg = "名称已更新") }
            }.onFailure { e ->
                _uiState.update { it.copy(updateNameMsg = e.localizedMessage ?: "更新失败") }
            }
        }
    }

    fun clearUpdateNameMsg() {
        _uiState.update { it.copy(updateNameMsg = null) }
    }

    fun logout() {
        authRepository.logout()
    }

    class Factory(
        private val workflowRepository: WorkflowRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(workflowRepository, authRepository) as T
        }
    }
}
