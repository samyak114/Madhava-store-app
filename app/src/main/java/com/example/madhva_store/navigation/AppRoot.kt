package com.example.madhva_store.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import com.example.madhva_store.core.layout.AdaptiveLayout
import com.example.madhva_store.core.sync.SyncStatus
import com.example.madhva_store.core.sync.observeOnline
import com.example.madhva_store.features.login.LoginScreen
import com.example.madhva_store.features.setup.SetupScreen
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.delay

// How often the inactivity timer is checked. The timeout itself is 10 minutes.
private const val TIMEOUT_CHECK_MILLIS = 15_000L

@Composable
fun AppRoot(
    layout: AdaptiveLayout,
    viewModel: AppRootViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val auditBroken by viewModel.auditBroken.collectAsState()
    val context = LocalContext.current
    val online by remember(context) { context.observeOnline() }.collectAsState(initial = true)
    val signedIn = state is RootState.SignedIn

    // Any touch restarts the inactivity timer. Returns to the tile picker after 10 minutes idle.
    LaunchedEffect(signedIn) {
        if (signedIn) {
            while (true) {
                delay(TIMEOUT_CHECK_MILLIS)
                viewModel.checkTimeout()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent(PointerEventPass.Initial)
                        viewModel.touch()
                    }
                }
            },
    ) {
        when (val current = state) {
            RootState.Loading -> Unit

            RootState.NeedsSetup -> SetupScreen(screenMargin = layout.screenMargin)

            RootState.NeedsLogin -> LoginScreen(screenMargin = layout.screenMargin)

            is RootState.SignedIn -> StoreApp(
                layout = layout,
                syncStatus = if (online) SyncStatus.Synced else SyncStatus.Offline,
                role = current.session.role,
                storeName = current.storeName,
                userName = current.session.name,
                auditAlert = auditBroken,
                onSwitchUser = viewModel::switchUser,
            )
        }
    }
}
