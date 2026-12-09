package com.purchasetracker.presentation.ui.home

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
import com.purchasetracker.presentation.ui.components.CurrencyAmount
import com.purchasetracker.presentation.ui.components.DebtStoreCard
import com.purchasetracker.presentation.ui.components.EmptyState
import com.purchasetracker.presentation.ui.components.RecentTransactionItem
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Store
import androidx.compose.material.icons.filled.Warning
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToStores: () -> Unit,
    onNavigateToNewPurchase: () -> Unit,
    onNavigateToPayments: () -> Unit,
    onNavigateToStoreDetail: (Long) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PurchaseTrackerTheme {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top App Bar
            TopAppBar(
                title = { Text(stringResource(com.purchasetracker.R.string.app_name), fontWeight = FontWeight.Bold) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Yenile")
                    }
                }
            )

            // Content
            androidx.compose.foundation.layout.Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
                ) {
                    // Summary Stats
                    item {
                        SummaryStatsSection(
                            totalStores = uiState.totalStores,
                            totalTmtDebt = uiState.totalTmtDebt,
                            totalUsdDebt = uiState.totalUsdDebt
                        )
                    }

                    // Quick Actions
                    item {
                        QuickActionsSection(
                            onNewPurchase = onNavigateToNewPurchase,
                            onNewPayment = onNavigateToPayments,
                            onViewStores = onNavigateToStores
                        )
                    }

                    // Stores with Debt
                    if (uiState.storesWithDebt.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = stringResource(com.purchasetracker.R.string.stores_with_debt),
                                actionText = stringResource(com.purchasetracker.R.string.nav_stores),
                                onActionClick = onNavigateToStores
                            )
                        }
                        item {
                            StoresWithDebtList(
                                stores = uiState.storesWithDebt,
                                onStoreClick = onNavigateToStoreDetail
                            )
                        }
                    }

                    // Recent Purchases
                    if (uiState.recentPurchases.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = stringResource(com.purchasetracker.R.string.recent_purchases),
                                actionText = stringResource(com.purchasetracker.R.string.nav_new_purchase),
                                onActionClick = onNavigateToNewPurchase
                            )
                        }
                        item {
                            RecentTransactionsList(
                                title = stringResource(com.purchasetracker.R.string.recent_purchases),
                                transactions = uiState.recentPurchases.map { purchase ->
                                    RecentTransactionItem.Data(
                                        id = purchase.id!!,
                                        title = purchase.receiptNumber,
                                        subtitle = "${purchase.getTotalAmount().toPlainString()} ${purchase.currency}",
                                        amount = purchase.getTotalAmount(),
                                        currency = purchase.currency,
                                        date = purchase.transactionDate,
                                        type = "ALIŞVERİŞ",
                                        tmtEquivalent = purchase.getTmtEquivalent()
                                    )
                                },
                                onItemClick = { _ -> }
                            )
                        }
                    }

                    // Recent Payments
                    if (uiState.recentPayments.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = stringResource(com.purchasetracker.R.string.recent_payments),
                                actionText = stringResource(com.purchasetracker.R.string.nav_payments),
                                onActionClick = onNavigateToPayments
                            )
                        }
                        item {
                            RecentTransactionsList(
                                title = stringResource(com.purchasetracker.R.string.recent_payments),
                                transactions = uiState.recentPayments.map { payment ->
                                    RecentTransactionItem.Data(
                                        id = payment.id!!,
                                        title = "Ödeme: ${payment.description}",
                                        subtitle = "${payment.getAmountPaid().toPlainString()} ${payment.paymentCurrency} → ${payment.debtCurrency}",
                                        amount = payment.getAmountPaid(),
                                        currency = payment.paymentCurrency,
                                        date = payment.paymentDate,
                                        type = "ÖDEME",
                                        tmtEquivalent = payment.getTmtEquivalent()
                                    )
                                },
                                onItemClick = { _ -> }
                            )
                        }
                    }

                    // Empty State
                    if (uiState.totalStores == 0) {
                        item {
                            EmptyState(
                                title = stringResource(com.purchasetracker.R.string.empty_state_add_first_store),
                                subtitle = "İlk mağazayı ekleyerek başlayın",
                                buttonText = stringResource(com.purchasetracker.R.string.nav_stores),
                                icon = Icons.Default.Store,
                                onButtonClick = onNavigateToStores
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryStatsSection(
    totalStores: Int,
    totalTmtDebt: java.math.BigDecimal,
    totalUsdDebt: java.math.BigDecimal
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatCard(
            title = stringResource(com.purchasetracker.R.string.total_stores),
            value = totalStores.toString(),
            icon = Icons.Default.Store,
            iconColor = MaterialTheme.colorScheme.primary
        )
        StatCard(
            title = stringResource(com.purchasetracker.R.string.total_tmt_debt),
            value = CurrencyFormatter.formatTmt(totalTmtDebt),
            icon = Icons.Default.Warning,
            iconColor = MaterialTheme.colorScheme.error,
            isDebt = true
        )
        StatCard(
            title = stringResource(com.purchasetracker.R.string.total_usd_debt),
            value = CurrencyFormatter.formatUsd(totalUsdDebt),
            icon = Icons.Default.Warning,
            iconColor = MaterialTheme.colorScheme.error,
            isDebt = true
        )
    }
}

@Composable
fun QuickActionsSection(
    onNewPurchase: () -> Unit,
    onNewPayment: () -> Unit,
    onViewStores: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Hızlı İşlemler",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionButton(
                    text = stringResource(com.purchasetracker.R.string.quick_add_purchase),
                    icon = Icons.Default.ShoppingCart,
                    onClick = onNewPurchase
                )
                ActionButton(
                    text = stringResource(com.purchasetracker.R.string.quick_add_payment),
                    icon = Icons.Default.Payments,
                    onClick = onNewPayment
                )
                ActionButton(
                    text = stringResource(com.purchasetracker.R.string.nav_stores),
                    icon = Icons.Default.Store,
                    onClick = onViewStores
                )
            }
        }
    }
}

@Composable
fun ActionButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.weight(1f, fill = true).height(56.dp),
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
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
            Text(text, fontWeight = FontWeight.Medium, maxLines = 1, overflow = androidx.compose.ui.text.TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String,
    onActionClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(
            text = actionText,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        ) { onActionClick() }
    }
}

@Composable
fun StoresWithDebtList(
    stores: List<com.purchasetracker.data.repository.StoreWithBalances>,
    onStoreClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(stores) { store ->
            DebtStoreCard(
                store = store,
                onClick = { onStoreClick(store.store.id!!) }
            )
        }
    }
}

@Composable
fun RecentTransactionsList(
    title: String,
    transactions: List<RecentTransactionItem.Data>,
    onItemClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(transactions) { transaction ->
            RecentTransactionItem(
                data = transaction,
                onClick = { onItemClick(transaction.id) }
            )
        }
    }
}