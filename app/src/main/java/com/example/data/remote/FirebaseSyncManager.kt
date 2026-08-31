package com.example.data.remote

import android.util.Log
import com.example.data.local.AppDatabase
import com.example.data.model.CropSaleBill
import com.example.data.model.Expense
import com.example.data.model.Farmer
import com.example.data.model.FarmerPayment
import com.example.data.model.Season
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class FirebaseSyncManager(private val db: AppDatabase) {

    private val firestore by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun syncAll(userId: String): Result<String> = withContext(Dispatchers.IO) {
        val fs = firestore ?: return@withContext Result.success("Offline storage mode active. Data saved locally.")
        try {
            val userDoc = fs.collection("users").document(userId)

            // 1. Sync Farmers
            val localFarmers = db.farmerDao().getFarmers(userId).firstOrNull() ?: emptyList()
            for (farmer in localFarmers) {
                userDoc.collection("farmers").document(farmer.id).set(farmer, SetOptions.merge()).await()
            }

            // Pull cloud farmers
            val remoteFarmersSnapshot = userDoc.collection("farmers").get().await()
            val remoteFarmers = remoteFarmersSnapshot.documents.mapNotNull { it.toObject(Farmer::class.java) }
            if (remoteFarmers.isNotEmpty()) {
                db.farmerDao().insertFarmers(remoteFarmers)
            }

            // 2. Sync Seasons
            val localSeasons = db.seasonDao().getSeasons(userId).firstOrNull() ?: emptyList()
            for (season in localSeasons) {
                userDoc.collection("seasons").document(season.id).set(season, SetOptions.merge()).await()
            }
            val remoteSeasonsSnapshot = userDoc.collection("seasons").get().await()
            val remoteSeasons = remoteSeasonsSnapshot.documents.mapNotNull { it.toObject(Season::class.java) }
            if (remoteSeasons.isNotEmpty()) {
                db.seasonDao().insertSeasons(remoteSeasons)
            }

            // 3. Sync Bills
            val localBills = db.cropSaleBillDao().getBills(userId).firstOrNull() ?: emptyList()
            for (bill in localBills) {
                userDoc.collection("crop_sale_bills").document(bill.id).set(bill, SetOptions.merge()).await()
            }
            val remoteBillsSnapshot = userDoc.collection("crop_sale_bills").get().await()
            val remoteBills = remoteBillsSnapshot.documents.mapNotNull { it.toObject(CropSaleBill::class.java) }
            if (remoteBills.isNotEmpty()) {
                db.cropSaleBillDao().insertBills(remoteBills)
            }

            // 4. Sync Expenses
            val localExpenses = db.expenseDao().getExpenses(userId).firstOrNull() ?: emptyList()
            for (exp in localExpenses) {
                userDoc.collection("expenses").document(exp.id).set(exp, SetOptions.merge()).await()
            }
            val remoteExpensesSnapshot = userDoc.collection("expenses").get().await()
            val remoteExpenses = remoteExpensesSnapshot.documents.mapNotNull { it.toObject(Expense::class.java) }
            if (remoteExpenses.isNotEmpty()) {
                db.expenseDao().insertExpenses(remoteExpenses)
            }

            // 5. Sync Payments
            val localPayments = db.farmerPaymentDao().getPayments(userId).firstOrNull() ?: emptyList()
            for (pay in localPayments) {
                userDoc.collection("farmer_payments").document(pay.id).set(pay, SetOptions.merge()).await()
            }
            val remotePaymentsSnapshot = userDoc.collection("farmer_payments").get().await()
            val remotePayments = remotePaymentsSnapshot.documents.mapNotNull { it.toObject(FarmerPayment::class.java) }
            if (remotePayments.isNotEmpty()) {
                db.farmerPaymentDao().insertPayments(remotePayments)
            }

            Result.success("Cloud database synchronized successfully.")
        } catch (e: Exception) {
            Log.w("FirebaseSync", "Cloud sync exception: ${e.message}")
            Result.success("Local offline data active (${e.localizedMessage ?: "Sync pending"})")
        }
    }
}
