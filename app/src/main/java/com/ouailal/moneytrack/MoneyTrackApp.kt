package com.ouailal.moneytrack

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.ouailal.moneytrack.ui.navigation.BottomNavBar
import com.ouailal.moneytrack.ui.navigation.MoneyTrackNavHost
import com.ouailal.moneytrack.ui.theme.MoneyTrackTheme
import kotlinx.coroutines.launch

@Composable
fun MoneyTrackApp() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        bottomBar = { BottomNavBar(navController) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        MoneyTrackNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding),
            onShowSnackbar = { message ->
                scope.launch {
                    snackbarHostState.showSnackbar(message)
                }
            }
        )
    }
}
