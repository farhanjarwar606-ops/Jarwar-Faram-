package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "farmers")
data class Farmer(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val name: String,
    val phone: String = "",
    val villageOrChak: String = "",
    val landAcres: Double = 0.0,
    val farmerSharePercentage: Double = 50.0,
    val landownerSharePercentage: Double = 50.0,
    val shareOption: String = "FIFTY_FIFTY", // "HUNDRED_FARMER", "FIFTY_FIFTY", "CUSTOM"
    val notes: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "seasons")
data class Season(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val name: String, // e.g. "2026 Cotton Season"
    val year: Int = 2026,
    val cropType: String = "Cotton", // Cotton, Chilli, Wheat, Rice, Other
    val isClosed: Boolean = false,
    val closedAt: Long? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "crop_sale_bills")
data class CropSaleBill(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val billNumber: String,
    val farmerId: String? = null, // null means collective distributed by land ratio
    val farmerName: String,
    val crop: String, // Cotton, Chilli, Wheat, Rice, Other
    val buyerName: String = "",
    val date: Long = System.currentTimeMillis(),
    val seasonId: String,
    val seasonName: String,
    val weightMann: Double = 0.0,
    val weightExtraKg: Double = 0.0,
    val totalWeightKg: Double = 0.0, // weightMann * 40 + weightExtraKg
    val ratePerMann: Double = 0.0, // Rs per 40kg (Mann)
    val totalAmount: Double = 0.0,
    val farmerSharePercentage: Double = 50.0,
    val landownerSharePercentage: Double = 50.0,
    val farmerGrossShare: Double = 0.0,
    val zamindarGrossShare: Double = 0.0,
    // Chunai / Harvesting / Mazdoori split
    val hasMazdoori: Boolean = false,
    val mazdooriTitle: String = "Chunai / Mazdoori",
    val mazdooriAmount: Double = 0.0,
    val mazdooriFarmerShare: Double = 0.0, // 50%
    val mazdooriZamindarShare: Double = 0.0, // 50%
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class ExpenseTargetType {
    FARMER,
    ZAMINDAR
}

enum class ExpenseCategory {
    CHUNAI_MAZDOORI,
    FERTILIZER,
    PESTICIDE_SPRAY,
    SEEDS,
    DIESEL_FUEL,
    TUBEWELL_ELECTRICITY,
    TRACTOR_MACHINERY,
    FARMER_DIRECT_EXPENSE,
    FARMER_CASH_TAKEN,
    ZAMINDAR_FARM_EXPENSE,
    ZAMINDAR_PERSONAL_EXPENSE,
    ZAMINDAR_CASH_TAKEN,
    OTHER
}

@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val targetType: ExpenseTargetType = ExpenseTargetType.FARMER, // FARMER or ZAMINDAR
    val category: ExpenseCategory,
    val farmerId: String? = null, // required if allocated to a farmer
    val farmerName: String? = null,
    val seasonId: String? = null,
    val seasonName: String? = null,
    val title: String,
    val amount: Double,
    val shareOption: String = "HUNDRED_FARMER", // "HUNDRED_FARMER", "FIFTY_FIFTY", "CUSTOM"
    val farmerSharePercentage: Double = 100.0,
    val landownerSharePercentage: Double = 0.0,
    val farmerShareAmount: Double = 0.0,
    val landownerShareAmount: Double = 0.0,
    val date: Long = System.currentTimeMillis(),
    val isCashWithdrawal: Boolean = false,
    val cropSaleBillId: String? = null, // if linked to a crop sale bill mazdoori
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "farmer_payments")
data class FarmerPayment(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val farmerId: String,
    val farmerName: String,
    val seasonId: String? = null,
    val amount: Double,
    val date: Long = System.currentTimeMillis(),
    val paymentMode: String = "Cash", // Cash, Bank, Cheque, Online
    val receiptNumber: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey val userId: String,
    val email: String,
    val fullName: String,
    val phone: String = "",
    val farmName: String = "Zamindar Farm",
    val passwordHash: String,
    val securityQuestion: String = "What is your primary crop?",
    val securityAnswerHash: String = "",
    val isAppLockEnabled: Boolean = false,
    val appLockPinHash: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
