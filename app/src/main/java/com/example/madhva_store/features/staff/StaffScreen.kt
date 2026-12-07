package com.example.madhva_store.features.staff

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.madhva_store.core.session.UserRole
import com.example.madhva_store.core.theme.Spacing
import com.example.madhva_store.data.repo.Staff

// Staff list and add form (design Screen 17, minimal part for Phase 1)
@Composable
fun StaffScreen(
    screenMargin: Dp,
    onBack: () -> Unit,
    viewModel: StaffViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val form = state.form

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = screenMargin, vertical = Spacing.Medium),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("Back") }
            Spacer(Modifier.weight(1f))
            Text("Staff", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(Spacing.Small))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.Small),
        ) {
            if (form == null) {
                state.staff.forEach { member -> StaffRow(member) }
                Spacer(Modifier.height(Spacing.Medium))
                Button(onClick = viewModel::startAdding) { Text("Add staff") }
            } else {
                AddStaffForm(form = form, saving = state.saving, viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun StaffRow(member: Staff) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.Small)) {
        Text(member.name, style = MaterialTheme.typography.titleMedium)
        val role = if (member.role == UserRole.ADMIN) "Admin" else "Staff"
        val status = when {
            !member.isActive -> "Inactive"
            member.isLocked -> "Locked"
            else -> "Active"
        }
        Text("$role · $status", style = MaterialTheme.typography.bodyMedium)
        HorizontalDivider(modifier = Modifier.padding(top = Spacing.Small))
    }
}

@Composable
private fun AddStaffForm(form: StaffForm, saving: Boolean, viewModel: StaffViewModel) {
    Text("Add staff", style = MaterialTheme.typography.titleLarge)
    OutlinedTextField(
        value = form.name,
        onValueChange = { value -> viewModel.edit { copy(name = value) } },
        label = { Text("Name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = form.phone,
        onValueChange = { value -> viewModel.edit { copy(phone = value) } },
        label = { Text("Phone (optional)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        FilterChip(
            selected = form.role == UserRole.STAFF,
            onClick = { viewModel.edit { copy(role = UserRole.STAFF) } },
            label = { Text("Staff") },
        )
        FilterChip(
            selected = form.role == UserRole.ADMIN,
            onClick = { viewModel.edit { copy(role = UserRole.ADMIN) } },
            label = { Text("Admin") },
        )
    }
    OutlinedTextField(
        value = form.pin,
        onValueChange = { value -> viewModel.edit { copy(pin = value.digitsOnly()) } },
        label = { Text("6-digit PIN") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = form.pinConfirm,
        onValueChange = { value -> viewModel.edit { copy(pinConfirm = value.digitsOnly()) } },
        label = { Text("Confirm PIN") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
    )
    form.error?.let { error ->
        Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        OutlinedButton(onClick = viewModel::cancelAdding, enabled = !saving) { Text("Cancel") }
        Button(onClick = viewModel::save, enabled = !saving) { Text("Save") }
    }
}

private fun String.digitsOnly(): String = filter { it in '0'..'9' }.take(6)
