package com.example.ui.screens.expenses

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.LocalAtm
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Expense
import com.example.data.model.ExpenseCategory
import com.example.data.model.ExpenseTargetType
import com.example.data.model.FarmerPayment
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
import com.example.ui.theme.CleanPrimary
import com.example.ui.theme.CleanSurface
import com.example.ui.theme.CleanTextMuted
import com.example.ui.theme.CleanTextSub
import com.example.ui.theme.CleanTextTitle
import com.example.ui.viewmodel.MainViewModel
import com.example.util.CurrencyUtil
import com.example.util.DateUtil

fun getExpenseCategoryLabel(cat: ExpenseCategory): String {
    return when (cat) {
        ExpenseCategory.CHUNAI_MAZDOORI -> "Chunai / Mazdoori"
        ExpenseCategory.FERTILIZER -> "Fertilizer / Khad"
        ExpenseCategory.PESTICIDE_SPRAY -> "Pesticide Spray"
        ExpenseCategory.SEEDS -> "Seeds / Beej"
        ExpenseCategory.DIESEL_FUEL -> "Diesel / Fuel"
        ExpenseCategory.TUBEWELL_ELECTRICITY -> "Tube-well & Electricity"
        ExpenseCategory.TRACTOR_MACHINERY -> "Tractor & Machinery"
        ExpenseCategory.FARMER_DIRECT_EXPENSE -> "Farmer Direct Expense"
        ExpenseCategory.FARMER_CASH_TAKEN -> "Farmer Cash Advance"
        ExpenseCategory.ZAMINDAR_FARM_EXPENSE -> "Zamindar Farm General"
        ExpenseCategory.ZAMINDAR_PERSONAL_EXPENSE -> "Zamindar Personal"
        ExpenseCategory.ZAMINDAR_CASH_TAKEN -> "Zamindar Cash Taken"
        ExpenseCategory.OTHER -> "Other"
    }
}

fun getExpenseCategoryEmoji(cat: ExpenseCategory): String {
    return when (cat) {
        ExpenseCategory.FERTILIZER -> "🧪"
        ExpenseCategory.DIESEL_FUEL -> "⛽"
        ExpenseCategory.SEEDS -> "🌱"
        ExpenseCategory.PESTICIDE_SPRAY -> "🧴"
        ExpenseCategory.TRACTOR_MACHINERY -> "🚜"
        ExpenseCategory.TUBEWELL_ELECTRICITY -> "⚡"
        ExpenseCategory.FARMER_CASH_TAKEN, ExpenseCategory.ZAMINDAR_CASH_TAKEN -> "💵"
        ExpenseCategory.CHUNAI_MAZDOORI -> "👷"
        else -> "📋"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpensesAndWasooliScreen(
    viewModel: MainViewModel,
    onNavigateToAddExpense: () -> Unit,
    onNavigateToAddWasooli: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val expenses by viewModel.filteredExpenses.collectAsState()
    val payments by viewModel.filteredPayments.collectAsState()
    val expenseSearch by viewModel.expenseSearchQuery.collectAsState()
    val wasooliSearch by viewModel.wasooliSearchQuery.collectAsState()

    var expenseToDelete by remember { mutableStateOf<Expense?>(null) }
    var paymentToDelete by remember { mutableStateOf<FarmerPayment?>(null) }

    if (expenseToDelete != null) {
        ConfirmActionDialog(
            title = "Delete Record?",
            message = "Delete \"${expenseToDelete?.title}\"? Ledgers will be updated immediately.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                val exp = expenseToDelete
                if (exp != null) viewModel.deleteExpense(exp.id, exp.title)
                expenseToDelete = null
            },
            onDismiss = { expenseToDelete = null }
        )
    }

    if (paymentToDelete != null) {
        ConfirmActionDialog(
            title = "Delete Payment Record?",
            message = "Delete Wasooli payment of Rs ${paymentToDelete?.amount}? Farmer ledger balance will be recalculated.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                val p = paymentToDelete
                if (p != null) viewModel.deletePayment(p.id)
                paymentToDelete = null
            },
            onDismiss = { paymentToDelete = null }
        )
    }

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "LEDGER ENTRIES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = CleanTextSub
                        )
                        Text(
                            text = "Expenses & Wasooli Khata",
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
                onClick = {
                    if (selectedTab == 0) onNavigateToAddExpense() else onNavigateToAddWasooli()
                },
                containerColor = if (selectedTab == 0) CleanDebitRed else CleanPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("fab_add_expense_wasooli")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = CleanHeaderBg
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            "Farm & Farmer Expenses (${expenses.size})",
                            fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == 0) CleanPrimary else CleanTextMuted
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "Wasooli Payments (${payments.size})",
                            fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                            color = if (selectedTab == 1) CleanPrimary else CleanTextMuted
                        )
                    }
                )
            }

            if (selectedTab == 0) {
                // Expenses Tab
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    AppSearchBar(
                        query = expenseSearch,
                        onQueryChange = { viewModel.expenseSearchQuery.value = it },
                        placeholder = "Search expenses by title, category, person..."
                    )
                }

                if (expenses.isEmpty()) {
                    EmptyStateView(
                        title = "No Expenses Recorded",
                        description = "Track fertilizer, diesel, seeds, cash advances, and tube-well expenses.",
                        icon = Icons.Default.TrendingDown
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(expenses, key = { it.id }) { exp ->
                            ExpenseItemCard(
                                expense = exp,
                                onDelete = { expenseToDelete = exp }
                            )
                        }
                    }
                }
            } else {
                // Wasooli Tab
                Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    AppSearchBar(
                        query = wasooliSearch,
                        onQueryChange = { viewModel.wasooliSearchQuery.value = it },
                        placeholder = "Search wasooli by farmer name, method, notes..."
                    )
                }

                if (payments.isEmpty()) {
                    EmptyStateView(
                        title = "No Wasooli Payments Found",
                        description = "Record when you settle accounts and pay net harvest balances to tenant farmers.",
                        icon = Icons.Default.LocalAtm
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(payments, key = { it.id }) { pay ->
                            PaymentItemCard(
                                payment = pay,
                                onDelete = { paymentToDelete = pay }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseItemCard(expense: Expense, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("expense_item_${expense.id}"),
        shape = RoundedCornerShape(20.dp),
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CleanDebitRedBg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = getExpenseCategoryEmoji(expense.category),
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextTitle
                )
                Text(
                    text = "${DateUtil.formatDate(expense.date)} • ${getExpenseCategoryLabel(expense.category)}",
                    fontSize = 11.sp,
                    color = CleanTextMuted
                )
                val splitLabel = if (expense.shareOption == "FIFTY_FIFTY") {
                    " • 50/50 Split (Farmer Rs ${CurrencyUtil.formatRs(expense.farmerShareAmount)} / Zamindar Rs ${CurrencyUtil.formatRs(expense.landownerShareAmount)})"
                } else if (expense.farmerSharePercentage in 0.01..99.99) {
                    " • ${expense.farmerSharePercentage.toInt()}% Farmer / ${expense.landownerSharePercentage.toInt()}% Zamindar"
                } else ""
                Text(
                    text = "Target: ${if (expense.farmerName != null) expense.farmerName else "Zamindar Farm"}$splitLabel",
                    fontSize = 11.sp,
                    color = CleanTextSub,
                    fontWeight = FontWeight.Medium
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "− " + CurrencyUtil.formatRs(expense.amount),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanDebitRed
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CleanTextMuted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun PaymentItemCard(payment: FarmerPayment, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("payment_item_${payment.id}"),
        shape = RoundedCornerShape(20.dp),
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
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(CleanCreditGreenBg),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "💰", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Wasooli to ${payment.farmerName}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanTextTitle
                )
                Text(
                    text = "${DateUtil.formatDate(payment.date)} • ${payment.paymentMode}",
                    fontSize = 11.sp,
                    color = CleanTextMuted
                )
                if (payment.notes.isNotBlank()) {
                    Text(
                        text = payment.notes,
                        fontSize = 11.sp,
                        color = CleanTextMuted
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = CurrencyUtil.formatRs(payment.amount),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CleanCreditGreen
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CleanTextMuted, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    viewModel: MainViewModel,
    presetFarmerId: String? = null,
    onNavigateBack: () -> Unit
) {
    val farmers by viewModel.allFarmers.collectAsState()
    val seasons by viewModel.allSeasons.collectAsState()

    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FERTILIZER) }
    var selectedFarmerId by remember { mutableStateOf(presetFarmerId ?: farmers.firstOrNull()?.id) }
    var selectedSeasonId by remember { mutableStateOf(seasons.firstOrNull()?.id ?: "") }
    var notes by remember { mutableStateOf("") }

    // Share / Percentage options: "HUNDRED_FARMER", "FIFTY_FIFTY", "CUSTOM"
    var shareOption by remember { mutableStateOf("HUNDRED_FARMER") }
    var customFarmerPercent by remember { mutableStateOf("50") }
    var customLandownerPercent by remember { mutableStateOf("50") }

    var categoryExpanded by remember { mutableStateOf(false) }
    var farmerExpanded by remember { mutableStateOf(false) }
    var seasonExpanded by remember { mutableStateOf(false) }

    // Ensure selectedFarmerId defaults to first farmer when farmers load
    if (selectedFarmerId == null && farmers.isNotEmpty()) {
        selectedFarmerId = presetFarmerId ?: farmers.first().id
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
        else -> { // CUSTOM
            val f = customFarmerPercent.toDoubleOrNull() ?: 50.0
            val l = customLandownerPercent.toDoubleOrNull() ?: (100.0 - f)
            effectiveFarmerPct = f
            effectiveLandownerPct = l
        }
    }

    val customFarmerVal = customFarmerPercent.toDoubleOrNull()
    val customLandownerVal = customLandownerPercent.toDoubleOrNull()
    val customSum = (customFarmerVal ?: 0.0) + (customLandownerVal ?: 0.0)
    val isCustomValid = customFarmerVal != null && customLandownerVal != null &&
            customFarmerVal >= 0.0 && customLandownerVal >= 0.0 &&
            kotlin.math.abs(customSum - 100.0) < 0.01

    val isPercentageValid = if (shareOption == "CUSTOM") isCustomValid else true

    val totalAmt = amount.toDoubleOrNull() ?: 0.0
    val farmerShareAmt = totalAmt * (effectiveFarmerPct / 100.0)
    val landownerShareAmt = totalAmt * (effectiveLandownerPct / 100.0)

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = { Text("Record Expense", fontWeight = FontWeight.Bold, color = CleanTextTitle) },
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
                value = title,
                onValueChange = { title = it },
                label = { Text("Expense Title *") },
                placeholder = { Text("e.g. Urea Khad 2 Boriyan or Diesel 50L") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_expense_title"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Total Amount (Rs) *") },
                placeholder = { Text("e.g. 18500") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_expense_amount"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Category Dropdown
            ExposedDropdownMenuBox(
                expanded = categoryExpanded,
                onExpandedChange = { categoryExpanded = !categoryExpanded }
            ) {
                OutlinedTextField(
                    value = getExpenseCategoryLabel(selectedCategory),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("dropdown_expense_category"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CleanPrimary,
                        unfocusedBorderColor = CleanBorder,
                        unfocusedContainerColor = CleanSurface,
                        focusedContainerColor = CleanSurface
                    )
                )
                ExposedDropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    ExpenseCategory.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(getExpenseCategoryLabel(cat)) },
                            onClick = {
                                selectedCategory = cat
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))

            // Charged / Allocated To Section with Share & Percentage System
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = BorderStroke(1.dp, CleanBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "CHARGED / ALLOCATED TO *",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextSub,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "Allocate expense between Farmer and Landowner",
                        fontSize = 12.sp,
                        color = CleanTextMuted
                    )

                    if (farmers.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        ExposedDropdownMenuBox(
                            expanded = farmerExpanded,
                            onExpandedChange = { farmerExpanded = !farmerExpanded }
                        ) {
                            val farmer = farmers.find { it.id == selectedFarmerId } ?: farmers.firstOrNull()
                            OutlinedTextField(
                                value = farmer?.name ?: "Select Farmer",
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Select Farmer *") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = farmerExpanded) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                                    .testTag("dropdown_target_farmer"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CleanPrimary,
                                    unfocusedBorderColor = CleanBorder,
                                    unfocusedContainerColor = CleanBackground,
                                    focusedContainerColor = CleanBackground
                                )
                            )
                            ExposedDropdownMenu(
                                expanded = farmerExpanded,
                                onDismissRequest = { farmerExpanded = false }
                            ) {
                                farmers.forEach { f ->
                                    DropdownMenuItem(
                                        text = { Text("${f.name} (${f.landAcres} Acres)") },
                                        onClick = {
                                            selectedFarmerId = f.id
                                            farmerExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Option 1: 100% Farmer
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { shareOption = "HUNDRED_FARMER" }
                            .background(if (shareOption == "HUNDRED_FARMER") CleanPrimary.copy(alpha = 0.08f) else Color.Transparent)
                            .padding(vertical = 6.dp, horizontal = 4.dp),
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
                            Text("100% debited to Farmer (0% Landowner)", fontSize = 11.sp, color = CleanTextMuted)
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
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { shareOption = "FIFTY_FIFTY" }
                            .background(if (shareOption == "FIFTY_FIFTY") CleanPrimary.copy(alpha = 0.08f) else Color.Transparent)
                            .padding(vertical = 6.dp, horizontal = 4.dp),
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
                            Text("Equal 50/50 division between Farmer and Landowner", fontSize = 11.sp, color = CleanTextMuted)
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

                    // Option 3: Custom Split
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { shareOption = "CUSTOM" }
                            .background(if (shareOption == "CUSTOM") CleanPrimary.copy(alpha = 0.08f) else Color.Transparent)
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = shareOption == "CUSTOM",
                            onClick = { shareOption = "CUSTOM" },
                            colors = RadioButtonDefaults.colors(selectedColor = CleanPrimary),
                            modifier = Modifier.testTag("radio_custom_split")
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Custom Split", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                            Text("Specify custom shares (Must total 100%)", fontSize = 11.sp, color = CleanTextMuted)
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

                    // Custom Split Percentage Inputs
                    if (shareOption == "CUSTOM") {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(thickness = 1.dp, color = CleanBorder.copy(alpha = 0.6f))
                        Spacer(modifier = Modifier.height(12.dp))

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
                                label = { Text("Farmer Share: % *") },
                                placeholder = { Text("e.g. 50") },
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
                                label = { Text("Landowner Share: % *") },
                                placeholder = { Text("e.g. 50") },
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

                        Spacer(modifier = Modifier.height(8.dp))

                        if (isCustomValid) {
                            Text(
                                text = "✓ Total is 100% (${effectiveFarmerPct.toInt()}% Farmer / ${effectiveLandownerPct.toInt()}% Landowner)",
                                fontSize = 11.sp,
                                color = CleanCreditGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = "⚠ The two percentages must total exactly 100% (Current sum: ${customSum.toInt()}%)",
                                fontSize = 11.sp,
                                color = CleanDebitRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Live calculation breakdown preview when amount is entered
                    if (totalAmt > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(CleanBackground)
                                .border(BorderStroke(1.dp, CleanBorder.copy(alpha = 0.5f)), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Farmer Share (${effectiveFarmerPct.toInt()}%):", fontSize = 12.sp, color = CleanTextSub)
                                    Text(CurrencyUtil.formatRs(farmerShareAmt), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanDebitRed)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Landowner Share (${effectiveLandownerPct.toInt()}%):", fontSize = 12.sp, color = CleanTextSub)
                                    Text(CurrencyUtil.formatRs(landownerShareAmt), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanPrimary)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Season Dropdown
            ExposedDropdownMenuBox(
                expanded = seasonExpanded,
                onExpandedChange = { seasonExpanded = !seasonExpanded }
            ) {
                val currentSeason = seasons.find { it.id == selectedSeasonId }
                OutlinedTextField(
                    value = currentSeason?.name ?: "General Season",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Season") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = seasonExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CleanPrimary,
                        unfocusedBorderColor = CleanBorder,
                        unfocusedContainerColor = CleanSurface,
                        focusedContainerColor = CleanSurface
                    )
                )
                ExposedDropdownMenu(
                    expanded = seasonExpanded,
                    onDismissRequest = { seasonExpanded = false }
                ) {
                    seasons.forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.name) },
                            onClick = {
                                selectedSeasonId = s.id
                                seasonExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Shop / Receipt #") },
                placeholder = { Text("e.g. Al-Madina Traders receipt #490") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_expense_notes"),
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
                    val sFarmer = farmers.find { it.id == selectedFarmerId } ?: farmers.firstOrNull()
                    val sSeason = seasons.find { it.id == selectedSeasonId }

                    val expense = Expense(
                        userId = "",
                        title = title.trim(),
                        amount = totalAmt,
                        category = selectedCategory,
                        targetType = if (effectiveFarmerPct > 0) ExpenseTargetType.FARMER else ExpenseTargetType.ZAMINDAR,
                        farmerId = if (effectiveFarmerPct > 0 || selectedFarmerId != null) (selectedFarmerId ?: sFarmer?.id) else null,
                        farmerName = if (effectiveFarmerPct > 0 || selectedFarmerId != null) (sFarmer?.name) else null,
                        seasonId = selectedSeasonId,
                        seasonName = sSeason?.name ?: "General Season",
                        shareOption = shareOption,
                        farmerSharePercentage = effectiveFarmerPct,
                        landownerSharePercentage = effectiveLandownerPct,
                        farmerShareAmount = farmerShareAmt,
                        landownerShareAmount = landownerShareAmt,
                        isCashWithdrawal = selectedCategory == ExpenseCategory.FARMER_CASH_TAKEN || selectedCategory == ExpenseCategory.ZAMINDAR_CASH_TAKEN,
                        notes = notes.trim()
                    )

                    viewModel.saveExpense(expense) {
                        onNavigateBack()
                    }
                },
                enabled = title.isNotBlank() && totalAmt > 0 && isPercentageValid,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_expense_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
            ) {
                Text("Save Expense Record", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWasooliScreen(
    viewModel: MainViewModel,
    presetFarmerId: String? = null,
    onNavigateBack: () -> Unit
) {
    val farmers by viewModel.allFarmers.collectAsState()
    val seasons by viewModel.allSeasons.collectAsState()

    var selectedFarmerId by remember { mutableStateOf(presetFarmerId ?: farmers.firstOrNull()?.id) }
    var amount by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf("Cash") }
    var notes by remember { mutableStateOf("") }
    var selectedSeasonId by remember { mutableStateOf(seasons.firstOrNull()?.id ?: "") }

    var farmerExpanded by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = { Text("Record Wasooli Payment", fontWeight = FontWeight.Bold, color = CleanTextTitle) },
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
            // Farmer Selection
            ExposedDropdownMenuBox(
                expanded = farmerExpanded,
                onExpandedChange = { farmerExpanded = !farmerExpanded }
            ) {
                val currentFarmer = farmers.find { it.id == selectedFarmerId }
                OutlinedTextField(
                    value = currentFarmer?.name ?: "Select Farmer",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tenant Farmer *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = farmerExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("dropdown_wasooli_farmer"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CleanPrimary,
                        unfocusedBorderColor = CleanBorder,
                        unfocusedContainerColor = CleanSurface,
                        focusedContainerColor = CleanSurface
                    )
                )
                ExposedDropdownMenu(
                    expanded = farmerExpanded,
                    onDismissRequest = { farmerExpanded = false }
                ) {
                    farmers.forEach { f ->
                        DropdownMenuItem(
                            text = { Text("${f.name} (${f.landAcres} Acres, ${f.villageOrChak})") },
                            onClick = {
                                selectedFarmerId = f.id
                                farmerExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it.filter { ch -> ch.isDigit() || ch == '.' } },
                label = { Text("Wasooli Payment Amount (Rs) *") },
                placeholder = { Text("e.g. 50000") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_wasooli_amount"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = paymentMode,
                onValueChange = { paymentMode = it },
                label = { Text("Payment Method") },
                placeholder = { Text("Cash / Bank Transfer / Cheque") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_wasooli_method"),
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
                label = { Text("Notes / Cheque # / Sign") },
                placeholder = { Text("e.g. Final Kharif harvest settlement") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_wasooli_notes"),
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
                    val sFarmer = farmers.find { it.id == selectedFarmerId }

                    if (sFarmer != null) {
                        val payment = FarmerPayment(
                            userId = "",
                            farmerId = sFarmer.id,
                            farmerName = sFarmer.name,
                            amount = amount.toDoubleOrNull() ?: 0.0,
                            seasonId = selectedSeasonId,
                            paymentMode = paymentMode.trim(),
                            notes = notes.trim()
                        )

                        viewModel.savePayment(payment) {
                            onNavigateBack()
                        }
                    }
                },
                enabled = selectedFarmerId != null && (amount.toDoubleOrNull() ?: 0.0) > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_wasooli_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
            ) {
                Text("Record Payment & Update Khata", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }
    }
}
