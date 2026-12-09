package com.purchasetracker.presentation.ui.report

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
import androidx.compose.material3.TopAppBar
import com.purchasetracker.domain.usecase.GlobalSummary
import com.purchasetracker.domain.usecase.StoreStatement
import com.purchasetracker.presentation.ui.components.CurrencyAmount
import com.purchasetracker.presentation.ui.theme.PurchaseTrackerTheme
import com.purchasetracker.util.currency.CurrencyFormatter
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.material.icons.filedownload
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Refresh
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ReportScreen(
    viewModel: ReportViewModel,
    onNavigateBack: () -> Unit
) {
    val statement by viewModel.statement.collectAsStateWithLifecycle()
    val globalSummary by viewModel.globalSummary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var selectedStore by remember { mutableStateOf<com.purchasetracker.data.entity.Store?>(null) }
    var showStorePicker by remember { mutableStateOf(false) }
    var fromDate by remember { mutableStateOf<java.time.LocalDateTime?>(null) }
    var toDate by remember { mutableStateOf<java.time.LocalDateTime?>(null) }

    PurchaseTrackerTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(stringResource(com.purchasetracker.R.string.store_account_statement), fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.loadGlobalSummary() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Yenile")
                    }
                    if (statement != null) {
                        IconButton(onClick = { /* Export report */ }) {
                            Icon(Icons.Default.FileDownload, contentDescription = "Excel'e Aktar")
                        }
                    }
                }
            )

            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
                ) {
                    // Global Summary
                    item {
                        if (globalSummary != null) {
                            GlobalSummaryCard(summary = globalSummary)
                        }
                    }

                    // Store Selector
                    item {
                        StoreSelectorCard(
                            selectedStore = selectedStore,
                            onStoreClick = { showStorePicker = true },
                            fromDate = fromDate,
                            toDate = toDate,
                            onFromDateClick = { /* Show date picker */ },
                            onToDateClick = { /* Show date picker */ },
                            onGenerate = {
                                selectedStore?.let { store ->
                                    viewModel.generateStatement(store, fromDate, toDate)
                                }
                            }
                        )
                    }

                    // Statement
                    item {
                        if (isLoading) {
                            LoadingIndicator()
                        } else if (statement != null) {
                            StatementSection(statement = statement!!)
                        } else if (selectedStore != null) {
                            EmptyStatement()
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GlobalSummaryCard(summary: GlobalSummary) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(stringResource(com.purchasetracker.R.string.nav_reports), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStat(
                    title = stringResource(com.purchasetracker.R.string.total_stores),
                    value = summary.totalStores.toString(),
                    icon = Icons.Default.Store,
                    color = MaterialTheme.colorScheme.primary
                )
                SummaryStat(
                    title = stringResource(com.purchasetracker.R.string.stores_with_debt),
                    value = summary.storesWithDebt.toString(),
                    icon = Icons.Default.Warning,
                    color = MaterialTheme.colorScheme.error
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStat(
                    title = stringResource(com.purchasetracker.R.string.total_tmt_debt),
                    value = CurrencyFormatter.formatTmt(summary.totalTmtDebt),
                    icon = Icons.Default.Warning,
                    color = MaterialTheme.colorScheme.error
                )
                SummaryStat(
                    title = stringResource(com.purchasetracker.R.string.total_usd_debt),
                    value = CurrencyFormatter.formatUsd(summary.totalUsdDebt),
                    icon = Icons.Default.Warning,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun SummaryStat(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: androidx.compose.ui.graphics.Color
) {
    Column(
        modifier = Modifier.weight(1f, fill = true),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(4.dp))
        Text(value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        Text(title, fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f), textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 2)
    }
}

@Composable
fun StoreSelectorCard(
    selectedStore: com.purchasetracker.data.entity.Store?,
    onStoreClick: () -> Unit,
    fromDate: java.time.LocalDateTime?,
    toDate: java.time.LocalDateTime?,
    onFromDateClick: () -> Unit,
    onToDateClick: () -> Unit,
    onGenerate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Mağaza Seçin", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

            // Store selection
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedStore?.name ?: "Mağaza seçin",
                    fontWeight = FontWeight.Medium,
                    color = if (selectedStore != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }.also {
                Modifier.fillMaxSize().clickable { onStoreClick() }
            }

            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

            // Date range
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DateField(
                    label = "Başlangıç",
                    value = fromDate?.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) ?: "Seçilmedi",
                    onClick = onFromDateClick
                )
                DateField(
                    label = "Bitiş",
                    value = toDate?.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy")) ?: "Seçilmedi",
                    onClick = onToDateClick
                )
            }

            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

            Button(
                onClick = onGenerate,
                modifier = Modifier.fillMaxWidth(),
                enabled = selectedStore != null,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Text("Rapor Oluştur", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun DateField(
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.weight(1f, fill = true)
    ) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(value)
            Icon(Icons.Default.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }.also { Modifier.fillMaxSize().clickable { onClick() } }
    }
}

@Composable
fun StatementSection(statement: StoreStatement) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Balance Summary
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("${statement.store.name} - Hesap Ekstresi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BalanceCard(
                        title = stringResource(com.purchasetracker.R.string.tmt_balance),
                        balance = statement.tmtBalance,
                        overpayment = statement.overpaymentTmt,
                        isOverpayment = statement.hasOverpaymentTmt
                    )
                    BalanceCard(
                        title = stringResource(com.purchasetracker.R.string.usd_balance),
                        balance = statement.usdBalance,
                        overpayment = statement.overpaymentUsd,
                        isOverpayment = statement.hasOverpaymentUsd
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SummaryStat(
                        title = stringResource(com.purchasetracker.R.string.total_purchase_count),
                        value = statement.purchaseCount.toString(),
                        icon = Icons.Default.ShoppingCart,
                        color = MaterialTheme.colorScheme.primary
                    )
                    SummaryStat(
                        title = stringResource(com.purchasetracker.R.string.total_payment_count),
                        value = statement.paymentCount.toString(),
                        icon = Icons.Default.Payments,
                        color = MaterialTheme.colorScheme.success
                    )
                )
            }
        }

        // Transactions
        if (statement.entries.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("İşlem Geçmişi", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(statement.entries) { entry ->
                            TransactionCard(entry = entry)
                        }
                    }
                }
            }
        } else {
            EmptyStatement()
        }
    }
}

@Composable
fun BalanceCard(
    title: String,
    balance: java.math.BigDecimal,
    overpayment: java.math.BigDecimal,
    isOverpayment: Boolean
) {
    val displayValue = if (isOverpayment) "Alacak: ${CurrencyFormatter.formatWithCurrency(overpayment, if (title.contains("TMT")) "TMT" else "USD")}" else CurrencyFormatter.formatWithCurrency(balance, if (title.contains("TMT")) "TMT" else "USD")
    val color = if (isOverpayment) MaterialTheme.colorScheme.success else if (balance > java.math.BigDecimal.ZERO) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier.weight(1f, fill = true)
    ) {
        Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(displayValue, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
    }
}

@Composable
fun TransactionCard(entry: com.purchasetracker.domain.usecase.StatementEntry) {
    val isPurchase = entry.type == "ALIŞVERİŞ"

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(entry.description, fontWeight = FontWeight.Medium, fontSize = 13.sp, maxLines = 1)
                    Text(entry.date.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")), fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isPurchase) "+ ${CurrencyFormatter.formatWithCurrency(entry.amount, entry.currency)}" else "- ${CurrencyFormatter.formatWithCurrency(entry.amount, entry.currency)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isPurchase) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.success
                    )
                    Text("TMT: ${CurrencyFormatter.formatTmt(entry.tmtEquivalent)}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
            }

            if (entry.debtCurrency != null) {
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Borç: ${entry.debtCurrency} - Kapatılan: ${CurrencyFormatter.formatWithCurrency(entry.debtCovered!!, entry.debtCurrency!!)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Kur: ${CurrencyFormatter.formatPlain(entry.exchangeRate, false)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun EmptyStatement() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Default.FileDownload, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(64.dp))
            Text("Henüz rapor oluşturulmadı", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Mağaza seçip tarih aralığı belirleyerek rapor oluşturun", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.CircularProgressIndicator()
    }
}