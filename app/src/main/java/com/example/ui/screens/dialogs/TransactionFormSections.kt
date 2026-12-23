package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DefaultPaymentMethods
import com.example.data.FinanceCategory
import com.example.data.TransactionType
import com.example.ui.components.categoryIcon
import com.example.ui.theme.SakuKosMonoStyles
import com.example.ui.theme.SakuKosTheme

@Composable
fun TransactionTypeToggle(
    selectedType: TransactionType,
    onSelectType: (TransactionType) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val ext = SakuKosTheme.extendedColors
    val isExp = selectedType == TransactionType.EXPENSE

    Surface(
        shape = CircleShape,
        color = colors.surfaceContainer,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                onClick = { onSelectType(TransactionType.EXPENSE) },
                shape = CircleShape,
                color = if (isExp) colors.primary else colors.surfaceContainer,
                modifier = Modifier.weight(1f).height(44.dp).testTag("tx_type_expense")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Pengeluaran",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isExp) colors.onPrimary else colors.onSurfaceVariant
                    )
                }
            }
            Surface(
                onClick = { onSelectType(TransactionType.INCOME) },
                shape = CircleShape,
                color = if (!isExp) ext.success else colors.surfaceContainer,
                modifier = Modifier.weight(1f).height(44.dp).testTag("tx_type_income")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Pemasukan",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (!isExp) ext.onSuccess else colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun QuickAmountChipsRow(onAddAmount: (Long) -> Unit) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        listOf(10_000L to "+10rb", 25_000L to "+25rb", 50_000L to "+50rb", 100_000L to "+100rb")
            .forEach { (delta, label) ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onAddAmount(delta) },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant)
                    ) {
                        Text(
                            text = label,
                            style = SakuKosMonoStyles.Small,
                            color = colors.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryPickerSection(
    categories: List<FinanceCategory>,
    selectedCategory: FinanceCategory,
    onSelectCategory: (FinanceCategory) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Kategori",
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { item ->
                val selected = selectedCategory == item
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectCategory(item) },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) colors.primary else colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = categoryIcon(item),
                                contentDescription = null,
                                tint = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) colors.onPrimary else colors.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PaymentMethodPickerSection(
    selectedMethod: String,
    onSelectMethod: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Metode Pembayaran",
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurface
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DefaultPaymentMethods.forEach { method ->
                val selected = selectedMethod == method
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectMethod(method) },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.primary else colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant)
                    ) {
                        Text(
                            text = method,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayChoicePickerSection(
    selectedDayChoice: Int,
    onSelectDayChoice: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Waktu",
            style = MaterialTheme.typography.labelLarge,
            color = colors.onSurface
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0 to "Hari ini", 1 to "Kemarin", 2 to "Tanggal lain").forEach { (idx, label) ->
                val selected = selectedDayChoice == idx
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onSelectDayChoice(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (selected) colors.surfaceVariant else colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) colors.primary else colors.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}
