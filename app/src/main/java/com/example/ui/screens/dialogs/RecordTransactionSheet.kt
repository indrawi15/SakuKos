package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.CurrencyFormatter
import com.example.data.FinanceCategory
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.ui.theme.SakuKosMonoStyles
import com.example.ui.theme.SakuKosTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordTransactionSheet(
    selectedMonth: String,
    existingTransaction: TransactionEntity? = null,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        title: String,
        amount: Long,
        type: TransactionType,
        categoryKey: String,
        paymentMethod: String,
        timeLabel: String,
        note: String
    ) -> Unit,
    onDelete: ((TransactionEntity) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val colors = MaterialTheme.colorScheme
    val ext = SakuKosTheme.extendedColors

    var txType by remember { mutableStateOf(existingTransaction?.txType ?: TransactionType.EXPENSE) }
    var amountText by remember { mutableStateOf(existingTransaction?.amount?.toString() ?: "") }
    var titleText by remember { mutableStateOf(existingTransaction?.title ?: "") }
    var category by remember { mutableStateOf(existingTransaction?.category ?: FinanceCategory.MAKAN) }
    var paymentMethod by remember { mutableStateOf(existingTransaction?.paymentMethod ?: "GoPay") }
    var dayChoice by remember {
        val initial = existingTransaction?.timeLabel
        mutableIntStateOf(
            when {
                initial == null -> 0
                initial.startsWith("Hari ini", ignoreCase = true) -> 0
                initial.startsWith("Kemarin", ignoreCase = true) -> 1
                else -> 2
            }
        )
    }
    var noteText by remember { mutableStateOf(existingTransaction?.note ?: "") }
    var showError by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val availableCategories = if (txType == TransactionType.EXPENSE) {
        FinanceCategory.expensePickerItems
    } else {
        FinanceCategory.incomePickerItems
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surfaceContainerLowest
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingTransaction == null) "Catat Transaksi" else "Ubah Transaksi",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onSurface
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (existingTransaction != null && onDelete != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_tx_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = "Hapus transaksi",
                                tint = colors.error
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Tutup",
                            tint = colors.onSurfaceVariant
                        )
                    }
                }
            }

            TransactionTypeToggle(
                selectedType = txType,
                onSelectType = { newType ->
                    txType = newType
                    if (newType == TransactionType.EXPENSE && !category.isExpense) {
                        category = FinanceCategory.MAKAN
                    } else if (newType == TransactionType.INCOME && category.isExpense) {
                        category = FinanceCategory.FREELANCE
                    }
                }
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { raw ->
                        amountText = raw.filter { it.isDigit() }.take(11)
                        showError = false
                    },
                    label = { Text("Nominal (Rp)") },
                    prefix = {
                        Text(
                            text = "Rp ",
                            style = SakuKosMonoStyles.Medium,
                            color = colors.onSurfaceVariant
                        )
                    },
                    textStyle = SakuKosMonoStyles.Large.copy(
                        color = if (txType == TransactionType.INCOME) ext.success else colors.primary
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = showError && (amountText.toLongOrNull() ?: 0L) <= 0L,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("tx_amount_input")
                )

                QuickAmountChipsRow { delta ->
                    val current = amountText.toLongOrNull() ?: 0L
                    amountText = (current + delta).toString()
                    showError = false
                }
            }

            OutlinedTextField(
                value = titleText,
                onValueChange = {
                    titleText = it
                    showError = false
                },
                label = { Text("Judul Transaksi") },
                placeholder = {
                    Text(if (txType == TransactionType.EXPENSE) "Contoh: Makan Siang" else "Contoh: Freelance Desain")
                },
                singleLine = true,
                isError = showError && titleText.isBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("tx_title_input")
            )

            CategoryPickerSection(
                categories = availableCategories,
                selectedCategory = category,
                onSelectCategory = { category = it }
            )

            PaymentMethodPickerSection(
                selectedMethod = paymentMethod,
                onSelectMethod = { paymentMethod = it }
            )

            DayChoicePickerSection(
                selectedDayChoice = dayChoice,
                onSelectDayChoice = { dayChoice = it }
            )

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("Catatan (Opsional)") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            if (showError) {
                Text(
                    text = "Isi nominal lebih dari Rp 0 dan judul transaksi.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.error
                )
            }

            Button(
                onClick = {
                    val amount = amountText.toLongOrNull() ?: 0L
                    if (amount <= 0L || titleText.isBlank()) {
                        showError = true
                    } else {
                        val finalLabel = if (existingTransaction != null && dayChoice == 2 &&
                            !existingTransaction.timeLabel.startsWith("Hari ini") &&
                            !existingTransaction.timeLabel.startsWith("Kemarin")
                        ) {
                            existingTransaction.timeLabel
                        } else {
                            CurrencyFormatter.formatTimeLabel(dayChoice, selectedMonth)
                        }
                        onSave(
                            existingTransaction?.id ?: 0L,
                            titleText,
                            amount,
                            txType,
                            category.key,
                            paymentMethod,
                            finalLabel,
                            noteText
                        )
                    }
                },
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_tx_button")
            ) {
                Text(
                    text = if (existingTransaction == null) "Simpan Transaksi" else "Perbarui Transaksi",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    if (showDeleteConfirm && existingTransaction != null && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus transaksi?") },
            text = {
                Text("\"${existingTransaction.title}\" (${CurrencyFormatter.formatRupiah(existingTransaction.amount)}) akan dihapus permanen dari perangkat.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(existingTransaction)
                    }
                ) {
                    Text("Hapus", color = colors.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal")
                }
            }
        )
    }
}
