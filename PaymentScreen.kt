package com.purchasetracker.presentation.ui.payment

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Save
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun PaymentScreen(
    viewModel: PaymentViewModel,
    onNavigateBack: () -> Unit
) {
    val selectedStoreId by viewModel.selectedStoreId.collectAsStateWithLifecycle()
    val paymentDate by viewModel.paymentDate.collectAsStateWithLifecycle()
    val amountPaid by viewModel.amountPaid.collectAsStateWithLifecycle()
    val paymentCurrency by viewModel.paymentCurrency.collectAsStateWithLifecycle()
    val debtCurrency by viewModel.debtCurrency.collectAsStateWithLifecycle()
    val exchangeRate by viewModel.exchangeRate.collectAsStateWithLifecycle()
    val description by viewModel.description.collectAsStateWithLifecycle()
    val debtCovered by viewModel.debtCovered.collectAsStateWithLifecycle()
    val tmtEquivalent by viewModel.tmtEquivalent.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var showStorePicker by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    PurchaseTrackerTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(stringResource(com.purchasetracker.R.string.new_payment), fontWeight = FontWeight.Bold) },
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

                    // Payment Date
                    item {
                        FormField(
                            label = stringResource(com.purchasetracker.R.string.payment_date),
                            value = formatDate(paymentDate),
                            onClick = { showDatePicker = true },
                            icon = Icons.Default.Edit
                        )
                    }

                    // Amount & Currencies
                    item {
                        AmountAndCurrencyFields(
                            amountPaid = amountPaid,
                            onAmountChange = { viewModel.setAmountPaid(it) },
                            paymentCurrency = paymentCurrency,
                            onPaymentCurrencyChange = { viewModel.setPaymentCurrency(it) },
                            debtCurrency = debtCurrency,
                            onDebtCurrencyChange = { viewModel.setDebtCurrency(it) },
                            exchangeRate = exchangeRate,
                            onExchangeRateChange = { viewModel.setExchangeRate(it) }
                        )
                    }

                    // Calculated Values
                    item {
                        CalculatedValuesSection(
                            debtCovered = debtCovered,
                            debtCurrency = debtCurrency,
                            tmtEquivalent = tmtEquivalent,
                            paymentCurrency = paymentCurrency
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
                }
            }

            // Save Button
            androidx.compose.material3.Button(
                onClick = { viewModel.savePayment() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                enabled = !isLoading && selectedStoreId != null && amountPaid.toBigDecimalOrNull() != null && (amountPaid.toBigDecimalOrNull() ?: java.math.BigDecimal.ZERO) > java.math.BigDecimal.ZERO,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.success,
                    contentColor = MaterialTheme.colorScheme.onSuccess,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                if (isLoading) {
                    androidx.compose.material3.CircularProgressIndicator(color = MaterialTheme.colorScheme.onSuccess, modifier = Modifier.size(24.dp))
                } else {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(8.dp))
                        Text(stringResource(com.purchasetracker.R.string.save_payment), fontWeight = FontWeight.Bold, fontSize = 16.sp)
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
                    keyboardOptions = if (!multiline) androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number) else androidx.compose.ui.text.input.KeyboardOptions.Default,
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
fun AmountAndCurrencyFields(
    amountPaid: String,
    onAmountChange: (String) -> Unit,
    paymentCurrency: String,
    onPaymentCurrencyChange: (String) -> Unit,
    debtCurrency: String,
    onDebtCurrencyChange: (String) -> Unit,
    exchangeRate: String,
    onExchangeRateChange: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Amount
            TextField(
                value = amountPaid,
                onValueChange = onAmountChange,
                label = { Text(stringResource(com.purchasetracker.R.string.payment_amount)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )

            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

            // Currencies Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Payment Currency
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
                            Text("Ödeme: $paymentCurrency", fontWeight = FontWeight.Medium)
                            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = anchor.isOpen,
                        onDismissRequest = { anchor.close() }
                    ) {
                        listOf("TMT", "USD").forEach { curr ->
                            androidx.compose.material3.DropdownMenuItem(
                                onClick = { onPaymentCurrencyChange(curr); anchor.close() },
                                text = { Text(curr) }
                            )
                        }
                    }
                }

                // Debt Currency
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
                            Text("Borç: $debtCurrency", fontWeight = FontWeight.Medium)
                            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = anchor.isOpen,
                        onDismissRequest = { anchor.close() }
                    ) {
                        listOf("TMT", "USD").forEach { curr ->
                            androidx.compose.material3.DropdownMenuItem(
                                onClick = { onDebtCurrencyChange(curr); anchor.close() },
                                text = { Text(curr) }
                            )
                        }
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

            // Exchange Rate
            TextField(
                value = exchangeRate,
                onValueChange = onExchangeRateChange,
                label = { Text("Kur (1 $ = ? TMT)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            )
        }
    }
}

@Composable
fun CalculatedValuesSection(
    debtCovered: java.math.BigDecimal,
    debtCurrency: String,
    tmtEquivalent: java.math.BigDecimal,
    paymentCurrency: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.successContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(com.purchasetracker.R.string.payment_calculated, "", ""), fontWeight = FontWeight.Bold, fontSize = 14.sp)
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Debt Covered
                Column(
                    modifier = Modifier.weight(1f, fill = true)
                ) {
                    Text("Kapatılacak Borç", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(CurrencyFormatter.formatWithCurrency(debtCovered, debtCurrency), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.success)
                }

                // TMT Equivalent
                Column(
                    modifier = Modifier.weight(1f, fill = true)
                ) {
                    Text("TMT Karşılığı", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(CurrencyFormatter.formatTmt(tmtEquivalent), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

private fun formatDate(date: java.time.LocalDateTime): String {
    return date.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", java.util.Locale.getDefault()))
}

private fun String.toBigDecimalOrNull(): java.math.BigDecimal? {
    return try {
        java.math.BigDecimal(this)
    } catch (e: Exception) {
        null
    }
}