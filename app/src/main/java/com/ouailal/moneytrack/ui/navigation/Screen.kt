package com.ouailal.moneytrack.ui.navigation

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Transactions : Screen("transactions")
    data object Debts : Screen("debts")
    data object Analytics : Screen("analytics")
    data object Settings : Screen("settings")
    data object Subscriptions : Screen("subscriptions")
}
