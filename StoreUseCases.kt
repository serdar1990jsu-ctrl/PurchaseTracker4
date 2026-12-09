package com.purchasetracker.domain.usecase

import com.purchasetracker.data.entity.Store
import com.purchasetracker.data.repository.StoreRepository
import com.purchasetracker.data.repository.PurchaseRepository
import com.purchasetracker.data.repository.PaymentRepository
import com.purchasetracker.data.repository.StoreWithBalances
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoreUseCases @Inject constructor(
    private val storeRepository: StoreRepository,
    private val purchaseRepository: PurchaseRepository,
    private val paymentRepository: PaymentRepository
) {

    suspend fun addStore(name: String, phone: String = "", address: String = "", description: String = ""): Result<Long> {
        return try {
            if (name.trim().isEmpty()) {
                Result.failure(IllegalArgumentException("Mağaza adı boş olamaz"))
            } else {
                val store = Store.create(name.trim(), phone.trim(), address.trim(), description.trim())
                val id = storeRepository.addStore(store)
                Result.success(id)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateStore(store: Store): Result<Int> {
        return try {
            if (store.name.trim().isEmpty()) {
                Result.failure(IllegalArgumentException("Mağaza adı boş olamaz"))
            } else {
                val updated = storeRepository.updateStore(store)
                Result.success(updated)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStore(storeId: Long): Result<Int> {
        return try {
            val deleted = storeRepository.deleteStoreById(storeId)
            Result.success(deleted)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getAllStores() = storeRepository.getAllStores()

    suspend fun getAllStoresSync() = storeRepository.getAllStoresSync()

    suspend fun getStoreById(id: Long) = storeRepository.getStoreById(id)

    fun searchStores(query: String) = storeRepository.searchStores(query)

    suspend fun getStoreCount() = storeRepository.getStoreCount()

    suspend fun getStoreWithBalances(storeId: Long): StoreWithBalances? {
        return withContext(Dispatchers.IO) {
            storeRepository.getStoreWithBalances(storeId, purchaseRepository, paymentRepository)
        }
    }

    suspend fun getAllStoresWithBalances(): List<StoreWithBalances> {
        return withContext(Dispatchers.IO) {
            val stores = storeRepository.getAllStoresSync()
            stores.mapNotNull { store ->
                storeRepository.getStoreWithBalances(store.id!!, purchaseRepository, paymentRepository)
            }
        }
    }
}

sealed class Result<out T> {
    data class Success<out T>(val value: T) : Result<T>()
    data class Failure(val exception: Exception) : Result<Nothing>()

    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(exception: Exception): Result<T> = Failure(exception)
    }

    fun isSuccess(): Boolean = this is Success<*>
    fun isFailure(): Boolean = this is Failure

    fun getOrNull(): T? = when (this) {
        is Success -> value
        is Failure -> null
    }

    fun getOrThrow(): T = when (this) {
        is Success -> value
        is Failure -> throw exception
    }
}