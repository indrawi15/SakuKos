package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CategoryReportSummary
import com.example.data.CurrencyFormatter
import com.example.ui.BudgetStatus
import com.example.ui.SakuKosUiState
import com.example.ui.components.categoryIcon
import com.example.ui.theme.SakuKosMonoStyles
import com.example.ui.theme.SakuKosTheme

@Composable
fun DailySafeLimitHeroCard(
    state: SakuKosUiState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val ext = SakuKosTheme.extendedColors
    val animatedProgress by animateFloatAsState(
        targetValue = state.dailyProgress,
        animationSpec = spring(stiffness = 300f),
        label = "daily_progress"
    )

    val (badgeBg, badgeText) = when (state.budgetStatus) {
        BudgetStatus.SAFE -> ext.successContainer to ext.onSuccessContainer
        BudgetStatus.WARNING -> colors.secondaryContainer to colors.onSecondaryContainer
        BudgetStatus.OVER -> colors.errorContainer to colors.onErrorContainer
    }
    val progressColor = when (state.budgetStatus) {
        BudgetStatus.SAFE -> colors.primary
        BudgetStatus.WARNING -> ext.accent
        BudgetStatus.OVER -> colors.error
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("hero_daily_limit_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.hero_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(badgeBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = state.budgetStatus.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeText
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                val displayText = if (state.dailyRemaining >= 0) {
                    CurrencyFormatter.formatRupiah(state.dailyRemaining)
                } else {
                    "-${CurrencyFormatter.formatRupiah(state.dailyRemaining)}"
                }
                Text(
                    text = displayText,
                    style = MaterialTheme.typography.displayLarge,
                    color = if (state.dailyRemaining < 0) colors.error else colors.primary
                )
                Text(
                    text = "Sisa jatah harian dari batas ${CurrencyFormatter.formatRupiah(state.dailySafeLimit)}/hari untuk ${state.remainingDaysInMonth} hari ke depan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceContainer)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(progressColor)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Terpakai ${CurrencyFormatter.formatRupiah(state.spentToday)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "Saldo ${CurrencyFormatter.formatRupiah(state.balance)}",
                        style = SakuKosMonoStyles.Small,
                        color = colors.onSurface
                    )
                }
            }

            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.income_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "+${CurrencyFormatter.formatRupiah(state.totalIncome)}",
                        style = SakuKosMonoStyles.Medium,
                        color = ext.success
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = stringResource(R.string.expense_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "-${CurrencyFormatter.formatRupiah(state.totalExpense)}",
                        style = SakuKosMonoStyles.Medium,
                        color = colors.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryBudgetPillCard(
    summary: CategoryReportSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val iconTint = if (summary.category.isSecondaryTone) colors.secondary else colors.primary
    val over = summary.limit > 0L && summary.spent > summary.limit

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = if (over) colors.error else colors.outlineVariant
        ),
        modifier = modifier.testTag("category_card_${summary.category.key}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = categoryIcon(summary.category),
                    contentDescription = summary.category.label,
                    tint = if (over) colors.error else iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = summary.category.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = CurrencyFormatter.formatCompactRupiah(summary.spent),
                style = SakuKosMonoStyles.Small,
                color = if (over) colors.error else colors.onSurface,
                maxLines = 1
            )
            Text(
                text = CurrencyFormatter.formatCompactLimit(summary.limit),
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
