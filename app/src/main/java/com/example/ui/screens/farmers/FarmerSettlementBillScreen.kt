package com.example.ui.screens.farmers

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FarmerSettlementBill
import com.example.data.model.SettlementStatus
import com.example.data.model.SettlementTransactionItem
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanBorder
import com.example.ui.theme.CleanCreditGreen
import com.example.ui.theme.CleanCreditGreenBg
import com.example.ui.theme.CleanDebitRed
import com.example.ui.theme.CleanDebitRedBg
import com.example.ui.theme.CleanHeaderBg
import com.example.ui.theme.CleanItemIconBg
import com.example.ui.theme.CleanPrimary
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.CleanTextBody
import com.example.ui.theme.CleanTextMuted
import com.example.ui.theme.CleanTextSub
import com.example.ui.theme.CleanTextTitle
import com.example.ui.viewmodel.MainViewModel
import com.example.util.CurrencyUtil
import com.example.util.DateUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerSettlementBillScreen(
    viewModel: MainViewModel,
    farmerId: String,
    initialSeasonId: String? = null,
    onNavigateBack: () -> Unit
) {
    val seasons by viewModel.allSeasons.collectAsState()
    var selectedSeasonId by remember { mutableStateOf(initialSeasonId) }
    val settlementBill by viewModel.getFarmerSettlementBill(farmerId, selectedSeasonId).collectAsState(initial = null)
    val context = LocalContext.current

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "OFFICIAL SETTLEMENT BILL",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = CleanTextSub
                        )
                        Text(
                            text = settlementBill?.farmer?.name?.let { "$it's Account" } ?: "Farmer Settlement Bill",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextTitle
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("button_settlement_back")
                    ) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = CleanTextTitle)
                    }
                },
                actions = {
                    settlementBill?.let { bill ->
                        IconButton(
                            onClick = { viewModel.shareFarmerSettlementBill(context, bill) },
                            modifier = Modifier.testTag("button_share_settlement_bill")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = "Share Bill", tint = CleanPrimary)
                        }
                        IconButton(
                            onClick = { viewModel.printFarmerSettlementBill(context, bill) },
                            modifier = Modifier.testTag("button_print_settlement_bill")
                        ) {
                            Icon(Icons.Default.Print, contentDescription = "Print or Save PDF", tint = CleanPrimary)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CleanHeaderBg)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Season Filter Chip Row
            if (seasons.isNotEmpty()) {
                Surface(
                    color = CleanSurface,
                    border = BorderStroke(1.dp, CleanBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            FilterChip(
                                selected = selectedSeasonId == null,
                                onClick = { selectedSeasonId = null },
                                label = { Text("All Seasons", fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CleanPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("chip_season_all")
                            )
                        }
                        items(seasons, key = { it.id }) { season ->
                            FilterChip(
                                selected = selectedSeasonId == season.id,
                                onClick = { selectedSeasonId = season.id },
                                label = { Text(season.name, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CleanPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier.testTag("chip_season_${season.id}")
                            )
                        }
                    }
                }
            }

            if (settlementBill == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CleanPrimary)
                }
            } else {
                val bill = settlementBill!!
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Action Banner (Print / Save as PDF / Share)
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CleanPrimary.copy(alpha = 0.08f)),
                            border = BorderStroke(1.dp, CleanPrimary.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Official Accounting Statement",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanPrimary
                                    )
                                    Text(
                                        text = "Printable & exportable with complete breakdown",
                                        fontSize = 11.sp,
                                        color = CleanTextMuted
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { viewModel.shareFarmerSettlementBill(context, bill) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        border = BorderStroke(1.dp, CleanPrimary),
                                        modifier = Modifier.testTag("btn_share_bill_summary")
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = CleanPrimary)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Share", fontSize = 11.sp, color = CleanPrimary, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { viewModel.printFarmerSettlementBill(context, bill) },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary),
                                        modifier = Modifier.testTag("btn_print_pdf_bill")
                                    ) {
                                        Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Print / PDF", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    // Bill Sheet Presentation Container
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, CleanBorder),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                // Farm Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = bill.companyName.uppercase(),
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CleanPrimary,
                                            letterSpacing = 0.5.sp
                                        )
                                        Text(
                                            text = "FARMER ACCOUNT SUMMARY & FINAL SETTLEMENT",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CleanTextSub
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = bill.settlementNumber,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CleanTextBody
                                        )
                                        Text(
                                            text = DateUtil.formatDate(bill.settlementDate),
                                            fontSize = 11.sp,
                                            color = CleanTextMuted
                                        )
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    thickness = 2.dp,
                                    color = CleanPrimary
                                )

                                // Farmer Details Grid
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CleanItemIconBg)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Farmer Name: ${bill.farmer.name}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                                        Text("ID: #FMR-${bill.farmer.id.take(6).uppercase()}", fontSize = 11.sp, color = CleanTextMuted)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Chak / Village: ${bill.villageOrChak}", fontSize = 11.sp, color = CleanTextBody)
                                        Text("Phone: ${bill.farmer.phone.ifEmpty { "N/A" }}", fontSize = 11.sp, color = CleanTextBody)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Land Area: ${bill.landAcres} Acres", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CleanTextBody)
                                        Text(
                                            "Share: ${bill.farmer.farmerSharePercentage.toInt()}% Farmer / ${bill.farmer.landownerSharePercentage.toInt()}% Zamindar",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CleanPrimary
                                        )
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Season: ${bill.seasonName}", fontSize = 11.sp, color = CleanTextMuted)
                                        Text("Crops: ${bill.cropNames.joinToString(", ")}", fontSize = 11.sp, color = CleanTextMuted)
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                // SECTION 1: ACCOUNT SUMMARY TABLE
                                Text(
                                    text = "1. ACCOUNT SUMMARY",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.5.sp,
                                    color = CleanPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White)
                                        .border(BorderStroke(1.dp, CleanBorder), RoundedCornerShape(10.dp))
                                ) {
                                    // Table Header
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(CleanPrimary)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text("PARTICULAR", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        Text("AMOUNT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }

                                    SummaryTableRow(
                                        title = "Total Crop Income (${bill.farmer.farmerSharePercentage.toInt()}% Share)",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.totalCropIncome),
                                        textColor = CleanPrimary,
                                        isBold = false
                                    )
                                    HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)

                                    SummaryTableRow(
                                        title = "Total Cash Advances",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.totalCashAdvances),
                                        textColor = CleanTextBody,
                                        isBold = false
                                    )
                                    HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)

                                    SummaryTableRow(
                                        title = "Total Fertilizer / Pesticide",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.totalFertilizerPesticide),
                                        textColor = CleanTextBody,
                                        isBold = false
                                    )
                                    HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)

                                    SummaryTableRow(
                                        title = "Total Labour / Chunai Mazdoori",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.totalLabour),
                                        textColor = CleanTextBody,
                                        isBold = false
                                    )
                                    HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)

                                    if (bill.totalTractorMachinery > 0) {
                                        SummaryTableRow(
                                            title = "Total Tractor / Machinery",
                                            amount = "Rs. " + CurrencyUtil.formatRs(bill.totalTractorMachinery),
                                            textColor = CleanTextBody,
                                            isBold = false
                                        )
                                        HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)
                                    }

                                    if (bill.totalIrrigationFuel > 0) {
                                        SummaryTableRow(
                                            title = "Total Irrigation / Diesel Fuel",
                                            amount = "Rs. " + CurrencyUtil.formatRs(bill.totalIrrigationFuel),
                                            textColor = CleanTextBody,
                                            isBold = false
                                        )
                                        HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)
                                    }

                                    if (bill.totalTransport > 0) {
                                        SummaryTableRow(
                                            title = "Total Transport / Freight",
                                            amount = "Rs. " + CurrencyUtil.formatRs(bill.totalTransport),
                                            textColor = CleanTextBody,
                                            isBold = false
                                        )
                                        HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)
                                    }

                                    SummaryTableRow(
                                        title = "Total Other Expenses",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.totalOtherExpenses),
                                        textColor = CleanTextBody,
                                        isBold = false
                                    )
                                    HorizontalDivider(thickness = 1.dp, color = CleanBorder)

                                    // Total Farming Expenses (excluding cash advances)
                                    SummaryTableRow(
                                        title = "Total Farming Expenses",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.totalFarmingExpenses),
                                        textColor = CleanTextTitle,
                                        isBold = true,
                                        backgroundColor = CleanPrimary.copy(alpha = 0.06f)
                                    )
                                    HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)

                                    // Total Advances
                                    SummaryTableRow(
                                        title = "Total Advances",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.totalAdvances),
                                        textColor = CleanTextTitle,
                                        isBold = true,
                                        backgroundColor = CleanPrimary.copy(alpha = 0.06f)
                                    )
                                    HorizontalDivider(thickness = 1.dp, color = CleanBorder)

                                    // Total Deduction = Total Farming Expenses + Total Cash Advances
                                    SummaryTableRow(
                                        title = "Total Deduction (Expenses + Advances)",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.totalDeduction),
                                        textColor = CleanDebitRed,
                                        isBold = true,
                                        backgroundColor = CleanDebitRedBg.copy(alpha = 0.6f)
                                    )
                                    HorizontalDivider(thickness = 1.dp, color = CleanBorder)

                                    // Farmer Net Balance = Crop Income - Total Deduction
                                    SummaryTableRow(
                                        title = "Farmer Net Balance (Income − Deductions)",
                                        amount = "Rs. " + CurrencyUtil.formatRs(bill.farmerNetBalance),
                                        textColor = if (bill.farmerNetBalance >= 0) CleanCreditGreen else CleanDebitRed,
                                        isBold = true,
                                        backgroundColor = if (bill.farmerNetBalance >= 0) CleanCreditGreenBg else CleanDebitRedBg
                                    )

                                    if (bill.totalWasooliSettled > 0) {
                                        HorizontalDivider(thickness = 0.5.dp, color = CleanBorder)
                                        SummaryTableRow(
                                            title = "Wasooli Payments Settled",
                                            amount = "− Rs. " + CurrencyUtil.formatRs(bill.totalWasooliSettled),
                                            textColor = CleanTextMuted,
                                            isBold = false
                                        )
                                        HorizontalDivider(thickness = 1.dp, color = CleanBorder)
                                        SummaryTableRow(
                                            title = "Final Settlement Balance",
                                            amount = "Rs. " + CurrencyUtil.formatRs(bill.finalNetBalance),
                                            textColor = if (bill.finalNetBalance >= 0) CleanCreditGreen else CleanDebitRed,
                                            isBold = true,
                                            backgroundColor = if (bill.finalNetBalance >= 0) CleanCreditGreenBg else CleanDebitRedBg
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(22.dp))

                                // SECTION 2: COMPLETE TRANSACTION HISTORY
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "2. COMPLETE TRANSACTION HISTORY",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp,
                                        color = CleanPrimary
                                    )
                                    Text(
                                        text = "${bill.transactions.size} Entries",
                                        fontSize = 11.sp,
                                        color = CleanTextMuted,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))

                                val horizontalScrollState = rememberScrollState()
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White)
                                        .border(BorderStroke(1.dp, CleanBorder), RoundedCornerShape(10.dp))
                                        .horizontalScroll(horizontalScrollState)
                                ) {
                                    Column(modifier = Modifier.width(680.dp)) {
                                        // Transaction Table Header
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(CleanPrimary.copy(alpha = 0.9f))
                                                .padding(horizontal = 8.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("Date", modifier = Modifier.width(70.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text("Type", modifier = Modifier.width(85.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text("Description", modifier = Modifier.width(175.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                            Text("Qty", modifier = Modifier.width(70.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
                                            Text("Debit", modifier = Modifier.width(90.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.End)
                                            Text("Credit", modifier = Modifier.width(90.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.End)
                                            Text("Balance", modifier = Modifier.width(100.dp), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.End)
                                        }

                                        if (bill.transactions.isEmpty()) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(24.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text("No transactions recorded for this period", fontSize = 12.sp, color = CleanTextMuted)
                                            }
                                        } else {
                                            bill.transactions.forEachIndexed { index, tx ->
                                                val rowBg = if (index % 2 == 0) Color.White else CleanItemIconBg.copy(alpha = 0.5f)
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(rowBg)
                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(DateUtil.formatDate(tx.date), modifier = Modifier.width(70.dp), fontSize = 10.5.sp, color = CleanTextBody)
                                                    Box(
                                                        modifier = Modifier
                                                            .width(85.dp)
                                                            .clip(RoundedCornerShape(4.dp))
                                                            .background(getTransactionTypeBg(tx.transactionType))
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = tx.transactionType,
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = getTransactionTypeColor(tx.transactionType)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.width(175.dp).padding(horizontal = 4.dp)) {
                                                        Text(tx.description, fontSize = 10.5.sp, fontWeight = FontWeight.Medium, color = CleanTextTitle, maxLines = 1)
                                                        if (tx.notes.isNotBlank()) {
                                                            Text(tx.notes, fontSize = 9.sp, color = CleanTextMuted, maxLines = 1)
                                                        }
                                                    }
                                                    Text(tx.quantity, modifier = Modifier.width(70.dp), fontSize = 10.sp, color = CleanTextMuted, textAlign = TextAlign.Center)
                                                    Text(
                                                        text = if (tx.debit > 0) CurrencyUtil.formatRs(tx.debit) else "−",
                                                        modifier = Modifier.width(90.dp),
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (tx.debit > 0) CleanDebitRed else CleanTextMuted,
                                                        textAlign = TextAlign.End
                                                    )
                                                    Text(
                                                        text = if (tx.credit > 0) CurrencyUtil.formatRs(tx.credit) else "−",
                                                        modifier = Modifier.width(90.dp),
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (tx.credit > 0) CleanCreditGreen else CleanTextMuted,
                                                        textAlign = TextAlign.End
                                                    )
                                                    Text(
                                                        text = CurrencyUtil.formatRs(tx.runningBalance),
                                                        modifier = Modifier.width(100.dp),
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (tx.runningBalance >= 0) CleanCreditGreen else CleanDebitRed,
                                                        textAlign = TextAlign.End
                                                    )
                                                }
                                                HorizontalDivider(thickness = 0.5.dp, color = CleanBorder.copy(alpha = 0.5f))
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                // SECTION 3: FINAL SETTLEMENT HIGHLIGHT CARD
                                val statusBg = when (bill.status) {
                                    SettlementStatus.PAYABLE_TO_FARMER -> CleanCreditGreenBg
                                    SettlementStatus.RECEIVABLE_FROM_FARMER -> CleanDebitRedBg
                                    SettlementStatus.SETTLED -> CleanItemIconBg
                                }
                                val statusColor = when (bill.status) {
                                    SettlementStatus.PAYABLE_TO_FARMER -> CleanCreditGreen
                                    SettlementStatus.RECEIVABLE_FROM_FARMER -> CleanDebitRed
                                    SettlementStatus.SETTLED -> CleanTextSub
                                }
                                val statusTitle = when (bill.status) {
                                    SettlementStatus.PAYABLE_TO_FARMER -> "PROFIT / AMOUNT PAYABLE TO FARMER"
                                    SettlementStatus.RECEIVABLE_FROM_FARMER -> "LOSS / AMOUNT RECEIVABLE FROM FARMER"
                                    SettlementStatus.SETTLED -> "ACCOUNT FULLY SETTLED"
                                }
                                val statusDirection = when (bill.status) {
                                    SettlementStatus.PAYABLE_TO_FARMER -> "Company (Zamindar) → Farmer"
                                    SettlementStatus.RECEIVABLE_FROM_FARMER -> "Farmer → Company (Zamindar)"
                                    SettlementStatus.SETTLED -> "No pending balance"
                                }

                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("card_final_settlement_status"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = statusBg),
                                    border = BorderStroke(1.5.dp, statusColor)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "FINAL SETTLEMENT BALANCE",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.8.sp,
                                            color = statusColor
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Rs. " + CurrencyUtil.formatRs(kotlin.math.abs(bill.finalNetBalance)),
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.Black,
                                            color = statusColor
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(20.dp))
                                                .background(statusColor)
                                                .padding(horizontal = 14.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                text = statusTitle,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Direction: $statusDirection",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = CleanTextBody
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(28.dp))

                                // Signatures Block
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(130.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(1.dp)
                                                .background(CleanTextMuted)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Prepared By", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                                        Text("Accountant / Manager", fontSize = 9.5.sp, color = CleanTextMuted)
                                    }

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.width(130.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(1.dp)
                                                .background(CleanTextMuted)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("Farmer Signature", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                                        Text("${bill.farmer.name} / Thumb", fontSize = 9.5.sp, color = CleanTextMuted)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "Generated automatically by Zamindar Khata Management System",
                                    fontSize = 9.5.sp,
                                    color = CleanTextMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryTableRow(
    title: String,
    amount: String,
    textColor: Color,
    isBold: Boolean,
    backgroundColor: Color = Color.Transparent
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isBold) CleanTextTitle else CleanTextBody
        )
        Text(
            text = amount,
            fontSize = 12.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.SemiBold,
            color = textColor
        )
    }
}

private fun getTransactionTypeBg(type: String): Color {
    return when (type) {
        "Crop Sale" -> CleanCreditGreenBg
        "Cash Advance" -> Color(0xFFFFF3E0)
        "Fertilizer", "Pesticide" -> Color(0xFFE3F2FD)
        "Labour" -> Color(0xFFF3E5F5)
        "Tractor", "Irrigation", "Transport" -> Color(0xFFEDE7F6)
        "Payment Received" -> CleanCreditGreenBg
        else -> CleanItemIconBg
    }
}

private fun getTransactionTypeColor(type: String): Color {
    return when (type) {
        "Crop Sale" -> CleanCreditGreen
        "Cash Advance" -> Color(0xFFE65100)
        "Fertilizer", "Pesticide" -> Color(0xFF1565C0)
        "Labour" -> Color(0xFF7B1FA2)
        "Tractor", "Irrigation", "Transport" -> Color(0xFF512DA8)
        "Payment Received" -> CleanCreditGreen
        else -> CleanTextBody
    }
}
