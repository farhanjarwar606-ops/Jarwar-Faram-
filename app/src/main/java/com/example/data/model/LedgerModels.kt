package com.example.data.model

data class FarmerLedgerSummary(
    val farmer: Farmer,
    val grossIncome: Double, // 50% from assigned bills + share from collective bills
    val chunaiMazdoori: Double, // 50% from assigned bills + share from collective bills
    val directExpenses: Double, // Direct farm expenses charged to farmer
    val cashTaken: Double, // Cash advances / withdrawals
    val netIncome: Double, // grossIncome - chunaiMazdoori - directExpenses - cashTaken
    val totalWasooliPaid: Double, // Wasooli / payments made by farmer
    val finalBalance: Double, // netIncome - totalWasooliPaid (Positive = zamindar owes farmer, Negative = farmer owes zamindar)
    val totalWeightKg: Double,
    val billCount: Int
)

data class ZamindarLedgerSummary(
    val grossIncome: Double, // 50% of ALL crop sale bills
    val chunaiMazdoori: Double, // 50% of all bills mazdoori
    val farmExpenses: Double, // Fertilizer, seeds, diesel, tube-well, machinery
    val personalExpenses: Double, // Personal/household expenses
    val cashTaken: Double, // Cash withdrawals from farm income
    val totalExpensesAndCash: Double, // chunaiMazdoori + farmExpenses + personalExpenses + cashTaken
    val netIncome: Double // grossIncome - totalExpensesAndCash
)

data class DashboardSummary(
    val totalFarmIncome: Double,
    val farmerGrossIncome: Double, // 50%
    val zamindarGrossIncome: Double, // 50%
    val totalFarmerExpenses: Double, // Mazdoori + Direct Expenses + Cash
    val totalZamindarExpenses: Double, // Mazdoori + Farm Expenses + Personal + Cash
    val farmerNetIncome: Double,
    val zamindarNetIncome: Double,
    val totalCropWeightKg: Double,
    val activeFarmersCount: Int,
    val activeSeasonsCount: Int,
    val farmerLedgers: List<FarmerLedgerSummary>,
    val zamindarSummary: ZamindarLedgerSummary
)

data class SeasonAccountingSummary(
    val season: Season,
    val totalSales: Double,
    val farmerGrossIncome: Double,
    val zamindarGrossIncome: Double,
    val farmerExpenses: Double,
    val zamindarExpenses: Double,
    val farmerNetIncome: Double,
    val zamindarNetIncome: Double,
    val totalWeightKg: Double,
    val cropWiseWeightKg: Map<String, Double>,
    val billsCount: Int,
    val farmerSummaries: List<FarmerLedgerSummary>
)

data class LedgerTransaction(
    val id: String,
    val date: Long,
    val title: String,
    val categoryName: String,
    val creditAmount: Double = 0.0, // Income added
    val debitAmount: Double = 0.0, // Expense / Cash / Mazdoori deducted
    val balanceAfter: Double = 0.0,
    val referenceType: String, // "BILL", "MAZDOORI", "EXPENSE", "CASH", "WASOOLI"
    val referenceId: String? = null,
    val notes: String = ""
)

enum class SettlementStatus {
    PAYABLE_TO_FARMER,       // Profit / Amount Payable to Farmer (Balance > 0)
    RECEIVABLE_FROM_FARMER,  // Loss / Amount Receivable from Farmer (Balance < 0)
    SETTLED                  // Account Settled (Balance == 0)
}

data class SettlementTransactionItem(
    val id: String,
    val date: Long,
    val transactionType: String,
    val description: String,
    val quantity: String = "-",
    val rate: String = "-",
    val debit: Double = 0.0,
    val credit: Double = 0.0,
    val runningBalance: Double = 0.0,
    val referenceType: String = "",
    val referenceId: String? = null,
    val notes: String = ""
)

data class FarmerSettlementBill(
    val settlementNumber: String,
    val settlementDate: Long = System.currentTimeMillis(),
    val companyName: String,
    val farmer: Farmer,
    val seasonId: String?,
    val seasonName: String,
    val cropNames: List<String>,
    val landAcres: Double,
    val villageOrChak: String,
    // Particulars
    val totalCropIncome: Double,
    val totalCashAdvances: Double,
    val totalFertilizer: Double,
    val totalPesticide: Double,
    val totalFertilizerPesticide: Double,
    val totalLabour: Double,
    val totalTractorMachinery: Double,
    val totalIrrigationFuel: Double,
    val totalTransport: Double,
    val totalOtherExpenses: Double,
    val totalFarmingExpenses: Double,
    val totalAdvances: Double,
    val totalDeduction: Double,
    val farmerNetBalance: Double,
    val totalWasooliSettled: Double,
    val finalNetBalance: Double,
    val status: SettlementStatus,
    val transactions: List<SettlementTransactionItem>
)
