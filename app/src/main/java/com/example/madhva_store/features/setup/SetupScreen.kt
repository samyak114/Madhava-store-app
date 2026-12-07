package com.example.madhva_store.features.setup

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
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.madhva_store.core.theme.Spacing

// First-time setup (design Screen 3). Four steps. Back is always available.
@Composable
fun SetupScreen(
    screenMargin: Dp,
    viewModel: SetupViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val isLast = state.step == SETUP_STEP_COUNT - 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = screenMargin, vertical = Spacing.Large),
    ) {
        Text("Set up the store", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Step ${state.step + 1} of $SETUP_STEP_COUNT: ${stepTitle(state.step)}",
            style = MaterialTheme.typography.labelLarge,
        )
        Spacer(Modifier.height(Spacing.Small))
        LinearProgressIndicator(
            progress = { (state.step + 1).toFloat() / SETUP_STEP_COUNT },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(Spacing.Medium))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
        ) {
            when (state.step) {
                0 -> StoreStep(state, viewModel)
                1 -> AdminStep(state, viewModel)
                2 -> PrinterStep(state, viewModel)
                else -> CategoryStep(state, viewModel)
            }
        }

        state.error?.let { error ->
            Spacer(Modifier.height(Spacing.Small))
            Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
        }

        Spacer(Modifier.height(Spacing.Medium))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.Medium, Alignment.End),
        ) {
            if (state.step > 0) {
                OutlinedButton(onClick = viewModel::back, enabled = !state.saving) { Text("Back") }
            }
            Button(onClick = viewModel::next, enabled = !state.saving) {
                Text(if (isLast) "Start billing" else "Next")
            }
        }
    }
}

private fun stepTitle(step: Int): String = when (step) {
    0 -> "Store"
    1 -> "Admin account"
    2 -> "Printers"
    else -> "Expense categories"
}

@Composable
private fun StoreStep(state: SetupState, viewModel: SetupViewModel) {
    OutlinedTextField(
        value = state.storeName,
        onValueChange = { value -> viewModel.edit { copy(storeName = value) } },
        label = { Text("Store name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.storeAddress,
        onValueChange = { value -> viewModel.edit { copy(storeAddress = value) } },
        label = { Text("Address") },
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.storePhone,
        onValueChange = { value -> viewModel.edit { copy(storePhone = value) } },
        label = { Text("Phone") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AdminStep(state: SetupState, viewModel: SetupViewModel) {
    Text(
        "This account can approve discounts, voids, and staff changes.",
        style = MaterialTheme.typography.bodyMedium,
    )
    OutlinedTextField(
        value = state.adminName,
        onValueChange = { value -> viewModel.edit { copy(adminName = value) } },
        label = { Text("Your name") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.adminPhone,
        onValueChange = { value -> viewModel.edit { copy(adminPhone = value) } },
        label = { Text("Phone (optional)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.adminPin,
        onValueChange = { value -> viewModel.edit { copy(adminPin = value.digitsOnly()) } },
        label = { Text("6-digit PIN") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
    )
    OutlinedTextField(
        value = state.adminPinConfirm,
        onValueChange = { value -> viewModel.edit { copy(adminPinConfirm = value.digitsOnly()) } },
        label = { Text("Confirm PIN") },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun PrinterStep(state: SetupState, viewModel: SetupViewModel) {
    Text("Paper width of the receipt printer", style = MaterialTheme.typography.bodyLarge)
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Small)) {
        listOf(58, 80).forEach { width ->
            FilterChip(
                selected = state.paperWidthMm == width,
                onClick = { viewModel.edit { copy(paperWidthMm = width) } },
                label = { Text("${width}mm") },
            )
        }
    }
    Text(
        "Printer pairing is set up in a later release. You can skip this step.",
        style = MaterialTheme.typography.bodyMedium,
    )
}

@Composable
private fun CategoryStep(state: SetupState, viewModel: SetupViewModel) {
    Text("Categories for expenses. Remove any you do not need.", style = MaterialTheme.typography.bodyMedium)
    state.categories.forEach { name ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = { viewModel.removeCategory(name) }) { Text("Remove") }
        }
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        OutlinedTextField(
            value = state.newCategory,
            onValueChange = { value -> viewModel.edit { copy(newCategory = value) } },
            label = { Text("New category") },
            singleLine = true,
            modifier = Modifier.weight(1f),
        )
        OutlinedButton(onClick = viewModel::addCategory) { Text("Add") }
    }
}

private fun String.digitsOnly(): String = filter { it in '0'..'9' }.take(6)
