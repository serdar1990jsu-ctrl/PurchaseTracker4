package com.purchasetracker.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import com.purchasetracker.util.currency.CurrencyFormatter
import java.math.BigDecimal
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconColor: Color,
    isDebt: Boolean = false
) {
    Card(
        modifier = Modifier
            .weight(1f, fill = true)
            .height(100.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(28.dp))
            Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = if (isDebt) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
            Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, maxLines = 2)
        }
    }
}

@Composable
fun DebtStoreCard(
    store: com.purchasetracker.data.repository.StoreWithBalances,
    onClick: () -> Unit
) {
    val hasTmtDebt = store.remainingTmtDebt > 0.01
    val hasUsdDebt = store.remainingUsdDebt > 0.01
    val hasOverpayment = store.hasOverpayment

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(12.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(store.store.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1)
                Icon(Icons.Default.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (hasTmtDebt || hasOverpayment) {
                    DebtBadge(
                        label = "TMT",
                        amount = CurrencyFormatter.formatTmt(BigDecimal.valueOf(store.remainingTmtDebt)),
                        isOverpayment = hasOverpayment && store.remainingTmtDebt < 0,
                        isDebt = hasTmtDebt
                    )
                }
                if (hasUsdDebt || hasOverpayment) {
                    DebtBadge(
                        label = "USD",
                        amount = CurrencyFormatter.formatUsd(BigDecimal.valueOf(store.remainingUsdDebt)),
                        isOverpayment = hasOverpayment && store.remainingUsdDebt < 0,
                        isDebt = hasUsdDebt
                    )
                }
            }
        }
    }
}

@Composable
fun DebtBadge(
    label: String,
    amount: String,
    isOverpayment: Boolean,
    isDebt: Boolean
) {
    val bgColor = if (isOverpayment) MaterialTheme.colorScheme.successContainer else if (isDebt) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isOverpayment) MaterialTheme.colorScheme.onSuccessContainer else if (isDebt) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .padding(8.dp)
            .background(bgColor, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text(amount, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    subtitle: String,
    buttonText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onButtonClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f), modifier = Modifier.size(64.dp))
            Text(title, fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center)
            Text(subtitle, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            androidx.compose.material3.Button(
                onClick = onButtonClick,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(buttonText, fontWeight = FontWeight.Medium)
            }
        }
    }
}

@Composable
fun CurrencyAmount(
    amount: java.math.BigDecimal,
    currency: String,
    style: TextStyle = TextStyle.BodyLarge
) {
    val formatted = when (currency.uppercase()) {
        "TMT" -> CurrencyFormatter.formatTmt(amount)
        "USD" -> CurrencyFormatter.formatUsd(amount)
        else -> CurrencyFormatter.formatPlain(amount)
    }
    Text(formatted, style = style)
}

@Composable
fun RecentTransactionItem(
    data: Data,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .fillMaxWidth(),
        onClick = onClick,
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
                    Text(data.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                    Text(data.subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (data.type == "ALIŞVERİŞ") "+ ${CurrencyFormatter.formatWithCurrency(data.amount, data.currency)}" else "- ${CurrencyFormatter.formatWithCurrency(data.amount, data.currency)}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (data.type == "ALIŞVERİŞ") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.success
                    )
                    Text(formatDate(data.date), fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            androidx.compose.foundation.layout.Spacer(modifier = androidx.compose.foundation.layout.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("TMT: ${CurrencyFormatter.formatTmt(data.tmtEquivalent)}", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                androidx.compose.material3.Text(
                    text = data.type,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ) {
                    androidx.compose.foundation.background(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        color = if (data.type == "ALIŞVERİŞ") MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.successContainer,
                        shape = RoundedCornerShape(4.dp)
                    )
                }
            }
        }
    }
}

data class Data(
    val id: Long,
    val title: String,
    val subtitle: String,
    val amount: java.math.BigDecimal,
    val currency: String,
    val date: LocalDateTime,
    val type: String,
    val tmtEquivalent: java.math.BigDecimal
)

private fun formatDate(date: LocalDateTime): String {
    return date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.getDefault()))
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "Evet",
    dismissText: String = "Hayır",
    isDestructive: Boolean = false
) {
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(message) },
        confirmButton = {
            androidx.compose.material3.Button(
                onClick = { onConfirm(); onDismiss() },
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                )
            ) {
                Text(confirmText)
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                Text(dismissText)
            }
        }
    )
}