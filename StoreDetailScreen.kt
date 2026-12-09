package com.purchasetracker.presentation.ui.store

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
import com.purchasetracker.domain.usecase.StoreStatement
import com.purchasetracker.presentation.ui.components.CurrencyAmount
import com.purchasetracker.presentation.ui.components.StatCard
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
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Warning
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StoreDetailScreen(
    storeId: Long,
    viewModel: ReportViewModel,
    onNavigateBack: () -> Unit
) {
    val statement by viewModel.statement.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    // Generate statement on first load
    androidx.compose.runtime.LaunchedEffect(storeId) {
        if (statement == null && !isLoading) {
            viewModel.generateStatement(
                store = com.purchasetracker.data.entity.Store(id = storeId, name = "", phone = "", address = "", description = ""),
                fromDate = null,
                toDate = null
            )
        }
    }

    PurchaseTrackerTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { 
                    if (statement != null) {
                        Text(statement.store.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
                    } else {
                        Text("Mağaza Detayı", fontWeight = FontWeight.Bold)
                    }
                },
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
                    if (statement != null) {
                        IconButton(onClick = { /* Export store report */ }) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = "Rapor")
                        }
                    }
                }
            )

            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                if (isLoading) {
                    LoadingIndicator()
                } else if (statement != null) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
                    ) {
                        // Balance Summary
                        item {
                            StoreBalanceSummary(statement = statement!!)
                        }

                        // Action Buttons
                        item {
                            StoreActionButtons(
                                onNewPurchase = { /* Navigate to purchase with storeId */ },
                                onNewPayment = { /* Navigate to payment with storeId */ }
                            )
                        }

                        // Transactions
                        if (statement.entries.isNotEmpty()) {
                            item {
                                TransactionsList(entries = statement.entries)
                            }
                        } else {
                            item {
                                EmptyTransactions()
                            }
                        }
                    }
                } else {
                    ErrorState(error = error ?: "Mağaza verileri yüklenemedi")
                }
            }
        }
    }
}

@Composable
fun StoreBalanceSummary(statement: StoreStatement) {
    val tmtOverpayment = if (statement.hasOverpaymentTmt) statement.overpaymentTmt else java.math.BigDecimal.ZERO
    val usdOverpayment = if (statement.hasOverpaymentUsd) statement.overpaymentUsd else java.math.BigDecimal.ZERO

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Summary Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = stringResource(com.purchasetracker.R.string.total_purchases),
                value = "${CurrencyFormatter.formatTmt(statement.tmtPurchases)} / ${CurrencyFormatter.formatUsd(statement.usdPurchases)}",
                icon = Icons.Default.ShoppingCart,
                iconColor = MaterialTheme.colorScheme.primary
            )
            StatCard(
                title = stringResource(com.purchasetracker.R.string.total_payments),
                value = "${CurrencyFormatter.formatTmt(statement.tmtPayments)} / ${CurrencyFormatter.formatUsd(statement.usdPayments)}",
                icon = Icons.Default.Payments,
                iconColor = MaterialTheme.colorScheme.success
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = stringResource(com.purchasetracker.R.string.remaining_tmt_debt),
                value = if (statement.hasOverpaymentTmt) "Alacak: ${CurrencyFormatter.formatTmt(tmtOverpayment)}" else CurrencyFormatter.formatTmt(statement.tmtBalance),
                icon = Icons.Default.Warning,
                iconColor = if (statement.hasOverpaymentTmt) MaterialTheme.colorScheme.success else MaterialTheme.colorScheme.error,
                isDebt = !statement.hasOverpaymentTmt && statement.tmtBalance > java.math.BigDecimal.ZERO
            )
            StatCard(
                title = stringResource(com.purchasetracker.R.string.remaining_usd_debt),
                value = if (statement.hasOverpaymentUsd) "Alacak: ${CurrencyFormatter.formatUsd(usdOverpayment)}" else CurrencyFormatter.formatUsd(statement.usdBalance),
                icon = Icons.Default.Warning,
                iconColor = if (statement.hasOverpaymentUsd) MaterialTheme.colorScheme.success else MaterialTheme.colorScheme.error,
                isDebt = !statement.hasOverpaymentUsd && statement.usdBalance > java.math.BigDecimal.ZERO
            )
        }

        // Counts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                title = stringResource(com.purchasetracker.R.string.total_purchase_count),
                value = statement.purchaseCount.toString(),
                icon = Icons.Default.ShoppingCart,
                iconColor = MaterialTheme.colorScheme.primary
            )
            StatCard(
                title = stringResource(com.purchasetracker.R.string.total_payment_count),
                value = statement.paymentCount.toString(),
                icon = Icons.Default.Payments,
                iconColor = MaterialTheme.colorScheme.success
            )
        }
    }
}

@Composable
fun StoreActionButtons(
    onNewPurchase: () -> Unit,
    onNewPayment: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = onNewPurchase,
                modifier = Modifier.weight(1f, fill = true).height(48.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(8.dp))
                    Text(stringResource(com.purchasetracker.R.string.quick_add_purchase), fontWeight = FontWeight.Medium)
                }
            }
            Button(
                onClick = onNewPayment,
                modifier = Modifier.weight(1f, fill = true).height(48.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.successContainer,
                    contentColor = MaterialTheme.colorScheme.onSuccessContainer
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Payments, contentDescription = null, tint = MaterialTheme.colorScheme.success)
                    androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.width(8.dp))
                    Text(stringResource(com.purchasetracker.R.string.quick_add_payment), fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}

@Composable
fun TransactionsList(entries: List<com.purchasetracker.domain.usecase.StatementEntry>) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(entries) { entry ->
            TransactionCard(entry = entry)
        }
    }
}

@Composable
fun TransactionCard(entry: com.purchasetracker.domain.usecase.StatementEntry) {
    val isPurchase = entry.type == "ALIŞVERİŞ"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(entry.description, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                    Text(formatDate(entry.date), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (isPurchase) "+ ${CurrencyFormatter.formatWithCurrency(entry.amount, entry.currency)}" else "- ${CurrencyFormatter.formatWithCurrency(entry.amount, entry.currency)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isPurchase) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.success
                    )
                    Text("TMT: ${CurrencyFormatter.formatTmt(entry.tmtEquivalent)}", fontSize = 10.sp, color = MaterialTheme.colorScheme.primary)
                }
            }

            if (entry.debtCurrency != null) {
                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Borç Para Birimi: ${entry.debtCurrency} - Kapatılan: ${CurrencyFormatter.formatWithCurrency(entry.debtCovered!!, entry.debtCurrency!!)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Kur: ${CurrencyFormatter.formatPlain(entry.exchangeRate, false)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun EmptyTransactions() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f), modifier = Modifier.size(64.dp))
            Text("Henüz işlem yok", fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Bu mağaza için alışveriş veya ödeme kaydı bulunmuyor", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }
    }
}

@Composable
fun ErrorState(error: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(64.dp))
            Text("Hata", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            Text(error, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Button(onClick = { /* Retry */ }) {
                Text("Tekrar Dene")
            }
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

private fun formatDate(date: java.time.LocalDateTime): String {
    return date.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", java.util.Locale.getDefault()))
}