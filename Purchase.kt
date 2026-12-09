package com.purchasetracker.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(
    tableName = "purchases",
    foreignKeys = [
        ForeignKey(
            entity = Store::class,
            parentColumns = ["id"],
            childColumns = ["store_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("store_id"), Index("transaction_date")]
)
data class Purchase(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @SerializedName("store_id")
    val storeId: Long,

    @SerializedName("receipt_number")
    val receiptNumber: String,

    @SerializedName("transaction_date")
    val transactionDate: LocalDateTime,

    @SerializedName("currency")
    val currency: String, // "TMT" or "USD"

    @SerializedName("exchange_rate")
    val exchangeRate: String, // Stored as String for BigDecimal precision

    @SerializedName("description")
    val description: String = "",

    @SerializedName("total_amount")
    val totalAmount: String, // Stored as String for BigDecimal precision

    @SerializedName("created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @SerializedName("updated_at")
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun create(
            storeId: Long,
            receiptNumber: String,
            transactionDate: LocalDateTime,
            currency: String,
            exchangeRate: BigDecimal,
            description: String = "",
            totalAmount: BigDecimal
        ): Purchase {
            val now = LocalDateTime.now()
            return Purchase(
                storeId = storeId,
                receiptNumber = receiptNumber,
                transactionDate = transactionDate,
                currency = currency,
                exchangeRate = exchangeRate.toPlainString(),
                description = description,
                totalAmount = totalAmount.toPlainString(),
                createdAt = now,
                updatedAt = now
            )
        }
    }

    fun getExchangeRate(): BigDecimal = BigDecimal(exchangeRate)
    fun getTotalAmount(): BigDecimal = BigDecimal(totalAmount)
    fun getTmtEquivalent(): BigDecimal {
        return if (currency == "TMT") {
            getTotalAmount()
        } else {
            getTotalAmount() * getExchangeRate()
        }
    }

    fun copyWith(
        receiptNumber: String? = null,
        transactionDate: LocalDateTime? = null,
        currency: String? = null,
        exchangeRate: BigDecimal? = null,
        description: String? = null,
        totalAmount: BigDecimal? = null
    ): Purchase {
        return copy(
            receiptNumber = receiptNumber ?: this.receiptNumber,
            transactionDate = transactionDate ?: this.transactionDate,
            currency = currency ?: this.currency,
            exchangeRate = exchangeRate?.toPlainString() ?: this.exchangeRate,
            description = description ?: this.description,
            totalAmount = totalAmount?.toPlainString() ?: this.totalAmount,
            updatedAt = LocalDateTime.now()
        )
    }
}