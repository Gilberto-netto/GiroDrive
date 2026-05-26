@file:Suppress("DEPRECATION")
package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.Ride
import com.example.ui.theme.*
import com.example.util.GiroPreferences
import com.example.util.DateUtil
import com.example.util.exportConsolidatedPdf
import com.example.util.toCurrency
import java.util.Locale

@Composable
fun DashboardScreen(
    viewModel: GiroViewModel,
    onNavigateToAnalyze: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val rides by viewModel.uiState.collectAsStateWithLifecycle()

    // Preferences
    val monthlyFixedCost = GiroPreferences.getMonthlyFixedCost(context)
    val maintenanceCostPerKm = GiroPreferences.getMaintenanceCostPerKm(context)

    // Filter states
    var periodType by remember { mutableStateOf("Hoje") } // "Hoje", "Ontem", "Ultimos7Dias", "MesAtual", "Especifico", "Todos"
    var selectedSpecificDate by remember { mutableStateOf<String?>(null) }
    var selectedSpecificDisplay by remember { mutableStateOf<String?>(null) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    // Grouping previous completed days dynamically
    val daysWithRides = remember(rides) { DateUtil.getDaysWithRides(rides) }

    // Filter rides
    val filteredRides = remember(rides, periodType, selectedSpecificDate) {
        DateUtil.filterRidesByPeriod(rides, periodType, selectedSpecificDate)
    }

    // Math metrics
    val totalEarnings = filteredRides.sumOf { it.value }
    val totalFuelCost = filteredRides.sumOf { it.displacementCost }
    val totalKm = filteredRides.sumOf { it.distanceKm }
    val totalMinutes = filteredRides.sumOf { it.durationMinutes }

    val uniqueDaysCount = filteredRides.map { DateUtil.formatDate(it.timestamp) }.distinct().size
    val activeDays = if (uniqueDaysCount > 0) uniqueDaysCount else if (filteredRides.isNotEmpty()) 1 else 0
    
    val proRatedFixedCost = (monthlyFixedCost / 30.0) * activeDays
    val totalMaintenanceCost = totalKm * maintenanceCostPerKm
    val totalOperationalCost = totalFuelCost + totalMaintenanceCost + proRatedFixedCost
    val netProfit = totalEarnings - totalOperationalCost

    val periodLabel = when (periodType) {
        "Hoje" -> "Hoje"
        "Ontem" -> "Ontem"
        "Ultimos7Dias" -> "Últimos 7 Dias"
        "MesAtual" -> "Mês Atual"
        "Todos" -> "Todo o Histórico"
        "Especifico" -> selectedSpecificDisplay ?: selectedSpecificDate ?: "Dia Escolhido"
        else -> "Período"
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        UrbanGridBackground()
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                HeaderSection(
                    onToggleTheme = { viewModel.toggleTheme() },
                    onNavigateToSettings = onNavigateToSettings
                )
            }

            // Period Selection Dropdown
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth().clickable { dropdownExpanded = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Visualizando: ",
                                fontSize = 13.sp,
                                color = GrayText
                            )
                            Text(
                                periodLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Expandir Filtro",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Hoje") },
                            onClick = {
                                periodType = "Hoje"; selectedSpecificDate = null
                                dropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Ontem") },
                            onClick = {
                                periodType = "Ontem"; selectedSpecificDate = null
                                dropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Últimos 7 Dias") },
                            onClick = {
                                periodType = "Ultimos7Dias"; selectedSpecificDate = null
                                dropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Mês Atual") },
                            onClick = {
                                periodType = "MesAtual"; selectedSpecificDate = null
                                dropdownExpanded = false
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Todo o Histórico") },
                            onClick = {
                                periodType = "Todos"; selectedSpecificDate = null
                                dropdownExpanded = false
                            }
                        )

                        if (daysWithRides.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                            DropdownMenuItem(
                                text = { Text("DIAS ANTERIORES:", fontWeight = FontWeight.Bold, color = GrayText, fontSize = 10.sp) },
                                onClick = {},
                                enabled = false
                            )
                            daysWithRides.forEach { (dateStr, displayStr) ->
                                DropdownMenuItem(
                                    text = { Text(displayStr) },
                                    onClick = {
                                        periodType = "Especifico"
                                        selectedSpecificDate = dateStr
                                        selectedSpecificDisplay = displayStr
                                        dropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            }
            
            // Gain and Cost breakdown
            item {
                val dailyGoal = GiroPreferences.getDailyGoal(context)
                MainGainCard(netProfit, totalEarnings, totalOperationalCost, dailyGoal)
            }

            // Real cost explanation breakdown
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "DETALHAMENTO DE CUSTOS REAIS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Custo de Combustível", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                            Text(totalFuelCost.toCurrency(), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Manutenção Preventiva", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("Taxa: ${maintenanceCostPerKm.toCurrency()}/km", fontSize = 10.sp, color = GrayText)
                            }
                            Text(totalMaintenanceCost.toCurrency(), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("Custos Fixos Prorrateados", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                                Text("Pró-Rata: $activeDays dia(s) ativo(s)", fontSize = 10.sp, color = GrayText)
                            }
                            Text(proRatedFixedCost.toCurrency(), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            
            // Metrics Row 1
            item {
                val averageKm = if (totalKm > 0) totalEarnings / totalKm else 0.0
                val averageMin = if (totalMinutes > 0) totalEarnings / totalMinutes else 0.0
                      Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MetricCard(
                        title = "MÉDIA P/ KM",
                        value = averageKm.toCurrency(),
                        status = if (averageKm >= 2.0) "BOA" else if (averageKm >= 1.5) "OK" else "RUIM",
                        statusColor = if (averageKm >= 2.0) GreenSuccess else if (averageKm >= 1.5) AlertYellow else RedError,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "MÉDIA P/ MIN",
                        value = averageMin.toCurrency(),
                        status = if (averageMin >= 0.85) "BOA" else if (averageMin >= 0.6) "OK" else "RUIM",
                        statusColor = if (averageMin >= 0.85) GreenSuccess else if (averageMin >= 0.6) AlertYellow else RedError,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Metrics Row 2
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MetricCard(
                        title = "CORRIDAS",
                        value = filteredRides.size.toString(),
                        status = "",
                        statusColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    MetricCard(
                        title = "KM RODADO",
                        value = String.format(Locale("pt", "BR"), "%.1f", totalKm),
                        status = "",
                        statusColor = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            
            // Dynamic Buttons Block
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onNavigateToAnalyze,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp)
                            .testTag("analyze_ride_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Nova Corrida", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    
                    Button(
                        onClick = {
                            exportConsolidatedPdf(
                                context = context,
                                rides = filteredRides,
                                periodTitle = periodLabel,
                                fixedCostsMonthly = monthlyFixedCost,
                                maintenanceCostPerKm = maintenanceCostPerKm
                            )
                        },
                        modifier = Modifier
                            .height(56.dp)
                            .testTag("export_pdf_button"),
                        enabled = filteredRides.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxHeight().aspectRatio(1f), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color.White)
                        }
                    }
                }
            }

            // Rides list section title
            if (filteredRides.isNotEmpty()) {
                item {
                    Text(
                        text = "HISTÓRICO NO PERÍODO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GrayText,
                        letterSpacing = 1.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(filteredRides) { ride ->
                    RideHistoryItem(
                        ride = ride,
                        onDelete = { viewModel.delete(ride.id) }
                    )
                }
            }
            
            item {
                Footer()
            }
        }
    }
}

@Composable
fun RideHistoryItem(ride: Ride, onDelete: () -> Unit) {
    var showConfirmDelete by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp).clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            ride.category,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            "Tipo: ${ride.rideType}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            DateUtil.formatDisplayDate(ride.timestamp),
                            fontSize = 11.sp,
                            color = GrayText
                        )
                    }
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            ride.value.toCurrency(),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val statusCol = when (ride.status) {
                            "Boa" -> GreenSuccess
                            "Viável" -> AlertYellow
                            else -> RedError
                        }
                        Text(
                            ride.status,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = statusCol
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { showConfirmDelete = true }, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Deletar", tint = RedError, modifier = Modifier.size(16.dp))
                    }
                }
            }

            if (showConfirmDelete) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Excluir corrida?", fontSize = 12.sp, color = GrayText)
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = { showConfirmDelete = false }, modifier = Modifier.height(30.dp)) {
                        Text("Não", fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            onDelete()
                            showConfirmDelete = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = RedError),
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.height(30.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Text("Sim", fontSize = 12.sp, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderSection(
    onToggleTheme: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {}
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_giro_logo), 
                    contentDescription = "Logo Swoop",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "GIRO ",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Light,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
                Text(
                    "DRIVE",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }
            Text(
                "Seu dia na direção do lucro.",
                color = GrayText,
                fontSize = 11.sp,
                fontWeight = FontWeight.Light,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 44.dp)
            )
        }
        
        Row(verticalAlignment = Alignment.CenterVertically) {
             IconButton(onClick = onNavigateToSettings) {
                 Icon(Icons.Default.Settings, contentDescription = "Configurações", tint = MaterialTheme.colorScheme.onBackground)
             }
             IconButton(onClick = onToggleTheme) {
                 Icon(Icons.Default.Palette, contentDescription = "Alternar Tema", tint = MaterialTheme.colorScheme.onBackground)
             }
        }
    }
}

@Composable
fun MainGainCard(netProfit: Double, totalEarnings: Double, totalCost: Double, dailyGoal: Double) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(160.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha=0.1f)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            val primaryColor = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.fillMaxSize()) {
               if (size.width.isNaN() || size.height.isNaN() || size.width <= 0f) return@Canvas
               drawCircle(
                   brush = Brush.radialGradient(
                       colors = listOf(primaryColor.copy(alpha = 0.15f), Color.Transparent),
                       center = Offset(size.width, 0f),
                       radius = 400f
                   )
               )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("LUCRO LÍQUIDO REAL", color = GrayText, fontSize = 10.sp, letterSpacing = 1.sp)
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(netProfit.toCurrency(), color = MaterialTheme.colorScheme.onSurface, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column {
                            Text("GANHOS", color = GrayText, fontSize = 10.sp)
                            Text(totalEarnings.toCurrency(), color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Column {
                            Text("CUSTOS REAIS", color = GrayText, fontSize = 10.sp)
                            Text("- ${totalCost.toCurrency()}", color = RedError, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    val percentage = if (dailyGoal > 0) ((totalEarnings / dailyGoal) * 100).toInt() else 0
                    val goalColor = when {
                        percentage <= 40 -> RedError
                        percentage < 80 -> AlertYellow
                        else -> GreenSuccess
                    }
                    
                    Box(
                        modifier = Modifier
                            .border(1.dp, goalColor.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .background(goalColor.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text("META $percentage%", color = goalColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MetricCard(title: String, value: String, status: String, statusColor: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(80.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha=0.1f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(title, fontSize = 10.sp, color = GrayText, letterSpacing = 1.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                if (status.isNotEmpty()) {
                    Text(status, fontSize = 10.sp, color = statusColor, fontWeight = FontWeight.Bold)
                } else {
                    Box(modifier = Modifier.size(6.dp).background(statusColor, RoundedCornerShape(3.dp)).align(Alignment.CenterVertically))
                }
            }
        }
    }
}

@Composable
fun UrbanGridBackground() {
    val primaryColor = MaterialTheme.colorScheme.primary
    Canvas(modifier = Modifier.fillMaxSize()) {
        val step = 20.dp.toPx()
        if (step <= 0f || size.width <= 0f || size.height <= 0f || size.width.isNaN() || size.height.isNaN()) return@Canvas
        val paintColor = primaryColor.copy(alpha = 0.05f)
        
        val cols = (size.width / step).toInt().coerceAtMost(100)
        val rows = (size.height / step).toInt().coerceAtMost(200)
        
        for (i in 0..cols) {
            val x = i * step
            drawLine(
                color = paintColor,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1f
            )
        }
        for (j in 0..rows) {
            val y = j * step
            drawLine(
                color = paintColor,
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
        }
    }
}

