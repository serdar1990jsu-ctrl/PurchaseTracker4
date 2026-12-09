package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.data.entity.Store
import com.purchasetracker.domain.usecase.ReportUseCases
import com.purchasetracker.domain.usecase.StoreStatement
import com.purchasetracker.util.currency.CurrencyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.time.LocalDateTime

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val reportUseCases: ReportUseCases
) : ViewModel() {

    private val _statement = MutableStateFlow<StoreStatement?>(null)
    val statement = _statement
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    private val _globalSummary = MutableStateFlow<com.purchasetracker.domain.usecase.GlobalSummary?>(null)
    val globalSummary = _globalSummary
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), false)

    private val _error = MutableStateFlow<String?>(null)
    val error = _error
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    init {
        loadGlobalSummary()
    }

    fun loadGlobalSummary() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val summary = reportUseCases.getGlobalSummary().await()
                _globalSummary.value = summary
            } catch (e: Exception) {
                _error.value = e.message ?: "Özet yüklenirken hata oluştu"
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun generateStatement(store: Store, fromDate: LocalDateTime? = null, toDate: LocalDateTime? = null) {
        _isLoading.value = true
        _error.value = null
        try {
            val stmt = reportUseCases.generateStoreStatement(store.id!!, fromDate, toDate).await()
            _statement.value = stmt
        } catch (e: Exception) {
            _error.value = e.message ?: "Rapor oluşturulurken hata oluştu"
            _statement.value = null
        } finally {
            _isLoading.value = false
        }
    }

    fun clearStatement() {
        _statement.value = null
    }
}

data class ReportUiState(
    val statement: StoreStatement? = null,
    val globalSummary: com.purchasetracker.domain.usecase.GlobalSummary? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)