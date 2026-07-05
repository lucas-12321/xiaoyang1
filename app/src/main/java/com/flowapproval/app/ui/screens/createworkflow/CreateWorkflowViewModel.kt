package com.flowapproval.app.ui.screens.createworkflow

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.flowapproval.app.data.model.User
import com.flowapproval.app.data.model.Workflow
import com.flowapproval.app.data.repository.AuthRepository
import com.flowapproval.app.data.repository.WorkflowRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CreateWorkflowUiState(
    val title: String = "",
    val description: String = "",
    val users: List<User> = emptyList(),
    val selectedApprover: User? = null,
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val titleError: Boolean = false,
    val approverError: Boolean = false
)

class CreateWorkflowViewModel(
    private val workflowRepository: WorkflowRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateWorkflowUiState())
    val uiState: StateFlow<CreateWorkflowUiState> = _uiState.asStateFlow()

    private val _submitSuccess = MutableStateFlow(false)
    val submitSuccess: StateFlow<Boolean> = _submitSuccess.asStateFlow()

    init {
        loadUsers()
    }

    private fun loadUsers() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val currentUserId = authRepository.currentUser?.uid
            val users = authRepository.getAllUsers()
                .filter { it.uid != currentUserId }
            _uiState.update { it.copy(users = users, isLoading = false) }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, titleError = false) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onApproverSelected(user: User) {
        _uiState.update { it.copy(selectedApprover = user, approverError = false) }
    }

    fun submit() {
        val state = _uiState.value
        var hasError = false

        if (state.title.isBlank()) {
            _uiState.update { it.copy(titleError = true) }
            hasError = true
        }
        if (state.selectedApprover == null) {
            _uiState.update { it.copy(approverError = true) }
            hasError = true
        }
        if (hasError) return

        val currentUser = authRepository.currentUser ?: return

        val workflow = Workflow(
            title = state.title.trim(),
            description = state.description.trim(),
            creatorId = currentUser.uid,
            creatorName = currentUser.displayName ?: currentUser.email ?: "Unknown",
            approverId = state.selectedApprover!!.uid,
            approverName = state.selectedApprover!!.displayName
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            workflowRepository.createWorkflow(workflow)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _submitSuccess.value = true
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            error = e.localizedMessage ?: "提交失败"
                        )
                    }
                }
        }
    }

    class Factory(
        private val workflowRepository: WorkflowRepository,
        private val authRepository: AuthRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return CreateWorkflowViewModel(workflowRepository, authRepository) as T
        }
    }
}
