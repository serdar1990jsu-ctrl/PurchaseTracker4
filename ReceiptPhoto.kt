package com.purchasetracker.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.time.LocalDateTime

@Entity(
    tableName = "receipt_photos",
    foreignKeys = [
        ForeignKey(
            entity = Purchase::class,
            parentColumns = ["id"],
            childColumns = ["purchase_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("purchase_id")]
)
data class ReceiptPhoto(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @SerializedName("purchase_id")
    val purchaseId: Long,

    @SerializedName("file_path")
    val filePath: String, // Relative path in app's files directory

    @SerializedName("file_name")
    val fileName: String,

    @SerializedName("sort_order")
    val sortOrder: Int = 0,

    @SerializedName("created_at")
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun create(purchaseId: Long, filePath: String, fileName: String, sortOrder: Int = 0): ReceiptPhoto {
            return ReceiptPhoto(
                purchaseId = purchaseId,
                filePath = filePath,
                fileName = fileName,
                sortOrder = sortOrder,
                createdAt = LocalDateTime.now()
            )
        }
    }

    fun copyWith(sortOrder: Int? = null): ReceiptPhoto {
        return copy(sortOrder = sortOrder ?: this.sortOrder)
    }
}