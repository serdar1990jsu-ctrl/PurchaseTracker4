package com.purchasetracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.purchasetracker.data.converter.Converters
import com.purchasetracker.data.dao.AppSettingsDao
import com.purchasetracker.data.dao.MaterialDao
import com.purchasetracker.data.dao.PaymentDao
import com.purchasetracker.data.dao.PurchaseDao
import com.purchasetracker.data.dao.ReceiptPhotoDao
import com.purchasetracker.data.dao.StoreDao
import com.purchasetracker.data.entity.AppSettings
import com.purchasetracker.data.entity.Material
import com.purchasetracker.data.entity.Payment
import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.PurchaseItem
import com.purchasetracker.data.entity.ReceiptPhoto
import com.purchasetracker.data.entity.Store

@Database(
    entities = [
        Store::class,
        Material::class,
        Purchase::class,
        PurchaseItem::class,
        Payment::class,
        ReceiptPhoto::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun storeDao(): StoreDao
    abstract fun materialDao(): MaterialDao
    abstract fun purchaseDao(): PurchaseDao
    abstract fun paymentDao(): PaymentDao
    abstract fun receiptPhotoDao(): ReceiptPhotoDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "purchase_tracker_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        fun destroyInstance() {
            INSTANCE?.close()
            INSTANCE = null
        }
    }
}