package com.example.ui.screens.seasons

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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.example.data.model.Season
import com.example.ui.components.AppSearchBar
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.CleanBackground
import com.example.ui.theme.CleanBorder
import com.example.ui.theme.CleanBorderStrong
import com.example.ui.theme.CleanChipBg
import com.example.ui.theme.CleanCreditGreen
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
import com.example.util.WeightUtil

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonsListScreen(
    viewModel: MainViewModel,
    onNavigateToAddSeason: () -> Unit,
    onNavigateToSeasonDetail: (String) -> Unit
) {
    val seasons by viewModel.filteredSeasons.collectAsState()
    val searchQuery by viewModel.seasonSearchQuery.collectAsState()

    var seasonToDelete by remember { mutableStateOf<Season?>(null) }

    if (seasonToDelete != null) {
        ConfirmActionDialog(
            title = "Delete Season?",
            message = "Delete \"${seasonToDelete?.name}\"? Bills and records linked to this season will remain.",
            confirmText = "Delete",
            isDestructive = true,
            onConfirm = {
                val s = seasonToDelete
                if (s != null) viewModel.deleteSeason(s.id, s.name)
                seasonToDelete = null
            },
            onDismiss = { seasonToDelete = null }
        )
    }

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "CYCLE MANAGEMENT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp,
                            color = CleanTextSub
                        )
                        Text(
                            text = "Crop Seasons",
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
                onClick = onNavigateToAddSeason,
                containerColor = CleanPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("fab_add_season")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Season")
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
                    onQueryChange = { viewModel.seasonSearchQuery.value = it },
                    placeholder = "Search season name, crop, year..."
                )
            }

            if (seasons.isEmpty()) {
                EmptyStateView(
                    title = "No Seasons Found",
                    description = "Organize farm records by crop seasons (e.g. Cotton Kharif 2026, Wheat Rabi 2025-26).",
                    icon = Icons.Default.CalendarMonth
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(seasons, key = { it.id }) { season ->
                        SeasonItemCard(
                            season = season,
                            onToggleClose = {
                                viewModel.toggleSeasonClosed(season)
                            },
                            onDelete = { seasonToDelete = season },
                            onClick = { onNavigateToSeasonDetail(season.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SeasonItemCard(
    season: Season,
    onToggleClose: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("season_item_${season.id}"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = CleanSurface),
        border = BorderStroke(1.dp, if (!season.isClosed) CleanPrimary else CleanBorder)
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
                            .background(if (!season.isClosed) CleanChipBg else CleanItemIconBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (season.cropType.lowercase()) {
                                "cotton", "kapas" -> "🌾"
                                "wheat", "gandum" -> "🌾"
                                "chilli", "mirch" -> "🌶️"
                                "rice", "dhan" -> "🌾"
                                else -> "🌱"
                            },
                            fontSize = 20.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = season.name,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = CleanTextTitle
                            )
                            if (!season.isClosed) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CleanPrimary
                                ) {
                                    Text(
                                        text = "ACTIVE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = "${season.cropType} • ${season.year}",
                            fontSize = 12.sp,
                            color = CleanTextMuted
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleClose, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = if (season.isClosed) Icons.Default.Lock else Icons.Default.LockOpen,
                            contentDescription = "Close Season",
                            tint = if (season.isClosed) CleanDebitRed else CleanTextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = CleanDebitRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeasonDetailScreen(
    viewModel: MainViewModel,
    seasonId: String,
    onNavigateBack: () -> Unit
) {
    val summary by viewModel.getSeasonSummary(seasonId).collectAsState(initial = null)

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = { Text(summary?.season?.name ?: "Season Accounting", fontWeight = FontWeight.Bold, color = CleanTextTitle) },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (summary != null) {
                val s = summary!!
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = CleanSurface),
                    border = BorderStroke(1.dp, CleanBorder)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = s.season.name,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = CleanTextTitle
                        )
                        Text(
                            text = "Crop: ${s.season.cropType} • Year: ${s.season.year} • Status: ${if (s.season.isClosed) "Closed" else "Active"}",
                            fontSize = 12.sp,
                            color = CleanTextMuted
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(CleanItemIconBg)
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Harvest Weight:", fontSize = 12.sp, color = CleanTextMuted)
                                Text(WeightUtil.formatMannKg(s.totalWeightKg), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTextBody)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Farm Crop Sales:", fontSize = 12.sp, color = CleanTextMuted)
                                Text(CurrencyUtil.formatRs(s.totalSales), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTextBody)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Farmer Gross Share (50%):", fontSize = 12.sp, color = CleanTextMuted)
                                Text(CurrencyUtil.formatRs(s.farmerGrossIncome), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanPrimary)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Zamindar Gross Share (50%):", fontSize = 12.sp, color = CleanTextMuted)
                                Text(CurrencyUtil.formatRs(s.zamindarGrossIncome), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTextBody)
                            }
                            androidx.compose.material3.HorizontalDivider(thickness = 1.dp, color = CleanBorder)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("ZAMINDAR NET PROFIT:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = CleanTextTitle)
                                Text(CurrencyUtil.formatRs(s.zamindarNetIncome), fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = CleanCreditGreen)
                            }
                        }
                    }
                }
            } else {
                EmptyStateView(
                    title = "Loading Season...",
                    description = "Fetching harvest accounting data.",
                    icon = Icons.Default.CalendarMonth
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditSeasonScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var cropType by remember { mutableStateOf("Cotton") }
    var year by remember { mutableStateOf("2026") }
    var notes by remember { mutableStateOf("") }

    Scaffold(
        containerColor = CleanBackground,
        topBar = {
            TopAppBar(
                title = { Text("Add Crop Season", fontWeight = FontWeight.Bold, color = CleanTextTitle) },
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
                label = { Text("Season Name *") },
                placeholder = { Text("e.g. Cotton Kharif 2026") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_season_name"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = cropType,
                onValueChange = { cropType = it },
                label = { Text("Crop Type *") },
                placeholder = { Text("e.g. Cotton / Wheat / Chilli") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_season_crop"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CleanPrimary,
                    unfocusedBorderColor = CleanBorder,
                    unfocusedContainerColor = CleanSurface,
                    focusedContainerColor = CleanSurface
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = year,
                onValueChange = { year = it.filter { ch -> ch.isDigit() } },
                label = { Text("Harvest Year *") },
                placeholder = { Text("e.g. 2026") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_season_year"),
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
                label = { Text("Notes / Description") },
                placeholder = { Text("e.g. Main Kharif cycle for tenants plot 1 to 8") },
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_season_notes"),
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
                    if (name.isNotBlank()) {
                        val season = Season(
                            userId = "",
                            name = name.trim(),
                            cropType = cropType.trim(),
                            year = year.toIntOrNull() ?: 2026,
                            isClosed = false,
                            notes = notes.trim()
                        )
                        viewModel.saveSeason(season) {
                            onNavigateBack()
                        }
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_season_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CleanPrimary)
            ) {
                Text("Save Season", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }
    }
}
