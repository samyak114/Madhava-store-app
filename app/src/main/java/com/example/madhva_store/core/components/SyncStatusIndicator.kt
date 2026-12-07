package com.example.madhva_store.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.madhva_store.core.sync.SyncStatus
import com.example.madhva_store.core.theme.MadhvastoreTheme
import com.example.madhva_store.core.theme.Spacing

@Composable
fun SyncStatusIndicator(status: SyncStatus, modifier: Modifier = Modifier) {
    when (status) {
        // Synced shows no icon, as in the design
        SyncStatus.Synced -> Unit

        SyncStatus.Syncing -> Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(Spacing.Small))
            Text("Syncing", style = MaterialTheme.typography.labelLarge)
        }

        SyncStatus.Offline -> Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            StatusDot(MaterialTheme.colorScheme.outline)
            Spacer(Modifier.width(Spacing.Small))
            Text("Saved on device", style = MaterialTheme.typography.labelLarge)
        }

        is SyncStatus.Error -> Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            StatusDot(MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(Spacing.Small))
            Text("Sync problem", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun StatusDot(color: Color) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(color)
    )
}

@Preview(showBackground = true)
@Composable
private fun SyncStatusIndicatorPreview() {
    MadhvastoreTheme {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SyncStatusIndicator(SyncStatus.Syncing)
            Spacer(Modifier.width(Spacing.Medium))
            SyncStatusIndicator(SyncStatus.Offline)
            Spacer(Modifier.width(Spacing.Medium))
            SyncStatusIndicator(SyncStatus.Error("Server unreachable"))
        }
    }
}
