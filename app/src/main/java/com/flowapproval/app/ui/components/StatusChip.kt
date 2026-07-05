package com.flowapproval.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.flowapproval.app.data.model.WorkflowStatus

@Composable
fun StatusChip(status: WorkflowStatus, modifier: Modifier = Modifier) {
    val (text, color) = when (status) {
        WorkflowStatus.PENDING -> "待审批" to Color(0xFFE65100)
        WorkflowStatus.APPROVED -> "已批准" to Color(0xFF2E7D32)
        WorkflowStatus.REJECTED -> "已驳回" to Color(0xFFC62828)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.2f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
    }
}
