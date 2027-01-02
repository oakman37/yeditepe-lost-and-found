package com.yeditepe.lostandfound.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class HandoverActionType {
    /** Finder records that the item was handed over to the claimant. */
    MARK_HANDED_OVER,

    /** Claimant / owner confirms that the item has been received. */
    CONFIRM_RECEIVED
}

/**
 * Material 3 confirmation modal for updating an item's handover/resolution status.
 */
@Composable
fun HandoverConfirmationDialog(
    itemTitle: String,
    actionType: HandoverActionType,
    suggestedCounterpartName: String? = null,
    onDismiss: () -> Unit,
    onConfirm: (counterpartName: String?) -> Unit
) {
    var counterpartInput by remember(itemTitle, suggestedCounterpartName) {
        mutableStateOf(suggestedCounterpartName.orEmpty())
    }

    val isHandOver = actionType == HandoverActionType.MARK_HANDED_OVER
    val titleText = if (isHandOver) "Mark as handed over?" else "Confirm item received?"
    val bodyText = if (isHandOver) {
        "Confirm that you handed over \"$itemTitle\" to its owner. Your approval will be saved while waiting for the other party's confirmation."
    } else {
        "Confirm that you received \"$itemTitle\"? This will mark the item as Returned and complete the handover."
    }
    val confirmLabel = if (isHandOver) "Yes, handed over" else "Confirm received"

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Icon(
                imageVector = if (isHandOver) Icons.Outlined.Handshake else Icons.Outlined.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = {
            Text(
                text = titleText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        text = {
            Column {
                Text(
                    text = bodyText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isHandOver) {
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedTextField(
                        value = counterpartInput,
                        onValueChange = { counterpartInput = it },
                        label = { Text("Recipient name (optional)") },
                        placeholder = { Text("e.g. Deniz") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanedName = counterpartInput.trim().takeIf { it.isNotEmpty() }
                    onConfirm(cleanedName)
                },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = confirmLabel, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "Cancel")
            }
        }
    )
}
