package com.example.madhva_store.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.madhva_store.core.components.SyncStatusIndicator
import com.example.madhva_store.core.layout.AdaptiveLayout
import com.example.madhva_store.core.session.UserRole
import com.example.madhva_store.core.sync.SyncStatus
import com.example.madhva_store.core.theme.MinTouchTarget
import com.example.madhva_store.core.theme.Spacing
import com.example.madhva_store.features.PlaceholderScreen
import com.example.madhva_store.features.settings.SettingsScreen
import com.example.madhva_store.features.staff.StaffScreen

private const val STAFF_ROUTE = "settings/staff"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoreApp(
    layout: AdaptiveLayout,
    syncStatus: SyncStatus,
    role: UserRole,
    storeName: String,
    userName: String,
    auditAlert: Boolean,
    onSwitchUser: () -> Unit,
) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    var showMore by rememberSaveable { mutableStateOf(false) }
    val adminSelected = Destination.admin.any { currentRoute?.startsWith(it.route) == true }

    fun navigateTo(destination: Destination) {
        showMore = false
        navController.navigate(destination.route) {
            popUpTo(navController.graph.startDestinationId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(storeName, style = MaterialTheme.typography.titleLarge)
                        Text("Signed in: $userName", style = MaterialTheme.typography.labelMedium)
                    }
                },
                actions = {
                    SyncStatusIndicator(
                        status = syncStatus,
                        modifier = Modifier.padding(end = Spacing.Small),
                    )
                    TextButton(onClick = onSwitchUser, modifier = Modifier.defaultMinSize(minHeight = MinTouchTarget)) {
                        Text("Switch user")
                    }
                    Spacer(Modifier.width(layout.screenMargin - Spacing.Small))
                },
            )
        },
        bottomBar = {
            if (!layout.isTablet) {
                NavigationBar {
                    Destination.staff.forEach { destination ->
                        NavigationBarItem(
                            selected = currentRoute == destination.route,
                            onClick = { navigateTo(destination) },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(destination.shortLabel) },
                        )
                    }
                    if (role == UserRole.ADMIN) {
                        NavigationBarItem(
                            selected = adminSelected,
                            onClick = { showMore = true },
                            icon = { Icon(Icons.Filled.MoreVert, contentDescription = null) },
                            label = { Text("More") },
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (auditAlert && role == UserRole.ADMIN) {
                Text(
                    "The audit log check failed. Tell the store owner before closing the day.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(horizontal = layout.screenMargin, vertical = Spacing.Small),
                )
            }

            Row(modifier = Modifier.fillMaxSize()) {
                if (layout.isTablet) {
                    NavigationRail {
                        Destination.staff.forEach { destination ->
                            NavigationRailItem(
                                selected = currentRoute == destination.route,
                                onClick = { navigateTo(destination) },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(destination.shortLabel) },
                            )
                        }
                        if (role == UserRole.ADMIN) {
                            NavigationRailItem(
                                selected = adminSelected,
                                onClick = { showMore = true },
                                icon = { Icon(Icons.Filled.MoreVert, contentDescription = null) },
                                label = { Text("More") },
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = Destination.Billing.route,
                    modifier = Modifier.weight(1f),
                ) {
                    Destination.entries.filter { it != Destination.Settings }.forEach { destination ->
                        composable(destination.route) {
                            PlaceholderScreen(
                                title = destination.label,
                                buildPhase = destination.buildPhase,
                                screenMargin = layout.screenMargin,
                            )
                        }
                    }
                    composable(Destination.Settings.route) {
                        SettingsScreen(
                            screenMargin = layout.screenMargin,
                            onStaffClick = { navController.navigate(STAFF_ROUTE) },
                        )
                    }
                    composable(STAFF_ROUTE) {
                        StaffScreen(
                            screenMargin = layout.screenMargin,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }

    if (showMore) {
        ModalBottomSheet(onDismissRequest = { showMore = false }) {
            Destination.admin.forEach { destination ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = MinTouchTarget)
                        .clickable { navigateTo(destination) }
                        .padding(horizontal = layout.screenMargin),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(destination.icon, contentDescription = null)
                    Spacer(Modifier.width(Spacing.Medium))
                    Text(destination.label, style = MaterialTheme.typography.bodyLarge)
                }
            }
            Spacer(Modifier.height(Spacing.Large))
        }
    }
}
