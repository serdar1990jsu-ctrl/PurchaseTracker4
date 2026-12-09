package com.purchasetracker.di

import android.content.Context
import com.purchasetracker.data.database.AppDatabase
import com.purchasetracker.data.dao.AppSettingsDao
import com.purchasetracker.data.dao.MaterialDao
import com.purchasetracker.data.dao.PaymentDao
import com.purchasetracker.data.dao.PurchaseDao
import com.purchasetracker.data.dao.ReceiptPhotoDao
import com.purchasetracker.data.dao.StoreDao
import com.purchasetracker.data.repository.AppSettingsRepository
import com.purchasetracker.data.repository.MaterialRepository
import com.purchasetracker.data.repository.PaymentRepository
import com.purchasetracker.data.repository.PurchaseRepository
import com.purchasetracker.data.repository.ReceiptPhotoRepository
import com.purchasetracker.data.repository.StoreRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@Suppress("UNUSED_PARAMETER") context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideStoreDao(database: AppDatabase): StoreDao = database.storeDao()

    @Provides
    @Singleton
    fun provideMaterialDao(database: AppDatabase): MaterialDao = database.materialDao()

    @Provides
    @Singleton
    fun providePurchaseDao(database: AppDatabase): PurchaseDao = database.purchaseDao()

    @Provides
    @Singleton
    fun providePaymentDao(database: AppDatabase): PaymentDao = database.paymentDao()

    @Provides
    @Singleton
    fun provideReceiptPhotoDao(database: AppDatabase): ReceiptPhotoDao = database.receiptPhotoDao()

    @Provides
    @Singleton
    fun provideAppSettingsDao(database: AppDatabase): AppSettingsDao = database.appSettingsDao()

    @Provides
    @Singleton
    fun provideStoreRepository(storeDao: StoreDao, purchaseRepository: PurchaseRepository, paymentRepository: PaymentRepository): StoreRepository {
        return StoreRepository(storeDao)
    }

    @Provides
    @Singleton
    fun provideMaterialRepository(materialDao: MaterialDao): MaterialRepository {
        return MaterialRepository(materialDao)
    }

    @Provides
    @Singleton
    fun providePurchaseRepository(purchaseDao: PurchaseDao): PurchaseRepository {
        return PurchaseRepository(purchaseDao)
    }

    @Provides
    @Singleton
    fun providePaymentRepository(paymentDao: PaymentDao): PaymentRepository {
        return PaymentRepository(paymentDao)
    }

    @Provides
    @Singleton
    fun provideReceiptPhotoRepository(photoDao: ReceiptPhotoDao): ReceiptPhotoRepository {
        return ReceiptPhotoRepository(photoDao)
    }

    @Provides
    @Singleton
    fun provideAppSettingsRepository(settingsDao: AppSettingsDao): AppSettingsRepository {
        return AppSettingsRepository(settingsDao)
    }
}