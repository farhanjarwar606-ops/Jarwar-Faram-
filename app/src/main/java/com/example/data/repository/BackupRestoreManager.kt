package com.example.data.repository

import android.content.Context
import android.os.Environment
import com.example.data.local.AppDatabase
import com.example.data.model.CropSaleBill
import com.example.data.model.Expense
import com.example.data.model.Farmer
import com.example.data.model.FarmerPayment
import com.example.data.model.Season
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileReader
import java.io.FileWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class KhataBackupData(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val appName: String = "Zamindar Khata",
    val userId: String,
    val farmers: List<Farmer> = emptyList(),
    val seasons: List<Season> = emptyList(),
    val cropSaleBills: List<CropSaleBill> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val farmerPayments: List<FarmerPayment> = emptyList()
)

class BackupRestoreManager(
    private val context: Context,
    private val db: AppDatabase
) {
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val adapter = moshi.adapter(KhataBackupData::class.java).indent("  ")

    suspend fun createBackup(userId: String): Result<File> = withContext(Dispatchers.IO) {
        try {
            val farmers = db.farmerDao().getFarmers(userId).firstOrNull() ?: emptyList()
            val seasons = db.seasonDao().getSeasons(userId).firstOrNull() ?: emptyList()
            val bills = db.cropSaleBillDao().getBills(userId).firstOrNull() ?: emptyList()
            val expenses = db.expenseDao().getExpenses(userId).firstOrNull() ?: emptyList()
            val payments = db.farmerPaymentDao().getPayments(userId).firstOrNull() ?: emptyList()

            val backup = KhataBackupData(
                userId = userId,
                farmers = farmers,
                seasons = seasons,
                cropSaleBills = bills,
                expenses = expenses,
                farmerPayments = payments
            )

            val json = adapter.toJson(backup)

            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Zamindar Khata")
            if (!dir.exists()) {
                dir.mkdirs()
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val file = File(dir, "zamindar_khata_backup_$timestamp.json")
            FileWriter(file).use { it.write(json) }

            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun restoreFromBackupJson(jsonString: String, targetUserId: String): Result<Int> = withContext(Dispatchers.IO) {
        try {
            val backup = adapter.fromJson(jsonString)
                ?: return@withContext Result.failure(Exception("Invalid backup file format."))

            var totalRestored = 0

            val mappedFarmers = backup.farmers.map { it.copy(userId = targetUserId) }
            val mappedSeasons = backup.seasons.map { it.copy(userId = targetUserId) }
            val mappedBills = backup.cropSaleBills.map { it.copy(userId = targetUserId) }
            val mappedExpenses = backup.expenses.map { it.copy(userId = targetUserId) }
            val mappedPayments = backup.farmerPayments.map { it.copy(userId = targetUserId) }

            if (mappedFarmers.isNotEmpty()) {
                db.farmerDao().insertFarmers(mappedFarmers)
                totalRestored += mappedFarmers.size
            }
            if (mappedSeasons.isNotEmpty()) {
                db.seasonDao().insertSeasons(mappedSeasons)
                totalRestored += mappedSeasons.size
            }
            if (mappedBills.isNotEmpty()) {
                db.cropSaleBillDao().insertBills(mappedBills)
                totalRestored += mappedBills.size
            }
            if (mappedExpenses.isNotEmpty()) {
                db.expenseDao().insertExpenses(mappedExpenses)
                totalRestored += mappedExpenses.size
            }
            if (mappedPayments.isNotEmpty()) {
                db.farmerPaymentDao().insertPayments(mappedPayments)
                totalRestored += mappedPayments.size
            }

            Result.success(totalRestored)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAvailableBackups(): List<File> = withContext(Dispatchers.IO) {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "Zamindar Khata")
        if (!dir.exists()) return@withContext emptyList()
        dir.listFiles { file -> file.isFile && file.name.endsWith(".json") }
            ?.sortedByDescending { it.lastModified() } ?: emptyList()
    }
}
