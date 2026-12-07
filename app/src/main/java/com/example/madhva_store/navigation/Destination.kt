package com.example.madhva_store.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

// Screens from design Section 3. buildPhase is the handover phase that builds the screen.
enum class Destination(
    val route: String,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector,
    val buildPhase: Int,
    val adminOnly: Boolean = false,
) {
    Billing("billing", "Billing", "Billing", Icons.Filled.ShoppingCart, buildPhase = 3),
    Returns("returns", "Returns", "Returns", Icons.Filled.Refresh, buildPhase = 6),
    Products("products", "Products", "Products", Icons.AutoMirrored.Filled.List, buildPhase = 2),
    Customers("customers", "Customers", "Customers", Icons.Filled.Person, buildPhase = 7),
    CashClosing("cash", "Cash closing", "Cash", Icons.Filled.Check, buildPhase = 7),
    Reports("reports", "Reports", "Reports", Icons.Filled.Home, buildPhase = 9, adminOnly = true),
    Purchases("purchases", "Purchases", "Purchases", Icons.Filled.Add, buildPhase = 8, adminOnly = true),
    Expenses("expenses", "Expenses", "Expenses", Icons.Filled.DateRange, buildPhase = 9, adminOnly = true),
    Settings("settings", "Settings", "Settings", Icons.Filled.Settings, buildPhase = 10, adminOnly = true);

    companion object {
        val staff: List<Destination> = entries.filter { !it.adminOnly }
        val admin: List<Destination> = entries.filter { it.adminOnly }
    }
}
