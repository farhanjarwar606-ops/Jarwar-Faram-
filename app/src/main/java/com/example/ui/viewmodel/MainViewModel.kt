package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.CropSaleBill
import com.example.data.model.DashboardSummary
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseTargetType
import com.example.data.model.Farmer
import com.example.data.model.FarmerLedgerSummary
import com.example.data.model.FarmerPayment
import com.example.data.model.FarmerSettlementBill
import com.example.data.model.LedgerTransaction
import com.example.data.model.Season
import com.example.data.model.SeasonAccountingSummary
import com.example.data.model.ZamindarLedgerSummary
import com.example.data.remote.FirebaseSyncManager
import com.example.data.repository.BackupRestoreManager
import com.example.data.repository.KhataRepository
import com.example.util.BillPrinterUtil
import com.example.util.WeightUtil
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    val khataRepo = KhataRepository(db)
    private val syncManager = FirebaseSyncManager(db)
    private val backupManager = BackupRestoreManager(application, db)

    private val _currentUserId = MutableStateFlow("zamindar_owner_1")
    val currentUserId: StateFlow<String> = _currentUserId.asStateFlow()

    private val _farmName = MutableStateFlow("Zamindar Khata")
    val farmName: StateFlow<String> = _farmName.asStateFlow()

    // Global Search Queries
    val farmerSearchQuery = MutableStateFlow("")
    val billSearchQuery = MutableStateFlow("")
    val expenseSearchQuery = MutableStateFlow("")
    val seasonSearchQuery = MutableStateFlow("")
    val wasooliSearchQuery = MutableStateFlow("")

    // Notification / Snackbars
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    fun setUserIdAndFarm(userId: String, farm: String) {
        _currentUserId.value = userId
        _farmName.value = farm
    }

    fun clearMessage() {
        _message.value = null
    }

    // ----------------------------------------------------
    // Observables (Reactive Flows)
    // ----------------------------------------------------
    @OptIn(ExperimentalCoroutinesApi::class)
    val dashboardSummary: StateFlow<DashboardSummary?> = _currentUserId.flatMapLatest { uid ->
        khataRepo.getDashboardSummary(uid)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allFarmers: StateFlow<List<Farmer>> = _currentUserId.flatMapLatest { uid ->
        khataRepo.getFarmers(uid)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredFarmers: StateFlow<List<Farmer>> = combine(allFarmers, farmerSearchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.villageOrChak.contains(query, ignoreCase = true) ||
            it.phone.contains(query)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val farmerLedgerSummaries: StateFlow<List<FarmerLedgerSummary>> = _currentUserId.flatMapLatest { uid ->
        khataRepo.getFarmerLedgerSummaries(uid)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allBills: StateFlow<List<CropSaleBill>> = _currentUserId.flatMapLatest { uid ->
        khataRepo.getBills(uid)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredBills: StateFlow<List<CropSaleBill>> = combine(allBills, billSearchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.billNumber.contains(query, ignoreCase = true) ||
            it.farmerName.contains(query, ignoreCase = true) ||
            it.crop.contains(query, ignoreCase = true) ||
            it.buyerName.contains(query, ignoreCase = true) ||
            it.seasonName.contains(query, ignoreCase = true)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allExpenses: StateFlow<List<Expense>> = _currentUserId.flatMapLatest { uid ->
        khataRepo.getExpenses(uid)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredExpenses: StateFlow<List<Expense>> = combine(allExpenses, expenseSearchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.title.contains(query, ignoreCase = true) ||
            (it.farmerName?.contains(query, ignoreCase = true) == true) ||
            it.notes.contains(query, ignoreCase = true)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allSeasons: StateFlow<List<Season>> = _currentUserId.flatMapLatest { uid ->
        khataRepo.getSeasons(uid)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredSeasons: StateFlow<List<Season>> = combine(allSeasons, seasonSearchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.name.contains(query, ignoreCase = true) ||
            it.cropType.contains(query, ignoreCase = true) ||
            it.year.toString().contains(query)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val allPayments: StateFlow<List<FarmerPayment>> = _currentUserId.flatMapLatest { uid ->
        khataRepo.getPayments(uid)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredPayments: StateFlow<List<FarmerPayment>> = combine(allPayments, wasooliSearchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter {
            it.farmerName.contains(query, ignoreCase = true) ||
            it.receiptNumber.contains(query, ignoreCase = true) ||
            it.notes.contains(query, ignoreCase = true)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val zamindarSummary: StateFlow<ZamindarLedgerSummary?> = _currentUserId.flatMapLatest { uid ->
        khataRepo.getZamindarSummary(uid)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    fun getFarmerTransactions(farmerId: String): Flow<List<LedgerTransaction>> {
        return khataRepo.getFarmerTransactions(_currentUserId.value, farmerId)
    }

    fun getFarmerSummary(farmerId: String): Flow<FarmerLedgerSummary?> {
        return khataRepo.getFarmerLedgerSummary(_currentUserId.value, farmerId)
    }

    fun getFarmerSettlementBill(farmerId: String, seasonId: String? = null): Flow<FarmerSettlementBill?> {
        return khataRepo.getFarmerSettlementBill(
            userId = _currentUserId.value,
            farmerId = farmerId,
            seasonId = seasonId,
            farmName = _farmName.value
        )
    }

    fun getSeasonSummary(seasonId: String): Flow<SeasonAccountingSummary?> {
        return khataRepo.getSeasonSummary(_currentUserId.value, seasonId)
    }

    // ----------------------------------------------------
    // Actions: Farmer Management
    // ----------------------------------------------------
    fun saveFarmer(farmer: Farmer, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            khataRepo.saveFarmer(farmer.copy(userId = _currentUserId.value))
            _message.value = "Farmer \"${farmer.name}\" saved successfully"
            onComplete()
        }
    }

    fun deleteFarmer(farmerId: String, name: String) {
        viewModelScope.launch {
            khataRepo.deleteFarmer(farmerId)
            _message.value = "Farmer \"$name\" deleted"
        }
    }

    // ----------------------------------------------------
    // Actions: Season Management
    // ----------------------------------------------------
    fun saveSeason(season: Season, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            khataRepo.saveSeason(season.copy(userId = _currentUserId.value))
            _message.value = "Season \"${season.name}\" saved"
            onComplete()
        }
    }

    fun toggleSeasonClosed(season: Season) {
        viewModelScope.launch {
            khataRepo.toggleSeasonClosed(season)
            _message.value = if (!season.isClosed) "Season \"${season.name}\" closed" else "Season \"${season.name}\" re-opened"
        }
    }

    fun deleteSeason(seasonId: String, name: String) {
        viewModelScope.launch {
            khataRepo.deleteSeason(seasonId)
            _message.value = "Season \"$name\" deleted"
        }
    }

    // ----------------------------------------------------
    // Actions: Crop Sale Bill (Strict 50/50 & Mazdoori rules)
    // ----------------------------------------------------
    fun saveCropSaleBill(
        bill: CropSaleBill,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            // Calculate accurate weights and shares
            val totalWeightKg = WeightUtil.toTotalKg(bill.weightMann, bill.weightExtraKg)
            val totalAmount = if (bill.totalAmount > 0) bill.totalAmount else WeightUtil.calculateAmount(totalWeightKg, bill.ratePerMann)
            val farmerGross = totalAmount * 0.50
            val zamindarGross = totalAmount * 0.50

            val mazdooriFarmer = if (bill.hasMazdoori) bill.mazdooriAmount * 0.50 else 0.0
            val mazdooriZamindar = if (bill.hasMazdoori) bill.mazdooriAmount * 0.50 else 0.0

            val finalBill = bill.copy(
                userId = _currentUserId.value,
                totalWeightKg = totalWeightKg,
                totalAmount = totalAmount,
                farmerGrossShare = farmerGross,
                zamindarGrossShare = zamindarGross,
                mazdooriFarmerShare = mazdooriFarmer,
                mazdooriZamindarShare = mazdooriZamindar,
                updatedAt = System.currentTimeMillis()
            )

            khataRepo.saveCropSaleBill(finalBill)
            _message.value = "Bill #${finalBill.billNumber} saved (${finalBill.crop})"
            onComplete()
        }
    }

    fun deleteCropSaleBill(billId: String, billNumber: String) {
        viewModelScope.launch {
            khataRepo.deleteCropSaleBill(billId)
            _message.value = "Bill #$billNumber deleted & accounts recalculated"
        }
    }

    // ----------------------------------------------------
    // Actions: Expenses & Cash Withdrawals
    // ----------------------------------------------------
    fun saveExpense(expense: Expense, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            khataRepo.saveExpense(expense.copy(userId = _currentUserId.value))
            _message.value = "${if (expense.isCashWithdrawal) "Cash" else "Expense"} \"${expense.title}\" saved"
            onComplete()
        }
    }

    fun deleteExpense(expenseId: String, title: String) {
        viewModelScope.launch {
            khataRepo.deleteExpense(expenseId)
            _message.value = "Record \"$title\" deleted"
        }
    }

    // ----------------------------------------------------
    // Actions: Farmer Wasooli Payments
    // ----------------------------------------------------
    fun savePayment(payment: FarmerPayment, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            khataRepo.savePayment(payment.copy(userId = _currentUserId.value))
            _message.value = "Wasooli payment of Rs ${payment.amount} recorded"
            onComplete()
        }
    }

    fun deletePayment(paymentId: String) {
        viewModelScope.launch {
            khataRepo.deletePayment(paymentId)
            _message.value = "Payment record removed"
        }
    }

    // ----------------------------------------------------
    // Actions: Cloud Sync & Backup / Restore
    // ----------------------------------------------------
    fun syncCloud() {
        viewModelScope.launch {
            _isSyncing.value = true
            val res = syncManager.syncAll(_currentUserId.value)
            _isSyncing.value = false
            _message.value = res.getOrDefault("Sync complete")
        }
    }

    fun createBackup(onSuccess: (File) -> Unit) {
        viewModelScope.launch {
            val res = backupManager.createBackup(_currentUserId.value)
            res.onSuccess { file ->
                _message.value = "Backup saved to: ${file.name}"
                onSuccess(file)
            }.onFailure {
                _message.value = "Backup failed: ${it.message}"
            }
        }
    }

    fun restoreBackupJson(json: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = backupManager.restoreFromBackupJson(json, _currentUserId.value)
            res.onSuccess { count ->
                _message.value = "Successfully restored $count records!"
                onComplete(true)
            }.onFailure {
                _message.value = "Restore failed: ${it.message}"
                onComplete(false)
            }
        }
    }

    // Sharing & Printing Utilities
    fun shareBill(context: Context, bill: CropSaleBill) {
        val text = BillPrinterUtil.generateBillReceiptText(bill, _farmName.value)
        BillPrinterUtil.shareText(context, "Crop Income Bill #${bill.billNumber} - ${bill.crop}", text)
    }

    fun printCropSaleBill(context: Context, bill: CropSaleBill) {
        viewModelScope.launch {
            val farmer = if (bill.farmerId.isNotBlank()) khataRepo.getFarmerById(bill.farmerId) else null
            val season = if (bill.seasonId.isNotBlank()) khataRepo.getSeasonById(bill.seasonId) else null
            val html = BillPrinterUtil.generateCropIncomeBillHtml(bill, farmer, season, _farmName.value)
            BillPrinterUtil.printHtml(context, "CropIncome_Bill_${bill.billNumber}", html)
        }
    }

    fun shareExpense(context: Context, expense: Expense) {
        val text = BillPrinterUtil.generateExpenseReceiptText(expense, _farmName.value)
        val title = if (expense.isCashWithdrawal) "Cash Advance Voucher" else "Expense Voucher"
        BillPrinterUtil.shareText(context, "$title - ${expense.title}", text)
    }

    fun printExpenseBill(context: Context, expense: Expense) {
        viewModelScope.launch {
            val farmer = expense.farmerId?.let { khataRepo.getFarmerById(it) }
            val season = expense.seasonId?.let { khataRepo.getSeasonById(it) }
            val html = BillPrinterUtil.generateExpenseBillHtml(expense, farmer, season, _farmName.value)
            val docType = if (expense.isCashWithdrawal) "CashAdvance" else "ExpenseBill"
            BillPrinterUtil.printHtml(context, "${docType}_${expense.id.take(6)}", html)
        }
    }

    fun sharePayment(context: Context, payment: FarmerPayment) {
        val text = BillPrinterUtil.generatePaymentReceiptText(payment, _farmName.value)
        BillPrinterUtil.shareText(context, "Payment Receipt - ${payment.farmerName}", text)
    }

    fun printPaymentReceipt(context: Context, payment: FarmerPayment) {
        viewModelScope.launch {
            val farmer = khataRepo.getFarmerById(payment.farmerId)
            val season = if (payment.seasonId.isNotBlank()) khataRepo.getSeasonById(payment.seasonId) else null
            val html = BillPrinterUtil.generatePaymentReceiptHtml(payment, farmer, season, _farmName.value)
            BillPrinterUtil.printHtml(context, "PaymentReceipt_${payment.id.take(6)}", html)
        }
    }

    fun shareFarmerLedger(context: Context, summary: FarmerLedgerSummary) {
        val text = BillPrinterUtil.generateFarmerLedgerText(summary, _farmName.value)
        BillPrinterUtil.shareText(context, "${summary.farmer.name} - Ledger Statement", text)
    }

    fun shareFarmerSettlementBill(context: Context, bill: FarmerSettlementBill) {
        val text = BillPrinterUtil.generateFarmerSettlementBillText(bill)
        BillPrinterUtil.shareText(context, "Settlement Bill - ${bill.farmer.name} (${bill.settlementNumber})", text)
    }

    fun printFarmerSettlementBill(context: Context, bill: FarmerSettlementBill) {
        BillPrinterUtil.printSettlementBill(context, bill)
    }

    fun shareZamindarLedger(context: Context, summary: ZamindarLedgerSummary) {
        val text = BillPrinterUtil.generateZamindarLedgerText(summary, _farmName.value)
        BillPrinterUtil.shareText(context, "Jarwar Agriculture Farm Statement", text)
    }
}
