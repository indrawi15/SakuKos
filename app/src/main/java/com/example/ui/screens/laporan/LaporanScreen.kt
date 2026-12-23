package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.CategoryReportSummary
import com.example.data.CurrencyFormatter
import com.example.ui.SakuKosUiState

@Composable
fun LaporanScreen(
    state: SakuKosUiState,
    onEditCategoryBudget: (CategoryReportSummary) -> Unit,
    onEditDailyLimit: () -> Unit,
    onSavePdfReport: () -> Unit,
    onSharePdfReport: () -> Unit,
    onSaveCsvReport: () -> Unit,
    onShareCsvReport: () -> Unit,
    onBackupToGoogleDrive: () -> Unit,
    onSaveBackupJson: () -> Unit,
    onRestoreBackup: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Row(
                modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Laporan ${CurrencyFormatter.formatYearMonthFull(state.selectedMonth)}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface
                )
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storage,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Lokal • Offline",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item {
            LaporanCashflowCard(
                state = state,
                onEditDailyLimit = onEditDailyLimit,
                modifier = Modifier.widthIn(max = 600.dp)
            )
        }

        item {
            LaporanCategoryCard(
                categorySummaries = state.categorySummaries,
                totalExpense = state.totalExpense,
                onEditCategoryBudget = onEditCategoryBudget,
                modifier = Modifier.widthIn(max = 600.dp)
            )
        }

        if (state.paymentBreakdown.isNotEmpty()) {
            item {
                LaporanPaymentBreakdownCard(
                    paymentBreakdown = state.paymentBreakdown,
                    modifier = Modifier.widthIn(max = 600.dp)
                )
            }
        }

        item {
            LaporanExportCard(
                selectedMonth = state.selectedMonth,
                onSavePdfReport = onSavePdfReport,
                onSharePdfReport = onSharePdfReport,
                onSaveCsvReport = onSaveCsvReport,
                onShareCsvReport = onShareCsvReport,
                modifier = Modifier.widthIn(max = 600.dp)
            )
        }

        item {
            LaporanBackupCard(
                lastBackupTimestamp = state.lastBackupTimestamp,
                onBackupToGoogleDrive = onBackupToGoogleDrive,
                onSaveBackupJson = onSaveBackupJson,
                onRestoreBackup = onRestoreBackup,
                modifier = Modifier.widthIn(max = 600.dp)
            )
        }
    }
}
