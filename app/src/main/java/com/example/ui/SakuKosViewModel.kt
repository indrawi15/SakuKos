package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppSettingEntity
import com.example.data.BackupPayload
import com.example.data.CategoryBudgetEntity
import com.example.data.CategoryReportSummary
import com.example.data.FinanceCategory
import com.example.data.SakuKosDatabase
import com.example.data.SakuKosRepository
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab {
    RINGKASAN,
    LAPORAN
}

enum class TransactionFilter(val label: String) {
    ALL("Semua"),
    OUT("Keluar"),
    IN("Masuk")
}

enum class BudgetStatus(val label: String) {
    SAFE("Aman"),
    WARNING("Waspada"),
    OVER("Melebihi")
}

data class PaymentMethodSummary(
    val method: String,
    val totalExpense: Long,
    val count: Int
)

data class SakuKosUiState(
    val selectedMonth: String = "2026-12",
    val activeTab: AppTab = AppTab.RINGKASAN,
    val activeFilter: TransactionFilter = TransactionFilter.ALL,
    val showAllTransactions: Boolean = false,
    val monthTransactions: List<TransactionEntity> = emptyList(),
    val filteredTransactions: List<TransactionEntity> = emptyList(),
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val balance: Long = 0L,
    val spentToday: Long = 0L,
    val dailySafeLimit: Long = 90_000L,
    val dailyRemaining: Long = 90_000L,
    val remainingDaysInMonth: Int = 10,
    val dailyProgress: Float = 0f,
    val budgetStatus: BudgetStatus = BudgetStatus.SAFE,
    val categorySummaries: List<CategoryReportSummary> = emptyList(),
    val topThreeBudgets: List<CategoryReportSummary> = emptyList(),
    val paymentBreakdown: List<PaymentMethodSummary> = emptyList(),
    val availableMonths: List<String> = listOf("2026-12"),
    val lastBackupTimestamp: Long = 0L,
    val pendingRestorePayload: BackupPayload? = null,
    val isLoaded: Boolean = false
)

@OptIn(ExperimentalCoroutinesApi::class)
class SakuKosViewModel @JvmOverloads constructor(
    application: Application
) : AndroidViewModel(application) {

    private val repository = SakuKosRepository(
        SakuKosDatabase.getInstance(application).sakuKosDao()
    )

    private val _selectedMonth = MutableStateFlow("2026-12")
    private val _activeTab = MutableStateFlow(AppTab.RINGKASAN)
    private val _activeFilter = MutableStateFlow(TransactionFilter.ALL)
    private val _showAllTransactions = MutableStateFlow(false)
    private val _pendingRestorePayload = MutableStateFlow<BackupPayload?>(null)

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val transactionsFlow = _selectedMonth.flatMapLatest { month ->
        repository.observeTransactions(month)
    }

    private data class ControlState(
        val selectedMonth: String,
        val activeTab: AppTab,
        val activeFilter: TransactionFilter,
        val showAll: Boolean,
        val pendingRestore: BackupPayload?
    )

    private val controlFlow = combine(
        _selectedMonth,
        _activeTab,
        _activeFilter,
        _showAllTransactions,
        _pendingRestorePayload
    ) { month, tab, filter, showAll, pendingRestore ->
        ControlState(month, tab, filter, showAll, pendingRestore)
    }

    private data class DbSnapshot(
        val transactions: List<TransactionEntity>,
        val budgets: List<CategoryBudgetEntity>,
        val settings: AppSettingEntity,
        val months: List<String>
    )

    private val dbSnapshotFlow = combine(
        transactionsFlow,
        repository.observeCategoryBudgets(),
        repository.observeSettings(),
        repository.observeAvailableMonths()
    ) { transactions, budgets, settings, months ->
        DbSnapshot(transactions, budgets, settings, months)
    }

    val uiState: StateFlow<SakuKosUiState> = combine(controlFlow, dbSnapshotFlow) { ctrl, db ->
        val txList = db.transactions
        val totalIncome = txList.filter { it.txType == TransactionType.INCOME }.sumOf { it.amount }
        val totalExpense = txList.filter { it.txType == TransactionType.EXPENSE }.sumOf { it.amount }
        val balance = totalIncome - totalExpense

        val spentToday = txList
            .filter {
                it.txType == TransactionType.EXPENSE &&
                    it.timeLabel.startsWith("Hari ini", ignoreCase = true)
            }
            .sumOf { it.amount }

        val dailyLimit = db.settings.dailySafeLimit.coerceAtLeast(1L)
        val dailyRemaining = dailyLimit - spentToday
        val dailyProgress = (spentToday.toFloat() / dailyLimit.toFloat()).coerceIn(0f, 1f)
        val budgetStatus = when {
            spentToday > dailyLimit -> BudgetStatus.OVER
            spentToday >= (dailyLimit * 0.75).toLong() -> BudgetStatus.WARNING
            else -> BudgetStatus.SAFE
        }

        val budgetMap = db.budgets.associate { it.categoryKey to it.monthlyLimit }
        val expenseByGroup = txList
            .filter { it.txType == TransactionType.EXPENSE }
            .groupBy { it.category.budgetGroupKey }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        val topThree = FinanceCategory.expenseBudgetGroups.map { cat ->
            CategoryReportSummary(
                category = cat,
                spent = expenseByGroup[cat.key] ?: 0L,
                limit = budgetMap[cat.key] ?: when (cat) {
                    FinanceCategory.MAKAN -> 1_200_000L
                    FinanceCategory.KOS -> 500_000L
                    FinanceCategory.TRANSPORT -> 300_000L
                    else -> 250_000L
                }
            )
        }

        val otherSpent = expenseByGroup[FinanceCategory.LAINNYA.key] ?: 0L
        val allSummaries = if (otherSpent > 0L) {
            topThree + CategoryReportSummary(
                category = FinanceCategory.LAINNYA,
                spent = otherSpent,
                limit = budgetMap[FinanceCategory.LAINNYA.key] ?: 250_000L
            )
        } else {
            topThree
        }

        val filtered = when (ctrl.activeFilter) {
            TransactionFilter.ALL -> txList
            TransactionFilter.OUT -> txList.filter { it.txType == TransactionType.EXPENSE }
            TransactionFilter.IN -> txList.filter { it.txType == TransactionType.INCOME }
        }

        val paymentBreakdown = txList
            .filter { it.txType == TransactionType.EXPENSE }
            .groupBy { it.paymentMethod }
            .map { (method, items) ->
                PaymentMethodSummary(
                    method = method,
                    totalExpense = items.sumOf { it.amount },
                    count = items.size
                )
            }
            .sortedByDescending { it.totalExpense }

        val mergedMonths = (db.months + ctrl.selectedMonth + "2026-12")
            .distinct()
            .sortedDescending()

        SakuKosUiState(
            selectedMonth = ctrl.selectedMonth,
            activeTab = ctrl.activeTab,
            activeFilter = ctrl.activeFilter,
            showAllTransactions = ctrl.showAll,
            monthTransactions = txList,
            filteredTransactions = filtered,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            balance = balance,
            spentToday = spentToday,
            dailySafeLimit = db.settings.dailySafeLimit,
            dailyRemaining = dailyRemaining,
            remainingDaysInMonth = db.settings.remainingDaysInMonth,
            dailyProgress = dailyProgress,
            budgetStatus = budgetStatus,
            categorySummaries = allSummaries,
            topThreeBudgets = topThree,
            paymentBreakdown = paymentBreakdown,
            availableMonths = mergedMonths,
            lastBackupTimestamp = db.settings.lastBackupTimestamp,
            pendingRestorePayload = ctrl.pendingRestore,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SakuKosUiState()
    )

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun selectFilter(filter: TransactionFilter) {
        _activeFilter.value = filter
    }

    fun toggleShowAllTransactions() {
        _showAllTransactions.value = !_showAllTransactions.value
    }

    fun selectMonth(yearMonth: String) {
        _selectedMonth.value = yearMonth
        _showAllTransactions.value = false
    }

    fun saveTransaction(
        existingId: Long,
        title: String,
        amount: Long,
        type: TransactionType,
        categoryKey: String,
        paymentMethod: String,
        timeLabel: String,
        note: String,
        timestampMillis: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                id = existingId,
                title = title.trim(),
                amount = amount,
                type = type.value,
                categoryKey = categoryKey,
                paymentMethod = paymentMethod,
                yearMonth = _selectedMonth.value,
                timestampMillis = timestampMillis,
                timeLabel = timeLabel,
                note = note.trim()
            )
            if (existingId == 0L) {
                repository.addTransaction(entity)
                _snackbarMessage.value = "Transaksi tersimpan di perangkat"
            } else {
                repository.updateTransaction(entity)
                _snackbarMessage.value = "Transaksi diperbarui"
            }
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
            _snackbarMessage.value = "Transaksi \"${transaction.title}\" dihapus"
        }
    }

    fun updateCategoryBudget(categoryKey: String, limit: Long) {
        viewModelScope.launch {
            repository.updateCategoryBudget(categoryKey, limit)
            _snackbarMessage.value = "Anggaran kategori diperbarui"
        }
    }

    fun updateDailySettings(dailyLimit: Long, remainingDays: Int) {
        viewModelScope.launch {
            repository.updateDailySettings(dailyLimit, remainingDays)
            _snackbarMessage.value = "Batas aman harian diperbarui"
        }
    }

    suspend fun getBackupJson(): String = repository.exportBackupJson()

    fun markBackupCompleted() {
        viewModelScope.launch {
            repository.markBackupCompleted()
            _snackbarMessage.value = "Backup SakuKos berhasil disimpan"
        }
    }

    fun stageBackupRestore(rawJson: String) {
        val result = repository.parseBackupJson(rawJson)
        result.onSuccess { payload ->
            _pendingRestorePayload.value = payload
        }.onFailure { err ->
            _snackbarMessage.value = err.message ?: "Gagal membaca file backup"
        }
    }

    fun dismissRestoreDialog() {
        _pendingRestorePayload.value = null
    }

    fun confirmRestoreBackup(replaceExisting: Boolean) {
        val payload = _pendingRestorePayload.value ?: return
        viewModelScope.launch {
            repository.restoreBackup(payload, replaceExisting)
            _pendingRestorePayload.value = null
            if (payload.transactions.isNotEmpty()) {
                val latestMonth = payload.transactions.maxOfOrNull { it.yearMonth }
                if (latestMonth != null) {
                    _selectedMonth.value = latestMonth
                }
            }
            _snackbarMessage.value = if (replaceExisting) {
                "Semua data diganti dari backup (${payload.transactions.size} transaksi)"
            } else {
                "Data backup digabungkan (${payload.transactions.size} transaksi)"
            }
        }
    }

    fun postMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }
}
