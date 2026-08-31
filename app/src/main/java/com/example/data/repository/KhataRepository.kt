package com.example.data.repository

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
import com.example.data.model.SettlementStatus
import com.example.data.model.SettlementTransactionItem
import com.example.data.model.ZamindarLedgerSummary
import com.example.util.CurrencyUtil
import com.example.util.DateUtil
import com.example.util.WeightUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

class KhataRepository(private val db: AppDatabase) {

    private val farmerDao = db.farmerDao()
    private val seasonDao = db.seasonDao()
    private val billDao = db.cropSaleBillDao()
    private val expenseDao = db.expenseDao()
    private val paymentDao = db.farmerPaymentDao()

    // ----------------------------------------------------
    // Flows
    // ----------------------------------------------------
    fun getFarmers(userId: String): Flow<List<Farmer>> = farmerDao.getFarmers(userId)

    fun getSeasons(userId: String): Flow<List<Season>> = seasonDao.getSeasons(userId)

    fun getBills(userId: String): Flow<List<CropSaleBill>> = billDao.getBills(userId)

    fun getExpenses(userId: String): Flow<List<Expense>> = expenseDao.getExpenses(userId)

    fun getPayments(userId: String): Flow<List<FarmerPayment>> = paymentDao.getPayments(userId)

    // ----------------------------------------------------
    // Dashboard Reactive Summary Flow
    // ----------------------------------------------------
    fun getDashboardSummary(userId: String): Flow<DashboardSummary> {
        return combine(
            farmerDao.getFarmers(userId),
            seasonDao.getSeasons(userId),
            billDao.getBills(userId),
            expenseDao.getExpenses(userId),
            paymentDao.getPayments(userId)
        ) { farmers, seasons, bills, expenses, payments ->
            calculateDashboardSummary(farmers, seasons, bills, expenses, payments)
        }
    }

    // ----------------------------------------------------
    // Farmer Ledger Reactive Summary Flow
    // ----------------------------------------------------
    fun getFarmerLedgerSummaries(userId: String): Flow<List<FarmerLedgerSummary>> {
        return combine(
            farmerDao.getFarmers(userId),
            billDao.getBills(userId),
            expenseDao.getExpenses(userId),
            paymentDao.getPayments(userId)
        ) { farmers, bills, expenses, payments ->
            farmers.map { farmer ->
                calculateFarmerLedger(farmer, farmers, bills, expenses, payments)
            }
        }
    }

    fun getFarmerLedgerSummary(userId: String, farmerId: String): Flow<FarmerLedgerSummary?> {
        return combine(
            farmerDao.getFarmers(userId),
            billDao.getBills(userId),
            expenseDao.getExpenses(userId),
            paymentDao.getPayments(userId)
        ) { farmers, bills, expenses, payments ->
            val farmer = farmers.find { it.id == farmerId } ?: return@combine null
            calculateFarmerLedger(farmer, farmers, bills, expenses, payments)
        }
    }

    // ----------------------------------------------------
    // Detailed Transactions for a Farmer
    // ----------------------------------------------------
    fun getFarmerTransactions(userId: String, farmerId: String): Flow<List<LedgerTransaction>> {
        return combine(
            farmerDao.getFarmers(userId),
            billDao.getBills(userId),
            expenseDao.getExpenses(userId),
            paymentDao.getPayments(userId)
        ) { farmers, bills, expenses, payments ->
            val farmer = farmers.find { it.id == farmerId } ?: return@combine emptyList()
            val totalAcres = farmers.sumOf { it.landAcres }.coerceAtLeast(0.001)
            val ratio = farmer.landAcres / totalAcres

            val txList = mutableListOf<LedgerTransaction>()

            // 1. Crop Sale Bills
            bills.forEach { bill ->
                if (bill.farmerId == farmerId) {
                    val fSharePct = if (bill.farmerSharePercentage > 0) bill.farmerSharePercentage else farmer.farmerSharePercentage
                    txList.add(
                        LedgerTransaction(
                            id = "bill_${bill.id}",
                            date = bill.date,
                            title = "Crop Sale: ${bill.crop} (${bill.billNumber})",
                            categoryName = "Crop Sale (${fSharePct.toInt()}% Share)",
                            creditAmount = bill.farmerGrossShare,
                            debitAmount = 0.0,
                            referenceType = "BILL",
                            referenceId = bill.id,
                            notes = "Rate: Rs ${bill.ratePerMann}/M, Weight: ${bill.weightMann}M ${bill.weightExtraKg}Kg. Buyer: ${bill.buyerName}"
                        )
                    )
                    // If mazdoori exists on this specific farmer's bill -> deducted ONLY from this farmer!
                    if (bill.hasMazdoori && bill.mazdooriFarmerShare > 0) {
                        txList.add(
                            LedgerTransaction(
                                id = "mazdoori_${bill.id}",
                                date = bill.date,
                                title = "${bill.mazdooriTitle} (${bill.crop})",
                                categoryName = "Chunai / Mazdoori (${fSharePct.toInt()}%)",
                                creditAmount = 0.0,
                                debitAmount = bill.mazdooriFarmerShare,
                                referenceType = "MAZDOORI",
                                referenceId = bill.id,
                                notes = "Bill No: ${bill.billNumber} (Farmer ${fSharePct.toInt()}% share)"
                            )
                        )
                    }
                } else if (bill.farmerId == null) {
                    // Collective bill distributed by land ratio
                    val fRatio = farmer.farmerSharePercentage / 100.0
                    val allocatedIncome = (bill.totalAmount * fRatio) * ratio
                    txList.add(
                        LedgerTransaction(
                            id = "bill_collective_${bill.id}_$farmerId",
                            date = bill.date,
                            title = "Collective Sale: ${bill.crop} (${bill.billNumber})",
                            categoryName = "Collective Crop Sale (${String.format("%.1f", ratio * 100)}%)",
                            creditAmount = allocatedIncome,
                            debitAmount = 0.0,
                            referenceType = "BILL",
                            referenceId = bill.id,
                            notes = "Land Share (${farmer.landAcres}/$totalAcres Acres @ ${farmer.farmerSharePercentage.toInt()}%)"
                        )
                    )
                    if (bill.hasMazdoori && bill.mazdooriAmount > 0) {
                        val allocatedMazdoori = (bill.mazdooriAmount * fRatio) * ratio
                        txList.add(
                            LedgerTransaction(
                                id = "mazdoori_collective_${bill.id}_$farmerId",
                                date = bill.date,
                                title = "Collective Mazdoori (${bill.crop})",
                                categoryName = "Chunai / Mazdoori",
                                creditAmount = 0.0,
                                debitAmount = allocatedMazdoori,
                                referenceType = "MAZDOORI",
                                referenceId = bill.id,
                                notes = "Land share of Mazdoori on Bill ${bill.billNumber}"
                            )
                        )
                    }
                }
            }

            // 2. Direct Farmer Expenses & Cash Taken
            expenses.filter { it.farmerId == farmerId }.forEach { exp ->
                if (exp.cropSaleBillId == null) { // avoid duplicating bill mazdoori if stored as expense
                    val fShare = if (exp.farmerShareAmount > 0) exp.farmerShareAmount
                    else if (exp.farmerSharePercentage > 0) exp.amount * (exp.farmerSharePercentage / 100.0)
                    else if (exp.targetType == ExpenseTargetType.FARMER) exp.amount
                    else 0.0

                    if (fShare > 0) {
                        val splitNote = if (exp.farmerSharePercentage in 0.01..99.99) {
                            " (${exp.farmerSharePercentage.toInt()}% Share of Rs ${CurrencyUtil.formatRs(exp.amount)})"
                        } else ""
                        txList.add(
                            LedgerTransaction(
                                id = "exp_${exp.id}",
                                date = exp.date,
                                title = "${exp.title}$splitNote",
                                categoryName = if (exp.isCashWithdrawal) "Cash Taken" else exp.category.name.replace("_", " "),
                                creditAmount = 0.0,
                                debitAmount = fShare,
                                referenceType = if (exp.isCashWithdrawal) "CASH" else "EXPENSE",
                                referenceId = exp.id,
                                notes = exp.notes
                            )
                        )
                    }
                }
            }

            // 3. Wasooli Payments
            payments.filter { it.farmerId == farmerId }.forEach { p ->
                txList.add(
                    LedgerTransaction(
                        id = "wasooli_${p.id}",
                        date = p.date,
                        title = "Wasooli / Payment Received (${p.paymentMode})",
                        categoryName = "Wasooli Payment",
                        creditAmount = 0.0,
                        debitAmount = p.amount,
                        referenceType = "WASOOLI",
                        referenceId = p.id,
                        notes = p.notes
                    )
                )
            }

            // Sort ascending by date for running balance, then reverse for display
            txList.sortBy { it.date }
            var runningBalance = 0.0
            val withRunningBalance = txList.map { tx ->
                runningBalance += (tx.creditAmount - tx.debitAmount)
                tx.copy(balanceAfter = runningBalance)
            }

            withRunningBalance.reversed()
        }
    }

    // ----------------------------------------------------
    // Professional Farmer Account Summary & Settlement Bill Flow
    // ----------------------------------------------------
    fun getFarmerSettlementBill(
        userId: String,
        farmerId: String,
        seasonId: String? = null,
        farmName: String = "Zamindar Farm Management"
    ): Flow<FarmerSettlementBill?> {
        return combine(
            farmerDao.getFarmers(userId),
            billDao.getBills(userId),
            expenseDao.getExpenses(userId),
            paymentDao.getPayments(userId),
            seasonDao.getSeasons(userId)
        ) { farmers, allBills, allExpenses, allPayments, allSeasons ->
            val farmer = farmers.find { it.id == farmerId } ?: return@combine null
            val season = if (!seasonId.isNullOrBlank()) allSeasons.find { it.id == seasonId } else null

            val bills = if (!seasonId.isNullOrBlank()) allBills.filter { it.seasonId == seasonId } else allBills
            val expenses = if (!seasonId.isNullOrBlank()) allExpenses.filter { it.seasonId == seasonId || (it.seasonId == null && it.farmerId == farmerId) } else allExpenses
            val payments = if (!seasonId.isNullOrBlank()) allPayments.filter { it.seasonId == seasonId || it.seasonId == null } else allPayments

            calculateFarmerSettlementBill(
                farmer = farmer,
                allFarmers = farmers,
                bills = bills,
                expenses = expenses,
                payments = payments,
                season = season,
                farmName = farmName
            )
        }
    }

    // ----------------------------------------------------
    // Zamindar Ledger Flow
    // ----------------------------------------------------
    fun getZamindarSummary(userId: String): Flow<ZamindarLedgerSummary> {
        return combine(
            billDao.getBills(userId),
            expenseDao.getExpenses(userId)
        ) { bills, expenses ->
            calculateZamindarLedger(bills, expenses)
        }
    }

    // ----------------------------------------------------
    // Season Detail Summary Flow
    // ----------------------------------------------------
    fun getSeasonSummary(userId: String, seasonId: String): Flow<SeasonAccountingSummary?> {
        return combine(
            seasonDao.getSeasons(userId),
            farmerDao.getFarmers(userId),
            billDao.getBillsBySeason(userId, seasonId),
            expenseDao.getExpenses(userId),
            paymentDao.getPayments(userId)
        ) { seasons, farmers, seasonBills, expenses, payments ->
            val season = seasons.find { it.id == seasonId } ?: return@combine null

            val totalSales = seasonBills.sumOf { it.totalAmount }
            val farmerGross = seasonBills.sumOf { it.farmerGrossShare }
            val zamindarGross = seasonBills.sumOf { it.zamindarGrossShare }

            val mazdooriFarmer = seasonBills.sumOf { if (it.hasMazdoori) it.mazdooriFarmerShare else 0.0 }
            val mazdooriZamindar = seasonBills.sumOf { if (it.hasMazdoori) it.mazdooriZamindarShare else 0.0 }

            val seasonExpenses = expenses.filter { it.seasonId == seasonId }
            val farmerDirectExp = seasonExpenses.filter { it.farmerId != null && !it.isCashWithdrawal }.sumOf { exp ->
                if (exp.farmerShareAmount > 0) exp.farmerShareAmount
                else if (exp.farmerSharePercentage > 0) exp.amount * (exp.farmerSharePercentage / 100.0)
                else if (exp.targetType == ExpenseTargetType.FARMER) exp.amount
                else 0.0
            }
            val farmerCash = seasonExpenses.filter { it.farmerId != null && it.isCashWithdrawal }.sumOf { exp ->
                if (exp.farmerShareAmount > 0) exp.farmerShareAmount
                else if (exp.farmerSharePercentage > 0) exp.amount * (exp.farmerSharePercentage / 100.0)
                else if (exp.targetType == ExpenseTargetType.FARMER) exp.amount
                else 0.0
            }
            val zamindarFarmExp = seasonExpenses.filter { !it.isCashWithdrawal && it.category != ExpenseCategory.ZAMINDAR_PERSONAL_EXPENSE }.sumOf { exp ->
                if (exp.landownerShareAmount > 0) exp.landownerShareAmount
                else if (exp.landownerSharePercentage > 0) exp.amount * (exp.landownerSharePercentage / 100.0)
                else if (exp.targetType == ExpenseTargetType.ZAMINDAR) exp.amount
                else 0.0
            }
            val zamindarCash = seasonExpenses.filter { it.isCashWithdrawal }.sumOf { exp ->
                if (exp.targetType == ExpenseTargetType.ZAMINDAR) exp.amount
                else if (exp.landownerShareAmount > 0) exp.landownerShareAmount
                else if (exp.landownerSharePercentage > 0) exp.amount * (exp.landownerSharePercentage / 100.0)
                else 0.0
            }

            val farmerTotalExp = mazdooriFarmer + farmerDirectExp + farmerCash
            val zamindarTotalExp = mazdooriZamindar + zamindarFarmExp + zamindarCash

            val totalWeight = seasonBills.sumOf { it.totalWeightKg }
            val cropWiseWeight = seasonBills.groupBy { it.crop }.mapValues { entry -> entry.value.sumOf { it.totalWeightKg } }

            val farmerSummaries = farmers.map { farmer ->
                calculateFarmerLedger(farmer, farmers, seasonBills, seasonExpenses, payments)
            }

            SeasonAccountingSummary(
                season = season,
                totalSales = totalSales,
                farmerGrossIncome = farmerGross,
                zamindarGrossIncome = zamindarGross,
                farmerExpenses = farmerTotalExp,
                zamindarExpenses = zamindarTotalExp,
                farmerNetIncome = farmerGross - farmerTotalExp,
                zamindarNetIncome = zamindarGross - zamindarTotalExp,
                totalWeightKg = totalWeight,
                cropWiseWeightKg = cropWiseWeight,
                billsCount = seasonBills.size,
                farmerSummaries = farmerSummaries
            )
        }
    }

    // ----------------------------------------------------
    // Internal Core Calculation Functions
    // ----------------------------------------------------
    private fun calculateDashboardSummary(
        farmers: List<Farmer>,
        seasons: List<Season>,
        bills: List<CropSaleBill>,
        expenses: List<Expense>,
        payments: List<FarmerPayment>
    ): DashboardSummary {
        val totalFarmIncome = bills.sumOf { it.totalAmount }
        val farmerGrossIncome = bills.sumOf { it.farmerGrossShare }
        val zamindarGrossIncome = bills.sumOf { it.zamindarGrossShare }

        val farmerLedgers = farmers.map { farmer ->
            calculateFarmerLedger(farmer, farmers, bills, expenses, payments)
        }

        val zamindarSummary = calculateZamindarLedger(bills, expenses)

        val totalFarmerExpenses = farmerLedgers.sumOf { it.chunaiMazdoori + it.directExpenses + it.cashTaken }
        val totalZamindarExpenses = zamindarSummary.totalExpensesAndCash

        val farmerNetIncome = farmerGrossIncome - totalFarmerExpenses
        val zamindarNetIncome = zamindarGrossIncome - totalZamindarExpenses
        val totalCropWeightKg = bills.sumOf { it.totalWeightKg }

        return DashboardSummary(
            totalFarmIncome = totalFarmIncome,
            farmerGrossIncome = farmerGrossIncome,
            zamindarGrossIncome = zamindarGrossIncome,
            totalFarmerExpenses = totalFarmerExpenses,
            totalZamindarExpenses = totalZamindarExpenses,
            farmerNetIncome = farmerNetIncome,
            zamindarNetIncome = zamindarNetIncome,
            totalCropWeightKg = totalCropWeightKg,
            activeFarmersCount = farmers.count { it.isActive },
            activeSeasonsCount = seasons.count { !it.isClosed },
            farmerLedgers = farmerLedgers,
            zamindarSummary = zamindarSummary
        )
    }

    private fun calculateFarmerLedger(
        farmer: Farmer,
        allFarmers: List<Farmer>,
        bills: List<CropSaleBill>,
        expenses: List<Expense>,
        payments: List<FarmerPayment>
    ): FarmerLedgerSummary {
        val totalAcres = allFarmers.sumOf { it.landAcres }.coerceAtLeast(0.001)
        val ratio = farmer.landAcres / totalAcres

        var grossIncome = 0.0
        var chunaiMazdoori = 0.0
        var weightKg = 0.0
        var billCount = 0

        bills.forEach { bill ->
            if (bill.farmerId == farmer.id) {
                // Belong to this specific farmer
                grossIncome += bill.farmerGrossShare
                if (bill.hasMazdoori) {
                    // MUST be deducted ONLY from this farmer
                    chunaiMazdoori += bill.mazdooriFarmerShare
                }
                weightKg += bill.totalWeightKg
                billCount++
            } else if (bill.farmerId == null) {
                // Collective crop bill
                val fRatio = farmer.farmerSharePercentage / 100.0
                val collectiveFarmerShare = bill.totalAmount * fRatio
                grossIncome += (collectiveFarmerShare * ratio)
                if (bill.hasMazdoori && bill.mazdooriAmount > 0) {
                    val collectiveMazdoori = bill.mazdooriAmount * fRatio
                    chunaiMazdoori += (collectiveMazdoori * ratio)
                }
                weightKg += (bill.totalWeightKg * ratio)
                billCount++
            }
        }

        val directExpenses = expenses
            .filter { it.farmerId == farmer.id && !it.isCashWithdrawal && it.cropSaleBillId == null }
            .sumOf { exp ->
                if (exp.farmerShareAmount > 0) exp.farmerShareAmount
                else if (exp.farmerSharePercentage > 0) exp.amount * (exp.farmerSharePercentage / 100.0)
                else if (exp.targetType == ExpenseTargetType.FARMER) exp.amount
                else 0.0
            }

        val cashTaken = expenses
            .filter { it.farmerId == farmer.id && it.isCashWithdrawal }
            .sumOf { exp ->
                if (exp.farmerShareAmount > 0) exp.farmerShareAmount
                else if (exp.farmerSharePercentage > 0) exp.amount * (exp.farmerSharePercentage / 100.0)
                else if (exp.targetType == ExpenseTargetType.FARMER) exp.amount
                else 0.0
            }

        val netIncome = grossIncome - chunaiMazdoori - directExpenses - cashTaken

        val totalWasooli = payments
            .filter { it.farmerId == farmer.id }
            .sumOf { it.amount }

        val finalBalance = netIncome - totalWasooli

        return FarmerLedgerSummary(
            farmer = farmer,
            grossIncome = grossIncome,
            chunaiMazdoori = chunaiMazdoori,
            directExpenses = directExpenses,
            cashTaken = cashTaken,
            netIncome = netIncome,
            totalWasooliPaid = totalWasooli,
            finalBalance = finalBalance,
            totalWeightKg = weightKg,
            billCount = billCount
        )
    }

    private fun calculateFarmerSettlementBill(
        farmer: Farmer,
        allFarmers: List<Farmer>,
        bills: List<CropSaleBill>,
        expenses: List<Expense>,
        payments: List<FarmerPayment>,
        season: Season?,
        farmName: String
    ): FarmerSettlementBill {
        val txList = mutableListOf<SettlementTransactionItem>()
        val cropNamesSet = mutableSetOf<String>()

        var totalCropIncome = 0.0
        var totalLabourMazdooriBills = 0.0

        // 1. Process Bills (Direct & Collective)
        val directBills = bills.filter { it.farmerId == farmer.id }
        directBills.forEach { bill ->
            cropNamesSet.add(bill.crop)
            totalCropIncome += bill.farmerGrossShare
            val fPct = bill.farmerSharePercentage.toInt()

            txList.add(
                SettlementTransactionItem(
                    id = "bill_${bill.id}",
                    date = bill.date,
                    transactionType = "Crop Sale",
                    description = "${bill.crop} Sale (Bill #${bill.billNumber})",
                    quantity = WeightUtil.formatMannKg(bill.totalWeightKg),
                    rate = "Rs ${CurrencyUtil.formatRs(bill.ratePerMann)}/Mann",
                    debit = 0.0,
                    credit = bill.farmerGrossShare,
                    referenceType = "BILL",
                    referenceId = bill.id,
                    notes = "$fPct% Share • Buyer: ${bill.buyerName.ifEmpty { "Arthi / Market" }}"
                )
            )

            if (bill.hasMazdoori && bill.mazdooriFarmerShare > 0) {
                totalLabourMazdooriBills += bill.mazdooriFarmerShare
                txList.add(
                    SettlementTransactionItem(
                        id = "mazdoori_${bill.id}",
                        date = bill.date,
                        transactionType = "Labour",
                        description = "Chunai / Mazdoori (${bill.crop} - Bill #${bill.billNumber})",
                        quantity = "-",
                        rate = "-",
                        debit = bill.mazdooriFarmerShare,
                        credit = 0.0,
                        referenceType = "MAZDOORI",
                        referenceId = bill.id,
                        notes = "$fPct% Harvesting Labour Share"
                    )
                )
            }
        }

        // Collective bills
        val collectiveBills = bills.filter { it.farmerId == null }
        if (collectiveBills.isNotEmpty()) {
            val totalAcres = allFarmers.sumOf { it.landAcres }
            val ratio = if (totalAcres > 0) farmer.landAcres / totalAcres else 0.0
            val fRatio = farmer.farmerSharePercentage / 100.0

            collectiveBills.forEach { bill ->
                cropNamesSet.add(bill.crop)
                val allocatedIncome = (bill.totalAmount * fRatio) * ratio
                totalCropIncome += allocatedIncome
                val allocatedWeight = bill.totalWeightKg * ratio

                txList.add(
                    SettlementTransactionItem(
                        id = "bill_collective_${bill.id}",
                        date = bill.date,
                        transactionType = "Crop Sale",
                        description = "Collective Sale: ${bill.crop} (Bill #${bill.billNumber})",
                        quantity = WeightUtil.formatMannKg(allocatedWeight),
                        rate = "Rs ${CurrencyUtil.formatRs(bill.ratePerMann)}/Mann",
                        debit = 0.0,
                        credit = allocatedIncome,
                        referenceType = "BILL",
                        referenceId = bill.id,
                        notes = "Proportional Share (${farmer.landAcres}/$totalAcres Acres @ ${farmer.farmerSharePercentage.toInt()}%)"
                    )
                )

                if (bill.hasMazdoori && bill.mazdooriAmount > 0) {
                    val allocatedMazdoori = (bill.mazdooriAmount * fRatio) * ratio
                    totalLabourMazdooriBills += allocatedMazdoori
                    txList.add(
                        SettlementTransactionItem(
                            id = "mazdoori_collective_${bill.id}",
                            date = bill.date,
                            transactionType = "Labour",
                            description = "Collective Mazdoori (${bill.crop} - Bill #${bill.billNumber})",
                            quantity = "-",
                            rate = "-",
                            debit = allocatedMazdoori,
                            credit = 0.0,
                            referenceType = "MAZDOORI",
                            referenceId = bill.id,
                            notes = "Proportional Mazdoori Share"
                        )
                    )
                }
            }
        }

        // 2. Expenses Categorization (Farming Expenses vs Cash Advances)
        var totalFertilizer = 0.0
        var totalPesticide = 0.0
        var totalLabourExpenses = 0.0
        var totalTractorMachinery = 0.0
        var totalIrrigationFuel = 0.0
        var totalTransport = 0.0
        var totalOtherExpenses = 0.0
        var totalCashAdvances = 0.0

        val farmerExpenses = expenses.filter { it.farmerId == farmer.id && it.cropSaleBillId == null }
        farmerExpenses.forEach { exp ->
            val fShare = if (exp.farmerShareAmount > 0) exp.farmerShareAmount
            else if (exp.farmerSharePercentage > 0) exp.amount * (exp.farmerSharePercentage / 100.0)
            else if (exp.targetType == ExpenseTargetType.FARMER) exp.amount
            else 0.0

            if (fShare > 0) {
                if (exp.isCashWithdrawal || exp.category == ExpenseCategory.FARMER_CASH_TAKEN) {
                    totalCashAdvances += fShare
                    txList.add(
                        SettlementTransactionItem(
                            id = "exp_${exp.id}",
                            date = exp.date,
                            transactionType = "Cash Advance",
                            description = exp.title,
                            quantity = "-",
                            rate = "-",
                            debit = fShare,
                            credit = 0.0,
                            referenceType = "CASH",
                            referenceId = exp.id,
                            notes = exp.notes.ifEmpty { "Cash advance given to farmer" }
                        )
                    )
                } else {
                    val txType: String
                    when (exp.category) {
                        ExpenseCategory.FERTILIZER -> {
                            totalFertilizer += fShare
                            txType = "Fertilizer"
                        }
                        ExpenseCategory.PESTICIDE_SPRAY -> {
                            totalPesticide += fShare
                            txType = "Pesticide"
                        }
                        ExpenseCategory.CHUNAI_MAZDOORI -> {
                            totalLabourExpenses += fShare
                            txType = "Labour"
                        }
                        ExpenseCategory.TRACTOR_MACHINERY -> {
                            totalTractorMachinery += fShare
                            txType = "Tractor"
                        }
                        ExpenseCategory.TUBEWELL_ELECTRICITY, ExpenseCategory.DIESEL_FUEL -> {
                            totalIrrigationFuel += fShare
                            txType = "Irrigation"
                        }
                        else -> {
                            val lower = exp.title.lowercase()
                            if (lower.contains("transport") || lower.contains("kiraya") || lower.contains("freight")) {
                                totalTransport += fShare
                                txType = "Transport"
                            } else if (lower.contains("tractor") || lower.contains("hal") || lower.contains("plough")) {
                                totalTractorMachinery += fShare
                                txType = "Tractor"
                            } else if (lower.contains("labour") || lower.contains("mazdoori")) {
                                totalLabourExpenses += fShare
                                txType = "Labour"
                            } else {
                                totalOtherExpenses += fShare
                                txType = "Other Expense"
                            }
                        }
                    }

                    txList.add(
                        SettlementTransactionItem(
                            id = "exp_${exp.id}",
                            date = exp.date,
                            transactionType = txType,
                            description = exp.title,
                            quantity = "-",
                            rate = "-",
                            debit = fShare,
                            credit = 0.0,
                            referenceType = "EXPENSE",
                            referenceId = exp.id,
                            notes = exp.notes
                        )
                    )
                }
            }
        }

        // 3. Wasooli / Payments
        val farmerPayments = payments.filter { it.farmerId == farmer.id }
        val totalWasooliSettled = farmerPayments.sumOf { it.amount }
        farmerPayments.forEach { p ->
            txList.add(
                SettlementTransactionItem(
                    id = "wasooli_${p.id}",
                    date = p.date,
                    transactionType = "Payment Received",
                    description = "Wasooli (${p.paymentMode}${if (p.receiptNumber.isNotBlank()) " #${p.receiptNumber}" else ""})",
                    quantity = "-",
                    rate = "-",
                    debit = p.amount,
                    credit = 0.0,
                    referenceType = "WASOOLI",
                    referenceId = p.id,
                    notes = p.notes.ifEmpty { "Payment / Wasooli settled" }
                )
            )
        }

        // Chronological running balance
        txList.sortBy { it.date }
        var currentRunningBalance = 0.0
        val finalizedTransactions = txList.map { tx ->
            currentRunningBalance += (tx.credit - tx.debit)
            tx.copy(runningBalance = currentRunningBalance)
        }

        val totalLabour = totalLabourMazdooriBills + totalLabourExpenses
        val totalFertilizerPesticide = totalFertilizer + totalPesticide
        val totalFarmingExpenses = totalFertilizer + totalPesticide + totalLabour + totalTractorMachinery + totalIrrigationFuel + totalTransport + totalOtherExpenses
        val totalAdvances = totalCashAdvances
        val totalDeduction = totalFarmingExpenses + totalAdvances
        val farmerNetBalance = totalCropIncome - totalDeduction
        val finalNetBalance = farmerNetBalance - totalWasooliSettled

        val status = when {
            finalNetBalance > 0.009 -> SettlementStatus.PAYABLE_TO_FARMER
            finalNetBalance < -0.009 -> SettlementStatus.RECEIVABLE_FROM_FARMER
            else -> SettlementStatus.SETTLED
        }

        val df = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault())
        val dateDigits = df.format(java.util.Date())
        val settlementNumber = "SETT-$dateDigits-${farmer.id.take(4).uppercase()}"

        return FarmerSettlementBill(
            settlementNumber = settlementNumber,
            settlementDate = System.currentTimeMillis(),
            companyName = farmName,
            farmer = farmer,
            seasonId = season?.id,
            seasonName = season?.name ?: "All Seasons",
            cropNames = if (cropNamesSet.isNotEmpty()) cropNamesSet.toList() else listOf(season?.cropType ?: "All Crops"),
            landAcres = farmer.landAcres,
            villageOrChak = farmer.villageOrChak.ifEmpty { "General Farm Land" },
            totalCropIncome = totalCropIncome,
            totalCashAdvances = totalCashAdvances,
            totalFertilizer = totalFertilizer,
            totalPesticide = totalPesticide,
            totalFertilizerPesticide = totalFertilizerPesticide,
            totalLabour = totalLabour,
            totalTractorMachinery = totalTractorMachinery,
            totalIrrigationFuel = totalIrrigationFuel,
            totalTransport = totalTransport,
            totalOtherExpenses = totalOtherExpenses,
            totalFarmingExpenses = totalFarmingExpenses,
            totalAdvances = totalAdvances,
            totalDeduction = totalDeduction,
            farmerNetBalance = farmerNetBalance,
            totalWasooliSettled = totalWasooliSettled,
            finalNetBalance = finalNetBalance,
            status = status,
            transactions = finalizedTransactions
        )
    }

    private fun calculateZamindarLedger(
        bills: List<CropSaleBill>,
        expenses: List<Expense>
    ): ZamindarLedgerSummary {
        val grossIncome = bills.sumOf { it.zamindarGrossShare }
        val chunaiMazdoori = bills.sumOf { if (it.hasMazdoori) it.mazdooriZamindarShare else 0.0 }

        val farmExpenses = expenses
            .filter { !it.isCashWithdrawal && it.category != ExpenseCategory.ZAMINDAR_PERSONAL_EXPENSE }
            .sumOf { exp ->
                if (exp.landownerShareAmount > 0) exp.landownerShareAmount
                else if (exp.landownerSharePercentage > 0) exp.amount * (exp.landownerSharePercentage / 100.0)
                else if (exp.targetType == ExpenseTargetType.ZAMINDAR) exp.amount
                else 0.0
            }

        val personalExpenses = expenses
            .filter { !it.isCashWithdrawal && it.category == ExpenseCategory.ZAMINDAR_PERSONAL_EXPENSE }
            .sumOf { it.amount }

        val cashTaken = expenses
            .filter { it.isCashWithdrawal }
            .sumOf { exp ->
                if (exp.targetType == ExpenseTargetType.ZAMINDAR) exp.amount
                else if (exp.landownerShareAmount > 0) exp.landownerShareAmount
                else if (exp.landownerSharePercentage > 0) exp.amount * (exp.landownerSharePercentage / 100.0)
                else 0.0
            }

        val totalExpensesAndCash = chunaiMazdoori + farmExpenses + personalExpenses + cashTaken
        val netIncome = grossIncome - totalExpensesAndCash

        return ZamindarLedgerSummary(
            grossIncome = grossIncome,
            chunaiMazdoori = chunaiMazdoori,
            farmExpenses = farmExpenses,
            personalExpenses = personalExpenses,
            cashTaken = cashTaken,
            totalExpensesAndCash = totalExpensesAndCash,
            netIncome = netIncome
        )
    }

    // ----------------------------------------------------
    // CRUD Operations (Transactional & Recalculating)
    // ----------------------------------------------------
    suspend fun saveFarmer(farmer: Farmer) {
        farmerDao.insertFarmer(farmer)
    }

    suspend fun deleteFarmer(farmerId: String) {
        farmerDao.deleteFarmerById(farmerId)
    }

    suspend fun saveSeason(season: Season) {
        seasonDao.insertSeason(season)
    }

    suspend fun toggleSeasonClosed(season: Season) {
        val updated = season.copy(
            isClosed = !season.isClosed,
            closedAt = if (!season.isClosed) System.currentTimeMillis() else null
        )
        seasonDao.updateSeason(updated)
    }

    suspend fun deleteSeason(seasonId: String) {
        seasonDao.deleteSeasonById(seasonId)
    }

    suspend fun saveCropSaleBill(bill: CropSaleBill) {
        billDao.insertBill(bill)
    }

    suspend fun deleteCropSaleBill(billId: String) {
        billDao.deleteBillById(billId)
        expenseDao.deleteExpensesByBillId(billId)
    }

    suspend fun saveExpense(expense: Expense) {
        expenseDao.insertExpense(expense)
    }

    suspend fun deleteExpense(expenseId: String) {
        expenseDao.deleteExpenseById(expenseId)
    }

    suspend fun savePayment(payment: FarmerPayment) {
        paymentDao.insertPayment(payment)
    }

    suspend fun deletePayment(paymentId: String) {
        paymentDao.deletePaymentById(paymentId)
    }

    // Bulk operations for backup & restore
    suspend fun getAllDataForBackup(userId: String): Map<String, Any> {
        // Will be serialized by BackupRestoreManager
        return emptyMap()
    }
}
