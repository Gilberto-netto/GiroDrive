package com.example.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.GiroPreferences
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    
    var monthlyFixedCost by remember { mutableStateOf("") }
    var maintenanceCostPerKm by remember { mutableStateOf("") }
    var defaultFuelPrice by remember { mutableStateOf("") }
    var defaultConsumption by remember { mutableStateOf("") }
    
    var dailyGoal by remember { mutableStateOf("") }
    var fuelType by remember { mutableStateOf("Gasolina") }
    var lastOilChangeDate by remember { mutableStateOf("") }
    var lastTireChangeDate by remember { mutableStateOf("") }
    
    var showSavedMessage by remember { mutableStateOf(false) }
    var fuelTypeDropdownExpanded by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        monthlyFixedCost = GiroPreferences.getMonthlyFixedCost(context).toString()
        maintenanceCostPerKm = GiroPreferences.getMaintenanceCostPerKm(context).toString()
        defaultFuelPrice = GiroPreferences.getDefaultFuelPrice(context).toString()
        defaultConsumption = GiroPreferences.getDefaultConsumption(context).toString()
        dailyGoal = GiroPreferences.getDailyGoal(context).toString()
        fuelType = GiroPreferences.getFuelType(context)
        lastOilChangeDate = GiroPreferences.getLastOilChangeDate(context)
        lastTireChangeDate = GiroPreferences.getLastTireChangeDate(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configurações") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "MINHA META DO DIA",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp
            )

            OutlinedTextField(
                value = dailyGoal,
                onValueChange = { dailyGoal = it },
                label = { Text("Valor da Meta (R$)") },
                placeholder = { Text("Ex: 150.0") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("daily_goal_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary
                )
            )

            Text(
                text = "CUSTOS OPERACIONAIS FIXOS",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            OutlinedTextField(
                value = monthlyFixedCost,
                onValueChange = { monthlyFixedCost = it },
                label = { Text("Custo Fixo Mensal (R$)") },
                placeholder = { Text("Ex: 2000.00") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("monthly_cost_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary
                )
            )
            
            OutlinedTextField(
                value = maintenanceCostPerKm,
                onValueChange = { maintenanceCostPerKm = it },
                label = { Text("Custo de Manutenção / KM Rodado (R$)") },
                placeholder = { Text("Óleo, pastilhas, etc. Ex: 0.15") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth().testTag("maintenance_cost_input"),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary
                )
            )
            
            Text(
                text = "GASTOS DO VEÍCULO",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            Box {
                OutlinedTextField(
                    value = fuelType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo de Combustível") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    ),
                    trailingIcon = {
                        IconButton(onClick = { fuelTypeDropdownExpanded = true }) {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Expandir")
                        }
                    }
                )
                DropdownMenu(
                    expanded = fuelTypeDropdownExpanded,
                    onDismissRequest = { fuelTypeDropdownExpanded = false }
                ) {
                    listOf("Etanol", "Gasolina", "Gás", "Diesel").forEach { type ->
                        DropdownMenuItem(
                            text = { Text(type) },
                            onClick = {
                                fuelType = type
                                fuelTypeDropdownExpanded = false
                            }
                        )
                    }
                }
            }
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = defaultFuelPrice,
                    onValueChange = { defaultFuelPrice = it },
                    label = { Text("Valor Combustível(R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("fuel_price_input"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = defaultConsumption,
                    onValueChange = { defaultConsumption = it },
                    label = { Text("Consumo(KM/L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f).testTag("consumption_input"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = lastOilChangeDate,
                    onValueChange = { lastOilChangeDate = it },
                    label = { Text("Data Troca de Óleo") },
                    placeholder = { Text("dd/mm/aaaa") },
                    modifier = Modifier.weight(1f).testTag("oil_change_date"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = lastTireChangeDate,
                    onValueChange = { lastTireChangeDate = it },
                    label = { Text("Data Troca de Pneus") },
                    placeholder = { Text("dd/mm/aaaa") },
                    modifier = Modifier.weight(1f).testTag("tire_change_date"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            if (showSavedMessage) {
                Text(
                    text = "Configurações salvas com sucesso!",
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val fixed = monthlyFixedCost.replace(",", ".").toDoubleOrNull() ?: 2000.0
                    val maintenance = maintenanceCostPerKm.replace(",", ".").toDoubleOrNull() ?: 0.15
                    val fuel = defaultFuelPrice.replace(",", ".").toDoubleOrNull() ?: 5.50
                    val consumptionVal = defaultConsumption.replace(",", ".").toDoubleOrNull() ?: 10.0
                    val goal = dailyGoal.replace(",", ".").toDoubleOrNull() ?: 150.0

                    GiroPreferences.setMonthlyFixedCost(context, fixed)
                    GiroPreferences.setMaintenanceCostPerKm(context, maintenance)
                    GiroPreferences.setDefaultFuelPrice(context, fuel)
                    GiroPreferences.setDefaultConsumption(context, consumptionVal)
                    GiroPreferences.setDailyGoal(context, goal)
                    GiroPreferences.setFuelType(context, fuelType)
                    GiroPreferences.setLastOilChangeDate(context, lastOilChangeDate)
                    GiroPreferences.setLastTireChangeDate(context, lastTireChangeDate)
                    
                    showSavedMessage = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("save_settings_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Salvar Configurações", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            Footer()
        }
    }
}
