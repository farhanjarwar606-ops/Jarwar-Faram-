package com.example.util

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.data.model.CropSaleBill
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.Farmer
import com.example.data.model.FarmerLedgerSummary
import com.example.data.model.FarmerPayment
import com.example.data.model.FarmerSettlementBill
import com.example.data.model.Season
import com.example.data.model.SettlementStatus
import com.example.data.model.SettlementTransactionItem
import com.example.data.model.ZamindarLedgerSummary

object BillPrinterUtil {

    const val DEFAULT_FARM_NAME = "JARWAR AGRICULTURE FARM"

    // -------------------------------------------------------------
    // Common Base CSS for all Jarwar Agriculture Farm documents
    // -------------------------------------------------------------
    private fun getSharedCss(): String {
        return """
            * { box-sizing: border-box; -webkit-print-color-adjust: exact !important; print-color-adjust: exact !important; }
            body {
                font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
                margin: 0;
                padding: 20px;
                background-color: #ffffff;
                color: #1a1a1a;
                font-size: 12px;
                line-height: 1.4;
            }
            .bill-container {
                max-width: 820px;
                margin: 0 auto;
                border: 2px solid #1b5e20;
                border-radius: 8px;
                padding: 24px;
                background: #ffffff;
            }
            .header-top {
                text-align: center;
                border-bottom: 2.5px solid #1b5e20;
                padding-bottom: 12px;
                margin-bottom: 16px;
            }
            .company-name {
                font-size: 24px;
                font-weight: 900;
                color: #1b5e20;
                letter-spacing: 1px;
                text-transform: uppercase;
                margin: 0 0 4px 0;
            }
            .document-title {
                font-size: 14px;
                font-weight: 800;
                color: #2e7d32;
                text-transform: uppercase;
                letter-spacing: 0.5px;
                margin: 0;
            }
            .document-subtitle {
                font-size: 11px;
                color: #616161;
                margin-top: 2px;
            }
            .info-grid {
                display: grid;
                grid-template-columns: 1fr 1fr;
                gap: 6px 16px;
                background-color: #f1f8e9;
                border: 1px solid #c8e6c9;
                border-radius: 6px;
                padding: 12px 16px;
                margin-bottom: 18px;
            }
            .info-row {
                display: flex;
                justify-content: space-between;
                font-size: 11.5px;
                padding: 2px 0;
            }
            .info-label {
                color: #1b5e20;
                font-weight: 700;
            }
            .info-value {
                color: #212121;
                font-weight: 500;
                text-align: right;
            }
            .section-title {
                font-size: 12.5px;
                font-weight: 800;
                color: #1b5e20;
                text-transform: uppercase;
                margin: 16px 0 8px 0;
                padding-bottom: 3px;
                border-bottom: 1.5px solid #a5d6a7;
            }
            .data-table {
                width: 100%;
                border-collapse: collapse;
                margin-bottom: 18px;
                border: 1px solid #dcdcdc;
                border-radius: 6px;
                overflow: hidden;
            }
            .data-table th {
                background-color: #2e7d32;
                color: #ffffff;
                text-align: left;
                padding: 8px 10px;
                font-size: 11px;
                font-weight: 700;
                text-transform: uppercase;
            }
            .data-table th.num-col {
                text-align: right;
            }
            .data-table td {
                padding: 7px 10px;
                border-bottom: 1px solid #eeeeee;
                font-size: 11.5px;
            }
            .data-table td.num-col {
                text-align: right;
                font-weight: 600;
            }
            .data-table tr.highlight-row {
                background-color: #e8f5e9;
                font-weight: 700;
            }
            .data-table tr.deduction-row {
                background-color: #fbe9e7;
                font-weight: 700;
                color: #b71c1c;
            }
            .data-table tr.net-balance-row {
                background-color: #e8f5e9;
                font-size: 13px;
                font-weight: 800;
                color: #1b5e20;
            }
            .highlight-card {
                border-radius: 6px;
                padding: 14px 18px;
                margin: 18px 0;
                text-align: center;
            }
            .highlight-card.profit {
                background-color: #e8f5e9;
                border: 2px solid #1b5e20;
            }
            .highlight-card.loss {
                background-color: #ffebee;
                border: 2px solid #b71c1c;
            }
            .highlight-card.neutral {
                background-color: #f5f5f5;
                border: 2px solid #616161;
            }
            .card-amount-label {
                font-size: 12px;
                font-weight: 700;
                text-transform: uppercase;
                letter-spacing: 0.5px;
            }
            .card-amount-value {
                font-size: 28px;
                font-weight: 900;
                margin: 4px 0;
            }
            .status-badge {
                display: inline-block;
                padding: 4px 14px;
                border-radius: 14px;
                font-size: 11px;
                font-weight: 800;
                letter-spacing: 0.5px;
                text-transform: uppercase;
                margin-top: 4px;
            }
            .status-badge.paid {
                background-color: #1b5e20;
                color: #ffffff;
            }
            .status-badge.received {
                background-color: #0d47a1;
                color: #ffffff;
            }
            .status-badge.pending {
                background-color: #e65100;
                color: #ffffff;
            }
            .signatures {
                display: flex;
                justify-content: space-between;
                margin-top: 36px;
                padding-top: 6px;
            }
            .sig-block {
                width: 200px;
                text-align: center;
                border-top: 1.5px dashed #424242;
                padding-top: 6px;
                font-size: 11px;
                color: #333333;
                font-weight: 600;
            }
            .footer-note {
                text-align: center;
                margin-top: 22px;
                font-size: 9.5px;
                color: #757575;
                border-top: 1px solid #eeeeee;
                padding-top: 8px;
            }
            @media print {
                body { padding: 0; }
                .bill-container { border: none; padding: 0; box-shadow: none; }
            }
        """.trimIndent()
    }

    // -------------------------------------------------------------
    // 1. FINAL SETTLEMENT & FARMER ACCOUNT STATEMENT
    // -------------------------------------------------------------
    fun generateSettlementBillHtml(bill: FarmerSettlementBill): String {
        val cardClass = when (bill.status) {
            SettlementStatus.PAYABLE_TO_FARMER -> "profit"
            SettlementStatus.RECEIVABLE_FROM_FARMER -> "loss"
            SettlementStatus.SETTLED -> "neutral"
        }
        val cardColor = when (bill.status) {
            SettlementStatus.PAYABLE_TO_FARMER -> "#1b5e20"
            SettlementStatus.RECEIVABLE_FROM_FARMER -> "#b71c1c"
            SettlementStatus.SETTLED -> "#424242"
        }
        val statusTitle = when (bill.status) {
            SettlementStatus.PAYABLE_TO_FARMER -> "AMOUNT PAYABLE TO FARMER"
            SettlementStatus.RECEIVABLE_FROM_FARMER -> "AMOUNT RECEIVABLE FROM FARMER"
            SettlementStatus.SETTLED -> "ACCOUNT SETTLED"
        }
        val statusSubtitle = when (bill.status) {
            SettlementStatus.PAYABLE_TO_FARMER -> "Profit / Credit (Jarwar Farm &rarr; Farmer)"
            SettlementStatus.RECEIVABLE_FROM_FARMER -> "Loss / Dues (Farmer &rarr; Jarwar Farm)"
            SettlementStatus.SETTLED -> "Zero Remaining Dues"
        }

        val rowsHtml = buildString {
            bill.transactions.forEachIndexed { index, tx ->
                val bg = if (index % 2 == 0) "#ffffff" else "#f9fbf9"
                val debitStr = if (tx.debit > 0) "Rs. " + CurrencyUtil.formatRs(tx.debit) else "-"
                val creditStr = if (tx.credit > 0) "Rs. " + CurrencyUtil.formatRs(tx.credit) else "-"
                val balStr = "Rs. " + CurrencyUtil.formatRs(tx.runningBalance)
                val balColor = if (tx.runningBalance >= 0) "#1b5e20" else "#b71c1c"

                append("""
                    <tr style="background-color: $bg;">
                        <td style="white-space: nowrap;">${DateUtil.formatDate(tx.date)}</td>
                        <td style="font-weight: 600; color: #2e7d32;">${tx.transactionType}</td>
                        <td>
                            <div style="font-weight: 500;">${tx.description}</div>
                            ${if (tx.notes.isNotBlank()) "<div style='font-size: 10px; color: #666;'>${tx.notes}</div>" else ""}
                        </td>
                        <td style="text-align: center;">${tx.quantity}</td>
                        <td class="num-col">${tx.rate}</td>
                        <td class="num-col" style="color: #c62828;">$debitStr</td>
                        <td class="num-col" style="color: #2e7d32;">$creditStr</td>
                        <td class="num-col" style="color: $balColor; font-weight: 700;">$balStr</td>
                    </tr>
                """.trimIndent())
            }
        }

        val farmName = bill.companyName.ifBlank { DEFAULT_FARM_NAME }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>${bill.settlementNumber} - ${bill.farmer.name}</title>
                <style>${getSharedCss()}</style>
            </head>
            <body>
                <div class="bill-container">
                    <div class="header-top">
                        <div class="company-name">$farmName</div>
                        <div class="document-title">Farmer Account & Settlement Statement</div>
                        <div class="document-subtitle">Final Settlement & Complete Transaction Ledger</div>
                    </div>

                    <div class="info-grid">
                        <div class="info-row"><span class="info-label">Farmer Name:</span><span class="info-value">${bill.farmer.name}</span></div>
                        <div class="info-row"><span class="info-label">Bill / Receipt No:</span><span class="info-value">${bill.settlementNumber}</span></div>
                        <div class="info-row"><span class="info-label">Farmer ID:</span><span class="info-value">#FMR-${bill.farmer.id.take(6).uppercase()}</span></div>
                        <div class="info-row"><span class="info-label">Date:</span><span class="info-value">${DateUtil.formatDate(bill.settlementDate)}</span></div>
                        <div class="info-row"><span class="info-label">Crop(s):</span><span class="info-value">${bill.cropNames.joinToString(", ").ifEmpty { "General Crops" }}</span></div>
                        <div class="info-row"><span class="info-label">Farm / Land Name:</span><span class="info-value">${bill.villageOrChak.ifEmpty { "Jarwar Farm Area" }}</span></div>
                        <div class="info-row"><span class="info-label">Season:</span><span class="info-value">${bill.seasonName}</span></div>
                        <div class="info-row"><span class="info-label">Land Area:</span><span class="info-value">${bill.landAcres} Acres (${bill.farmer.farmerSharePercentage.toInt()}% Share)</span></div>
                    </div>

                    <div class="section-title">1. Particulars & Final Settlement Summary</div>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Particular</th>
                                <th class="num-col">Amount</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>Total Crop Income (${bill.farmer.farmerSharePercentage.toInt()}% Share)</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.totalCropIncome)}</td>
                            </tr>
                            <tr class="highlight-row">
                                <td>Total Farming Expenses</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.totalFarmingExpenses)}</td>
                            </tr>
                            <tr class="highlight-row">
                                <td>Total Cash Advances</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.totalAdvances)}</td>
                            </tr>
                            <tr class="deduction-row">
                                <td>Total Deduction (Farming Expenses + Cash Advances)</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.totalDeduction)}</td>
                            </tr>
                            <tr class="net-balance-row">
                                <td>Farmer Net Balance (Total Crop Income &minus; Total Farming Expenses &minus; Total Cash Advances)</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.farmerNetBalance)}</td>
                            </tr>
                            ${if (bill.totalWasooliSettled > 0) """
                            <tr>
                                <td>Wasooli Payments Settled</td>
                                <td class="num-col">- Rs. ${CurrencyUtil.formatRs(bill.totalWasooliSettled)}</td>
                            </tr>
                            <tr class="net-balance-row" style="background-color: #c8e6c9;">
                                <td>Final Settlement Balance</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.finalNetBalance)}</td>
                            </tr>
                            """.trimIndent() else ""}
                        </tbody>
                    </table>

                    <div class="section-title">2. Complete Transaction History</div>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Date</th>
                                <th>Type</th>
                                <th>Description</th>
                                <th style="text-align: center;">Qty</th>
                                <th class="num-col">Rate</th>
                                <th class="num-col">Debit (Exp/Adv)</th>
                                <th class="num-col">Credit (Income)</th>
                                <th class="num-col">Balance</th>
                            </tr>
                        </thead>
                        <tbody>
                            $rowsHtml
                        </tbody>
                    </table>

                    <div class="highlight-card $cardClass">
                        <div class="card-amount-label" style="color: $cardColor;">Final Farmer Settlement Balance</div>
                        <div class="card-amount-value" style="color: $cardColor;">Rs. ${CurrencyUtil.formatRs(bill.finalNetBalance)}</div>
                        <div class="status-badge" style="background-color: $cardColor; color: #ffffff;">$statusTitle</div>
                        <div style="font-size: 11.5px; color: #555; margin-top: 6px; font-weight: 500;">$statusSubtitle</div>
                    </div>

                    <div class="signatures">
                        <div class="sig-block">
                            Farmer Signature / Thumb<br>
                            <span style="font-weight: normal; font-size: 10px; color: #777;">${bill.farmer.name}</span>
                        </div>
                        <div class="sig-block">
                            Authorized Person<br>
                            <span style="font-weight: normal; font-size: 10px; color: #777;">$farmName Management</span>
                        </div>
                    </div>

                    <div class="footer-note">
                        Official document generated automatically on ${DateUtil.formatDateTime(System.currentTimeMillis())} by $farmName Management System
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    // -------------------------------------------------------------
    // 2. CROP INCOME / SALE RECEIPT
    // -------------------------------------------------------------
    fun generateCropIncomeBillHtml(
        bill: CropSaleBill,
        farmer: Farmer?,
        season: Season?,
        farmName: String = DEFAULT_FARM_NAME
    ): String {
        val fSharePct = if (bill.farmerSharePercentage > 0) bill.farmerSharePercentage.toInt() else 50
        val zSharePct = if (bill.landownerSharePercentage > 0) bill.landownerSharePercentage.toInt() else (100 - fSharePct)
        val farmerName = bill.farmerName.ifBlank { farmer?.name ?: "All Tenant Farmers" }
        val farmerId = farmer?.id?.take(6)?.uppercase() ?: "GENERAL"
        val village = farmer?.villageOrChak ?: "Main Farm"
        val landAcres = farmer?.landAcres ?: 0.0

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Crop Income Bill #${bill.billNumber} - $farmerName</title>
                <style>${getSharedCss()}</style>
            </head>
            <body>
                <div class="bill-container">
                    <div class="header-top">
                        <div class="company-name">$farmName</div>
                        <div class="document-title">CROP INCOME / SALE RECEIPT</div>
                        <div class="document-subtitle">Harvest Sale Record & Income Division</div>
                    </div>

                    <div class="info-grid">
                        <div class="info-row"><span class="info-label">Farmer Name:</span><span class="info-value">$farmerName</span></div>
                        <div class="info-row"><span class="info-label">Receipt / Bill No:</span><span class="info-value">#${bill.billNumber}</span></div>
                        <div class="info-row"><span class="info-label">Farmer ID:</span><span class="info-value">#FMR-$farmerId</span></div>
                        <div class="info-row"><span class="info-label">Date:</span><span class="info-value">${DateUtil.formatDateTime(bill.date)}</span></div>
                        <div class="info-row"><span class="info-label">Crop:</span><span class="info-value">${bill.crop}</span></div>
                        <div class="info-row"><span class="info-label">Farm / Land Name:</span><span class="info-value">$village</span></div>
                        <div class="info-row"><span class="info-label">Season:</span><span class="info-value">${bill.seasonName.ifBlank { season?.name ?: "Current Season" }}</span></div>
                        <div class="info-row"><span class="info-label">Land Area / Buyer:</span><span class="info-value">${if (landAcres > 0) "$landAcres Acres • " else ""}${bill.buyerName.ifBlank { "Local Market" }}</span></div>
                    </div>

                    <div class="section-title">Crop Sale Particulars</div>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Description</th>
                                <th class="num-col">Qty</th>
                                <th style="text-align: center;">Unit</th>
                                <th class="num-col">Rate (Rs)</th>
                                <th class="num-col">Total (Rs)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td>${bill.crop} Crop Sale (${WeightUtil.formatMannKg(bill.totalWeightKg)})</td>
                                <td class="num-col">${WeightUtil.formatMannOnly(bill.totalWeightKg)}</td>
                                <td style="text-align: center;">Maund (40 Kg)</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.ratePerMann)}</td>
                                <td class="num-col" style="font-weight: 700;">Rs. ${CurrencyUtil.formatRs(bill.totalAmount)}</td>
                            </tr>
                            <tr class="highlight-row">
                                <td colspan="4">Farmer Gross Share ($fSharePct%)</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.farmerGrossShare)}</td>
                            </tr>
                            <tr class="highlight-row">
                                <td colspan="4">Zamindar / Landowner Gross Share ($zSharePct%)</td>
                                <td class="num-col">Rs. ${CurrencyUtil.formatRs(bill.zamindarGrossShare)}</td>
                            </tr>
                            ${if (bill.hasMazdoori && bill.mazdooriAmount > 0) """
                            <tr class="deduction-row">
                                <td colspan="4">Chunai / Harvesting Mazdoori ($fSharePct% Farmer share: Rs. ${CurrencyUtil.formatRs(bill.mazdooriFarmerShare)})</td>
                                <td class="num-col">- Rs. ${CurrencyUtil.formatRs(bill.mazdooriAmount)}</td>
                            </tr>
                            """.trimIndent() else ""}
                        </tbody>
                    </table>

                    <div class="highlight-card profit">
                        <div class="card-amount-label" style="color: #1b5e20;">TOTAL CROP INCOME (FARMER SHARE)</div>
                        <div class="card-amount-value" style="color: #1b5e20;">Rs. ${CurrencyUtil.formatRs(bill.farmerGrossShare)}</div>
                        <div style="font-size: 12px; color: #2e7d32; font-weight: 600;">Total Sale Value: Rs. ${CurrencyUtil.formatRs(bill.totalAmount)}</div>
                        <div style="margin-top: 8px;">
                            <span style="font-size: 11px; font-weight: bold; color: #424242; margin-right: 6px;">Payment Status:</span>
                            <span class="status-badge paid">PAID / RECORDED IN LEDGER</span>
                        </div>
                    </div>

                    ${if (bill.notes.isNotBlank()) """
                    <div style="background-color: #fafafa; border: 1px solid #e0e0e0; border-radius: 6px; padding: 10px; margin: 12px 0; font-size: 11px;">
                        <strong>Notes:</strong> ${bill.notes}
                    </div>
                    """.trimIndent() else ""}

                    <div class="signatures">
                        <div class="sig-block">
                            Farmer: _____________________<br>
                            <span style="font-weight: normal; font-size: 10px; color: #777;">$farmerName</span>
                        </div>
                        <div class="sig-block">
                            Authorized Person: _____________________<br>
                            <span style="font-weight: normal; font-size: 10px; color: #777;">$farmName Management</span>
                        </div>
                    </div>

                    <div class="footer-note">
                        Official document generated automatically on ${DateUtil.formatDateTime(System.currentTimeMillis())} by $farmName Management System
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    // -------------------------------------------------------------
    // 3. FARMER EXPENSE BILL / CASH ADVANCE RECEIPT
    // -------------------------------------------------------------
    fun generateExpenseBillHtml(
        expense: Expense,
        farmer: Farmer?,
        season: Season?,
        farmName: String = DEFAULT_FARM_NAME
    ): String {
        val isCash = expense.category == ExpenseCategory.FARMER_CASH_TAKEN || expense.isCashWithdrawal
        val docTitle = if (isCash) "CASH ADVANCE RECEIPT" else "FARMER EXPENSE BILL"
        val farmerName = expense.farmerName ?: farmer?.name ?: "Tenant Farmer"
        val farmerId = farmer?.id?.take(6)?.uppercase() ?: "GENERAL"
        val village = farmer?.villageOrChak ?: "Main Farm"
        val landAcres = farmer?.landAcres ?: 0.0

        val categoryLabel = when (expense.category) {
            ExpenseCategory.CHUNAI_MAZDOORI -> "Labour / Chunai Mazdoori"
            ExpenseCategory.FERTILIZER -> "Fertilizer / Khad"
            ExpenseCategory.PESTICIDE_SPRAY -> "Pesticide & Spray"
            ExpenseCategory.SEEDS -> "Seeds / Beej"
            ExpenseCategory.DIESEL_FUEL -> "Diesel & Fuel"
            ExpenseCategory.TUBEWELL_ELECTRICITY -> "Tube-well & Electricity"
            ExpenseCategory.TRACTOR_MACHINERY -> "Tractor & Machinery Rental"
            ExpenseCategory.FARMER_DIRECT_EXPENSE -> "Farmer Direct Farm Expense"
            ExpenseCategory.FARMER_CASH_TAKEN -> "Farmer Cash Advance"
            else -> "Other Farming Expense"
        }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>$docTitle - $farmerName</title>
                <style>${getSharedCss()}</style>
            </head>
            <body>
                <div class="bill-container">
                    <div class="header-top">
                        <div class="company-name">$farmName</div>
                        <div class="document-title">$docTitle</div>
                        <div class="document-subtitle">Official Expense & Advance Voucher</div>
                    </div>

                    <div class="info-grid">
                        <div class="info-row"><span class="info-label">Farmer Name:</span><span class="info-value">$farmerName</span></div>
                        <div class="info-row"><span class="info-label">Receipt / Voucher No:</span><span class="info-value">#EXP-${expense.id.take(6).uppercase()}</span></div>
                        <div class="info-row"><span class="info-label">Farmer ID:</span><span class="info-value">#FMR-$farmerId</span></div>
                        <div class="info-row"><span class="info-label">Date:</span><span class="info-value">${DateUtil.formatDateTime(expense.date)}</span></div>
                        <div class="info-row"><span class="info-label">Expense Category:</span><span class="info-value">$categoryLabel</span></div>
                        <div class="info-row"><span class="info-label">Farm / Land Name:</span><span class="info-value">$village</span></div>
                        <div class="info-row"><span class="info-label">Season:</span><span class="info-value">${expense.seasonName ?: season?.name ?: "Current Season"}</span></div>
                        <div class="info-row"><span class="info-label">Land Area:</span><span class="info-value">${if (landAcres > 0) "$landAcres Acres" else "General Plot"}</span></div>
                    </div>

                    <div class="section-title">Expense / Advance Particulars</div>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Description / Item</th>
                                <th>Category</th>
                                <th class="num-col">Split Ratio</th>
                                <th class="num-col">Farmer Share (Rs)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td style="font-weight: 600;">${expense.title}</td>
                                <td>$categoryLabel</td>
                                <td class="num-col">${if (expense.shareOption == "FIFTY_FIFTY") "50/50 Split" else "100% Farmer"}</td>
                                <td class="num-col" style="font-weight: 700; color: #b71c1c;">Rs. ${CurrencyUtil.formatRs(if (expense.shareOption == "FIFTY_FIFTY") expense.farmerShareAmount else expense.amount)}</td>
                            </tr>
                            ${if (expense.shareOption == "FIFTY_FIFTY") """
                            <tr class="highlight-row">
                                <td colspan="3">Total Bill Amount: Rs. ${CurrencyUtil.formatRs(expense.amount)} (Zamindar Share: Rs. ${CurrencyUtil.formatRs(expense.landownerShareAmount)})</td>
                                <td class="num-col">Farmer: Rs. ${CurrencyUtil.formatRs(expense.farmerShareAmount)}</td>
                            </tr>
                            """.trimIndent() else ""}
                        </tbody>
                    </table>

                    <div class="highlight-card loss">
                        <div class="card-amount-label" style="color: #b71c1c;">TOTAL ${if (isCash) "CASH ADVANCE" else "EXPENSE CHARGED TO FARMER"}</div>
                        <div class="card-amount-value" style="color: #b71c1c;">Rs. ${CurrencyUtil.formatRs(if (expense.shareOption == "FIFTY_FIFTY") expense.farmerShareAmount else expense.amount)}</div>
                        <div style="margin-top: 8px;">
                            <span style="font-size: 11px; font-weight: bold; color: #424242; margin-right: 6px;">Status:</span>
                            <span class="status-badge received">DEBITED TO FARMER ACCOUNT</span>
                        </div>
                    </div>

                    ${if (expense.notes.isNotBlank()) """
                    <div style="background-color: #fafafa; border: 1px solid #e0e0e0; border-radius: 6px; padding: 10px; margin: 12px 0; font-size: 11px;">
                        <strong>Notes:</strong> ${expense.notes}
                    </div>
                    """.trimIndent() else ""}

                    <div class="signatures">
                        <div class="sig-block">
                            Farmer Signature / Thumb<br>
                            <span style="font-weight: normal; font-size: 10px; color: #777;">$farmerName</span>
                        </div>
                        <div class="sig-block">
                            Authorized Person<br>
                            <span style="font-weight: normal; font-size: 10px; color: #777;">$farmName Management</span>
                        </div>
                    </div>

                    <div class="footer-note">
                        Official document generated automatically on ${DateUtil.formatDateTime(System.currentTimeMillis())} by $farmName Management System
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    // -------------------------------------------------------------
    // 4. PAYMENT RECEIPT / WASOOLI RECEIPT
    // -------------------------------------------------------------
    fun generatePaymentReceiptHtml(
        payment: FarmerPayment,
        farmer: Farmer?,
        season: Season?,
        farmName: String = DEFAULT_FARM_NAME
    ): String {
        val farmerName = payment.farmerName.ifBlank { farmer?.name ?: "Tenant Farmer" }
        val farmerId = farmer?.id?.take(6)?.uppercase() ?: "GENERAL"
        val village = farmer?.villageOrChak ?: "Main Farm"
        val landAcres = farmer?.landAcres ?: 0.0
        val receiptNo = payment.receiptNumber.ifBlank { "RCP-" + payment.id.take(6).uppercase() }

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Payment Receipt #$receiptNo - $farmerName</title>
                <style>${getSharedCss()}</style>
            </head>
            <body>
                <div class="bill-container">
                    <div class="header-top">
                        <div class="company-name">$farmName</div>
                        <div class="document-title">PAYMENT RECEIPT</div>
                        <div class="document-subtitle">Official Settlement & Wasooli Payment Voucher</div>
                    </div>

                    <div class="info-grid">
                        <div class="info-row"><span class="info-label">Farmer Name:</span><span class="info-value">$farmerName</span></div>
                        <div class="info-row"><span class="info-label">Receipt No:</span><span class="info-value">#$receiptNo</span></div>
                        <div class="info-row"><span class="info-label">Farmer ID:</span><span class="info-value">#FMR-$farmerId</span></div>
                        <div class="info-row"><span class="info-label">Date:</span><span class="info-value">${DateUtil.formatDateTime(payment.date)}</span></div>
                        <div class="info-row"><span class="info-label">Payment Mode:</span><span class="info-value">${payment.paymentMode}</span></div>
                        <div class="info-row"><span class="info-label">Farm / Land Name:</span><span class="info-value">$village</span></div>
                        <div class="info-row"><span class="info-label">Season:</span><span class="info-value">${season?.name ?: "Active Crop Season"}</span></div>
                        <div class="info-row"><span class="info-label">Land Area:</span><span class="info-value">${if (landAcres > 0) "$landAcres Acres" else "General Tenancy"}</span></div>
                    </div>

                    <div class="section-title">Payment Settlement Details</div>
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Particulars / Description</th>
                                <th>Payment Mode</th>
                                <th class="num-col">Amount Settled (Rs)</th>
                            </tr>
                        </thead>
                        <tbody>
                            <tr>
                                <td style="font-weight: 600;">Farmer Net Account Settlement / Wasooli Payment</td>
                                <td>${payment.paymentMode}</td>
                                <td class="num-col" style="font-weight: 700; color: #1b5e20;">Rs. ${CurrencyUtil.formatRs(payment.amount)}</td>
                            </tr>
                        </tbody>
                    </table>

                    <div class="highlight-card profit">
                        <div class="card-amount-label" style="color: #1b5e20;">TOTAL PAYMENT AMOUNT RECEIVED / SETTLED</div>
                        <div class="card-amount-value" style="color: #1b5e20;">Rs. ${CurrencyUtil.formatRs(payment.amount)}</div>
                        <div style="margin-top: 8px;">
                            <span style="font-size: 11px; font-weight: bold; color: #424242; margin-right: 6px;">Payment Status:</span>
                            <span class="status-badge paid">PAID & SETTLED</span>
                        </div>
                    </div>

                    ${if (payment.notes.isNotBlank()) """
                    <div style="background-color: #fafafa; border: 1px solid #e0e0e0; border-radius: 6px; padding: 10px; margin: 12px 0; font-size: 11px;">
                        <strong>Notes:</strong> ${payment.notes}
                    </div>
                    """.trimIndent() else ""}

                    <div class="signatures">
                        <div class="sig-block">
                            Received By / Farmer<br>
                            <span style="font-weight: normal; font-size: 10px; color: #777;">$farmerName</span>
                        </div>
                        <div class="sig-block">
                            Paid By / Authorized Person<br>
                            <span style="font-weight: normal; font-size: 10px; color: #777;">$farmName Management</span>
                        </div>
                    </div>

                    <div class="footer-note">
                        Official document generated automatically on ${DateUtil.formatDateTime(System.currentTimeMillis())} by $farmName Management System
                    </div>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    // -------------------------------------------------------------
    // 5. GENERIC PRINT & PDF ADAPTER
    // -------------------------------------------------------------
    fun printHtml(context: Context, jobName: String, htmlContent: String) {
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
                if (printManager != null) {
                    val cleanJobName = jobName.replace("[^a-zA-Z0-9_\\-]".toRegex(), "_")
                    val printAdapter = webView.createPrintDocumentAdapter(cleanJobName)
                    val attributes = PrintAttributes.Builder()
                        .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                        .setResolution(PrintAttributes.Resolution("id", "print", 300, 300))
                        .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                        .build()
                    printManager.print(cleanJobName, printAdapter, attributes)
                }
            }
        }
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "utf-8", null)
    }

    fun printSettlementBill(context: Context, bill: FarmerSettlementBill) {
        val html = generateSettlementBillHtml(bill)
        val jobName = "Settlement_${bill.farmer.name}_${bill.settlementNumber}"
        printHtml(context, jobName, html)
    }

    // -------------------------------------------------------------
    // TEXT FORMAT GENERATORS FOR SHARE (WhatsApp / SMS)
    // -------------------------------------------------------------
    fun generateFarmerSettlementBillText(bill: FarmerSettlementBill): String {
        val farm = bill.companyName.ifBlank { DEFAULT_FARM_NAME }
        return buildString {
            appendLine("==================================================")
            appendLine("             ${farm.uppercase()}")
            appendLine("    FARMER ACCOUNT SUMMARY & FINAL SETTLEMENT")
            appendLine("==================================================")
            appendLine("Settlement No: ${bill.settlementNumber}")
            appendLine("Date:          ${DateUtil.formatDate(bill.settlementDate)}")
            appendLine("Farmer:        ${bill.farmer.name} (#FMR-${bill.farmer.id.take(6).uppercase()})")
            appendLine("Phone:         ${bill.farmer.phone.ifEmpty { "N/A" }}")
            appendLine("Farm / Land:   ${bill.villageOrChak}")
            appendLine("Land Area:     ${bill.landAcres} Acres (${bill.farmer.farmerSharePercentage.toInt()}% Share)")
            appendLine("Season:        ${bill.seasonName}")
            appendLine("Crops:         ${bill.cropNames.joinToString(", ")}")
            appendLine("--------------------------------------------------")
            appendLine("             1. ACCOUNT SUMMARY")
            appendLine("--------------------------------------------------")
            appendLine("Total Crop Income:            ${CurrencyUtil.formatRs(bill.totalCropIncome)}")
            appendLine("Total Farming Expenses:       ${CurrencyUtil.formatRs(bill.totalFarmingExpenses)}")
            appendLine("Total Cash Advances:          ${CurrencyUtil.formatRs(bill.totalAdvances)}")
            appendLine("TOTAL DEDUCTION:              ${CurrencyUtil.formatRs(bill.totalDeduction)}")
            appendLine("--------------------------------------------------")
            appendLine("FARMER NET BALANCE:           ${CurrencyUtil.formatRs(bill.farmerNetBalance)}")
            if (bill.totalWasooliSettled > 0) {
                appendLine("Total Wasooli Received:       -${CurrencyUtil.formatRs(bill.totalWasooliSettled)}")
                appendLine("FINAL SETTLEMENT BALANCE:     ${CurrencyUtil.formatRs(bill.finalNetBalance)}")
            }
            appendLine("--------------------------------------------------")
            val statusText = when (bill.status) {
                SettlementStatus.PAYABLE_TO_FARMER -> "STATUS: AMOUNT PAYABLE TO FARMER (JARWAR FARM -> FARMER)"
                SettlementStatus.RECEIVABLE_FROM_FARMER -> "STATUS: AMOUNT RECEIVABLE FROM FARMER (FARMER -> JARWAR FARM)"
                SettlementStatus.SETTLED -> "STATUS: ACCOUNT FULLY SETTLED"
            }
            appendLine(statusText)
            appendLine("==================================================")
            appendLine("  Generated by $farm Management System")
            appendLine("==================================================")
        }
    }

    fun generateBillReceiptText(bill: CropSaleBill, farmName: String = DEFAULT_FARM_NAME): String {
        return buildString {
            appendLine("==========================================")
            appendLine("             ${farmName.uppercase()}")
            appendLine("      CROP INCOME / SALE RECEIPT")
            appendLine("==========================================")
            appendLine("Receipt / Bill No: #${bill.billNumber}")
            appendLine("Date:              ${DateUtil.formatDateTime(bill.date)}")
            appendLine("Season:            ${bill.seasonName}")
            appendLine("Crop:              ${bill.crop}")
            appendLine("Farmer:            ${bill.farmerName}")
            appendLine("Buyer/Arthi:       ${bill.buyerName}")
            appendLine("------------------------------------------")
            appendLine("Weight (Mann/Kg):  ${WeightUtil.formatMannKg(bill.totalWeightKg)}")
            appendLine("Rate per 40 Kg:    ${CurrencyUtil.formatRs(bill.ratePerMann)}")
            appendLine("TOTAL SALE AMOUNT: ${CurrencyUtil.formatRs(bill.totalAmount)}")
            appendLine("------------------------------------------")
            val fPct = if (bill.farmerSharePercentage > 0) bill.farmerSharePercentage.toInt() else 50
            val zPct = if (bill.landownerSharePercentage > 0) bill.landownerSharePercentage.toInt() else (100 - fPct)
            appendLine("INCOME DIVISION ($fPct% Farmer / $zPct% Zamindar):")
            appendLine("  Farmer Gross Share ($fPct%):   ${CurrencyUtil.formatRs(bill.farmerGrossShare)}")
            appendLine("  Zamindar Gross Share ($zPct%): ${CurrencyUtil.formatRs(bill.zamindarGrossShare)}")
            if (bill.hasMazdoori && bill.mazdooriAmount > 0) {
                appendLine("------------------------------------------")
                appendLine("Chunai / Harvesting Mazdoori:")
                appendLine("  Total Mazdoori:        ${CurrencyUtil.formatRs(bill.mazdooriAmount)}")
                appendLine("  Farmer Share ($fPct%):  -${CurrencyUtil.formatRs(bill.mazdooriFarmerShare)}")
                appendLine("  Zamindar Share ($zPct%):-${CurrencyUtil.formatRs(bill.mazdooriZamindarShare)}")
            }
            appendLine("------------------------------------------")
            appendLine("TOTAL CROP INCOME (FARMER): ${CurrencyUtil.formatRs(bill.farmerGrossShare)}")
            appendLine("Payment Status: PAID / RECORDED IN LEDGER")
            appendLine("==========================================")
            appendLine("  Generated by $farmName")
            appendLine("==========================================")
        }
    }

    fun generateExpenseReceiptText(expense: Expense, farmName: String = DEFAULT_FARM_NAME): String {
        val isCash = expense.category == ExpenseCategory.FARMER_CASH_TAKEN || expense.isCashWithdrawal
        val docTitle = if (isCash) "CASH ADVANCE RECEIPT" else "FARMER EXPENSE BILL"
        return buildString {
            appendLine("==========================================")
            appendLine("             ${farmName.uppercase()}")
            appendLine("        $docTitle")
            appendLine("==========================================")
            appendLine("Voucher No:   #EXP-${expense.id.take(6).uppercase()}")
            appendLine("Date:         ${DateUtil.formatDateTime(expense.date)}")
            appendLine("Farmer:       ${expense.farmerName ?: "Tenant Farmer"}")
            appendLine("Season:       ${expense.seasonName ?: "General"}")
            appendLine("Item / Title: ${expense.title}")
            appendLine("------------------------------------------")
            appendLine("Total Amount: Rs. ${CurrencyUtil.formatRs(expense.amount)}")
            if (expense.shareOption == "FIFTY_FIFTY") {
                appendLine("Split: 50/50 (Farmer Rs. ${CurrencyUtil.formatRs(expense.farmerShareAmount)} / Zamindar Rs. ${CurrencyUtil.formatRs(expense.landownerShareAmount)})")
            }
            appendLine("Deducted from Farmer: Rs. ${CurrencyUtil.formatRs(if (expense.shareOption == "FIFTY_FIFTY") expense.farmerShareAmount else expense.amount)}")
            appendLine("==========================================")
            appendLine("  Generated by $farmName")
            appendLine("==========================================")
        }
    }

    fun generatePaymentReceiptText(payment: FarmerPayment, farmName: String = DEFAULT_FARM_NAME): String {
        val receiptNo = payment.receiptNumber.ifBlank { "RCP-" + payment.id.take(6).uppercase() }
        return buildString {
            appendLine("==========================================")
            appendLine("             ${farmName.uppercase()}")
            appendLine("          PAYMENT RECEIPT")
            appendLine("==========================================")
            appendLine("Receipt No:   #$receiptNo")
            appendLine("Date:         ${DateUtil.formatDateTime(payment.date)}")
            appendLine("Farmer:       ${payment.farmerName}")
            appendLine("Payment Mode: ${payment.paymentMode}")
            appendLine("------------------------------------------")
            appendLine("SETTLED AMOUNT: Rs. ${CurrencyUtil.formatRs(payment.amount)}")
            appendLine("Status: PAID & SETTLED")
            appendLine("==========================================")
            appendLine("  Generated by $farmName")
            appendLine("==========================================")
        }
    }

    fun generateFarmerLedgerText(summary: FarmerLedgerSummary, farmName: String = DEFAULT_FARM_NAME): String {
        val f = summary.farmer
        return buildString {
            appendLine("==========================================")
            appendLine("             ${farmName.uppercase()}")
            appendLine("      FARMER ACCOUNT STATEMENT")
            appendLine("==========================================")
            appendLine("Farmer Name:  ${f.name}")
            appendLine("Farmer ID:    #FMR-${f.id.take(6).uppercase()}")
            appendLine("Phone:        ${f.phone.ifEmpty { "N/A" }}")
            appendLine("Farm / Chak:  ${f.villageOrChak.ifEmpty { "N/A" }}")
            appendLine("Land Area:    ${f.landAcres} Acres")
            val fPct = f.farmerSharePercentage.toInt()
            val zPct = f.landownerSharePercentage.toInt()
            appendLine("Share Ratio:  $fPct% Farmer / $zPct% Zamindar")
            appendLine("Date:         ${DateUtil.formatDate(System.currentTimeMillis())}")
            appendLine("------------------------------------------")
            appendLine("1. Total Crop Income ($fPct%):  +${CurrencyUtil.formatRs(summary.grossIncome)}")
            appendLine("2. Chunai / Mazdoori Share:  -${CurrencyUtil.formatRs(summary.chunaiMazdoori)}")
            appendLine("3. Farming Expenses:         -${CurrencyUtil.formatRs(summary.directExpenses)}")
            appendLine("4. Cash Advances:            -${CurrencyUtil.formatRs(summary.cashTaken)}")
            appendLine("------------------------------------------")
            appendLine("FARMER NET BALANCE:          ${CurrencyUtil.formatRs(summary.netIncome)}")
            appendLine("Wasooli Payments Received:   ${CurrencyUtil.formatRs(summary.totalWasooliPaid)}")
            appendLine("------------------------------------------")
            appendLine("FINAL BALANCE OWED:          ${CurrencyUtil.formatRs(summary.finalBalance)}")
            appendLine("==========================================")
            appendLine("  Generated by $farmName")
            appendLine("==========================================")
        }
    }

    fun generateZamindarLedgerText(summary: ZamindarLedgerSummary, farmName: String = DEFAULT_FARM_NAME): String {
        return buildString {
            appendLine("==========================================")
            appendLine("             ${farmName.uppercase()}")
            appendLine("         ZAMINDAR KHATA / LEDGER")
            appendLine("==========================================")
            appendLine("Statement As Of: ${DateUtil.formatDate(System.currentTimeMillis())}")
            appendLine("------------------------------------------")
            appendLine("1. Zamindar Gross Income (50%): +${CurrencyUtil.formatRs(summary.grossIncome)}")
            appendLine("2. Chunai / Mazdoori (50%):     -${CurrencyUtil.formatRs(summary.chunaiMazdoori)}")
            appendLine("3. Farm Expenses (Fertilizer/Diesel/Tube-well): -${CurrencyUtil.formatRs(summary.farmExpenses)}")
            appendLine("4. Personal Expenses:           -${CurrencyUtil.formatRs(summary.personalExpenses)}")
            appendLine("5. Cash Withdrawals:            -${CurrencyUtil.formatRs(summary.cashTaken)}")
            appendLine("------------------------------------------")
            appendLine("TOTAL DEDUCTIONS:               -${CurrencyUtil.formatRs(summary.totalExpensesAndCash)}")
            appendLine("ZAMINDAR NET PROFIT/INCOME:      ${CurrencyUtil.formatRs(summary.netIncome)}")
            appendLine("==========================================")
            appendLine("  Generated by $farmName")
            appendLine("==========================================")
        }
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Share via"))
    }
}
