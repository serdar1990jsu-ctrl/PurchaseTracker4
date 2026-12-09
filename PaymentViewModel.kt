package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.data.entity.Payment
import com.purchasetracker.domain.usecase.PaymentUseCases
import com.purchasetracker.util.currency.CurrencyFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.time.LocalDateTime

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val paymentUseCases: PaymentUseCases
) : ViewModel() {

    // Form state
    private val _selectedStoreId = MutableStateFlow<Long?>(null)
    val selectedStoreId = _selectedStoreId.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    private val _paymentDate = MutableStateFlow(LocalDateTime.now())
    val paymentDate = _paymentDate.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), LocalDateTime.now())

    private val _amountPaid = MutableStateFlow("")
    val amountPaid = _amountPaid.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "")

    private val _paymentCurrency = MutableStateFlow("TMT")
    val paymentCurrency = _paymentCurrency.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "TMT")

    private val _debtCurrency = MutableStateFlow("TMT")
    val debtCurrency = _debtCurrency.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "TMT")

    private val _exchangeRate = MutableStateFlow("19.0")
    val exchangeRate = _exchangeRate.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "19.0")

    private val _description = MutableStateFlow("")
    val description = _description.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "")

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), false)

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    // Computed - debt covered
    val debtCovered = combine(amountPaid, paymentCurrency, debtCurrency, exchangeRate) { amountStr, payCurr, debtCurr, rateStr ->
        val amount = amountStr.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val rate = rateStr.toBigDecimalOrNull() ?: BigDecimal("19.0")
        paymentUseCases.calculateDebtCovered(amount, payCurr, debtCurr, rate)
    }.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), BigDecimal.ZERO)

    // TMT equivalent
    val tmtEquivalent = combine(amountPaid, paymentCurrency, exchangeRate) { amountStr, payCurr, rateStr ->
        val amount = amountStr.toBigDecimalOrNull() ?: BigDecimal.ZERO
        val rate = rateStr.toBigDecimalOrNull() ?: BigDecimal("19.0")
        if (payCurr == "TMT") amount else (amount * rate).setScale(2, java.math.RoundingMode.HALF_UP)
    }.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), BigDecimal.ZERO)

    fun setSelectedStoreId(storeId: Long?) {
        _selectedStoreId.value = storeId
        // Auto-set debt currency based on store's debt
        // Could be enhanced to check actual debt
    }

    fun setPaymentDate(date: LocalDateTime) {
        _paymentDate.value = date
    }

    fun setAmountPaid(amount: String) {
        _amountPaid.value = amount
    }

    fun setPaymentCurrency(curr: String) {
        _paymentCurrency.value = curr
    }

    fun setDebtCurrency(curr: String) {
        _debtCurrency.value = curr
    }

    fun setExchangeRate(rate: String) {
        _exchangeRate.value = rate
    }

    fun setDescription(desc: String) {
        _description.value = desc
    }

    fun clearForm() {
        _selectedStoreId.value = null
        _paymentDate.value = LocalDateTime.now()
        _amountPaid.value = ""
        _paymentCurrency.value = "TMT"
        _debtCurrency.value = "TMT"
        _exchangeRate.value = "19.0"
        _description.value = ""
        _error.value = null
    }

    fun loadPaymentForEdit(payment: Payment) {
        _selectedStoreId.value = payment.storeId
        _paymentDate.value = payment.paymentDate
        _amountPaid.value = payment.getAmountPaid().toPlainString()
        _paymentCurrency.value = payment.paymentCurrency
        _debtCurrency.value = payment.debtCurrency
        _exchangeRate.value = payment.getExchangeRate().toPlainString()
        _description.value = payment.description
        _error.value = null
    }

    suspend fun savePayment(): Boolean {
        _error.value = null
        _isLoading.value = true
        return try {
            val storeId = _selectedStoreId.value ?: return@try false
            val amount = _amountPaid.value.toBigDecimalOrNull() ?: return@try false
            val payCurr = _paymentCurrency.value
            val debtCurr = _debtCurrency.value
            val rate = _exchangeRate.value.toBigDecimalOrNull() ?: return@try false
            val desc = _description.value.trim()

            if (amount <= BigDecimal.ZERO) {
                _error.value = "Ödeme tutarı sıfırdan büyük olmalıdır"
                return@try false
            }

            val result = paymentUseCases.createPayment(
                storeId = storeId,
                paymentDate = _paymentDate.value,
                amountPaid = amount,
                paymentCurrency = payCurr,
                debtCurrency = debtCurr,
                exchangeRate = rate,
                description = desc
            ).await()

            result.getOrNull()?.let { clearForm(); true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun updatePayment(paymentId: Long): Boolean {
        _error.value = null
        _isLoading.value = true
        return try {
            val amount = _amountPaid.value.toBigDecimalOrNull() ?: return@try false
            val payCurr = _paymentCurrency.value
            val debtCurr = _debtCurrency.value
            val rate = _exchangeRate.value.toBigDecimalOrNull() ?: return@try false
            val desc = _description.value.trim()

            if (amount <= BigDecimal.ZERO) {
                _error.value = "Ödeme tutarı sıfırdan büyük olmalıdır"
                return@try false
            }

            val result = paymentUseCases.updatePayment(
                paymentId = paymentId,
                paymentDate = _paymentDate.value,
                amountPaid = amount,
                paymentCurrency = payCurr,
                debtCurrency = debtCurr,
                exchangeRate = rate,
                description = desc
            ).await()

            result.getOrNull()?.let { true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun deletePayment(paymentId: Long): Boolean {
        _error.value = null
        return try {
            val result = paymentUseCases.deletePayment(paymentId).await()
            result.getOrNull() != null
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }
}

private fun String.toBigDecimalOrNull(): java.math.BigDecimal? {
    return try {
        java.math.BigDecimal(this)
    } catch (e: Exception) {
        null
    }
}