package com.ouailal.moneytrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.ouailal.moneytrack.domain.repository.AppTheme
import com.ouailal.moneytrack.domain.repository.UserPreferencesRepository
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.ouailal.moneytrack.ui.theme.MoneyTrackTheme
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var preferencesRepository: UserPreferencesRepository

    @Inject
    lateinit var recurringTransactionManager: com.ouailal.moneytrack.domain.manager.RecurringTransactionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.lifecycleScope.launch {
            recurringTransactionManager.processDueTransactions()
        }
        enableEdgeToEdge()
        setContent {
            val preferences by preferencesRepository.userPreferencesFlow.collectAsState(initial = null)
            
            if (preferences != null) {
                val darkTheme = when (preferences!!.theme) {
                    AppTheme.LIGHT -> false
                    AppTheme.DARK -> true
                    AppTheme.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
                }

                MoneyTrackTheme(darkTheme = darkTheme) {
                    MoneyTrackApp()
                }
            }
        }
    }
}
