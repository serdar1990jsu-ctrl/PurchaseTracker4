package com.purchasetracker.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(
    tableName = "purchase_items",
    foreignKeys = [
        ForeignKey(
            entity = Purchase::class,
            parentColumns = ["id"],
            childColumns = ["purchase_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Material::class,
            parentColumns = ["id"],
            childColumns = ["material_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("purchase_id"), Index("material_id")]
)
data class PurchaseItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @SerializedName("purchase_id")
    val purchaseId: Long,

    @SerializedName("material_id")
    val materialId: Long?,

    @SerializedName("material_name")
    val materialName: String,

    @SerializedName("quantity")
    val quantity: String, // BigDecimal as String

    @SerializedName("unit")
    val unit: String,

    @SerializedName("unit_price")
    val unitPrice: String, // BigDecimal as String

    @SerializedName("total_price")
    val totalPrice: String, // BigDecimal as String

    @SerializedName("sort_order")
    val sortOrder: Int = 0,

    @SerializedName("created_at")
    val createdAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun create(
            purchaseId: Long,
            materialId: Long?,
            materialName: String,
            quantity: BigDecimal,
            unit: String,
            unitPrice: BigDecimal,
            sortOrder: Int = 0
        ): PurchaseItem {
            val total = quantity * unitPrice
            return PurchaseItem(
                purchaseId = purchaseId,
                materialId = materialId,
                materialName = materialName,
                quantity = quantity.toPlainString(),
                unit = unit,
                unitPrice = unitPrice.toPlainString(),
                totalPrice = total.toPlainString(),
                sortOrder = sortOrder,
                createdAt = LocalDateTime.now()
            )
        }
    }

    fun getQuantity(): BigDecimal = BigDecimal(quantity)
    fun getUnitPrice(): BigDecimal = BigDecimal(unitPrice)
    fun getTotalPrice(): BigDecimal = BigDecimal(totalPrice)

    fun copyWith(
        materialId: Long? = null,
        materialName: String? = null,
        quantity: BigDecimal? = null,
        unit: String? = null,
        unitPrice: BigDecimal? = null,
        sortOrder: Int? = null
    ): PurchaseItem {
        val newQuantity = quantity?.toPlainString() ?: this.quantity
        val newUnitPrice = unitPrice?.toPlainString() ?: this.unitPrice
        val newTotal = BigDecimal(newQuantity) * BigDecimal(newUnitPrice)
        return copy(
            materialId = materialId ?? this.materialId,
            materialName = materialName ?: this.materialName,
            quantity = newQuantity,
            unit = unit ?: this.unit,
            unitPrice = newUnitPrice,
            totalPrice = newTotal.toPlainString(),
            sortOrder = sortOrder ?: this.sortOrder
        )
    }
}