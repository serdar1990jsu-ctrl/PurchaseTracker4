package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.data.entity.Store
import com.purchasetracker.data.repository.StoreWithBalances
import com.purchasetracker.domain.usecase.StoreUseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class StoreViewModel @Inject constructor(
    private val storeUseCases: StoreUseCases
) : ViewModel() {

    private val _stores = MutableStateFlow<List<StoreWithBalances>>(emptyList())
    val stores = _stores
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), emptyList())

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), false)

    private val _error = MutableStateFlow<String?>(null)
    val error = _error
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    init {
        loadStores()
    }

    fun loadStores() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val storesWithBalances = storeUseCases.getAllStoresWithBalances().await()
                _stores.value = storesWithBalances
            } catch (e: Exception) {
                _error.value = e.message ?: "Mağazalar yüklenirken hata oluştu"
            } finally {
                _isLoading.value = false
            }
        }
    }

    suspend fun addStore(name: String, phone: String, address: String, description: String): Boolean {
        _error.value = null
        return try {
            val result = storeUseCases.addStore(name, phone, address, description).await()
            result.getOrNull()?.let { loadStores(); true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    suspend fun updateStore(store: Store): Boolean {
        _error.value = null
        return try {
            val result = storeUseCases.updateStore(store).await()
            result.getOrNull()?.let { loadStores(); true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    suspend fun deleteStore(storeId: Long): Boolean {
        _error.value = null
        return try {
            val result = storeUseCases.deleteStore(storeId).await()
            result.getOrNull()?.let { loadStores(); true } ?: false
        } catch (e: Exception) {
            _error.value = e.message
            false
        }
    }

    fun searchStores(query: String) {
        // For now, just reload - could implement search flow
        if (query.isBlank()) {
            loadStores()
        }
    }
}