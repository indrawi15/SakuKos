package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.BackupPayload
import com.example.data.CurrencyFormatter

@Composable
fun EditDailyLimitDialog(
    currentLimit: Long,
    currentRemainingDays: Int,
    onDismiss: () -> Unit,
    onSave: (Long, Int) -> Unit
) {
    var limitText by remember { mutableStateOf(currentLimit.toString()) }
    var daysText by remember { mutableStateOf(currentRemainingDays.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur Batas Aman Harian") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it.filter(Char::isDigit).take(9) },
                    label = { Text("Batas harian (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("daily_limit_input")
                )
                OutlinedTextField(
                    value = daysText,
                    onValueChange = { daysText = it.filter(Char::isDigit).take(2) },
                    label = { Text("Sisa hari bulan ini") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().testTag("remaining_days_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val limit = limitText.toLongOrNull()?.coerceAtLeast(10_000L) ?: currentLimit
                    val days = daysText.toIntOrNull()?.coerceIn(1, 31) ?: currentRemainingDays
                    onSave(limit, days)
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun EditCategoryBudgetDialog(
    categoryLabel: String,
    currentLimit: Long,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var limitText by remember { mutableStateOf(currentLimit.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Anggaran $categoryLabel") },
        text = {
            OutlinedTextField(
                value = limitText,
                onValueChange = { limitText = it.filter(Char::isDigit).take(10) },
                label = { Text("Batas bulanan (Rp)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(limitText.toLongOrNull()?.coerceAtLeast(0L) ?: currentLimit) }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}

@Composable
fun MonthPickerDialog(
    selectedMonth: String,
    availableMonths: List<String>,
    onSelectMonth: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pilih Periode Bulan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onSelectMonth(CurrencyFormatter.shiftYearMonth(selectedMonth, -1)) }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = "Bulan sebelumnya"
                        )
                    }
                    Text(
                        text = CurrencyFormatter.formatYearMonthFull(selectedMonth),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.primary
                    )
                    IconButton(
                        onClick = { onSelectMonth(CurrencyFormatter.shiftYearMonth(selectedMonth, 1)) }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Bulan berikutnya"
                        )
                    }
                }
                HorizontalDivider(color = colors.outlineVariant)
                availableMonths.take(6).forEach { month ->
                    OutlinedButton(
                        onClick = {
                            onSelectMonth(month)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (month == selectedMonth) colors.primary else colors.outlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = CurrencyFormatter.formatYearMonthFull(month),
                            color = if (month == selectedMonth) colors.primary else colors.onSurface
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Selesai") }
        }
    )
}

@Composable
fun RestoreBackupDialog(
    payload: BackupPayload,
    onDismiss: () -> Unit,
    onReplaceAll: () -> Unit,
    onMerge: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pulihkan Backup SakuKos") },
        text = {
            Text(
                "Ditemukan ${payload.transactions.size} transaksi dan ${payload.budgets.size} anggaran (dibuat ${CurrencyFormatter.formatTimestampShort(payload.exportedAtMillis)}).\n\nPilih cara pemulihan data:"
            )
        },
        confirmButton = {
            Button(onClick = onReplaceAll) { Text("Ganti Semua") }
        },
        dismissButton = {
            OutlinedButton(onClick = onMerge) { Text("Gabungkan") }
        }
    )
}
