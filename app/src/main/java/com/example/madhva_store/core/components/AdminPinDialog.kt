package com.example.madhva_store.core.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.madhva_store.core.theme.Spacing
import com.example.madhva_store.data.repo.Staff

// Approval dialog (design Screen 2). Used for admin unlock now, and for discounts, voids, and write-offs later.
@Composable
fun AdminPinDialog(
    title: String,
    admins: List<Staff>,
    error: String?,
    onApprove: (admin: Staff, pin: String) -> Unit,
    onDismiss: () -> Unit,
) {
    var selectedId by remember(admins) { mutableStateOf(admins.firstOrNull()?.id) }
    var pin by remember { mutableStateOf("") }

    // A wrong PIN clears the entry so the admin starts again
    LaunchedEffect(error) {
        if (error != null) pin = ""
    }

    val selected = admins.firstOrNull { it.id == selectedId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            if (selected == null) {
                Text("No admin is available to approve this. Ask the store owner.")
            } else {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.Small, Alignment.CenterHorizontally),
                    ) {
                        admins.forEach { admin ->
                            FilterChip(
                                selected = admin.id == selectedId,
                                onClick = {
                                    selectedId = admin.id
                                    pin = ""
                                },
                                label = { Text(admin.name) },
                            )
                        }
                    }
                    Text(
                        "Enter ${selected.name}'s PIN to approve",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    PinDots(length = 6, entered = pin.length)
                    if (error != null) {
                        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                    }
                    PinPad(
                        onDigit = { digit -> if (pin.length < 6) pin += digit },
                        onBackspace = { pin = pin.dropLast(1) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = selected != null && pin.length == 6,
                onClick = { selected?.let { onApprove(it, pin) } },
            ) { Text("Approve") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
