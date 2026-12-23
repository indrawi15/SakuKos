package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Calendar

@Database(
    entities = [
        TransactionEntity::class,
        CategoryBudgetEntity::class,
        AppSettingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SakuKosDatabase : RoomDatabase() {
    abstract fun sakuKosDao(): SakuKosDao

    companion object {
        @Volatile
        private var INSTANCE: SakuKosDatabase? = null

        fun getInstance(context: Context): SakuKosDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SakuKosDatabase::class.java,
                    "sakukos_local.db"
                )
                    .addCallback(SeedDatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class SeedDatabaseCallback(private val appContext: Context) : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    val dao = getInstance(appContext).sakuKosDao()
                    seedInitialData(dao)
                }
            }
        }

        private suspend fun seedInitialData(dao: SakuKosDao) {
            dao.upsertSettings(
                AppSettingEntity(
                    id = 1,
                    dailySafeLimit = 90_000L,
                    remainingDaysInMonth = 10,
                    lastBackupTimestamp = 0L
                )
            )
            dao.upsertBudgets(
                listOf(
                    CategoryBudgetEntity(FinanceCategory.MAKAN.key, 1_200_000L),
                    CategoryBudgetEntity(FinanceCategory.KOS.key, 500_000L),
                    CategoryBudgetEntity(FinanceCategory.TRANSPORT.key, 300_000L),
                    CategoryBudgetEntity(FinanceCategory.LAINNYA.key, 250_000L)
                )
            )

            // Seed timestamps matching Des 2026 in design/Ringkasan_Keuangan.html
            fun decTimestamp(day: Int, hour: Int, minute: Int): Long =
                Calendar.getInstance().apply {
                    set(2026, Calendar.DECEMBER, day, hour, minute, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis

            val seedTransactions = listOf(
                // 6 visible recent transactions exactly from Ringkasan_Keuangan.html
                TransactionEntity(
                    title = "Makan Siang",
                    amount = 25_000L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.MAKAN.key,
                    paymentMethod = "GoPay",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(22, 12, 15),
                    timeLabel = "Hari ini, 12:15",
                    note = "Nasi padang deket kos"
                ),
                TransactionEntity(
                    title = "GoRide Kampus",
                    amount = 16_000L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.TRANSPORT.key,
                    paymentMethod = "GoPay",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(21, 8, 20),
                    timeLabel = "Kemarin, 08:20",
                    note = "Berangkat kuliah pagi"
                ),
                TransactionEntity(
                    title = "Token Listrik",
                    amount = 102_500L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.UTILITAS.key,
                    paymentMethod = "BCA",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(20, 19, 40),
                    timeLabel = "20 Des",
                    note = "Token PLN 100rb + admin"
                ),
                TransactionEntity(
                    title = "Freelance Poster",
                    amount = 350_000L,
                    type = TransactionType.INCOME.value,
                    categoryKey = FinanceCategory.FREELANCE.key,
                    paymentMethod = "BCA",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(19, 16, 10),
                    timeLabel = "19 Des",
                    note = "Desain poster event UKM"
                ),
                TransactionEntity(
                    title = "Kopi Susu",
                    amount = 18_000L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.KOPI.key,
                    paymentMethod = "Tunai",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(19, 14, 5),
                    timeLabel = "19 Des",
                    note = "Es kopi gula aren"
                ),
                TransactionEntity(
                    title = "Laundry Kiloan",
                    amount = 28_000L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.LAUNDRY.key,
                    paymentMethod = "Tunai",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(18, 17, 30),
                    timeLabel = "18 Des",
                    note = "Cuci setrika 4 kg"
                ),
                // Earlier December entries so totals reconcile 100% mathematically with the Stitch hero card:
                // Pemasukan: 2.900.000 + 350.000 = 3.250.000
                // Makan (+Kopi): 25.000 + 18.000 + 437.000 + 300.000 = 780.000
                // Kos (+Listrik/Laundry): 102.500 + 28.000 + 319.500 = 450.000
                // Transport: 16.000 + 159.000 = 175.000
                // Total Pengeluaran: 780.000 + 450.000 + 175.000 = 1.405.000
                // Saldo: 3.250.000 - 1.405.000 = 1.845.000
                TransactionEntity(
                    title = "Belanja Dapur & Makan",
                    amount = 437_000L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.MAKAN.key,
                    paymentMethod = "Tunai",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(14, 10, 0),
                    timeLabel = "14 Des",
                    note = "Stok beras, telur & lauk"
                ),
                TransactionEntity(
                    title = "Bensin & GoRide Awal Bulan",
                    amount = 159_000L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.TRANSPORT.key,
                    paymentMethod = "GoPay",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(10, 9, 15),
                    timeLabel = "10 Des",
                    note = "Komuter kampus 1-10 Des"
                ),
                TransactionEntity(
                    title = "Langganan Katering",
                    amount = 300_000L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.MAKAN.key,
                    paymentMethod = "BCA",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(5, 11, 0),
                    timeLabel = "5 Des",
                    note = "Makan malam paket hemat"
                ),
                TransactionEntity(
                    title = "Iuran Kos & WiFi",
                    amount = 319_500L,
                    type = TransactionType.EXPENSE.value,
                    categoryKey = FinanceCategory.KOS.key,
                    paymentMethod = "BCA",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(2, 13, 0),
                    timeLabel = "2 Des",
                    note = "Sisa iuran kos + WiFi"
                ),
                TransactionEntity(
                    title = "Uang Bulanan & Kiriman",
                    amount = 2_900_000L,
                    type = TransactionType.INCOME.value,
                    categoryKey = FinanceCategory.UANG_SAKU.key,
                    paymentMethod = "BCA",
                    yearMonth = "2026-12",
                    timestampMillis = decTimestamp(1, 8, 0),
                    timeLabel = "1 Des",
                    note = "Kiriman bulanan orang tua"
                )
            )
            dao.insertTransactions(seedTransactions)
        }
    }
}
