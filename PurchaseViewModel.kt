package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.PurchaseItem
import com.purchasetracker.domain.usecase.PurchaseUseCases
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
class PurchaseViewModel @Inject constructor(
    private val purchaseUseCases: PurchaseUseCases
) : ViewModel() {

    // Form state
    private val _selectedStoreId = MutableStateFlow<Long?>(null)
    val selectedStoreId = _selectedStoreId.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    private val _receiptNumber = MutableStateFlow("")
    val receiptNumber = _receiptNumber.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "")

    private val _transactionDate = MutableStateFlow(LocalDateTime.now())
    val transactionDate = _transactionDate.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), LocalDateTime.now())

    private val _currency = MutableStateFlow("TMT")
    val currency = _currency.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "TMT")

    private val _exchangeRate = MutableStateFlow("19.0")
    val exchangeRate = _exchangeRate.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "19.0")

    private val _description = MutableStateFlow("")
    val description = _description.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "")

    private val _items = MutableStateFlow<List<PurchaseItem>>(emptyList())
    val items = _items.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), false)

    private val _error = MutableStateFlow<String?>(null)
    val error = _error.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    // Computed
    val grandTotal = combine(items, currency, exchangeRate) { items, currency, rateStr ->
        val total = items.sumOf { it.getTotalPrice() }
        val rate = rateStr.toBigDecimalOrNull() ?: BigDecimal("19.0")
        Pair(total, rate)
    }.map { (total, rate) ->
        Triple(total, currency, rate)
    }.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), Triple(BigDecimal.ZERO, "TMT", BigDecimal("19.0")))

    val tmtEquivalent = combine(grandTotal, currency) { triple, curr ->
        val (total, _, rate) = triple
        if (curr == "TMT") total else (total * rate).setScale(2, java.math.RoundingMode.HALF_UP)
    }.distinctUntilChanged().stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), BigDecimal.ZERO)

    fun setSelectedStoreId(storeId: Long?) {
        _selectedStoreId.value = storeId
    }

    fun setReceiptNumber(number: String) {
        _receiptNumber.value = number
    }

    fun setTransactionDate(date: LocalDateTime) {
        _transactionDate.value = date
    }

    fun setCurrency(curr: String) {
        _currency.value = curr
    }

    fun setExchangeRate(rate: String) {
        _exchangeRate.value = rate
    }

    fun setDescription(desc: String) {
        _description.value = desc
    }

    fun addItem(item: PurchaseItem) {
        _items.value = _items.value + item
    }

    fun updateItem(index: Int, item: PurchaseItem) {
        val current = _items.value.toMutableList()
        if (index in current.indices) {
            current[index] = item
            _items.value = current
        }
    }

    fun removeItem(index: Int) {
        val current = _items.value.toMutableList()
        if (index in current.indices) {
            current.removeAt(index)
            // Re-index sort orders
            _items.value = current.mapIndexed { i, item -> item.copy(sortOrder = i) }
        }
    }

    fun moveItem(fromIndex: Int, toIndex: Int) {
        val current = _items.value.toMutableList()
        if (fromIndex in current.indices && toIndex in current.indices) {
            val item = current.removeAt(fromIndex)
            current.add(toIndex, item)
            _items.value = current.mapIndexed { i, it -> it.copy(sortOrder = i) }
        }
    }

    fun clearForm() {
        _selectedStoreId.value = null
        _receiptNumber.value = ""
        _transactionDate.value = LocalDateTime.now()
        _currency.value = "TMT"
        _exchangeRate.value = "19.0"
        _description.value = ""
        _items.value = emptyList()
        _error.value = null
    }

    fun loadPurchaseForEdit(purchase: Purchase, items: List<PurchaseItem>) {
        _selectedStoreId.value = purchase.storeId
        _receiptNumber.value = purchase.receiptNumber
        _transactionDate.value = purchase.transactionDate
        _currency.value = purchase.currency
        _exchangeRate.value = purchase.getExchangeRate().toPlainString()
        _description.value = purchase.description
        _items.value = items.sortedBy { it.sortOrder }
        _error.value = null
    }

    suspend fun savePurchase(): Boolean {
        _error.value = null
        _isLoading.value = true
        return try {
            val storeId = _selectedStoreId.value ?: return@try false
            val receiptNumber = _receiptNumber.value.trim()
            val currency = _currency.value
            val exchangeRate = _exchangeRate.value.toBigDecimalOrNull() ?: return@try false
            val description = _description.value.trim()
            val items = _items.value

            if (items.isEmpty()) {
                _error.value = "En az bir malzeme eklenmelidir"
                return@try false
            }

            val result = purchaseUseCases.createPurchase(
                storeId = storeId,
                receiptNumber = receiptNumber,
                transactionDate = _transactionDate.value,
                currency = currency,
                exchangeRate = exchangeRate,
                description = description,
                items = items
            ).await()

            result.getOrNull()?.let { clearForm(); true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun updatePurchase(purchaseId: Long): Boolean {
        _error.value = null
        _isLoading.value = true
        return try {
            val receiptNumber = _receiptNumber.value.trim()
            val currency = _currency.value
            val exchangeRate = _exchangeRate.value.toBigDecimalOrNull() ?: return@try false
            val description = _description.value.trim()
            val items = _items.value

            if (items.isEmpty()) {
                _error.value = "En az bir malzeme eklenmelidir"
                return@try false
            }

            val result = purchaseUseCases.updatePurchase(
                purchaseId = purchaseId,
                receiptNumber = receiptNumber,
                transactionDate = _transactionDate.value,
                currency = currency,
                exchangeRate = exchangeRate,
                description = description,
                items = items
            ).await()

            result.getOrNull()?.let { true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun deletePurchase(purchaseId: Long): Boolean {
        _error.value = null
        return try {
            val result = purchaseUseCases.deletePurchase(purchaseId).await()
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