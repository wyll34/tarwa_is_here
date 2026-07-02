package com.ouailal.moneytrack.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ouailal.moneytrack.domain.repository.AppTheme
import com.ouailal.moneytrack.domain.repository.BackupRepository
import com.ouailal.moneytrack.domain.repository.UserPreferences
import com.ouailal.moneytrack.domain.repository.UserPreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: UserPreferencesRepository,
    private val backupRepository: BackupRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserPreferences())
    val uiState: StateFlow<UserPreferences> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            preferencesRepository.userPreferencesFlow.collect { prefs ->
                _uiState.value = prefs
            }
        }
    }

    fun setTheme(theme: AppTheme) {
        viewModelScope.launch {
            preferencesRepository.updateTheme(theme)
        }
    }

    fun setCurrency(currency: String) {
        viewModelScope.launch {
            preferencesRepository.updateCurrency(currency)
        }
    }

    fun exportData(onSuccess: (String) -> Unit, onError: (Exception) -> Unit) {
        viewModelScope.launch {
            try {
                val jsonString = backupRepository.exportData()
                onSuccess(jsonString)
            } catch (e: Exception) {
                onError(e)
            }
        }
    }

    fun importData(jsonString: String, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        viewModelScope.launch {
            try {
                backupRepository.importData(jsonString)
                onSuccess()
            } catch (e: Exception) {
                onError(e)
            }
        }
    }
}
