package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SakuKosDao {

    @Query("SELECT * FROM transactions WHERE yearMonth = :yearMonth ORDER BY timestampMillis DESC, id DESC")
    fun observeTransactionsByMonth(yearMonth: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC, id DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY timestampMillis DESC, id DESC")
    suspend fun getAllTransactionsOnce(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE yearMonth = :yearMonth ORDER BY timestampMillis DESC, id DESC")
    suspend fun getTransactionsByMonthOnce(yearMonth: String): List<TransactionEntity>

    @Query("SELECT DISTINCT yearMonth FROM transactions ORDER BY yearMonth DESC")
    fun observeAvailableMonths(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(transactions: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions")
    suspend fun clearAllTransactions()

    @Query("SELECT * FROM category_budgets")
    fun observeCategoryBudgets(): Flow<List<CategoryBudgetEntity>>

    @Query("SELECT * FROM category_budgets")
    suspend fun getCategoryBudgetsOnce(): List<CategoryBudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: CategoryBudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudgets(budgets: List<CategoryBudgetEntity>)

    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingEntity)

    @Transaction
    suspend fun replaceAllData(
        transactions: List<TransactionEntity>,
        budgets: List<CategoryBudgetEntity>,
        settings: AppSettingEntity
    ) {
        clearAllTransactions()
        insertTransactions(transactions.map { it.copy(id = 0) })
        upsertBudgets(budgets)
        upsertSettings(settings)
    }

    @Transaction
    suspend fun mergeBackupData(
        transactions: List<TransactionEntity>,
        budgets: List<CategoryBudgetEntity>
    ) {
        insertTransactions(transactions.map { it.copy(id = 0) })
        upsertBudgets(budgets)
    }
}
