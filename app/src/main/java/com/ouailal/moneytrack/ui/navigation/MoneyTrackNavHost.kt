package com.ouailal.moneytrack.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ouailal.moneytrack.ui.dashboard.DashboardScreen
import com.ouailal.moneytrack.ui.debts.DebtListScreen
import com.ouailal.moneytrack.ui.settings.SettingsScreen
import com.ouailal.moneytrack.ui.transactions.TransactionListScreen

@Composable
fun MoneyTrackNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    onShowSnackbar: (String) -> Unit
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(300)
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(300)) + slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(300)) + slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(300)
            )
        }
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(onShowSnackbar = onShowSnackbar)
        }

        composable(Screen.Transactions.route) {
            TransactionListScreen(onShowSnackbar = onShowSnackbar)
        }

        composable(Screen.Debts.route) {
            DebtListScreen(onShowSnackbar = onShowSnackbar)
        }

        composable(Screen.Analytics.route) {
            com.ouailal.moneytrack.ui.analytics.AnalyticsScreen()
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateToSubscriptions = { navController.navigate(Screen.Subscriptions.route) }
            )
        }

        composable(Screen.Subscriptions.route) {
            com.ouailal.moneytrack.ui.subscriptions.SubscriptionsScreen()
        }
    }
}
