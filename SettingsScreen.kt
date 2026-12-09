package com.purchasetracker.presentation.ui.settings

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
import com.purchasetracker.presentation.ui.theme.PurchaseTrackerTheme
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
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Info
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit
) {
    val defaultTmtRate by viewModel.defaultTmtRate.collectAsStateWithLifecycle()
    val theme by viewModel.theme.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()

    var rateInput by remember { mutableStateOf(defaultTmtRate.toPlainString()) }
    var selectedTheme by remember { mutableStateOf(theme) }

    PurchaseTrackerTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            TopAppBar(
                title = { Text(stringResource(com.purchasetracker.R.string.settings_title), fontWeight = FontWeight.Bold) },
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
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp)
                ) {
                    // Currency Settings
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(stringResource(com.purchasetracker.R.string.currency_settings), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(16.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    TextField(
                                        value = rateInput,
                                        onValueChange = { rateInput = it },
                                        label = { Text(stringResource(com.purchasetracker.R.string.default_tmt_rate)) },
                                        modifier = Modifier.weight(1f, fill = true),
                                        singleLine = true,
                                        keyboardOptions = androidx.compose.ui.text.input.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                                        colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                        )
                                    )
                                    Text("TMT / 1 USD", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

                                Button(
                                    onClick = {
                                        java.math.BigDecimal(rateInput).also { viewModel.saveDefaultTmtRate(it) }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !isLoading && rateInput.toBigDecimalOrNull() != null,
                                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                ) {
                                    Text(stringResource(com.purchasetracker.R.string.save), fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }

                    // Theme Settings
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(stringResource(com.purchasetracker.R.string.appearance), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(16.dp))

                                ThemeOption(
                                    title = stringResource(com.purchasetracker.R.string.theme_light),
                                    description = "Her zaman açık tema",
                                    icon = Icons.Default.Palette,
                                    isSelected = selectedTheme == "light",
                                    onClick = { selectedTheme = "light"; viewModel.saveTheme("light") }
                                )
                                ThemeOption(
                                    title = stringResource(com.purchasetracker.R.string.theme_dark),
                                    description = "Her zaman koyu tema",
                                    icon = Icons.Default.Palette,
                                    isSelected = selectedTheme == "dark",
                                    onClick = { selectedTheme = "dark"; viewModel.saveTheme("dark") }
                                )
                                ThemeOption(
                                    title = stringResource(com.purchasetracker.R.string.theme_system),
                                    description = "Sistem ayarını takip et",
                                    icon = Icons.Default.Palette,
                                    isSelected = selectedTheme == "system",
                                    onClick = { selectedTheme = "system"; viewModel.saveTheme("system") }
                                )
                            }
                        }
                    }

                    // About
                    item {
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
                                    Column {
                                        Text("Satın Alma Takip", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                        Text(stringResource(com.purchasetracker.R.string.version), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }

                                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(12.dp))

                                Text(stringResource(com.purchasetracker.R.string.developer), fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                                androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(16.dp))

                                Text("Bu uygulama inşaat sektöründe satın alma departmanı işlemleri için geliştirilmiştir.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    // Error
                    if (error != null) {
                        item {
                            ErrorCard(error = error!!)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThemeOption(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        elevation = if (isSelected) androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp) else androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(28.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(title, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                Text(description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (isSelected) {
                Icon(Icons.Default.Settings, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
            }
        }
    }
}

@Composable
fun ErrorCard(error: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(24.dp))
            Text(error, color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f))
            androidx.compose.material3.TextButton(onClick = { /* Dismiss */ }) {
                Text("Kapat")
            }
        }
    }
}

private fun String.toBigDecimalOrNull(): java.math.BigDecimal? {
    return try {
        java.math.BigDecimal(this)
    } catch (e: Exception) {
        null
    }
}