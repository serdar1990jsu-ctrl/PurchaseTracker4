package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.data.entity.Store
import com.purchasetracker.data.repository.PurchaseRepository
import com.purchasetracker.data.repository.PaymentRepository
import com.purchasetracker.data.repository.StoreRepository
import com.purchasetracker.data.repository.StoreWithBalances
import com.purchasetracker.domain.usecase.ReportUseCases
import com.purchasetracker.util.currency.CurrencyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class MainViewModel @Inject constructor(
    private val storeRepository: StoreRepository,
    private val purchaseRepository: PurchaseRepository,
    private val paymentRepository: PaymentRepository,
    private val reportUseCases: ReportUseCases
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState = _uiState
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), MainUiState())

    init {
        loadData()
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val globalSummary = reportUseCases.getGlobalSummary().await()
                val recentPurchases = purchaseRepository.getRecentPurchasesSync(5)
                val recentPayments = paymentRepository.getRecentPaymentsSync(5)
                val storesWithDebt = storeRepository.getAllStoresWithBalances().await()
                    .filter { it.hasDebt }
                    .sortedByDescending { it.remainingTmtDebt + it.remainingUsdDebt }
                    .take(5)

                _uiState.update { it.copy(
                    isLoading = false,
                    totalStores = globalSummary.totalStores,
                    totalTmtDebt = globalSummary.totalTmtDebt,
                    totalUsdDebt = globalSummary.totalUsdDebt,
                    recentPurchases = recentPurchases,
                    recentPayments = recentPayments,
                    storesWithDebt = storesWithDebt,
                    error = null
                )}
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Veriler yüklenirken hata oluştu") }
            }
        }
    }

    fun refresh() {
        loadData()
    }
}

data class MainUiState(
    val isLoading: Boolean = false,
    val totalStores: Int = 0,
    val totalTmtDebt: java.math.BigDecimal = java.math.BigDecimal.ZERO,
    val totalUsdDebt: java.math.BigDecimal = java.math.BigDecimal.ZERO,
    val recentPurchases: List<com.purchasetracker.data.entity.Purchase> = emptyList(),
    val recentPayments: List<com.purchasetracker.data.entity.Payment> = emptyList(),
    val storesWithDebt: List<StoreWithBalances> = emptyList(),
    val error: String? = null
) {
    val formattedTmtDebt: String
        get() = CurrencyFormatter.formatTmt(totalTmtDebt)
    val formattedUsdDebt: String
        get() = CurrencyFormatter.formatUsd(totalUsdDebt)
}