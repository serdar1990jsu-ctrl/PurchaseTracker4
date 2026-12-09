package com.purchasetracker.presentation.ui.purchase

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import com.purchasetracker.data.entity.PurchaseItem
import com.purchasetracker.presentation.ui.components.CurrencyAmount
import com.purchasetracker.presentation.ui.theme.PurchaseTrackerTheme
import com.purchasetracker.util.currency.CurrencyFormatter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PurchaseScreen(
    viewModel: PurchaseViewModel,
    onNavigateBack: () -> Unit
) {
    val selectedStoreId by viewModel.selectedStoreId.collectAsStateWithLifecycle()
    val receiptNumber by viewModel.receiptNumber.collectAsStateWithLifecycle()
    val transactionDate by viewModel.transactionDate.collectAsStateWithLifecycle()
    val currency by viewModel.currency.collectAsStateWithLifecycle()
    val exchangeRate by viewModel.exchangeRate.collectAsStateWithLifecycle()
    val description by viewModel.description.collectAsStateWithLifecycle()
    val items by viewModel.items.collectAsStateWithLifecycle()
    val grandTotal by viewModel.grandTotal.collectAsStateWithLifecycle()
    val tmtEquivalent by viewModel.tmtEquivalent.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var showStorePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showAddItemDialog by remember { mutableStateOf(false) }
    var editingItemIndex by remember { mutableStateOf<Int?>(null) }
    var newItemName by remember { mutableStateOf("") }
    var newItemQuantity by remember { mutableStateOf("") }
    var newItemUnit by remember { mutableStateOf("Adet") }
    var newItemUnitPrice by remember { mutableStateOf("") }

    val units = listOf("Adet", "Metre", "Kg", "Ton", "Kutu", "Paket", "Rulo")

    PurchaseTrackerTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(stringResource(com.purchasetracker.R.string.new_purchase), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )

            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
                ) {
                    // Store Selection
                    item {
                        FormField(
                            label = stringResource(com.purchasetracker.R.string.select_store),
                            value = selectedStoreId?.toString() ?: "Mağaza seçin",
                            onClick = { showStorePicker = true },
                            icon = Icons.Default.Store
                        )
                    }

                    // Receipt Number
                    item {
                        FormField(
                            label = stringResource(com.purchasetracker.R.string.receipt_number),
                            value = receiptNumber,
                            onValueChange = { viewModel.setReceiptNumber(it) },
                            placeholder = "Fiş no girin",
                            icon = Icons.Default.Edit
                        )
                    }

                    // Date
                    item {
                        FormField(
                            label = stringResource(com.purchasetracker.R.string.transaction_date),
                            value = formatDate(transactionDate),
                            onClick = { showDatePicker = true },
                            icon = Icons.Default.Edit
                        )
                    }

                    // Currency & Exchange Rate
                    item {
                        CurrencyAndRateFields(
                            currency = currency,
                            onCurrencyChange = { viewModel.setCurrency(it) },
                            exchangeRate = exchangeRate,
                            onExchangeRateChange = { viewModel.setExchangeRate(it) }
                        )
                    }

                    // Description
                    item {
                        FormField(
                            label = stringResource(com.purchasetracker.R.string.description),
                            value = description,
                            onValueChange = { viewModel.setDescription(it) },
                            placeholder = "Açıklama (isteğe bağlı)",
                            icon = Icons.Default.Edit,
                            multiline = true
                        )
                    }

                    // Items List
                    item {
                        SectionHeader(title = stringResource(com.purchasetracker.R.string.add_item))
                    }

                    item {
                        ItemsList(
                            items = items,
                            onAddItem = { showAddItemDialog = true },
                            onEditItem = { index, item ->
                                editingItemIndex = index
                                newItemName = item.materialName
                                newItemQuantity = item.getQuantity().toPlainString()
                                newItemUnit = item.unit
                                newItemUnitPrice = item.getUnitPrice().toPlainString()
                                showAddItemDialog = true
                            },
                            onDeleteItem = { index -> viewModel.removeItem(index) },
                            onMoveItem = { from, to -> viewModel.moveItem(from, to) }
                        )
                    }

                    // Totals
                    item {
                        TotalsSection(
                            grandTotal = grandTotal,
                            tmtEquivalent = tmtEquivalent,
                            currency = currency
                        )
                    }

                    // Receipt Photos
                    item {
                        ReceiptPhotosSection()
                    }
                }
            }

            // Save Button
            androidx.compose.material3.Button(
                onClick = { viewModel.savePurchase() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                enabled = !isLoading && selectedStoreId != null && receiptNumber.isNotBlank() && items.isNotEmpty(),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                if (isLoading) {
                    androidx.compose.material3.CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(24.dp))
                } else {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(8.dp))
                        Text(stringResource(com.purchasetracker.R.string.save_purchase), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun FormField(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null,
    onValueChange: ((String) -> Unit)? = null,
    placeholder: String = "",
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    multiline: Boolean = false
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Medium)
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(4.dp))
            if (onValueChange != null) {
                TextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = { Text(placeholder) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = !multiline,
                    maxLines = if (multiline) 3 else 1,
                    colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(value.ifEmpty { placeholder }, color = if (value.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                    icon?.let { Icon(it, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                }.also { onClick?.let { Modifier.fillMaxSize().clickable { it() } } }
            }
        }
    }
}

@Composable
fun CurrencyAndRateFields(
    currency: String,
    onCurrencyChange: (String) -> Unit,
    exchangeRate: String,
    onExchangeRateChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Currency Dropdown
                androidx.compose.material3.MenuAnchor { anchor ->
                    androidx.compose.material3.DropdownMenuButton(
                        modifier = Modifier.weight(1f, fill = true),
                        onClick = { anchor.open() }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(currency, fontWeight = FontWeight.Medium)
                            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = anchor.isOpen,
                        onDismissRequest = { anchor.close() }
                    ) {
                        listOf("TMT", "USD").forEach { curr ->
                            androidx.compose.material3.DropdownMenuItem(
                                onClick = { onCurrencyChange(curr); anchor.close() },
                                text = { Text(curr) }
                            )
                        }
                    }
                }

                // Exchange Rate
                TextField(
                    value = exchangeRate,
                    onValueChange = onExchangeRateChange,
                    label = { Text("Kur (1 $ = ? TMT)") },
                    modifier = Modifier.weight(1f, fill = true),
                    singleLine = true,
                    keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                    )
                )
            }
        }
    }
}

@Composable
fun ItemsList(
    items: List<PurchaseItem>,
    onAddItem: () -> Unit,
    onEditItem: (Int, PurchaseItem) -> Unit,
    onDeleteItem: (Int) -> Unit,
    onMoveItem: (Int, Int) -> Unit
) {
    if (items.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(48.dp))
                Text("Henüz malzeme eklenmedi", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onAddItem) {
                    Text(stringResource(com.purchasetracker.R.string.add_item))
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items) { item ->
                ItemCard(
                    item = item,
                    index = items.indexOf(item),
                    onEdit = { onEditItem(items.indexOf(item), item) },
                    onDelete = { onDeleteItem(items.indexOf(item)) },
                    onMoveUp = { if (items.indexOf(item) > 0) onMoveItem(items.indexOf(item), items.indexOf(item) - 1) },
                    onMoveDown = { if (items.indexOf(item) < items.size - 1) onMoveItem(items.indexOf(item), items.indexOf(item) + 1) }
                )
            }
        }
    }
}

@Composable
fun ItemCard(
    item: PurchaseItem,
    index: Int,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("${index + 1}. ${item.materialName}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row {
                    IconButton(onClick = onMoveUp, enabled = index > 0) { Icon(Icons.Default.ArrowBack, contentDescription = "Yukarı") }
                    IconButton(onClick = onMoveDown, enabled = index < 100) { Icon(Icons.Default.ArrowBack, contentDescription = "Aşağı") { androidx.compose.ui.graphics.vector.ImageVector.Builder } }
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Düzenle") }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.error) }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FormField(
                    label = "Miktar",
                    value = item.getQuantity().toPlainString(),
                    onValueChange = null,
                    placeholder = "Miktar"
                )
                FormField(
                    label = "Birim",
                    value = item.unit,
                    onValueChange = null,
                    placeholder = "Birim"
                )
                FormField(
                    label = "Birim Fiyat",
                    value = CurrencyFormatter.formatPlain(item.getUnitPrice()),
                    onValueChange = null,
                    placeholder = "Fiyat"
                )
                FormField(
                    label = "Toplam",
                    value = CurrencyFormatter.formatPlain(item.getTotalPrice()),
                    onValueChange = null,
                    placeholder = "Toplam"
                )
            }
        }
    }
}

@Composable
fun TotalsSection(
    grandTotal: androidx.compose.runtime.Triple<java.math.BigDecimal, String, java.math.BigDecimal>,
    tmtEquivalent: java.math.BigDecimal,
    currency: String
) {
    val (total, curr, rate) = grandTotal

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Genel Toplam", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(CurrencyFormatter.formatWithCurrency(total, curr), fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
            }

            if (curr == "USD") {
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("TMT Karşılığı (Kur: ${CurrencyFormatter.formatPlain(rate, false)})", fontSize = 14.sp)
                    Text(CurrencyFormatter.formatTmt(tmtEquivalent), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.success)
                }
            }
        }
    }
}

@Composable
fun ReceiptPhotosSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(com.purchasetracker.R.string.receipt_photos), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Row {
                    IconButton(onClick = { /* Take photo */ }) {
                        Icon(Icons.Default.CameraAlt, contentDescription = "Fotoğraf çek")
                    }
                    IconButton(onClick = { /* Choose from gallery */ }) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = "Galeriden seç")
                    }
                }
            }
            Text("Fiş fotoğrafları eklenecek", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(vertical = 8.dp))
}

private fun formatDate(date: java.time.LocalDateTime): String {
    return date.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", java.util.Locale.getDefault()))
}