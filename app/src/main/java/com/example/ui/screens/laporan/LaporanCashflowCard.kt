package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.CurrencyFormatter
import com.example.ui.SakuKosUiState
import com.example.ui.theme.SakuKosMonoStyles
import com.example.ui.theme.SakuKosTheme

@Composable
fun LaporanCashflowCard(
    state: SakuKosUiState,
    onEditDailyLimit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val ext = SakuKosTheme.extendedColors

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Arus Kas Bersih",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(state.balance),
                        style = SakuKosMonoStyles.Large,
                        color = if (state.balance < 0) colors.error else colors.primary
                    )
                }
                Surface(
                    onClick = onEditDailyLimit,
                    shape = CircleShape,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "Ubah batas harian",
                            tint = colors.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Batas Harian",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.primary
                        )
                    }
                }
            }

            val maxFlow = maxOf(state.totalIncome, state.totalExpense, 1L).toFloat()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowBarRow(
                    label = "Pemasukan",
                    amountText = "+${CurrencyFormatter.formatRupiah(state.totalIncome)}",
                    ratio = state.totalIncome / maxFlow,
                    barColor = ext.success,
                    textColor = ext.success
                )
                FlowBarRow(
                    label = "Pengeluaran",
                    amountText = "-${CurrencyFormatter.formatRupiah(state.totalExpense)}",
                    ratio = state.totalExpense / maxFlow,
                    barColor = colors.primary,
                    textColor = colors.onSurface
                )
            }

            HorizontalDivider(color = colors.outlineVariant)

            val savingRate = if (state.totalIncome > 0L) {
                (((state.totalIncome - state.totalExpense).toFloat() / state.totalIncome.toFloat()) * 100f).toInt()
            } else 0
            val dailyAvg = state.totalExpense / (31 - state.remainingDaysInMonth).coerceAtLeast(1)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Rasio Tabungan",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "$savingRate%",
                        style = SakuKosMonoStyles.Medium,
                        color = if (savingRate >= 0) ext.success else colors.error
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Rata-rata / hari",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.formatRupiah(dailyAvg),
                        style = SakuKosMonoStyles.Medium,
                        color = colors.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun FlowBarRow(
    label: String,
    amountText: String,
    ratio: Float,
    barColor: Color,
    textColor: Color
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
            Text(
                text = amountText,
                style = SakuKosMonoStyles.Small,
                color = textColor
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(colors.surfaceContainer)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio.coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}
