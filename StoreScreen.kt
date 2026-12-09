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
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import com.purchasetracker.presentation.ui.components.CurrencyAmount
import com.purchasetracker.presentation.ui.components.DebtStoreCard
import com.purchasetracker.presentation.ui.components.EmptyState
import com.purchasetracker.presentation.ui.components.StatCard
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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Store
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun StoreScreen(
    viewModel: StoreViewModel,
    onNavigateToDetail: (Long) -> Unit,
    onNavigateToNewPurchase: () -> Unit,
    onNavigateToPayment: () -> Unit
) {
    val stores by viewModel.stores.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }

    PurchaseTrackerTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(stringResource(com.purchasetracker.R.string.nav_stores), fontWeight = FontWeight.Bold) },
                colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.loadStores() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Yenile")
                    }
                }
            )

            Box(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 100.dp)
                ) {
                    // Search Bar
                    item {
                        SearchBar(
                            query = searchQuery,
                            onQueryChange = { newQuery ->
                                searchQuery = newQuery
                                viewModel.searchStores(newQuery)
                            }
                        )
                    }

                    // Summary Stats
                    item {
                        StoreSummaryStats(stores = stores)
                    }

                    // Stores List
                    item {
                        if (isLoading) {
                            LoadingIndicator()
                        } else if (stores.isEmpty()) {
                            EmptyState(
                                title = "Henüz mağaza yok",
                                subtitle = "İlk mağazayı ekleyerek başlayın",
                                buttonText = stringResource(com.purchasetracker.R.string.add_store),
                                icon = Icons.Default.Store,
                                onButtonClick = { showAddStoreDialog() }
                            )
                        } else {
                            StoresList(
                                stores = stores,
                                onStoreClick = onNavigateToDetail
                            )
                        }
                    }
                }
            }

            // Floating Action Button
            androidx.compose.material3.FloatingActionButton(
                onClick = { showAddStoreDialog() },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Mağaza Ekle")
            }
        }
    }
}

@Composable
fun StoreSummaryStats(stores: List<com.purchasetracker.data.repository.StoreWithBalances>) {
    val totalStores = stores.size
    val totalTmtDebt = stores.sumOf { it.remainingTmtDebt }
    val totalUsdDebt = stores.sumOf { it.remainingUsdDebt }
    val storesWithDebt = stores.count { it.hasDebt }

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
            title = stringResource(com.purchasetracker.R.string.stores_with_debt),
            value = storesWithDebt.toString(),
            icon = Icons.Default.Warning,
            iconColor = MaterialTheme.colorScheme.error
        )
        StatCard(
            title = stringResource(com.purchasetracker.R.string.total_tmt_debt),
            value = CurrencyFormatter.formatTmt(java.math.BigDecimal.valueOf(totalTmtDebt)),
            icon = Icons.Default.Warning,
            iconColor = MaterialTheme.colorScheme.error,
            isDebt = true
        )
        StatCard(
            title = stringResource(com.purchasetracker.R.string.total_usd_debt),
            value = CurrencyFormatter.formatUsd(java.math.BigDecimal.valueOf(totalUsdDebt)),
            icon = Icons.Default.Warning,
            iconColor = MaterialTheme.colorScheme.error,
            isDebt = true
        )
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        label = { Text(stringResource(com.purchasetracker.R.string.search_materials)) },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Ara") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
        )
    )
}

@Composable
fun StoresList(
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
fun LoadingIndicator() {
    Box(
        modifier = Modifier.fillMaxWidth().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.material3.CircularProgressIndicator()
    }
}

@Composable
fun showAddStoreDialog() {
    // This would be implemented with a Dialog composable in the parent
    // For now, placeholder
}