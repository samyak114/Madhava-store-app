package com.example.madhva_store.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.madhva_store.core.theme.Spacing

// Filled dots show how many digits are entered. The digits themselves are never shown.
@Composable
fun PinDots(length: Int, entered: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.semantics { contentDescription = "$entered of $length digits entered" },
        horizontalArrangement = Arrangement.spacedBy(Spacing.Medium),
    ) {
        repeat(length) { index ->
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        if (index < entered) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant,
                    ),
            )
        }
    }
}

// Large numeric keypad for PIN, admin approval, and cash entry (design Section 10.5)
@Composable
fun PinPad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Spacing.Small),
    ) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
                row.forEach { digit -> KeyButton(label = digit.toString()) { onDigit(digit) } }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.Medium)) {
            Spacer(Modifier.size(KeySize))
            KeyButton(label = "0") { onDigit('0') }
            FilledTonalButton(
                onClick = onBackspace,
                modifier = Modifier.size(KeySize),
                shape = CircleShape,
            ) {
                Icon(Icons.Filled.Clear, contentDescription = "Delete last digit")
            }
        }
    }
}

private val KeySize = 80.dp

@Composable
private fun KeyButton(label: String, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.size(KeySize),
        shape = CircleShape,
    ) {
        Text(label, style = MaterialTheme.typography.headlineSmall)
    }
}
