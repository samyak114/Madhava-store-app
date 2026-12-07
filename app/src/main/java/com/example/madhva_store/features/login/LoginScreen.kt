package com.example.madhva_store.features.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.madhva_store.core.components.AdminPinDialog
import com.example.madhva_store.core.components.PinDots
import com.example.madhva_store.core.components.PinPad
import com.example.madhva_store.core.theme.MinTouchTarget
import com.example.madhva_store.core.theme.Spacing
import com.example.madhva_store.data.repo.Staff

// Counter login (design Screen 1): tap a name tile, enter the 6-digit PIN
@Composable
fun LoginScreen(
    screenMargin: Dp,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val selected = state.selected

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = screenMargin, vertical = Spacing.Large),
    ) {
        if (selected == null) {
            Text("Who is at the counter?", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(Spacing.Medium))
            if (state.tiles.isEmpty()) {
                Text(
                    "Ask the admin to add staff.",
                    style = MaterialTheme.typography.bodyLarge,
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 150.dp),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
                    verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
                    modifier = Modifier.weight(1f),
                ) {
                    items(state.tiles, key = { it.id }) { member ->
                        StaffTile(member = member, onClick = { viewModel.onTileTapped(member) })
                    }
                }
            }
        } else {
            PinEntry(
                member = selected,
                pinLength = state.pin.length,
                onDigit = viewModel::onDigit,
                onBackspace = viewModel::onBackspace,
                onBack = viewModel::onBack,
                modifier = Modifier.weight(1f),
            )
        }

        state.message?.let { message ->
            Spacer(Modifier.height(Spacing.Small))
            Text(message, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.error)
        }
    }

    state.unlockTarget?.let { target ->
        AdminPinDialog(
            title = "Unlock ${target.name}",
            admins = state.admins,
            error = state.unlockError,
            onApprove = { admin, pin -> viewModel.approveUnlock(admin, pin) },
            onDismiss = viewModel::cancelUnlock,
        )
    }
}

@Composable
private fun StaffTile(member: Staff, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (member.isLocked) {
                MaterialTheme.colorScheme.surfaceVariant
            } else {
                MaterialTheme.colorScheme.primaryContainer
            },
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(Spacing.Medium),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Initials(member.name)
            Spacer(Modifier.height(Spacing.Small))
            Text(member.name, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            if (member.isLocked) {
                Text(
                    "Ask admin to unlock",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun Initials(name: String) {
    val letters = name.trim().split(" ").filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            letters,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
private fun PinEntry(
    member: Staff,
    pinLength: Int,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack, modifier = Modifier.height(MinTouchTarget)) { Text("Back") }
        }
        Text("Enter PIN for ${member.name}", style = MaterialTheme.typography.titleLarge)
        PinDots(length = 6, entered = pinLength)
        PinPad(onDigit = onDigit, onBackspace = onBackspace)
    }
}
