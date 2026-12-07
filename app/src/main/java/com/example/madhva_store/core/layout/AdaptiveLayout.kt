package com.example.madhva_store.core.layout

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// Phone (compact width) uses bottom navigation. Tablet (medium and expanded) uses the left rail.
data class AdaptiveLayout(
    val isTablet: Boolean,
    val screenMargin: Dp,
)

fun WindowSizeClass.toAdaptiveLayout(): AdaptiveLayout =
    if (widthSizeClass == WindowWidthSizeClass.Compact) {
        AdaptiveLayout(isTablet = false, screenMargin = 16.dp)
    } else {
        AdaptiveLayout(isTablet = true, screenMargin = 24.dp)
    }
