package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TransactionEntity
import com.example.ui.SakuKosUiState
import com.example.ui.TransactionFilter
import com.example.ui.components.EmptyTransactionsCard
import com.example.ui.components.TransactionRowItem

@Composable
fun RingkasanScreen(
    state: SakuKosUiState,
    onFilterSelected: (TransactionFilter) -> Unit,
    onSeeAllBudgets: () -> Unit,
    onEditDailyLimit: () -> Unit,
    onTransactionClick: (TransactionEntity) -> Unit,
    onToggleShowAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val visibleTransactions = if (state.showAllTransactions || state.activeFilter != TransactionFilter.ALL) {
        state.filteredTransactions
    } else {
        state.filteredTransactions.take(6)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Box(modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth()) {
                DailySafeLimitHeroCard(
                    state = state,
                    onClick = onEditDailyLimit
                )
            }
        }

        item {
            Column(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.category_budgets_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                    Text(
                        text = stringResource(R.string.see_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.primary,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onSeeAllBudgets)
                            .padding(horizontal = 4.dp, vertical = 12.dp)
                            .testTag("see_all_budgets_button")
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.topThreeBudgets.forEach { summary ->
                        CategoryBudgetPillCard(
                            summary = summary,
                            onClick = onSeeAllBudgets,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .animateContentSize(animationSpec = spring()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.recent_activity_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                    val shownCount = visibleTransactions.size
                    val totalFiltered = state.filteredTransactions.size
                    val countLabel = if (shownCount < totalFiltered) {
                        "$shownCount dari $totalFiltered transaksi"
                    } else {
                        "$totalFiltered transaksi"
                    }
                    Text(
                        text = countLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.testTag("tx_count_label")
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TransactionFilter.entries.forEach { filter ->
                        FilterChipPill(
                            label = filter.label,
                            selected = state.activeFilter == filter,
                            onClick = { onFilterSelected(filter) },
                            modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}")
                        )
                    }
                }

                if (visibleTransactions.isEmpty()) {
                    EmptyTransactionsCard()
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            visibleTransactions.forEachIndexed { index, tx ->
                                TransactionRowItem(
                                    transaction = tx,
                                    onClick = { onTransactionClick(tx) }
                                )
                                if (index < visibleTransactions.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
                                }
                            }
                        }
                    }

                    if (state.activeFilter == TransactionFilter.ALL && state.filteredTransactions.size > 6) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                onClick = onToggleShowAll,
                                shape = CircleShape,
                                color = colors.surfaceContainerLow,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("toggle_all_tx_button")
                            ) {
                                Text(
                                    text = if (state.showAllTransactions) {
                                        "Tampilkan ringkas (6)"
                                    } else {
                                        "Lihat semua (${state.filteredTransactions.size} transaksi)"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = CircleShape,
            color = if (selected) colors.primary else colors.surfaceContainerLowest,
            border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}
