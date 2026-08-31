package com.example.ui.screens.bills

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
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.data.model.CropSaleBill
import com.example.ui.components.AppSearchBar
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanBorder
import com.example.ui.theme.CleanChipBg
import com.example.ui.theme.CleanDebitRed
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
fun BillsListScreen(
    viewModel: MainViewModel,
    onNavigateToAddBill: () -> Unit,
    onNavigateToEditBill: (String) -> Unit
) {
    val bills by viewModel.filteredBills.collectAsState()
    val searchQuery by viewModel.billSearchQuery.collectAsState()
    val context = LocalContext.current

    var billToDelete by remember { mutableStateOf<CropSaleBill?>(null) }

    if (billToDelete != null) {
        ConfirmActionDialog(
            title = "Delete Crop Sale Bill?",
            message = "Are you sure you want to delete Bill #${billToDelete?.billNumber}? 50/50 ledgers and farmer accounts will automatically recalculate.",
            confirmText = "Delete Bill",
            isDestructive = true,
            onConfirm = {
                val b = billToDelete
                if (b != null) viewModel.deleteCropSaleBill(b.id, b.billNumber)
                billToDelete = null
            },
            onDismiss = { billToDelete = null }
        )
    }

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "HARVEST & SALES",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = CleanTextSub
                        )
                        Text(
                            text = "Crop Sale Bills",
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
                onClick = onNavigateToAddBill,
                containerColor = CleanPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("fab_add_bill")
            ) {
                Icon(Icons.Default.Add, contentDescription = "New Bill")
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
                    onQueryChange = { viewModel.billSearchQuery.value = it },
                    placeholder = "Search bill #, farmer, crop, buyer, season..."
                )
            }

            if (bills.isEmpty()) {
                EmptyStateView(
                    title = "No Crop Bills Found",
                    description = "Create crop sale bills with automatic 50/50 division, weight calculation, and Chunai mazdoori splits.",
                    icon = Icons.Default.Receipt
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(bills, key = { it.id }) { bill ->
                        BillItemCard(
                            bill = bill,
                            onClick = { onNavigateToEditBill(bill.id) },
                            onShare = { viewModel.shareBill(context, bill) },
                            onDelete = { billToDelete = bill }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BillItemCard(
    bill: CropSaleBill,
    onClick: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("bill_item_${bill.id}"),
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
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CleanItemIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (bill.crop.lowercase()) {
                                "cotton", "kapas" -> "🌾"
                                "wheat", "gandum" -> "🌾"
                                "rice", "dhan" -> "🌾"
                                "chilli", "mirch" -> "🌶️"
                                else -> "🌱"
                            },
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "Bill #${bill.billNumber} • ${bill.crop}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextTitle
                        )
                        Text(
                            text = "Farmer: ${bill.farmerName} • ${DateUtil.formatDate(bill.date)}",
                            fontSize = 12.sp,
                            color = CleanTextMuted
                        )
                    }
                }

                Row {
                    IconButton(onClick = onShare, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Share, contentDescription = "Share Bill", tint = CleanPrimary, modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete Bill", tint = CleanDebitRed, modifier = Modifier.size(18.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Breakdown box
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CleanItemIconBg)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Weight / Rate:", fontSize = 12.sp, color = CleanTextMuted)
                    Text(
                        "${WeightUtil.formatMannKg(bill.totalWeightKg)} @ Rs ${bill.ratePerMann.toInt()}/M",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextBody
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Sale Value:", fontSize = 12.sp, color = CleanTextMuted)
                    Text(
                        CurrencyUtil.formatRs(bill.totalAmount),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = CleanPrimary
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = CleanBorder.copy(alpha = 0.5f))

                val fPct = if (bill.farmerSharePercentage > 0) bill.farmerSharePercentage.toInt() else 50
                val zPct = if (bill.landownerSharePercentage > 0) bill.landownerSharePercentage.toInt() else (100 - fPct)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Farmer Share ($fPct%):", fontSize = 11.sp, color = CleanTextMuted)
                    Text(CurrencyUtil.formatRs(bill.farmerGrossShare), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CleanTextBody)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Zamindar Share ($zPct%):", fontSize = 11.sp, color = CleanTextMuted)
                    Text(CurrencyUtil.formatRs(bill.zamindarGrossShare), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = CleanTextBody)
                }

                if (bill.hasMazdoori && bill.mazdooriAmount > 0) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Chunai Mazdoori Split:", fontSize = 11.sp, color = CleanDebitRed)
                        Text(
                            "− Rs ${bill.mazdooriFarmerShare.toInt()} ($fPct%) / − Rs ${bill.mazdooriZamindarShare.toInt()} ($zPct%)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CleanDebitRed
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditBillScreen(
    viewModel: MainViewModel,
    billId: String? = null,
    onNavigateBack: () -> Unit
) {
    val farmers by viewModel.allFarmers.collectAsState()
    val seasons by viewModel.allSeasons.collectAsState()
    val existingBill = viewModel.allBills.collectAsState().value.find { it.id == billId }

    var billNumber by remember { mutableStateOf(existingBill?.billNumber ?: ((1000..9999).random().toString())) }
    var selectedFarmerId by remember { mutableStateOf(existingBill?.farmerId ?: farmers.firstOrNull()?.id) }
    var crop by remember { mutableStateOf(existingBill?.crop ?: "Cotton") }
    var buyerName by remember { mutableStateOf(existingBill?.buyerName ?: "") }
    var selectedSeasonId by remember { mutableStateOf(existingBill?.seasonId ?: seasons.firstOrNull()?.id ?: "") }

    var weightMann by remember { mutableStateOf(if (existingBill != null && existingBill.weightMann > 0) existingBill.weightMann.toString() else "") }
    var weightExtraKg by remember { mutableStateOf(if (existingBill != null && existingBill.weightExtraKg > 0) existingBill.weightExtraKg.toString() else "") }
    var ratePerMann by remember { mutableStateOf(if (existingBill != null && existingBill.ratePerMann > 0) existingBill.ratePerMann.toString() else "") }

    var hasMazdoori by remember { mutableStateOf(existingBill?.hasMazdoori ?: false) }
    var mazdooriAmount by remember { mutableStateOf(if (existingBill != null && existingBill.mazdooriAmount > 0) existingBill.mazdooriAmount.toString() else "") }
    var notes by remember { mutableStateOf(existingBill?.notes ?: "") }

    var farmerExpanded by remember { mutableStateOf(false) }
    var seasonExpanded by remember { mutableStateOf(false) }

    // Live Calculations
    val selectedFarmer = farmers.find { it.id == selectedFarmerId }
    val fSharePct = existingBill?.farmerSharePercentage ?: selectedFarmer?.farmerSharePercentage ?: 50.0
    val zSharePct = existingBill?.landownerSharePercentage ?: selectedFarmer?.landownerSharePercentage ?: (100.0 - fSharePct)

    val mannVal = weightMann.toDoubleOrNull() ?: 0.0
    val kgVal = weightExtraKg.toDoubleOrNull() ?: 0.0
    val rateVal = ratePerMann.toDoubleOrNull() ?: 0.0
    val totalKg = WeightUtil.toTotalKg(mannVal, kgVal)
    val totalBillAmount = WeightUtil.calculateAmount(totalKg, rateVal)
    val farmerGrossShare = totalBillAmount * (fSharePct / 100.0)
    val zamindarGrossShare = totalBillAmount * (zSharePct / 100.0)
    val mazdooriVal = if (hasMazdoori) (mazdooriAmount.toDoubleOrNull() ?: 0.0) else 0.0
    val mazdooriFarmerShare = mazdooriVal * (fSharePct / 100.0)
    val mazdooriZamindarShare = mazdooriVal * (zSharePct / 100.0)

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingBill != null) "Edit Crop Sale Bill" else "New Crop Sale Bill",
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
            // Bill Number & Crop Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = billNumber,
                    onValueChange = { billNumber = it },
                    label = { Text("Bill # *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_bill_number"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CleanPrimary,
                        unfocusedBorderColor = CleanBorder,
                        unfocusedContainerColor = CleanSurface,
                        focusedContainerColor = CleanSurface
                    )
                )
                OutlinedTextField(
                    value = crop,
                    onValueChange = { crop = it },
                    label = { Text("Crop *") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_bill_crop"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CleanPrimary,
                        unfocusedBorderColor = CleanBorder,
                        unfocusedContainerColor = CleanSurface,
                        focusedContainerColor = CleanSurface
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Farmer Selector
            ExposedDropdownMenuBox(
                expanded = farmerExpanded,
                onExpandedChange = { farmerExpanded = !farmerExpanded }
            ) {
                val currentFarmer = farmers.find { it.id == selectedFarmerId }
                OutlinedTextField(
                    value = currentFarmer?.let { "${it.name} (${it.landAcres} Acres)" } ?: "Select Tenant Farmer",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tenant Farmer *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = farmerExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("dropdown_bill_farmer"),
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

            // Season Selector
            ExposedDropdownMenuBox(
                expanded = seasonExpanded,
                onExpandedChange = { seasonExpanded = !seasonExpanded }
            ) {
                val currentSeason = seasons.find { it.id == selectedSeasonId }
                OutlinedTextField(
                    value = currentSeason?.name ?: "Select Crop Season",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Season *") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = seasonExpanded) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                        .testTag("dropdown_bill_season"),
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
                value = buyerName,
                onValueChange = { buyerName = it },
                label = { Text("Buyer / Arthi / Factory Name") },
                placeholder = { Text("e.g. Al-Rehman Cotton Factory") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_bill_buyer"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Weight & Rate Calculation Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = BorderStroke(1.dp, CleanBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WEIGHT & RATE CALCULATION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = CleanTextSub
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = weightMann,
                            onValueChange = { weightMann = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Mann (40kg)") },
                            placeholder = { Text("e.g. 45") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_bill_mann"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CleanPrimary,
                                unfocusedBorderColor = CleanBorder
                            )
                        )
                        OutlinedTextField(
                            value = weightExtraKg,
                            onValueChange = { weightExtraKg = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Extra Kg") },
                            placeholder = { Text("e.g. 20") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("input_bill_extra_kg"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CleanPrimary,
                                unfocusedBorderColor = CleanBorder
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = ratePerMann,
                        onValueChange = { ratePerMann = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Rate per 40 Kg Mann (Rs) *") },
                        placeholder = { Text("e.g. 8500") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_bill_rate"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CleanPrimary,
                            unfocusedBorderColor = CleanBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Live Total summary
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CleanItemIconBg)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Converted Weight:", fontSize = 12.sp, color = CleanTextMuted)
                            Text(WeightUtil.formatMannKg(totalKg), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTextBody)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Sale Amount:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                            Text(CurrencyUtil.formatRs(totalBillAmount), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = CleanPrimary)
                        }
                        HorizontalDivider(thickness = 1.dp, color = CleanBorder)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Farmer Share (${fSharePct.toInt()}%):", fontSize = 12.sp, color = CleanTextMuted)
                            Text(CurrencyUtil.formatRs(farmerGrossShare), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanPrimary)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Zamindar Share (${zSharePct.toInt()}%):", fontSize = 12.sp, color = CleanTextMuted)
                            Text(CurrencyUtil.formatRs(zamindarGrossShare), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTextBody)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Harvesting / Chunai Mazdoori
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CleanSurface),
                border = BorderStroke(1.dp, CleanBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Chunai / Harvesting Mazdoori", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                            Text("Split ${fSharePct.toInt()}% to Farmer & ${zSharePct.toInt()}% to Zamindar", fontSize = 11.sp, color = CleanTextMuted)
                        }
                        Checkbox(
                            checked = hasMazdoori,
                            onCheckedChange = { hasMazdoori = it },
                            colors = CheckboxDefaults.colors(checkedColor = CleanPrimary),
                            modifier = Modifier.testTag("checkbox_mazdoori")
                        )
                    }

                    if (hasMazdoori) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = mazdooriAmount,
                            onValueChange = { mazdooriAmount = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text("Total Chunai / Mazdoori Amount (Rs)") },
                            placeholder = { Text("e.g. 12000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_mazdoori_amount"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CleanPrimary,
                                unfocusedBorderColor = CleanBorder
                            )
                        )
                        if (mazdooriVal > 0) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Deductions: Farmer ledger −Rs ${mazdooriFarmerShare.toInt()} (${fSharePct.toInt()}%) • Zamindar accounts −Rs ${mazdooriZamindarShare.toInt()} (${zSharePct.toInt()}%)",
                                fontSize = 11.sp,
                                color = CleanDebitRed,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Bill Notes") },
                placeholder = { Text("e.g. Weighbridge slip #823, payment via cheque") },
                minLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_bill_notes"),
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
                    val sSeason = seasons.find { it.id == selectedSeasonId }

                    val bill = CropSaleBill(
                        id = existingBill?.id ?: java.util.UUID.randomUUID().toString(),
                        userId = "",
                        billNumber = billNumber.trim(),
                        farmerId = selectedFarmerId,
                        farmerName = sFarmer?.name ?: "All Tenant Farmers",
                        crop = crop.trim(),
                        buyerName = buyerName.trim(),
                        seasonId = selectedSeasonId,
                        seasonName = sSeason?.name ?: "Current Season",
                        weightMann = mannVal,
                        weightExtraKg = kgVal,
                        totalWeightKg = totalKg,
                        ratePerMann = rateVal,
                        totalAmount = totalBillAmount,
                        farmerSharePercentage = fSharePct,
                        landownerSharePercentage = zSharePct,
                        farmerGrossShare = farmerGrossShare,
                        zamindarGrossShare = zamindarGrossShare,
                        hasMazdoori = hasMazdoori,
                        mazdooriAmount = mazdooriVal,
                        mazdooriFarmerShare = mazdooriFarmerShare,
                        mazdooriZamindarShare = mazdooriZamindarShare,
                        notes = notes.trim()
                    )

                    viewModel.saveCropSaleBill(bill) {
                        onNavigateBack()
                    }
                },
                enabled = billNumber.isNotBlank() && crop.isNotBlank() && rateVal > 0 && totalKg > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_bill_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
            ) {
                Text(if (existingBill != null) "Update Crop Bill" else "Save Bill (${fSharePct.toInt()}% / ${zSharePct.toInt()}%)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }
    }
}
