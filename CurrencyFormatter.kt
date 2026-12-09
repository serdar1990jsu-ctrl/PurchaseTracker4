package com.purchasetracker.util.currency

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object CurrencyFormatter {

    private val tmtSymbols = DecimalFormatSymbols(Locale.US).apply {
        currencySymbol = "TMT"
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val usdSymbols = DecimalFormatSymbols(Locale.US).apply {
        currencySymbol = "$"
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val plainSymbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    private val tmtFormat = DecimalFormat("#,##0.00", tmtSymbols).apply {
        roundingMode = RoundingMode.HALF_UP
    }

    private val usdFormat = DecimalFormat("#,##0.00", usdSymbols).apply {
        roundingMode = RoundingMode.HALF_UP
    }

    private val plainFormat = DecimalFormat("#,##0.00", plainSymbols).apply {
        roundingMode = RoundingMode.HALF_UP
    }

    private val plainFormatNoDecimals = DecimalFormat("#,##0", plainSymbols).apply {
        roundingMode = RoundingMode.HALF_UP
    }

    fun formatTmt(amount: BigDecimal?): String {
        return amount?.let { tmtFormat.format(it) } ?: "0,00 TMT"
    }

    fun formatUsd(amount: BigDecimal?): String {
        return amount?.let { usdFormat.format(it) } ?: "\$0,00"
    }

    fun formatPlain(amount: BigDecimal?, showDecimals: Boolean = true): String {
        return amount?.let {
            if (showDecimals) plainFormat.format(it) else plainFormatNoDecimals.format(it)
        } ?: "0,00"
    }

    fun formatWithCurrency(amount: BigDecimal?, currency: String): String {
        return when (currency.uppercase()) {
            "TMT" -> formatTmt(amount)
            "USD" -> formatUsd(amount)
            else -> formatPlain(amount)
        }
    }

    fun formatDebt(amount: BigDecimal?, currency: String): String {
        val absAmount = amount?.abs() ?: BigDecimal.ZERO
        val formatted = formatWithCurrency(absAmount, currency)
        val prefix = if ((amount ?: BigDecimal.ZERO) < 0) "- " else ""
        return "$prefix$formatted"
    }

    fun parseAmount(input: String): BigDecimal? {
        return try {
            // Remove currency symbols and spaces
            val cleaned = input.replace("[^\\d.,-]".toRegex(), "").trim()
            // Handle Turkish/German number format (dot as thousands, comma as decimal)
            val normalized = if (cleaned.contains(',') && cleaned.lastIndexOf(',') > cleaned.lastIndexOf('.')) {
                cleaned.replace(".", "").replace(",", ".")
            } else {
                cleaned.replace(",", "")
            }
            BigDecimal(normalized)
        } catch (e: Exception) {
            null
        }
    }

    fun parseExchangeRate(input: String): BigDecimal? {
        return parseAmount(input)?.setScale(4, RoundingMode.HALF_UP)
    }

    fun calculateTotal(quantity: BigDecimal, unitPrice: BigDecimal): BigDecimal {
        return (quantity * unitPrice).setScale(2, RoundingMode.HALF_UP)
    }

    fun convertCurrency(amount: BigDecimal, fromCurrency: String, toCurrency: String, rate: BigDecimal): BigDecimal {
        if (fromCurrency == toCurrency) return amount.setScale(2, RoundingMode.HALF_UP)
        return when {
            fromCurrency == "USD" && toCurrency == "TMT" -> (amount * rate).setScale(2, RoundingMode.HALF_UP)
            fromCurrency == "TMT" && toCurrency == "USD" -> (amount / rate).setScale(2, RoundingMode.HALF_UP)
            else -> amount.setScale(2, RoundingMode.HALF_UP)
        }
    }
}