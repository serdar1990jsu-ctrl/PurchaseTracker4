package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.data.repository.AppSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: AppSettingsRepository
) : ViewModel() {

    private val _defaultTmtRate = MutableStateFlow<BigDecimal>(BigDecimal("19.0"))
    val defaultTmtRate = _defaultTmtRate
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), BigDecimal("19.0"))

    private val _theme = MutableStateFlow("system")
    val theme = _theme
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "system")

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), false)

    private val _error = MutableStateFlow<String?>(null)
    val error = _error
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    init {
        loadSettings()
    }

    fun loadSettings() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val rate = settingsRepository.getDefaultTmtRate().await()
                val theme = settingsRepository.getTheme().await()
                _defaultTmtRate.value = rate
                _theme.value = theme
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun saveDefaultTmtRate(rate: BigDecimal): Boolean {
        _error.value = null
        return try {
            settingsRepository.setDefaultTmtRate(rate).await()
            _defaultTmtRate.value = rate
            true
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    suspend fun saveTheme(theme: String): Boolean {
        _error.value = null
        return try {
            settingsRepository.setTheme(theme).await()
            _theme.value = theme
            true
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    fun setDefaultTmtRate(rate: BigDecimal) {
        _defaultTmtRate.value = rate
    }

    fun setTheme(theme: String) {
        _theme.value = theme
    }
}