package com.purchasetracker.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(
            entity = Store::class,
            parentColumns = ["id"],
            childColumns = ["store_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("store_id"), Index("payment_date"), Index("debt_currency")]
)
data class Payment(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @SerializedName("store_id")
    val storeId: Long,

    @SerializedName("payment_date")
    val paymentDate: LocalDateTime,

    @SerializedName("amount_paid")
    val amountPaid: String, // BigDecimal as String - amount in payment currency

    @SerializedName("payment_currency")
    val paymentCurrency: String, // "TMT" or "USD" - currency of payment

    @SerializedName("debt_currency")
    val debtCurrency: String, // "TMT" or "USD" - which debt this payment covers

    @SerializedName("exchange_rate")
    val exchangeRate: String, // BigDecimal as String - rate used for conversion

    @SerializedName("description")
    val description: String = "",

    @SerializedName("created_at")
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @SerializedName("updated_at")
    val updatedAt: LocalDateTime = LocalDateTime.now()
) {
    companion object {
        fun create(
            storeId: Long,
            paymentDate: LocalDateTime,
            amountPaid: BigDecimal,
            paymentCurrency: String,
            debtCurrency: String,
            exchangeRate: BigDecimal,
            description: String = ""
        ): Payment {
            val now = LocalDateTime.now()
            return Payment(
                storeId = storeId,
                paymentDate = paymentDate,
                amountPaid = amountPaid.toPlainString(),
                paymentCurrency = paymentCurrency,
                debtCurrency = debtCurrency,
                exchangeRate = exchangeRate.toPlainString(),
                description = description,
                createdAt = now,
                updatedAt = now
            )
        }
    }

    fun getAmountPaid(): BigDecimal = BigDecimal(amountPaid)
    fun getExchangeRate(): BigDecimal = BigDecimal(exchangeRate)

    // Calculate how much debt this payment covers in the debt currency
    fun getDebtCovered(): BigDecimal {
        return if (paymentCurrency == debtCurrency) {
            getAmountPaid()
        } else if (paymentCurrency == "TMT" && debtCurrency == "USD") {
            // Paying TMT to cover USD debt
            getAmountPaid() / getExchangeRate()
        } else {
            // Paying USD to cover TMT debt
            getAmountPaid() * getExchangeRate()
        }
    }

    // Get TMT equivalent of payment
    fun getTmtEquivalent(): BigDecimal {
        return if (paymentCurrency == "TMT") {
            getAmountPaid()
        } else {
            getAmountPaid() * getExchangeRate()
        }
    }

    fun copyWith(
        paymentDate: LocalDateTime? = null,
        amountPaid: BigDecimal? = null,
        paymentCurrency: String? = null,
        debtCurrency: String? = null,
        exchangeRate: BigDecimal? = null,
        description: String? = null
    ): Payment {
        return copy(
            paymentDate = paymentDate ?: this.paymentDate,
            amountPaid = amountPaid?.toPlainString() ?? this.amountPaid,
            paymentCurrency = paymentCurrency ?: this.paymentCurrency,
            debtCurrency = debtCurrency ?: this.debtCurrency,
            exchangeRate = exchangeRate?.toPlainString() ?? this.exchangeRate,
            description = description ?: this.description,
            updatedAt = LocalDateTime.now()
        )
    }
}