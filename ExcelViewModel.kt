package com.purchasetracker.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.purchasetracker.data.entity.Store
import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.Payment
import com.purchasetracker.data.entity.PurchaseItem
import com.purchasetracker.data.entity.ReceiptPhoto
import com.purchasetracker.data.repository.PurchaseRepository
import com.purchasetracker.data.repository.PaymentRepository
import com.purchasetracker.data.repository.ReceiptPhotoRepository
import com.purchasetracker.data.repository.StoreRepository
import com.purchasetracker.util.excel.ExcelManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class ExcelViewModel @Inject constructor(
    private val storeRepository: StoreRepository,
    private val purchaseRepository: PurchaseRepository,
    private val paymentRepository: PaymentRepository,
    private val photoRepository: ReceiptPhotoRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), false)

    private val _progress = MutableStateFlow<String>("")
    val progress = _progress
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), "")

    private val _error = MutableStateFlow<String?>(null)
    val error = _error
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    private val _lastExportUri = MutableStateFlow<android.net.Uri?>(null)
    val lastExportUri = _lastExportUri
        .distinctUntilChanged()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(), null)

    suspend fun exportAllData(context: android.content.Context): android.net.Uri? {
        _isLoading.value = true
        _progress.value = "Veriler hazırlanıyor..."
        _error.value = null
        return try {
            val stores = storeRepository.getAllStoresSync().await()

            // Load all purchases and payments
            val purchasesMap = mutableMapOf<Long, List<Purchase>>()
            val paymentsMap = mutableMapOf<Long, List<Payment>>()

            _progress.value = "Alışverişler yükleniyor..."
            for (store in stores) {
                purchasesMap[store.id!!] = purchaseRepository.getPurchasesByStoreSync(store.id!!).await()
                paymentsMap[store.id!!] = paymentRepository.getPaymentsByStoreSync(store.id!!).await()
            }

            _progress.value = "Excel oluşturuluyor..."
            val excelManager = ExcelManager.createInstance(context)
            val uri = excelManager.exportAllStores(stores, purchasesMap, paymentsMap)

            _lastExportUri.value = uri
            uri
        } catch (e: Exception) {
            _error.value = e.message
            null
        } finally {
            _isLoading.value = false
            _progress.value = ""
        }
    }

    suspend fun exportStoreDetail(
        context: android.content.Context,
        store: Store
    ): android.net.Uri? {
        _isLoading.value = true
        _progress.value = "Mağaza detayı hazırlanıyor..."
        _error.value = null
        return try {
            val purchases = purchaseRepository.getPurchasesByStoreSync(store.id!!).await()
            val payments = paymentRepository.getPaymentsByStoreSync(store.id!!).await()

            val itemsMap = mutableMapOf<Long, List<PurchaseItem>>()
            val photosMap = mutableMapOf<Long, List<ReceiptPhoto>>()

            _progress.value = "Kalemler ve fotoğraflar yükleniyor..."
            for (purchase in purchases) {
                itemsMap[purchase.id!!] = purchaseRepository.getItemsByPurchaseId(purchase.id!!).await()
                photosMap[purchase.id!!] = photoRepository.getPhotosByPurchaseIdSync(purchase.id!!).await()
            }

            _progress.value = "Excel oluşturuluyor..."
            val excelManager = ExcelManager.createInstance(context)
            val uri = excelManager.exportStoreDetail(store, purchases, payments, itemsMap, photosMap)

            _lastExportUri.value = uri
            uri
        } catch (e: Exception) {
            _error.value = e.message
            null
        } finally {
            _isLoading.value = false
            _progress.value = ""
        }
    }

    suspend fun exportMaterials(context: android.content.Context): android.net.Uri? {
        _isLoading.value = true
        _error.value = null
        return try {
            // Note: Would need MaterialRepository here
            // For now, return null
            _error.value = "Malzeme dışa aktarma henüz uygulanmadı"
            null
        } catch (e: Exception) {
            _error.value = e.message
            null
        } finally {
            _isLoading.value = false
        }
    }

    suspend fun exportPayments(context: android.content.Context): android.net.Uri? {
        _isLoading.value = true
        _progress.value = "Ödemeler hazırlanıyor..."
        _error.value = null
        return try {
            val stores = storeRepository.getAllStoresSync().await()
            val storesMap = stores.associateBy({ it.id!! }, { it })

            var allPayments = mutableListOf<Payment>()
            for (store in stores) {
                allPayments.addAll(paymentRepository.getPaymentsByStoreSync(store.id!!).await())
            }

            _progress.value = "Excel oluşturuluyor..."
            val excelManager = ExcelManager.createInstance(context)
            val uri = excelManager.exportPayments(allPayments, storesMap)

            _lastExportUri.value = uri
            uri
        } catch (e: Exception) {
            _error.value = e.message
            null
        } finally {
            _isLoading.value = false
            _progress.value = ""
        }
    }
}