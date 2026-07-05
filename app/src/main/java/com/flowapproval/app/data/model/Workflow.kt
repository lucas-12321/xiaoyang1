package com.flowapproval.app.data.model

import java.util.Date

data class Workflow(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val creatorId: String = "",
    val creatorName: String = "",
    val approverId: String = "",
    val approverName: String = "",
    val status: WorkflowStatus = WorkflowStatus.PENDING,
    val createdAt: Date? = null,
    val updatedAt: Date? = null,
    val approvedAt: Date? = null,
    val rejectedAt: Date? = null,
    val rejectReason: String? = null
)
