package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

data class BackupPayload(
    val transactions: List<TransactionEntity>,
    val budgets: List<CategoryBudgetEntity>,
    val settings: AppSettingEntity,
    val exportedAtMillis: Long
)

class SakuKosRepository(private val dao: SakuKosDao) {

    fun observeTransactions(yearMonth: String): Flow<List<TransactionEntity>> =
        dao.observeTransactionsByMonth(yearMonth)

    fun observeAvailableMonths(): Flow<List<String>> =
        dao.observeAvailableMonths()

    fun observeCategoryBudgets(): Flow<List<CategoryBudgetEntity>> =
        dao.observeCategoryBudgets()

    fun observeSettings(): Flow<AppSettingEntity> =
        dao.observeSettings().map { it ?: AppSettingEntity() }

    suspend fun getTransactionsForMonth(yearMonth: String): List<TransactionEntity> =
        dao.getTransactionsByMonthOnce(yearMonth)

    suspend fun getBudgetsOnce(): List<CategoryBudgetEntity> =
        dao.getCategoryBudgetsOnce()

    suspend fun addTransaction(transaction: TransactionEntity): Long =
        dao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        dao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) =
        dao.deleteTransaction(transaction)

    suspend fun updateCategoryBudget(categoryKey: String, limit: Long) =
        dao.upsertBudget(CategoryBudgetEntity(categoryKey, limit.coerceAtLeast(0L)))

    suspend fun updateDailySettings(dailyLimit: Long, remainingDays: Int) {
        val current = dao.getSettingsOnce() ?: AppSettingEntity()
        dao.upsertSettings(
            current.copy(
                dailySafeLimit = dailyLimit.coerceAtLeast(0L),
                remainingDaysInMonth = remainingDays.coerceIn(1, 31)
            )
        )
    }

    suspend fun markBackupCompleted(timestampMillis: Long = System.currentTimeMillis()) {
        val current = dao.getSettingsOnce() ?: AppSettingEntity()
        dao.upsertSettings(current.copy(lastBackupTimestamp = timestampMillis))
    }

    suspend fun exportBackupJson(): String {
        val transactions = dao.getAllTransactionsOnce()
        val budgets = dao.getCategoryBudgetsOnce()
        val settings = dao.getSettingsOnce() ?: AppSettingEntity()
        val exportedAt = System.currentTimeMillis()

        val root = JSONObject().apply {
            put("app", "SakuKos")
            put("version", 1)
            put("exportedAt", exportedAt)
            put(
                "settings",
                JSONObject().apply {
                    put("dailySafeLimit", settings.dailySafeLimit)
                    put("remainingDaysInMonth", settings.remainingDaysInMonth)
                }
            )
            put(
                "budgets",
                JSONArray().apply {
                    budgets.forEach { budget ->
                        put(
                            JSONObject().apply {
                                put("categoryKey", budget.categoryKey)
                                put("monthlyLimit", budget.monthlyLimit)
                            }
                        )
                    }
                }
            )
            put(
                "transactions",
                JSONArray().apply {
                    transactions.forEach { tx ->
                        put(
                            JSONObject().apply {
                                put("title", tx.title)
                                put("amount", tx.amount)
                                put("type", tx.type)
                                put("categoryKey", tx.categoryKey)
                                put("paymentMethod", tx.paymentMethod)
                                put("yearMonth", tx.yearMonth)
                                put("timestampMillis", tx.timestampMillis)
                                put("timeLabel", tx.timeLabel)
                                put("note", tx.note)
                            }
                        )
                    }
                }
            )
        }
        return root.toString(2)
    }

    fun parseBackupJson(rawJson: String): Result<BackupPayload> = runCatching {
        val root = JSONObject(rawJson)
        val appName = root.optString("app", "")
        if (appName != "SakuKos") {
            throw IllegalArgumentException("File bukan backup SakuKos yang valid.")
        }

        val settingsObj = root.optJSONObject("settings")
        val settings = AppSettingEntity(
            id = 1,
            dailySafeLimit = settingsObj?.optLong("dailySafeLimit", 90_000L) ?: 90_000L,
            remainingDaysInMonth = (settingsObj?.optInt("remainingDaysInMonth", 10) ?: 10).coerceIn(1, 31),
            lastBackupTimestamp = System.currentTimeMillis()
        )

        val budgets = mutableListOf<CategoryBudgetEntity>()
        val budgetsArray = root.optJSONArray("budgets") ?: JSONArray()
        for (i in 0 until budgetsArray.length()) {
            val obj = budgetsArray.getJSONObject(i)
            val key = obj.optString("categoryKey")
            val limit = obj.optLong("monthlyLimit", 0L)
            if (key.isNotBlank() && limit >= 0L) {
                budgets.add(CategoryBudgetEntity(key, limit))
            }
        }

        val transactions = mutableListOf<TransactionEntity>()
        val txArray = root.optJSONArray("transactions") ?: JSONArray()
        for (i in 0 until txArray.length()) {
            val obj = txArray.getJSONObject(i)
            val title = obj.optString("title").trim()
            val amount = obj.optLong("amount", 0L)
            if (title.isBlank() || amount <= 0L) continue
            val type = if (obj.optString("type") == TransactionType.INCOME.value) {
                TransactionType.INCOME.value
            } else {
                TransactionType.EXPENSE.value
            }
            transactions.add(
                TransactionEntity(
                    title = title,
                    amount = amount,
                    type = type,
                    categoryKey = obj.optString("categoryKey", FinanceCategory.LAINNYA.key),
                    paymentMethod = obj.optString("paymentMethod", "Tunai"),
                    yearMonth = obj.optString("yearMonth", "2026-12"),
                    timestampMillis = obj.optLong("timestampMillis", System.currentTimeMillis()),
                    timeLabel = obj.optString("timeLabel", "Hari ini"),
                    note = obj.optString("note", "")
                )
            )
        }

        BackupPayload(
            transactions = transactions,
            budgets = budgets,
            settings = settings,
            exportedAtMillis = root.optLong("exportedAt", System.currentTimeMillis())
        )
    }

    suspend fun restoreBackup(payload: BackupPayload, replaceExisting: Boolean) {
        if (replaceExisting) {
            dao.replaceAllData(payload.transactions, payload.budgets, payload.settings)
        } else {
            dao.mergeBackupData(payload.transactions, payload.budgets)
            markBackupCompleted()
        }
    }
}
