package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType(val value: String) {
    EXPENSE("out"),
    INCOME("in");

    companion object {
        fun fromValue(value: String): TransactionType =
            if (value == INCOME.value) INCOME else EXPENSE
    }
}

enum class FinanceCategory(
    val key: String,
    val label: String,
    val isExpense: Boolean,
    val isSecondaryTone: Boolean = false
) {
    MAKAN("makan", "Makan", isExpense = true),
    KOS("kos", "Kos", isExpense = true, isSecondaryTone = true),
    TRANSPORT("transport", "Transport", isExpense = true),
    KOPI("kopi", "Kopi", isExpense = true),
    UTILITAS("utilitas", "Listrik", isExpense = true, isSecondaryTone = true),
    LAUNDRY("laundry", "Laundry", isExpense = true, isSecondaryTone = true),
    LAINNYA("lainnya", "Lainnya", isExpense = true),
    FREELANCE("freelance", "Freelance", isExpense = false),
    UANG_SAKU("uang_saku", "Uang Saku", isExpense = false),
    GAJI("gaji", "Gaji", isExpense = false),
    PEMASUKAN_LAIN("pemasukan_lain", "Lainnya", isExpense = false);

    /** Maps sub-categories like Kopi/Listrik/Laundry into primary budget buckets for the 3-card grid & report */
    val budgetGroupKey: String
        get() = when (this) {
            MAKAN, KOPI -> MAKAN.key
            KOS, UTILITAS, LAUNDRY -> KOS.key
            TRANSPORT -> TRANSPORT.key
            LAINNYA -> LAINNYA.key
            else -> key
        }

    companion object {
        fun fromKey(key: String): FinanceCategory =
            entries.firstOrNull { it.key == key } ?: LAINNYA

        val expenseBudgetGroups = listOf(MAKAN, KOS, TRANSPORT)
        val expensePickerItems = listOf(MAKAN, KOS, TRANSPORT, KOPI, UTILITAS, LAUNDRY, LAINNYA)
        val incomePickerItems = listOf(FREELANCE, UANG_SAKU, GAJI, PEMASUKAN_LAIN)
    }
}

val DefaultPaymentMethods = listOf("GoPay", "BCA", "Tunai", "QRIS", "OVO")

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Long,
    val type: String, // "out" or "in"
    val categoryKey: String,
    val paymentMethod: String,
    val yearMonth: String, // e.g. "2026-12"
    val timestampMillis: Long,
    val timeLabel: String, // e.g. "Hari ini, 12:15", "Kemarin, 08:20", "20 Des"
    val note: String = ""
) {
    val txType: TransactionType
        get() = TransactionType.fromValue(type)

    val category: FinanceCategory
        get() = FinanceCategory.fromKey(categoryKey)
}

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey val categoryKey: String,
    val monthlyLimit: Long
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey val id: Int = 1,
    val dailySafeLimit: Long = 90_000L,
    val remainingDaysInMonth: Int = 10,
    val lastBackupTimestamp: Long = 0L
)
