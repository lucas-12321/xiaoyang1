package com.flowapproval.app.data.model

enum class WorkflowStatus(val value: String) {
    PENDING("pending"),
    APPROVED("approved"),
    REJECTED("rejected");

    companion object {
        fun fromValue(value: String): WorkflowStatus =
            entries.first { it.value == value }
    }
}
