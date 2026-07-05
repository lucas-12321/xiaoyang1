package com.flowapproval.app.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier

@Composable
fun RejectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("驳回原因") },
        text = {
            OutlinedTextField(
                value = reason,
                onValueChange = {
                    reason = it
                    error = false
                },
                label = { Text("请输入驳回原因") },
                isError = error,
                supportingText = if (error) {{ Text("请填写驳回原因") }} else null,
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val trimmed = reason.trim()
                    if (trimmed.isEmpty()) {
                        error = true
                    } else {
                        onConfirm(trimmed)
                    }
                }
            ) {
                Text("确认驳回", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
