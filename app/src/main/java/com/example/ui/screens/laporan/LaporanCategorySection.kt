package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.data.CategoryReportSummary
import com.example.data.CurrencyFormatter
import com.example.data.FinanceCategory
import com.example.ui.PaymentMethodSummary
import com.example.ui.components.categoryIcon
import com.example.ui.theme.SakuKosMonoStyles
import com.example.ui.theme.SakuKosTheme

@Composable
fun LaporanCategoryCard(
    categorySummaries: List<CategoryReportSummary>,
    totalExpense: Long,
    onEditCategoryBudget: (CategoryReportSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Distribusi & Anggaran",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Text(
                    text = "Ketuk untuk ubah",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            CategoryDonutSection(
                summaries = categorySummaries,
                totalExpense = totalExpense
            )

            HorizontalDivider(color = colors.outlineVariant)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                categorySummaries.forEach { summary ->
                    EditableCategoryBudgetRow(
                        summary = summary,
                        onClick = { onEditCategoryBudget(summary) }
                    )
                }
            }
        }
    }
}

@Composable
fun LaporanPaymentBreakdownCard(
    paymentBreakdown: List<PaymentMethodSummary>,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pengeluaran per Metode",
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            paymentBreakdown.forEachIndexed { idx, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = item.method,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface
                        )
                        Text(
                            text = "${item.count} transaksi",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatRupiah(item.totalExpense),
                        style = SakuKosMonoStyles.Medium,
                        color = colors.onSurface
                    )
                }
                if (idx < paymentBreakdown.lastIndex) {
                    HorizontalDivider(color = colors.outlineVariant)
                }
            }
        }
    }
}

@Composable
private fun CategoryDonutSection(
    summaries: List<CategoryReportSummary>,
    totalExpense: Long
) {
    val colors = MaterialTheme.colorScheme
    val ext = SakuKosTheme.extendedColors
    val chartColors = mapOf(
        FinanceCategory.MAKAN.key to colors.primary,
        FinanceCategory.KOS.key to ext.accent,
        FinanceCategory.TRANSPORT.key to colors.primaryContainer,
        FinanceCategory.LAINNYA.key to colors.outline
    )
    val trackColor = colors.surfaceContainer

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Box(
            modifier = Modifier.size(116.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 18.dp.toPx()
                val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                if (totalExpense <= 0L) {
                    drawArc(
                        color = trackColor,
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                    )
                } else {
                    var startAngle = -90f
                    summaries.filter { it.spent > 0L }.forEach { summary ->
                        val sweep = (summary.spent.toFloat() / totalExpense.toFloat()) * 360f
                        drawArc(
                            color = chartColors[summary.category.key] ?: colors.primary,
                            startAngle = startAngle,
                            sweepAngle = sweep.coerceAtLeast(2f),
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                        )
                        startAngle += sweep
                    }
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Keluar",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Text(
                    text = CurrencyFormatter.formatCompactRupiah(totalExpense),
                    style = SakuKosMonoStyles.Small,
                    color = colors.onSurface
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            summaries.forEach { summary ->
                val pct = if (totalExpense > 0L) {
                    ((summary.spent.toFloat() / totalExpense.toFloat()) * 100f).toInt()
                } else 0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(chartColors[summary.category.key] ?: colors.primary)
                        )
                        Text(
                            text = summary.category.label,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface
                        )
                    }
                    Text(
                        text = "$pct%",
                        style = SakuKosMonoStyles.Small,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EditableCategoryBudgetRow(
    summary: CategoryReportSummary,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val over = summary.limit > 0L && summary.spent > summary.limit
    val ratio = if (summary.limit > 0L) {
        (summary.spent.toFloat() / summary.limit.toFloat()).coerceIn(0f, 1f)
    } else 0f
    val barColor = when {
        over -> colors.error
        summary.category.isSecondaryTone -> colors.secondary
        else -> colors.primary
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = categoryIcon(summary.category),
                    contentDescription = summary.category.label,
                    tint = barColor,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = summary.category.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
            }
            Text(
                text = "${CurrencyFormatter.formatRupiah(summary.spent)} / ${CurrencyFormatter.formatCompactRupiah(summary.limit)}",
                style = SakuKosMonoStyles.Small,
                color = if (over) colors.error else colors.onSurfaceVariant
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
                    .fillMaxWidth(ratio)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(barColor)
            )
        }
    }
}
