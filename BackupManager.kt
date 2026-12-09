package com.purchasetracker.util.backup

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.documentfile.provider.DocumentFile
import com.purchasetracker.data.database.AppDatabase
import com.purchasetracker.data.entity.AppSettings
import com.purchasetracker.data.entity.Material
import com.purchasetracker.data.entity.Payment
import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.PurchaseItem
import com.purchasetracker.data.entity.ReceiptPhoto
import com.purchasetracker.data.entity.Store
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

class BackupManager(private val context: Context, private val database: AppDatabase) {

    private val BACKUP_DIR_NAME = "backups"
    private val IMAGES_DIR_NAME = "images"
    private val BACKUP_PREFIX = "purchase_tracker_backup_"
    private val BACKUP_EXTENSION = ".zip"

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    // ==================== BACKUP ====================

    suspend fun createFullBackup(onProgress: (String) -> Unit = {}): Result<Uri> {
        return try {
            onProgress("Yedekleme başlatılıyor...")

            val backupDir = getBackupDirectory()
            val timestamp = java.text.SimpleDateFormat("yyyyMMdd_HHmmss", java.util.Locale.getDefault()).format(java.util.Date())
            val backupFile = File(backupDir, "$BACKUP_PREFIX$timestamp$BACKUP_EXTENSION")

            onProgress("Veritabanı verileri alınıyor...")
            val backupData = BackupData(
                stores = database.storeDao().getAllStoresSync(),
                materials = database.materialDao().getAllMaterialsSync(),
                purchases = database.purchaseDao().getAllPurchasesSync(),
                purchaseItems = database.purchaseDao().getAllPurchaseItemsSync(),
                payments = database.paymentDao().getAllPaymentsSync(),
                receiptPhotos = database.receiptPhotoDao().getAllPhotosSync(),
                settings = database.appSettingsDao().getAllSettingsSync(),
                backupDate = java.time.LocalDateTime.now(),
                version = 1
            )

            onProgress("Yedek dosyası oluşturuluyor...")
            createZipBackup(backupFile, backupData)

            onProgress("Fotoğraflar yedekleniyor...")
            backupPhotos(backupFile)

            onProgress("Yedekleme tamamlandı: ${backupFile.name}")
            Result.success(android.net.Uri.fromFile(backupFile))
        } catch (e: Exception) {
            Log.e("BackupManager", "Backup failed", e)
            Result.failure(e)
        }
    }

    private suspend fun createZipBackup(backupFile: File, backupData: BackupData) {
        val zipOut = ZipOutputStream(FileOutputStream(backupFile))
        try {
            // Write JSON data
            zipOut.putNextEntry(ZipEntry("data.json"))
            val jsonString = json.encodeToString(backupData)
            zipOut.write(jsonString.toByteArray())
            zipOut.closeEntry()

            // Write images info
            zipOut.putNextEntry(ZipEntry("images_info.json"))
            val imagesInfo = ImagesInfo(backupData.receiptPhotos.map { it.fileName })
            zipOut.write(json.encodeToString(imagesInfo).toByteArray())
            zipOut.closeEntry()
        } finally {
            zipOut.close()
        }
    }

    private suspend fun backupPhotos(zipFile: File) {
        val imagesDir = getImagesDirectory()
        if (!imagesDir.exists()) return

        val zipOut = ZipOutputStream(FileOutputStream(zipFile, true)) // Append mode
        try {
            val imageFiles = imagesDir.listFiles() ?: emptyArray()
            for (imageFile in imageFiles) {
                if (imageFile.isFile) {
                    zipOut.putNextEntry(ZipEntry("images/${imageFile.name}"))
                    FileInputStream(imageFile).use { input ->
                        input.copyTo(zipOut)
                    }
                    zipOut.closeEntry()
                }
            }
        } finally {
            zipOut.close()
        }
    }

    private fun getAllPurchasesSync(): List<Purchase> {
        val stores = database.storeDao().getAllStoresSync()
        val allPurchases = mutableListOf<Purchase>()
        for (store in stores) {
            allPurchases.addAll(database.purchaseDao().getPurchasesByStoreSync(store.id!!))
        }
        return allPurchases
    }

    private fun getAllPurchaseItemsSync(): List<PurchaseItem> {
        val purchases = getAllPurchasesSync()
        val allItems = mutableListOf<PurchaseItem>()
        for (purchase in purchases) {
            allItems.addAll(database.purchaseDao().getItemsByPurchaseId(purchase.id!!))
        }
        return allItems
    }

    private fun getAllPaymentsSync(): List<Payment> {
        val stores = database.storeDao().getAllStoresSync()
        val allPayments = mutableListOf<Payment>()
        for (store in stores) {
            allPayments.addAll(database.paymentDao().getPaymentsByStoreSync(store.id!!))
        }
        return allPayments
    }

    private fun getAllPhotosSync(): List<ReceiptPhoto> {
        val purchases = getAllPurchasesSync()
        val allPhotos = mutableListOf<ReceiptPhoto>()
        for (purchase in purchases) {
            allPhotos.addAll(database.receiptPhotoDao().getPhotosByPurchaseIdSync(purchase.id!!))
        }
        return allPhotos
    }

    // ==================== RESTORE ====================

    suspend fun restoreFromBackup(backupUri: Uri, onProgress: (String) -> Unit = {}): Result<Unit> {
        return try {
            onProgress("Yedekten geri yükleniyor...")

            val inputStream = context.contentResolver.openInputStream(backupUri)
                ?: return Result.failure(Exception("Yedek dosyası açılamadı"))

            val zipIn = ZipInputStream(inputStream)
            var dataJson: String? = null

            try {
                var entry: ZipEntry? = zipIn.nextEntry
                while (entry != null) {
                    if (entry.name == "data.json") {
                        dataJson = zipIn.readAllBytes().decodeToString()
                    } else if (entry.name.startsWith("images/")) {
                        // Extract image
                        val fileName = entry.name.substringAfterLast("/")
                        saveImageFromZip(zipIn, fileName)
                    }
                    entry = zipIn.nextEntry
                }
            } finally {
                zipIn.close()
            }

            dataJson?.let { jsonString ->
                onProgress("Veriler işleniyor...")
                val backupData = json.decodeFromString<BackupData>(jsonString)
                restoreData(backupData, onProgress)
            }

            onProgress("Geri yükleme tamamlandı. Uygulama yeniden başlatılıyor...")
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("BackupManager", "Restore failed", e)
            Result.failure(e)
        }
    }

    private suspend fun restoreData(backupData: BackupData, onProgress: (String) -> Unit) {
        // Clear existing data
        onProgress("Mevcut veriler temizleniyor...")
        clearAllData()

        // Restore in order (respecting foreign keys)
        onProgress("Mağazalar yükleniyor...")
        for (store in backupData.stores) {
            database.storeDao().insert(store.copy(id = 0))
        }

        onProgress("Malzemeler yükleniyor...")
        for (material in backupData.materials) {
            database.materialDao().insert(material.copy(id = 0))
        }

        onProgress("Alışverişler yükleniyor...")
        for (purchase in backupData.purchases) {
            database.purchaseDao().insert(purchase.copy(id = 0))
        }

        onProgress("Alışveriş kalemleri yükleniyor...")
        for (item in backupData.purchaseItems) {
            database.purchaseDao().insertItem(item.copy(id = 0))
        }

        onProgress("Ödemeler yükleniyor...")
        for (payment in backupData.payments) {
            database.paymentDao().insert(payment.copy(id = 0))
        }

        onProgress("Fiş fotoğrafları yükleniyor...")
        for (photo in backupData.receiptPhotos) {
            database.receiptPhotoDao().insert(photo.copy(id = 0))
        }

        onProgress("Ayarlar yükleniyor...")
        for (setting in backupData.settings) {
            database.appSettingsDao().insert(setting)
        }
    }

    private suspend fun clearAllData() {
        // Delete in reverse order of dependencies
        val purchases = getAllPurchasesSync()
        for (purchase in purchases) {
            database.purchaseDao().deleteItemsByPurchaseId(purchase.id!!)
            database.receiptPhotoDao().deleteByPurchaseId(purchase.id!!)
            database.purchaseDao().deleteById(purchase.id!!)
        }

        val payments = getAllPaymentsSync()
        for (payment in payments) {
            database.paymentDao().deleteById(payment.id!!)
        }

        val stores = database.storeDao().getAllStoresSync()
        for (store in stores) {
            database.storeDao().deleteById(store.id!!)
        }

        val materials = database.materialDao().getAllMaterialsSync()
        for (material in materials) {
            database.materialDao().deleteById(material.id!!)
        }

        val settings = database.appSettingsDao().getAllSettingsSync()
        for (setting in settings) {
            database.appSettingsDao().deleteByKey(setting.key)
        }
    }

    private fun saveImageFromZip(zipIn: ZipInputStream, fileName: String) {
        val imagesDir = getImagesDirectory()
        imagesDir.mkdirs()
        val imageFile = File(imagesDir, fileName)
        FileOutputStream(imageFile).use { output ->
            zipIn.copyTo(output)
        }
    }

    // ==================== HELPER FUNCTIONS ====================

    private fun getBackupDirectory(): File {
        val dir = File(context.getExternalFilesDir(null)!!, BACKUP_DIR_NAME)
        dir.mkdirs()
        return dir
    }

    private fun getImagesDirectory(): File {
        val dir = File(context.getExternalFilesDir(null)!!, IMAGES_DIR_NAME)
        dir.mkdirs()
        return dir
    }

    fun getBackupFiles(): List<File> {
        val dir = getBackupDirectory()
        return dir.listFiles()?.filter { it.name.endsWith(BACKUP_EXTENSION) }?.sortedByDescending { it.lastModified() }?.toList() ?: emptyList()
    }

    fun deleteBackup(file: File): Boolean {
        return file.delete()
    }

    fun getBackupDirectoryUri(): Uri {
        return android.net.Uri.fromFile(getBackupDirectory())
    }
}

// ==================== DATA CLASSES ====================

@kotlinx.serialization.Serializable
data class BackupData(
    val stores: List<Store>,
    val materials: List<Material>,
    val purchases: List<Purchase>,
    val purchaseItems: List<PurchaseItem>,
    val payments: List<Payment>,
    val receiptPhotos: List<ReceiptPhoto>,
    val settings: List<AppSettings>,
    val backupDate: java.time.LocalDateTime,
    val version: Int
)

@kotlinx.serialization.Serializable
data class ImagesInfo(
    val imageFiles: List<String>
)

sealed class Result<out T> {
    data class Success<out T>(val value: T) : Result<T>()
    data class Failure(val exception: Exception) : Result<Nothing>()

    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(exception: Exception): Result<T> = Failure(exception)
    }
}