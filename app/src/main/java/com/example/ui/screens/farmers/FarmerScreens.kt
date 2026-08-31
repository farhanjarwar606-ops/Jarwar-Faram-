package com.example.ui.screens.farmers

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Farmer
import com.example.data.model.FarmerLedgerSummary
import com.example.data.model.LedgerTransaction
import com.example.ui.components.AppSearchBar
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateView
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
import com.example.util.WeightUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmersListScreen(
    viewModel: MainViewModel,
    onNavigateToAddFarmer: () -> Unit,
    onNavigateToFarmerDetail: (String) -> Unit
) {
    val farmers by viewModel.filteredFarmers.collectAsState()
    val summaries by viewModel.farmerLedgerSummaries.collectAsState()
    val searchQuery by viewModel.farmerSearchQuery.collectAsState()

    var farmerToDelete by remember { mutableStateOf<Farmer?>(null) }

    if (farmerToDelete != null) {
        ConfirmActionDialog(
            title = "Delete Farmer Record?",
            message = "Are you sure you want to delete ${farmerToDelete?.name}? Existing bills will remain but the farmer's profile will be removed.",
            confirmText = "Delete Farmer",
            isDestructive = true,
            onConfirm = {
                val f = farmerToDelete
                if (f != null) viewModel.deleteFarmer(f.id, f.name)
                farmerToDelete = null
            },
            onDismiss = { farmerToDelete = null }
        )
    }

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "TENANT MANAGEMENT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = CleanTextSub
                        )
                        Text(
                            text = "Farmers Khata Directory",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextTitle
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = CleanHeaderBg)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddFarmer,
                containerColor = CleanPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("fab_add_farmer")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Farmer")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                AppSearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.farmerSearchQuery.value = it },
                    placeholder = "Search farmer by name, chak, phone..."
                )
            }

            if (farmers.isEmpty()) {
                EmptyStateView(
                    title = "No Tenant Farmers Added",
                    description = "Add farmers with their allocated acreage, chak details, and phone to maintain individual ledgers.",
                    icon = Icons.Default.People
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(farmers, key = { it.id }) { farmer ->
                        val summary = summaries.find { it.farmer.id == farmer.id }
                        FarmerItemCard(
                            farmer = farmer,
                            summary = summary,
                            onClick = { onNavigateToFarmerDetail(farmer.id) },
                            onDelete = { farmerToDelete = farmer }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FarmerItemCard(
    farmer: Farmer,
    summary: FarmerLedgerSummary?,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("farmer_item_${farmer.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CleanSurface),
        border = BorderStroke(1.dp, CleanBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CleanItemIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = farmer.name.take(1).uppercase(),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanPrimary
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = farmer.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextTitle
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "${farmer.landAcres} Acres • ${farmer.villageOrChak.ifBlank { "Chak General" }}",
                                fontSize = 12.sp,
                                color = CleanTextMuted
                            )
                            val fPct = farmer.farmerSharePercentage.toInt()
                            val zPct = farmer.landownerSharePercentage.toInt()
                            val shareBadgeText = when {
                                fPct == 100 -> "100% Farmer"
                                fPct == 50 && zPct == 50 -> "50/50"
                                else -> "$fPct% / $zPct%"
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(CleanPrimary.copy(alpha = 0.12f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = shareBadgeText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanPrimary
                                )
                            }
                        }
                    }
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CleanDebitRed, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick financial stats
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CleanItemIconBg)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    val fPct = farmer.farmerSharePercentage.toInt()
                    Text("$fPct% Crop Gross", fontSize = 10.sp, color = CleanTextMuted)
                    Text(
                        CurrencyUtil.formatRs(summary?.grossIncome ?: 0.0),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextBody
                    )
                }

                Column {
                    Text("Deductions & Cash", fontSize = 10.sp, color = CleanTextMuted)
                    val totalDebits = (summary?.chunaiMazdoori ?: 0.0) + (summary?.directExpenses ?: 0.0) + (summary?.cashTaken ?: 0.0)
                    Text(
                        "− " + CurrencyUtil.formatRs(totalDebits),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanDebitRed
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    val bal = summary?.finalBalance ?: 0.0
                    Text(
                        text = if (bal >= 0) "Zamindar Owes" else "Farmer Owes",
                        fontSize = 10.sp,
                        color = if (bal >= 0) CleanCreditGreen else CleanDebitRed,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        CurrencyUtil.formatRs(kotlin.math.abs(bal)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (bal >= 0) CleanCreditGreen else CleanDebitRed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmerDetailLedgerScreen(
    viewModel: MainViewModel,
    farmerId: String,
    onNavigateBack: () -> Unit,
    onNavigateToEditFarmer: () -> Unit,
    onNavigateToAddExpense: (String) -> Unit,
    onNavigateToAddWasooli: (String) -> Unit,
    onNavigateToSettlementBill: (String) -> Unit = {}
) {
    val summary by viewModel.getFarmerSummary(farmerId).collectAsState(initial = null)
    val transactions by viewModel.getFarmerTransactions(farmerId).collectAsState(initial = emptyList())
    val context = LocalContext.current

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = summary?.farmer?.name ?: "Farmer Ledger",
                        fontWeight = FontWeight.Bold,
                        color = CleanTextTitle
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = CleanTextTitle)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onNavigateToSettlementBill(farmerId) },
                        modifier = Modifier.testTag("btn_top_settlement_bill")
                    ) {
                        Icon(Icons.Default.ReceiptLong, contentDescription = "Settlement Bill", tint = CleanPrimary)
                    }
                    IconButton(onClick = onNavigateToEditFarmer) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Farmer", tint = CleanTextTitle)
                    }
                    IconButton(onClick = {
                        summary?.let { viewModel.shareFarmerLedger(context, it) }
                    }) {
                        Icon(Icons.Default.Share, contentDescription = "Share Khata", tint = CleanPrimary)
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Farmer Summary Card
                item {
                    if (summary != null) {
                        val s = summary!!
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CleanSurface),
                            border = BorderStroke(1.dp, CleanBorder)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = s.farmer.name,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CleanTextTitle
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = "Land: ${s.farmer.landAcres} Acres • ${s.farmer.villageOrChak}",
                                                fontSize = 12.sp,
                                                color = CleanTextMuted
                                            )
                                            val fPct = s.farmer.farmerSharePercentage.toInt()
                                            val zPct = s.farmer.landownerSharePercentage.toInt()
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(CleanPrimary.copy(alpha = 0.12f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Share: $fPct% / $zPct%",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CleanPrimary
                                                )
                                            }
                                        }
                                        if (s.farmer.phone.isNotBlank()) {
                                            Text(
                                                text = "📞 ${s.farmer.phone}",
                                                fontSize = 12.sp,
                                                color = CleanPrimary
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (s.finalBalance >= 0) CleanCreditGreenBg else CleanDebitRedBg)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = if (s.finalBalance >= 0) "PAYABLE TO FARMER" else "DUE FROM FARMER",
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (s.finalBalance >= 0) CleanCreditGreen else CleanDebitRed
                                            )
                                            Text(
                                                text = CurrencyUtil.formatRs(kotlin.math.abs(s.finalBalance)),
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (s.finalBalance >= 0) CleanCreditGreen else CleanDebitRed
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Breakdown List
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(CleanItemIconBg)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val fPct = s.farmer.farmerSharePercentage.toInt()
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("$fPct% Crop Sale Gross Income:", fontSize = 12.sp, color = CleanTextMuted)
                                        Text(CurrencyUtil.formatRs(s.grossIncome), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanPrimary)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("− $fPct% Chunai Mazdoori Share:", fontSize = 12.sp, color = CleanTextMuted)
                                        Text("− " + CurrencyUtil.formatRs(s.chunaiMazdoori), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanDebitRed)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("− Direct Farm Expenses:", fontSize = 12.sp, color = CleanTextMuted)
                                        Text("− " + CurrencyUtil.formatRs(s.directExpenses), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanDebitRed)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("− Cash Advances Taken:", fontSize = 12.sp, color = CleanTextMuted)
                                        Text("− " + CurrencyUtil.formatRs(s.cashTaken), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanDebitRed)
                                    }
                                    HorizontalDivider(thickness = 1.dp, color = CleanBorder)
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("Net Harvest Income:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                                        Text(CurrencyUtil.formatRs(s.netIncome), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CleanTextBody)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("− Wasooli Payments Settled:", fontSize = 12.sp, color = CleanTextMuted)
                                        Text("− " + CurrencyUtil.formatRs(s.totalWasooliPaid), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanCreditGreen)
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Quick Actions
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(
                                        onClick = { onNavigateToAddExpense(farmerId) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, CleanBorder)
                                    ) {
                                        Text("+ Add Expense / Cash", fontSize = 11.sp, color = CleanTextBody, fontWeight = FontWeight.SemiBold)
                                    }
                                    Button(
                                        onClick = { onNavigateToAddWasooli(farmerId) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
                                    ) {
                                        Text("+ Record Wasooli", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedButton(
                                    onClick = { onNavigateToSettlementBill(farmerId) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("btn_view_settlement_bill_screen"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = CleanPrimary.copy(alpha = 0.08f)
                                    ),
                                    border = BorderStroke(1.dp, CleanPrimary.copy(alpha = 0.5f))
                                ) {
                                    Icon(
                                        Icons.Default.ReceiptLong,
                                        contentDescription = null,
                                        tint = CleanPrimary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "🧾 View Account Summary & Final Settlement Bill",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanPrimary
                                    )
                                }
                            }
                        }
                    }
                }

                // Transaction Ledger Title
                item {
                    Text(
                        text = "DETAILED LEDGER PASSBOOK (${transactions.size} Entries)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = CleanTextSub,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (transactions.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = "No Transactions",
                            description = "Transactions from crop bills, expenses, and wasooli will appear chronologically here.",
                            icon = Icons.Default.Receipt
                        )
                    }
                } else {
                    items(transactions, key = { it.id }) { tx ->
                        LedgerTransactionCard(tx = tx)
                    }
                }
            }
        }
    }
}

@Composable
fun LedgerTransactionCard(tx: LedgerTransaction) {
    val isCredit = tx.creditAmount > 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CleanSurface),
        border = BorderStroke(1.dp, CleanBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isCredit) CleanCreditGreenBg else CleanDebitRedBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isCredit) "➕" else "➖",
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextTitle
                )
                Text(
                    text = "${DateUtil.formatDate(tx.date)} • ${tx.categoryName}",
                    fontSize = 11.sp,
                    color = CleanTextMuted
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isCredit) "+ ${CurrencyUtil.formatRs(tx.creditAmount)}" else "− ${CurrencyUtil.formatRs(tx.debitAmount)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isCredit) CleanCreditGreen else CleanDebitRed
                )
                Text(
                    text = "Bal: ${CurrencyUtil.formatRs(tx.balanceAfter)}",
                    fontSize = 10.sp,
                    color = CleanTextMuted
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditFarmerScreen(
    viewModel: MainViewModel,
    farmerId: String? = null,
    onNavigateBack: () -> Unit
) {
    val existingFarmer = viewModel.allFarmers.collectAsState().value.find { it.id == farmerId }

    var name by remember { mutableStateOf(existingFarmer?.name ?: "") }
    var phone by remember { mutableStateOf(existingFarmer?.phone ?: "") }
    var villageOrChak by remember { mutableStateOf(existingFarmer?.villageOrChak ?: "") }
    var landAcres by remember { mutableStateOf(if (existingFarmer != null && existingFarmer.landAcres > 0) existingFarmer.landAcres.toString() else "") }
    var notes by remember { mutableStateOf(existingFarmer?.notes ?: "") }

    // Share & Ownership Option: "HUNDRED_FARMER", "FIFTY_FIFTY", "CUSTOM"
    var shareOption by remember {
        mutableStateOf(
            existingFarmer?.shareOption ?: if (existingFarmer != null) {
                if (existingFarmer.farmerSharePercentage == 100.0) "HUNDRED_FARMER"
                else if (existingFarmer.farmerSharePercentage == 50.0 && existingFarmer.landownerSharePercentage == 50.0) "FIFTY_FIFTY"
                else "CUSTOM"
            } else "FIFTY_FIFTY"
        )
    }

    var customFarmerPercent by remember {
        mutableStateOf(
            if (existingFarmer != null) {
                val f = existingFarmer.farmerSharePercentage
                if (f % 1.0 == 0.0) f.toInt().toString() else f.toString()
            } else "50"
        )
    }

    var customLandownerPercent by remember {
        mutableStateOf(
            if (existingFarmer != null) {
                val l = existingFarmer.landownerSharePercentage
                if (l % 1.0 == 0.0) l.toInt().toString() else l.toString()
            } else "50"
        )
    }

    val effectiveFarmerPct: Double
    val effectiveLandownerPct: Double

    when (shareOption) {
        "HUNDRED_FARMER" -> {
            effectiveFarmerPct = 100.0
            effectiveLandownerPct = 0.0
        }
        "FIFTY_FIFTY" -> {
            effectiveFarmerPct = 50.0
            effectiveLandownerPct = 50.0
        }
        else -> {
            effectiveFarmerPct = customFarmerPercent.toDoubleOrNull() ?: 50.0
            effectiveLandownerPct = customLandownerPercent.toDoubleOrNull() ?: (100.0 - effectiveFarmerPct)
        }
    }

    val customFarmerVal = customFarmerPercent.toDoubleOrNull()
    val customLandownerVal = customLandownerPercent.toDoubleOrNull()
    val customSum = (customFarmerVal ?: 0.0) + (customLandownerVal ?: 0.0)
    val isCustomValid = customFarmerVal != null && customLandownerVal != null &&
            customFarmerVal >= 0.0 && customLandownerVal >= 0.0 &&
            kotlin.math.abs(customSum - 100.0) < 0.01

    val isPercentageValid = if (shareOption == "CUSTOM") isCustomValid else true

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingFarmer != null) "Edit Farmer" else "Add Tenant Farmer",
                        fontWeight = FontWeight.Bold,
                        color = CleanTextTitle
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = CleanTextTitle)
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
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Farmer Full Name *") },
                placeholder = { Text("e.g. Muhammad Aslam") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_farmer_name"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = villageOrChak,
                onValueChange = { villageOrChak = it },
                label = { Text("Chak / Village / Moza *") },
                placeholder = { Text("e.g. Chak 88/10-R") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_farmer_chak"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = landAcres,
                onValueChange = { landAcres = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("Assigned Land (Acres) *") },
                placeholder = { Text("e.g. 12.5") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_farmer_acres"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Farmer Share / Ownership Percentage Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = BorderStroke(1.dp, CleanBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "FARMER SHARE & OWNERSHIP",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextSub,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Choose crop harvest & mazdoori sharing ratio",
                        fontSize = 12.sp,
                        color = CleanTextMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Option 1: 100% Farmer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { shareOption = "HUNDRED_FARMER" }
                            .background(if (shareOption == "HUNDRED_FARMER") CleanPrimary.copy(alpha = 0.08f) else Color.Transparent)
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = shareOption == "HUNDRED_FARMER",
                            onClick = { shareOption = "HUNDRED_FARMER" },
                            colors = RadioButtonDefaults.colors(selectedColor = CleanPrimary),
                            modifier = Modifier.testTag("radio_100_farmer")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("100% Farmer", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                            Text("Farmer receives 100% harvest share (0% Landowner)", fontSize = 11.sp, color = CleanTextMuted)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CleanPrimary.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("100 / 0", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CleanPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Option 2: 50% Farmer / 50% Landowner
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { shareOption = "FIFTY_FIFTY" }
                            .background(if (shareOption == "FIFTY_FIFTY") CleanPrimary.copy(alpha = 0.08f) else Color.Transparent)
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = shareOption == "FIFTY_FIFTY",
                            onClick = { shareOption = "FIFTY_FIFTY" },
                            colors = RadioButtonDefaults.colors(selectedColor = CleanPrimary),
                            modifier = Modifier.testTag("radio_50_50")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("50% Farmer / 50% Landowner", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                            Text("Standard equal division between Farmer and Landowner", fontSize = 11.sp, color = CleanTextMuted)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CleanPrimary.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("50 / 50", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CleanPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Option 3: Custom Percentage
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { shareOption = "CUSTOM" }
                            .background(if (shareOption == "CUSTOM") CleanPrimary.copy(alpha = 0.08f) else Color.Transparent)
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = shareOption == "CUSTOM",
                            onClick = { shareOption = "CUSTOM" },
                            colors = RadioButtonDefaults.colors(selectedColor = CleanPrimary),
                            modifier = Modifier.testTag("radio_custom_share")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Custom Percentage", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                            Text("Enter custom Farmer % and Landowner % (Must total 100%)", fontSize = 11.sp, color = CleanTextMuted)
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CleanPrimary.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text("Custom", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = CleanPrimary)
                        }
                    }

                    // Custom Percentage inputs
                    if (shareOption == "CUSTOM") {
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(thickness = 1.dp, color = CleanBorder.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedTextField(
                                value = customFarmerPercent,
                                onValueChange = { input ->
                                    customFarmerPercent = input.filter { c -> c.isDigit() || c == '.' }
                                    val f = customFarmerPercent.toDoubleOrNull()
                                    if (f != null && f in 0.0..100.0) {
                                        val rem = 100.0 - f
                                        customLandownerPercent = if (rem % 1.0 == 0.0) rem.toInt().toString() else rem.toString()
                                    }
                                },
                                label = { Text("Farmer Share % *") },
                                placeholder = { Text("e.g. 60") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_custom_farmer_percent"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CleanPrimary,
                                    unfocusedBorderColor = CleanBorder,
                                    unfocusedContainerColor = CleanBackground,
                                    focusedContainerColor = CleanBackground
                                )
                            )

                            OutlinedTextField(
                                value = customLandownerPercent,
                                onValueChange = { input ->
                                    customLandownerPercent = input.filter { c -> c.isDigit() || c == '.' }
                                    val l = customLandownerPercent.toDoubleOrNull()
                                    if (l != null && l in 0.0..100.0) {
                                        val rem = 100.0 - l
                                        customFarmerPercent = if (rem % 1.0 == 0.0) rem.toInt().toString() else rem.toString()
                                    }
                                },
                                label = { Text("Landowner Share % *") },
                                placeholder = { Text("e.g. 40") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_custom_landowner_percent"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CleanPrimary,
                                    unfocusedBorderColor = CleanBorder,
                                    unfocusedContainerColor = CleanBackground,
                                    focusedContainerColor = CleanBackground
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Visual Ratio Progress Bar
                        if (effectiveFarmerPct + effectiveLandownerPct > 0) {
                            val fWeight = (effectiveFarmerPct / 100.0).toFloat().coerceIn(0.01f, 0.99f)
                            val zWeight = (1.0f - fWeight).coerceIn(0.01f, 0.99f)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(CleanBorder)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(fWeight)
                                        .fillMaxSize()
                                        .background(CleanPrimary)
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(zWeight)
                                        .fillMaxSize()
                                        .background(CleanTextSub.copy(alpha = 0.35f))
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                        }

                        // Validation status
                        if (isCustomValid) {
                            Text(
                                text = "✓ Total is 100% (${effectiveFarmerPct.toInt()}% Farmer / ${effectiveLandownerPct.toInt()}% Landowner)",
                                fontSize = 11.sp,
                                color = CleanCreditGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = "⚠ Total must always equal 100%. (Current sum: ${customSum.toInt()}%)",
                                fontSize = 11.sp,
                                color = CleanDebitRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Mobile Phone") },
                placeholder = { Text("e.g. 0300-1234567") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_farmer_phone"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / CNIC") },
                placeholder = { Text("e.g. Plot #3 east tubewell area") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_farmer_notes"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    if (name.isNotBlank() && isPercentageValid) {
                        val farmer = Farmer(
                            id = existingFarmer?.id ?: java.util.UUID.randomUUID().toString(),
                            userId = "",
                            name = name.trim(),
                            phone = phone.trim(),
                            villageOrChak = villageOrChak.trim(),
                            landAcres = landAcres.toDoubleOrNull() ?: 0.0,
                            farmerSharePercentage = effectiveFarmerPct,
                            landownerSharePercentage = effectiveLandownerPct,
                            shareOption = shareOption,
                            notes = notes.trim()
                        )
                        viewModel.saveFarmer(farmer) {
                            onNavigateBack()
                        }
                    }
                },
                enabled = name.isNotBlank() && isPercentageValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_farmer_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
            ) {
                Text(if (existingFarmer != null) "Update Farmer" else "Save Farmer Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }
    }
}
