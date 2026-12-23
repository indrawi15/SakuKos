package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.BackupShareHelper
import com.example.data.CategoryReportSummary
import com.example.data.CsvExporter
import com.example.data.PdfExporter
import com.example.data.TransactionEntity
import com.example.ui.AppTab
import com.example.ui.SakuKosViewModel
import com.example.ui.components.SakuKosHeader
import com.example.ui.screens.EditCategoryBudgetDialog
import com.example.ui.screens.EditDailyLimitDialog
import com.example.ui.screens.LaporanScreen
import com.example.ui.screens.MonthPickerDialog
import com.example.ui.screens.RecordTransactionSheet
import com.example.ui.screens.RestoreBackupDialog
import com.example.ui.screens.RingkasanScreen
import com.example.ui.theme.SakuKosTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SakuKosTheme {
                SakuKosApp()
            }
        }
    }
}

@Composable
fun SakuKosApp(
    viewModel: SakuKosViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showRecordSheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<TransactionEntity?>(null) }
    var showDailyLimitDialog by remember { mutableStateOf(false) }
    var editingBudget by remember { mutableStateOf<CategoryReportSummary?>(null) }
    var showMonthPicker by remember { mutableStateOf(false) }

    val createPdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        PdfExporter.writePdfReport(
                            out,
                            state.selectedMonth,
                            state.monthTransactions,
                            state.categorySummaries
                        ).getOrThrow()
                    } ?: error("Tidak dapat membuka lokasi penyimpanan.")
                }
                viewModel.postMessage(
                    if (result.isSuccess) "Laporan PDF berhasil disimpan"
                    else "Gagal menyimpan PDF: ${result.exceptionOrNull()?.message ?: "Error"}"
                )
            }
        }
    }

    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        CsvExporter.writeCsvReport(
                            out,
                            state.selectedMonth,
                            state.monthTransactions
                        ).getOrThrow()
                    } ?: error("Tidak dapat membuka lokasi penyimpanan.")
                }
                viewModel.postMessage(
                    if (result.isSuccess) "Laporan CSV berhasil disimpan"
                    else "Gagal menyimpan CSV: ${result.exceptionOrNull()?.message ?: "Error"}"
                )
            }
        }
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val json = viewModel.getBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        BackupShareHelper.writeBackupJson(out, json).getOrThrow()
                    } ?: error("Tidak dapat menyimpan file backup.")
                }
                if (result.isSuccess) {
                    viewModel.markBackupCompleted()
                } else {
                    viewModel.postMessage("Gagal menyimpan backup: ${result.exceptionOrNull()?.message ?: "Error"}")
                }
            }
        }
    }

    val openBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val textResult = BackupShareHelper.readTextFromUri(context, uri)
                textResult.onSuccess { json ->
                    viewModel.stageBackupRestore(json)
                }.onFailure { err ->
                    viewModel.postMessage(err.message ?: "Gagal membaca file backup")
                }
            }
        }
    }

    BackHandler(enabled = state.activeTab == AppTab.LAPORAN) {
        viewModel.selectTab(AppTab.RINGKASAN)
    }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            if (state.activeTab == AppTab.RINGKASAN) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingTransaction = null
                        showRecordSheet = true
                    },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                    modifier = Modifier.testTag("fab_catat"),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = "Catat transaksi baru"
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.fab_record),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            SakuKosHeader(
                selectedMonth = state.selectedMonth,
                activeTab = state.activeTab,
                onMonthClick = { showMonthPicker = true },
                onTabSelected = viewModel::selectTab
            )

            Box(modifier = Modifier.weight(1f)) {
                Crossfade(targetState = state.activeTab, label = "tab_crossfade") { tab ->
                    when (tab) {
                        AppTab.RINGKASAN -> RingkasanScreen(
                            state = state,
                            onFilterSelected = viewModel::selectFilter,
                            onSeeAllBudgets = { viewModel.selectTab(AppTab.LAPORAN) },
                            onEditDailyLimit = { showDailyLimitDialog = true },
                            onTransactionClick = { tx ->
                                editingTransaction = tx
                                showRecordSheet = true
                            },
                            onToggleShowAll = viewModel::toggleShowAllTransactions
                        )
                        AppTab.LAPORAN -> LaporanScreen(
                            state = state,
                            onEditCategoryBudget = { editingBudget = it },
                            onEditDailyLimit = { showDailyLimitDialog = true },
                            onSavePdfReport = {
                                createPdfLauncher.launch("SakuKos_Laporan_${state.selectedMonth}.pdf")
                            },
                            onSharePdfReport = {
                                scope.launch {
                                    PdfExporter.createCachedPdfFile(
                                        context,
                                        state.selectedMonth,
                                        state.monthTransactions,
                                        state.categorySummaries
                                    ).onSuccess { file ->
                                        if (!BackupShareHelper.shareFileToDriveOrChooser(
                                                context, file, "application/pdf", "Bagikan Laporan PDF"
                                            )
                                        ) viewModel.postMessage("Tidak ada aplikasi untuk membagikan PDF")
                                    }.onFailure { viewModel.postMessage("Gagal membuat file PDF") }
                                }
                            },
                            onSaveCsvReport = {
                                createCsvLauncher.launch("SakuKos_Laporan_${state.selectedMonth}.csv")
                            },
                            onShareCsvReport = {
                                scope.launch {
                                    CsvExporter.createCachedCsvFile(
                                        context,
                                        state.selectedMonth,
                                        state.monthTransactions
                                    ).onSuccess { file ->
                                        if (!BackupShareHelper.shareFileToDriveOrChooser(
                                                context, file, "text/csv", "Bagikan Laporan CSV"
                                            )
                                        ) viewModel.postMessage("Tidak ada aplikasi untuk membagikan CSV")
                                    }.onFailure { viewModel.postMessage("Gagal membuat file CSV") }
                                }
                            },
                            onBackupToGoogleDrive = {
                                scope.launch {
                                    val json = viewModel.getBackupJson()
                                    BackupShareHelper.createCachedBackupFile(context, json)
                                        .onSuccess { file ->
                                            val launched = BackupShareHelper.shareFileToDriveOrChooser(
                                                context,
                                                file,
                                                "application/json",
                                                "Simpan Backup ke Google Drive",
                                                preferGoogleDrive = true
                                            )
                                            if (launched) viewModel.markBackupCompleted()
                                            else viewModel.postMessage("Tidak ada aplikasi Drive / berbagi tersedia")
                                        }.onFailure { viewModel.postMessage("Gagal menyiapkan file backup") }
                                }
                            },
                            onSaveBackupJson = {
                                createBackupLauncher.launch("SakuKos_Backup_${state.selectedMonth}.json")
                            },
                            onRestoreBackup = {
                                openBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            }
                        )
                    }
                }
            }
        }
    }

    if (showRecordSheet) {
        RecordTransactionSheet(
            selectedMonth = state.selectedMonth,
            existingTransaction = editingTransaction,
            onDismiss = {
                showRecordSheet = false
                editingTransaction = null
            },
            onSave = { id, title, amount, type, categoryKey, paymentMethod, timeLabel, note ->
                viewModel.saveTransaction(id, title, amount, type, categoryKey, paymentMethod, timeLabel, note)
                showRecordSheet = false
                editingTransaction = null
            },
            onDelete = editingTransaction?.let {
                { tx ->
                    viewModel.deleteTransaction(tx)
                    showRecordSheet = false
                    editingTransaction = null
                }
            }
        )
    }

    if (showDailyLimitDialog) {
        EditDailyLimitDialog(
            currentLimit = state.dailySafeLimit,
            currentRemainingDays = state.remainingDaysInMonth,
            onDismiss = { showDailyLimitDialog = false },
            onSave = { limit, days ->
                viewModel.updateDailySettings(limit, days)
                showDailyLimitDialog = false
            }
        )
    }

    editingBudget?.let { summary ->
        EditCategoryBudgetDialog(
            categoryLabel = summary.category.label,
            currentLimit = summary.limit,
            onDismiss = { editingBudget = null },
            onSave = { newLimit ->
                viewModel.updateCategoryBudget(summary.category.key, newLimit)
                editingBudget = null
            }
        )
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            selectedMonth = state.selectedMonth,
            availableMonths = state.availableMonths,
            onSelectMonth = viewModel::selectMonth,
            onDismiss = { showMonthPicker = false }
        )
    }

    state.pendingRestorePayload?.let { payload ->
        RestoreBackupDialog(
            payload = payload,
            onDismiss = viewModel::dismissRestoreDialog,
            onReplaceAll = { viewModel.confirmRestoreBackup(replaceExisting = true) },
            onMerge = { viewModel.confirmRestoreBackup(replaceExisting = false) }
        )
    }
}
