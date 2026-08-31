package com.example.ui.screens.dashboard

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.FarmerLedgerSummary
import com.example.ui.components.EmptyStateView
import com.example.util.CurrencyUtil
import com.example.util.DateUtil
import com.example.util.WeightUtil
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanBorder
import com.example.ui.theme.CleanBorderStrong
import com.example.ui.theme.CleanChipBg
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

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToAddBill: () -> Unit,
    onNavigateToAddFarmer: () -> Unit,
    onNavigateToAddExpense: () -> Unit,
    onNavigateToFarmerDetail: (String) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    val summary by viewModel.dashboardSummary.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val farmName by viewModel.farmName.collectAsState()
    val seasons by viewModel.allSeasons.collectAsState()
    val bills by viewModel.allBills.collectAsState()

    val currentSeasonName = seasons.firstOrNull { !it.isClosed }?.name ?: "Kharif 2026"

    Scaffold(
        containerColor = CleanBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Clean Utility Sage Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(CleanHeaderBg)
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Column {
                        // Header Top Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "ZAMINDAR KHATA",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp,
                                    color = CleanTextSub
                                )
                                Text(
                                    text = "Dashboard",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanTextTitle
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                IconButton(
                                    onClick = { viewModel.syncCloud() },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("dashboard_sync_button")
                                ) {
                                    if (isSyncing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = CleanPrimary,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.CloudSync,
                                            contentDescription = "Sync Cloud",
                                            tint = CleanPrimary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = onNavigateToSettings,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .testTag("dashboard_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings",
                                        tint = CleanTextSub,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(CleanBorderStrong)
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "ZK",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanTextBody
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Header White Summary Card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CleanSurface),
                            border = BorderStroke(1.dp, CleanBorder),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(18.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "TOTAL FARM INCOME",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = CleanTextMuted
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = CurrencyUtil.formatRs(summary?.totalFarmIncome ?: 0.0),
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = CleanPrimary
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "SEASON",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 0.8.sp,
                                            color = CleanTextMuted
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = CleanChipBg,
                                            border = BorderStroke(1.dp, CleanBorderStrong)
                                        ) {
                                            Text(
                                                text = currentSeasonName,
                                                color = CleanTextBody,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                androidx.compose.material3.HorizontalDivider(
                                    thickness = 1.dp,
                                    color = CleanBorder.copy(alpha = 0.6f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.Scale,
                                            contentDescription = null,
                                            tint = CleanPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Total Harvest Weight:",
                                            fontSize = 12.sp,
                                            color = CleanTextMuted,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                    Text(
                                        text = WeightUtil.formatMannKg(summary?.totalCropWeightKg ?: 0.0),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanTextBody
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. 50/50 Division Cards (Zamindar 50% vs Farmer 50%)
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Zamindar 50%
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CleanSurface),
                            border = BorderStroke(1.dp, CleanBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "ZAMINDAR (50%)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = CleanTextSub
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = CurrencyUtil.formatRs(summary?.zamindarGrossIncome ?: 0.0),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanTextTitle
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // Progress bar indicator
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(CleanChipBg)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.5f)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(CleanPrimary)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Net Take:", fontSize = 11.sp, color = CleanTextMuted)
                                    Text(
                                        text = CurrencyUtil.formatRs(summary?.zamindarNetIncome ?: 0.0),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanCreditGreen
                                    )
                                }
                            }
                        }

                        // Farmer 50%
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(containerColor = CleanSurface),
                            border = BorderStroke(1.dp, CleanBorder)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "FARMER (50%)",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.6.sp,
                                    color = CleanTextSub
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = CurrencyUtil.formatRs(summary?.farmerGrossIncome ?: 0.0),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CleanTextTitle
                                )
                                Spacer(modifier = Modifier.height(8.dp))

                                // Progress bar indicator
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape)
                                        .background(CleanDebitRedBg)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.5f)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(CleanDebitRed)
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Net Payout:", fontSize = 11.sp, color = CleanTextMuted)
                                    Text(
                                        text = CurrencyUtil.formatRs(summary?.farmerNetIncome ?: 0.0),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanCreditGreen
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Quick Utility 4-Button Grid
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickNavButton(
                        title = "Add Bill",
                        icon = "📦",
                        onClick = onNavigateToAddBill,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_add_bill_button")
                    )
                    QuickNavButton(
                        title = "Farmer",
                        icon = "👥",
                        onClick = onNavigateToAddFarmer,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_add_farmer_button")
                    )
                    QuickNavButton(
                        title = "Expense",
                        icon = "🚜",
                        onClick = onNavigateToAddExpense,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("dashboard_add_expense_button")
                    )
                    QuickNavButton(
                        title = "Settings",
                        icon = "⚙️",
                        onClick = onNavigateToSettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Recent Farm Ledger Section
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = CleanSurface),
                        border = BorderStroke(1.dp, CleanBorder)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "RECENT FARM LEDGER",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp,
                                    color = CleanTextTitle
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CleanChipBg,
                                    modifier = Modifier.clickable { onNavigateToAddBill() }
                                ) {
                                    Text(
                                        text = "+ New Bill",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CleanPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            val recentBills = bills.take(4)
                            if (recentBills.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "No crop sales bills recorded yet",
                                        fontSize = 12.sp,
                                        color = CleanTextMuted
                                    )
                                }
                            } else {
                                recentBills.forEachIndexed { index, bill ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(CleanItemIconBg),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = when (bill.crop.lowercase()) {
                                                    "cotton", "kapas" -> "🌾"
                                                    "wheat", "gandum" -> "🌾"
                                                    "rice", "dhan", "munji" -> "🌾"
                                                    "chilli", "mirch" -> "🌶️"
                                                    "sugarcane", "kamad" -> "🎋"
                                                    else -> "🌱"
                                                },
                                                fontSize = 18.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${bill.crop} Sale • ${bill.farmerName}",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CleanTextBody
                                            )
                                            Text(
                                                text = "${WeightUtil.formatMannKg(bill.totalWeightKg)} @ Rs ${bill.ratePerMann.toInt()}/M",
                                                fontSize = 11.sp,
                                                color = CleanTextMuted
                                            )
                                        }

                                        Column(horizontalAlignment = Alignment.End) {
                                            Text(
                                                text = "+ " + CurrencyUtil.formatRs(bill.totalAmount),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = CleanPrimary
                                            )
                                            Text(
                                                text = DateUtil.formatDate(bill.date),
                                                fontSize = 10.sp,
                                                color = CleanTextMuted
                                            )
                                        }
                                    }

                                    if (index < recentBills.size - 1) {
                                        androidx.compose.material3.HorizontalDivider(
                                            thickness = 1.dp,
                                            color = CleanBorder.copy(alpha = 0.5f),
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Farmer-wise Khata Cards
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "FARMER-WISE BALANCES",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = CleanTextTitle
                    )
                    Text(
                        text = "${summary?.farmerLedgers?.size ?: 0} Farmers",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = CleanTextMuted
                    )
                }
            }

            val ledgers = summary?.farmerLedgers ?: emptyList()
            if (ledgers.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        EmptyStateView(
                            title = "No Farmers Added Yet",
                            description = "Tap \"Farmer\" above to add your first tenant farmer and begin tracking land and sales.",
                            icon = Icons.Default.Agriculture
                        )
                    }
                }
            } else {
                items(ledgers, key = { it.farmer.id }) { item ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        FarmerCleanCard(
                            summary = item,
                            onClick = { onNavigateToFarmerDetail(item.farmer.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickNavButton(
    title: String,
    icon: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CleanChipBg),
        border = BorderStroke(1.dp, CleanBorderStrong)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = icon, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CleanTextBody
            )
        }
    }
}

@Composable
fun FarmerCleanCard(
    summary: FarmerLedgerSummary,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("farmer_card_${summary.farmer.id}"),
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
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CleanItemIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "👨‍🌾", fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = summary.farmer.name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextBody
                        )
                        Text(
                            text = "${summary.farmer.landAcres} Acres • ${summary.farmer.villageOrChak.ifEmpty { "Main Farm" }}",
                            fontSize = 11.sp,
                            color = CleanTextMuted
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "View Ledger",
                    tint = CleanTextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Breakdown pill box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CleanItemIconBg)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Gross (50%)",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextMuted
                    )
                    Text(
                        text = CurrencyUtil.formatRs(summary.grossIncome),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextBody
                    )
                }

                Column {
                    Text(
                        text = "Mazdoori & Exp",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextMuted
                    )
                    Text(
                        text = "- " + CurrencyUtil.formatRs(summary.chunaiMazdoori + summary.directExpenses + summary.cashTaken),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CleanDebitRed
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Net Balance",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CleanTextMuted
                    )
                    Text(
                        text = CurrencyUtil.formatRs(summary.finalBalance),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (summary.finalBalance >= 0) CleanCreditGreen else CleanDebitRed
                    )
                }
            }
        }
    }
}
