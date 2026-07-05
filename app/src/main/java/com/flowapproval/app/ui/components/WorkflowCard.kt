package com.flowapproval.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.flowapproval.app.data.model.Workflow
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun WorkflowCard(
    workflow: Workflow,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: androidx.compose.ui.graphics.Color? = null
) {
    val isCustomBg = containerColor != null
    val textColor = if (isCustomBg) Color(0xFF212121) else MaterialTheme.colorScheme.onSurface
    val secondaryTextColor = if (isCustomBg) Color(0xFF616161) else MaterialTheme.colorScheme.onSurfaceVariant

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = if (isCustomBg)
            CardDefaults.cardColors(containerColor = containerColor!!)
        else
            CardDefaults.cardColors()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = workflow.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = textColor,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                StatusChip(status = workflow.status)
            }

            if (workflow.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = workflow.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryTextColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${workflow.creatorName} → ${workflow.approverName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = secondaryTextColor
                )
                Text(
                    text = workflow.createdAt?.let { formatDate(it) } ?: "",
                    style = MaterialTheme.typography.labelMedium,
                    color = secondaryTextColor
                )
            }
        }
    }
}

private fun formatDate(date: Date): String {
    val sdf = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())
    return sdf.format(date)
}
