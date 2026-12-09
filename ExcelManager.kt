package com.purchasetracker.util.excel

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.purchasetracker.data.entity.Material
import com.purchasetracker.data.entity.Payment
import com.purchasetracker.data.entity.Purchase
import com.purchasetracker.data.entity.PurchaseItem
import com.purchasetracker.data.entity.ReceiptPhoto
import com.purchasetracker.data.entity.Store
import com.purchasetracker.util.currency.CurrencyFormatter
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.math.BigDecimal
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class ExcelManager(private val context: Context) {

    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    private val isoFormat = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    // ==================== EXPORT FUNCTIONS ====================

    fun exportAllStores(stores: List<Store>, purchases: Map<Long, List<Purchase>>, payments: Map<Long, List<Payment>>): Uri? {
        val workbook = XSSFWorkbook()
        val style = createHeaderStyle(workbook)
        val dataStyle = createDataStyle(workbook)
        val currencyStyle = createCurrencyStyle(workbook)
        val dateStyle = createDateStyle(workbook)

        // Summary Sheet
        createSummarySheet(workbook, stores, purchases, payments, style, dataStyle, currencyStyle)

        // Each Store Detail Sheet
        for (store in stores) {
            val storePurchases = purchases[store.id!!] ?: emptyList()
            val storePayments = payments[store.id!!] ?: emptyList()
            createStoreDetailSheet(workbook, store, storePurchases, storePayments, style, dataStyle, currencyStyle, dateStyle)
        }

        // Materials Sheet
        createMaterialsSheet(workbook, style, dataStyle)

        return saveWorkbook(workbook, "tum_magazalar_${getTimestamp()}.xlsx")
    }

    fun exportStoreDetail(store: Store, purchases: List<Purchase>, payments: List<Payment>, items: Map<Long, List<PurchaseItem>>, photos: Map<Long, List<ReceiptPhoto>>): Uri? {
        val workbook = XSSFWorkbook()
        val style = createHeaderStyle(workbook)
        val dataStyle = createDataStyle(workbook)
        val currencyStyle = createCurrencyStyle(workbook)
        val dateStyle = createDateStyle(workbook)

        createStoreDetailSheet(workbook, store, purchases, payments, style, dataStyle, currencyStyle, dateStyle, items, photos)

        return saveWorkbook(workbook, "${store.name.replace(" ", "_")}_${getTimestamp()}.xlsx")
    }

    fun exportMaterials(materials: List<Material>): Uri? {
        val workbook = XSSFWorkbook()
        val style = createHeaderStyle(workbook)
        val dataStyle = createDataStyle(workbook)

        val sheet = workbook.createSheet("Malzemeler")
        val headers = listOf("ID", "Malzeme Adı", "Birim", "Oluşturulma Tarihi")

        createHeaderRow(sheet, headers, style)

        materials.forEachIndexed { index, material ->
            val row = sheet.createRow(index + 1)
            createCell(row, 0, material.id, dataStyle)
            createCell(row, 1, material.name, dataStyle)
            createCell(row, 2, material.unit, dataStyle)
            createCell(row, 3, dateFormat.format(java.util.Date.from(material.createdAt.atZone(java.time.ZoneId.systemDefault()).toInstant())), dataStyle)
        }

        autoSizeColumns(sheet, headers.size)
        return saveWorkbook(workbook, "malzeme_listesi_${getTimestamp()}.xlsx")
    }

    fun exportPayments(payments: List<Payment>, stores: Map<Long, Store>): Uri? {
        val workbook = XSSFWorkbook()
        val style = createHeaderStyle(workbook)
        val dataStyle = createDataStyle(workbook)
        val currencyStyle = createCurrencyStyle(workbook)
        val dateStyle = createDateStyle(workbook)

        val sheet = workbook.createSheet("Ödemeler")
        val headers = listOf("ID", "Mağaza", "Tarih", "Ödenen Tutar", "Ödeme Para Birimi", "Borç Para Birimi", "Kur", "TMT Karşılığı", "Açıklama")

        createHeaderRow(sheet, headers, style)

        payments.forEachIndexed { index, payment ->
            val store = stores[payment.storeId]
            val row = sheet.createRow(index + 1)
            createCell(row, 0, payment.id, dataStyle)
            createCell(row, 1, store?.name ?? "Bilinmiyor", dataStyle)
            createCell(row, 2, dateFormat.format(java.util.Date.from(payment.paymentDate.atZone(java.time.ZoneId.systemDefault()).toInstant())), dateStyle)
            createCell(row, 3, payment.getAmountPaid().toPlainString(), currencyStyle)
            createCell(row, 4, payment.paymentCurrency, dataStyle)
            createCell(row, 5, payment.debtCurrency, dataStyle)
            createCell(row, 6, payment.getExchangeRate().toPlainString(), currencyStyle)
            createCell(row, 7, payment.getTmtEquivalent().toPlainString(), currencyStyle)
            createCell(row, 8, payment.description, dataStyle)
        }

        autoSizeColumns(sheet, headers.size)
        return saveWorkbook(workbook, "odemeler_${getTimestamp()}.xlsx")
    }

    // ==================== IMPORT FUNCTIONS ====================

    fun importMaterials(inputStream: InputStream): List<Material> {
        val workbook = XSSFWorkbook(inputStream)
        val sheet = workbook.getSheetAt(0)
        val materials = mutableListOf<Material>()

        for (i in 1..sheet.lastRowNum) {
            val row = sheet.getRow(i)
            if (row == null) continue

            val name = getCellStringValue(row.getCell(0))?.trim()
            val unit = getCellStringValue(row.getCell(1))?.trim() ?: "Adet"

            if (name.isNullOrBlank()) continue

            materials.add(Material.create(name, unit))
        }

        workbook.close()
        return materials
    }

    // ==================== HELPER FUNCTIONS ====================

    private fun createSummarySheet(
        workbook: XSSFWorkbook,
        stores: List<Store>,
        purchases: Map<Long, List<Purchase>>,
        payments: Map<Long, List<Payment>>,
        headerStyle: CellStyle,
        dataStyle: CellStyle,
        currencyStyle: CellStyle
    ) {
        val sheet = workbook.createSheet("Genel Özet")
        val headers = listOf("Mağaza", "Toplam Alışveriş (TMT)", "Toplam Alışveriş (USD)", "Toplam Ödeme (TMT)", "Toplam Ödeme (USD)", "Kalan Borç (TMT)", "Kalan Borç (USD)")

        createHeaderRow(sheet, headers, headerStyle)

        stores.forEachIndexed { index, store ->
            val storePurchases = purchases[store.id!!] ?: emptyList()
            val storePayments = payments[store.id!!] ?: emptyList()

            var tmtPurchases = BigDecimal.ZERO
            var usdPurchases = BigDecimal.ZERO
            var tmtPayments = BigDecimal.ZERO
            var usdPayments = BigDecimal.ZERO

            for (p in storePurchases) {
                if (p.currency == "TMT") tmtPurchases += p.getTotalAmount() else usdPurchases += p.getTotalAmount()
            }
            for (p in storePayments) {
                if (p.paymentCurrency == "TMT" && p.debtCurrency == "TMT") tmtPayments += p.getAmountPaid()
                else if (p.paymentCurrency == "USD" && p.debtCurrency == "USD") usdPayments += p.getAmountPaid()
                else if (p.paymentCurrency == "TMT" && p.debtCurrency == "USD") usdPayments += p.getAmountPaid() / p.getExchangeRate()
                else if (p.paymentCurrency == "USD" && p.debtCurrency == "TMT") tmtPayments += p.getAmountPaid() * p.getExchangeRate()
            }

            val tmtDebt = tmtPurchases - tmtPayments
            val usdDebt = usdPurchases - usdPayments

            val row = sheet.createRow(index + 1)
            createCell(row, 0, store.name, dataStyle)
            createCell(row, 1, tmtPurchases.toPlainString(), currencyStyle)
            createCell(row, 2, usdPurchases.toPlainString(), currencyStyle)
            createCell(row, 3, tmtPayments.toPlainString(), currencyStyle)
            createCell(row, 4, usdPayments.toPlainString(), currencyStyle)
            createCell(row, 5, tmtDebt.toPlainString(), currencyStyle)
            createCell(row, 6, usdDebt.toPlainString(), currencyStyle)
        }

        autoSizeColumns(sheet, headers.size)
    }

    private fun createStoreDetailSheet(
        workbook: XSSFWorkbook,
        store: Store,
        purchases: List<Purchase>,
        payments: List<Payment>,
        headerStyle: CellStyle,
        dataStyle: CellStyle,
        currencyStyle: CellStyle,
        dateStyle: CellStyle,
        items: Map<Long, List<PurchaseItem>> = emptyMap(),
        photos: Map<Long, List<ReceiptPhoto>> = emptyMap()
    ) {
        val safeName = store.name.replace("[\\\\/*?:[]".toRegex(), "_").substring(0, minOf(31, store.name.length))
        val sheet = workbook.createSheet(safeName)

        // Store Info
        val infoStyle = createInfoStyle(workbook)
        var rowIndex = 0
        addInfoRow(sheet, rowIndex++, "Mağaza Adı", store.name, infoStyle, dataStyle)
        addInfoRow(sheet, rowIndex++, "Telefon", store.phone, infoStyle, dataStyle)
        addInfoRow(sheet, rowIndex++, "Adres", store.address, infoStyle, dataStyle)
        addInfoRow(sheet, rowIndex++, "Açıklama", store.description, infoStyle, dataStyle)
        rowIndex++

        // Purchases Section
        val purchaseHeaders = listOf("Tarih", "Fiş No", "Para Birimi", "Kur", "Tutar", "TMT Karşılığı", "Açıklama", "Malzemeler")
        rowIndex = createHeaderRow(sheet, rowIndex, purchaseHeaders, headerStyle)

        for (purchase in purchases) {
            val purchaseItems = items[purchase.id!!] ?: emptyList()
            val materialsStr = purchaseItems.joinToString(", ") { "${it.materialName} (${it.getQuantity()}${it.unit} x ${CurrencyFormatter.formatPlain(it.getUnitPrice())}) = ${CurrencyFormatter.formatPlain(it.getTotalPrice())}" }

            val row = sheet.createRow(rowIndex++)
            createCell(row, 0, dateFormat.format(java.util.Date.from(purchase.transactionDate.atZone(java.time.ZoneId.systemDefault()).toInstant())), dateStyle)
            createCell(row, 1, purchase.receiptNumber, dataStyle)
            createCell(row, 2, purchase.currency, dataStyle)
            createCell(row, 3, purchase.getExchangeRate().toPlainString(), currencyStyle)
            createCell(row, 4, purchase.getTotalAmount().toPlainString(), currencyStyle)
            createCell(row, 5, purchase.getTmtEquivalent().toPlainString(), currencyStyle)
            createCell(row, 6, purchase.description, dataStyle)
            createCell(row, 7, materialsStr, dataStyle)
        }

        rowIndex++

        // Payments Section
        val paymentHeaders = listOf("Tarih", "Ödenen Tutar", "Ödeme Para Birimi", "Borç Para Birimi", "Kur", "TMT Karşılığı", "Açıklama")
        rowIndex = createHeaderRow(sheet, rowIndex, paymentHeaders, headerStyle)

        for (payment in payments) {
            val row = sheet.createRow(rowIndex++)
            createCell(row, 0, dateFormat.format(java.util.Date.from(payment.paymentDate.atZone(java.time.ZoneId.systemDefault()).toInstant())), dateStyle)
            createCell(row, 1, payment.getAmountPaid().toPlainString(), currencyStyle)
            createCell(row, 2, payment.paymentCurrency, dataStyle)
            createCell(row, 3, payment.debtCurrency, dataStyle)
            createCell(row, 4, payment.getExchangeRate().toPlainString(), currencyStyle)
            createCell(row, 5, payment.getTmtEquivalent().toPlainString(), currencyStyle)
            createCell(row, 6, payment.description, dataStyle)
        }

        // Summary at bottom
        rowIndex++
        addSummaryRow(sheet, rowIndex++, "TOPLAM ALIŞVERİŞ (TMT)", purchases.filter { it.currency == "TMT" }.sumOf { it.getTotalAmount().toDouble() }, currencyStyle)
        addSummaryRow(sheet, rowIndex++, "TOPLAM ALIŞVERİŞ (USD)", purchases.filter { it.currency == "USD" }.sumOf { it.getTotalAmount().toDouble() }, currencyStyle)
        addSummaryRow(sheet, rowIndex++, "TOPLAM ÖDEME (TMT)", payments.filter { it.paymentCurrency == "TMT" && it.debtCurrency == "TMT" }.sumOf { it.getAmountPaid().toDouble() } + payments.filter { it.paymentCurrency == "USD" && it.debtCurrency == "TMT" }.sumOf { it.getAmountPaid().toDouble() * it.getExchangeRate().toDouble() }, currencyStyle)
        addSummaryRow(sheet, rowIndex++, "TOPLAM ÖDEME (USD)", payments.filter { it.paymentCurrency == "USD" && it.debtCurrency == "USD" }.sumOf { it.getAmountPaid().toDouble() } + payments.filter { it.paymentCurrency == "TMT" && it.debtCurrency == "USD" }.sumOf { it.getAmountPaid().toDouble() / it.getExchangeRate().toDouble() }, currencyStyle)

        autoSizeColumns(sheet, maxOf(purchaseHeaders.size, paymentHeaders.size))
    }

    private fun createMaterialsSheet(workbook: XSSFWorkbook, headerStyle: CellStyle, dataStyle: CellStyle) {
        val sheet = workbook.createSheet("Malzeme Listesi")
        val headers = listOf("ID", "Malzeme Adı", "Birim")
        createHeaderRow(sheet, headers, headerStyle)
        // Materials will be added by exportMaterials function
        autoSizeColumns(sheet, headers.size)
    }

    private fun createHeaderRow(sheet: Sheet, headers: List<String>, style: CellStyle): Int {
        val row = sheet.createRow(0)
        headers.forEachIndexed { index, header ->
            createCell(row, index, header, style)
        }
        return 1
    }

    private fun createHeaderRow(sheet: Sheet, rowIndex: Int, headers: List<String>, style: CellStyle): Int {
        val row = sheet.createRow(rowIndex)
        headers.forEachIndexed { index, header ->
            createCell(row, index, header, style)
        }
        return rowIndex + 1
    }

    private fun addInfoRow(sheet: Sheet, rowIndex: Int, label: String, value: String, labelStyle: CellStyle, valueStyle: CellStyle) {
        val row = sheet.createRow(rowIndex)
        createCell(row, 0, label, labelStyle)
        createCell(row, 1, value, valueStyle)
    }

    private fun addSummaryRow(sheet: Sheet, rowIndex: Int, label: String, value: Double, style: CellStyle) {
        val row = sheet.createRow(rowIndex)
        createCell(row, 0, label, style)
        createCell(row, 1, value, style)
    }

    private fun createCell(row: Row, column: Int, value: Any?, style: CellStyle) {
        val cell = row.createCell(column)
        cell.cellStyle = style
        when (value) {
            String -> cell.setCellValue(value)
            Long -> cell.setCellValue(value.toDouble())
            Int -> cell.setCellValue(value.toDouble())
            Double -> cell.setCellValue(value)
            Float -> cell.setCellValue(value.toDouble())
            BigDecimal -> cell.setCellValue(value.toPlainString())
            else -> cell.setCellValue(value.toString())
        }
    }

    private fun autoSizeColumns(sheet: Sheet, columnCount: Int) {
        for (i in 0 until columnCount) {
            sheet.autoSizeColumn(i)
            // Set max width to prevent extremely wide columns
            if (sheet.getColumnWidth(i) > 15000) {
                sheet.setColumnWidth(i, 15000)
            }
        }
    }

    private fun createHeaderStyle(workbook: Workbook): CellStyle {
        val style = workbook.createCellStyle()
        val font = workbook.createFont()
        font.isBold = true
        font.color = IndexedColors.WHITE.index
        style.font = font
        style.fillForegroundColor = IndexedColors.DARK_BLUE.index
        style.fillPattern = FillPatternType.SOLID_FOREGROUND
        style.borderBottom = BorderStyle.THIN
        style.borderTop = BorderStyle.THIN
        style.borderLeft = BorderStyle.THIN
        style.borderRight = BorderStyle.THIN
        style.alignment = HorizontalAlignment.CENTER
        style.verticalAlignment = VerticalAlignment.CENTER
        return style
    }

    private fun createDataStyle(workbook: Workbook): CellStyle {
        val style = workbook.createCellStyle()
        style.borderBottom = BorderStyle.THIN
        style.borderTop = BorderStyle.THIN
        style.borderLeft = BorderStyle.THIN
        style.borderRight = BorderStyle.THIN
        style.verticalAlignment = VerticalAlignment.CENTER
        style.wrapText = true
        return style
    }

    private fun createCurrencyStyle(workbook: Workbook): CellStyle {
        val style = createDataStyle(workbook)
        val format = workbook.createDataFormat()
        style.dataFormat = format.getFormat("#,##0.00")
        style.alignment = HorizontalAlignment.RIGHT
        return style
    }

    private fun createDateStyle(workbook: Workbook): CellStyle {
        val style = createDataStyle(workbook)
        val format = workbook.createDataFormat()
        style.dataFormat = format.getFormat("DD.MM.YYYY HH:MM")
        style.alignment = HorizontalAlignment.CENTER
        return style
    }

    private fun createInfoStyle(workbook: Workbook): CellStyle {
        val style = workbook.createCellStyle()
        val font = workbook.createFont()
        font.isBold = true
        style.font = font
        style.borderBottom = BorderStyle.THIN
        style.borderTop = BorderStyle.THIN
        style.borderLeft = BorderStyle.THIN
        style.borderRight = BorderStyle.THIN
        style.verticalAlignment = VerticalAlignment.CENTER
        return style
    }

    private fun getCellStringValue(cell: Cell?): String? {
        return cell?.let {
            when (it.cellType) {
                CellType.STRING -> it.stringCellValue
                CellType.NUMERIC -> if (DateUtil.isCellDateFormatted(it)) {
                    it.dateCellValue?.let { dateFormat.format(it) }
                } else {
                    it.numericCellValue.toString()
                }
                CellType.BOOLEAN -> it.booleanCellValue.toString()
                CellType.FORMULA -> it.stringCellValue
                else -> null
            }
        }
    }

    private fun saveWorkbook(workbook: XSSFWorkbook, fileName: String): Uri? {
        try {
            val downloadsDir = context.getExternalFilesDir(android.os.Environment.DIRECTORY_DOWNLOADS)
                ?: context.filesDir
            val file = File(downloadsDir, fileName)

            FileOutputStream(file).use { outputStream ->
                workbook.write(outputStream)
            }
            workbook.close()

            return Uri.fromFile(file)
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun getTimestamp(): String {
        return SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(java.util.Date())
    }

    companion object {
        fun createInstance(context: Context): ExcelManager {
            return ExcelManager(context)
        }
    }
}