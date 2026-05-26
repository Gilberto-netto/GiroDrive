package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

import com.example.util.GiroPreferences
import com.example.util.toCurrency
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyzeRideScreen(
    viewModel: GiroViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var platform by remember { mutableStateOf("Uber") }
    val platforms = listOf("Uber", "99", "inDriver", "Outros")
    val categories = when (platform) {
        "Uber" -> listOf("X", "Comfort", "Black", "VIP", "Flash")
        "99" -> listOf("Pop", "Comfort", "Negocia", "Plus", "Moto")
        "inDriver" -> listOf("inDriver", "Comfort", "Moto")
        else -> listOf("Padrão", "Outros")
    }
    var category by remember { mutableStateOf("X") }
    var value by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var fuelPrice by remember { mutableStateOf("5.50") }
    var consumption by remember { mutableStateOf("10.0") }

    val context = androidx.compose.ui.platform.LocalContext.current

    var resultStatus by remember { mutableStateOf<String?>(null) }
    var resultDetails by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Análise de Corrida") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Result Card
            if (resultStatus != null) {
                val color = when (resultStatus) {
                    "Boa" -> GreenSuccess
                    "Viável" -> AlertYellow
                    else -> RedError
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha=0.8f)),
                    border = BorderStroke(1.dp, color.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text("Veredito: $resultStatus", color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(resultDetails ?: "", color = Color.White)
                    }
                }
            }

            // Inputs
            Text("Vou de:", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                platforms.forEach { plt ->
                    FilterChip(
                        selected = platform == plt,
                        onClick = { 
                            platform = plt
                            category = when (plt) {
                                "Uber" -> "X"
                                "99" -> "Pop"
                                "inDriver" -> "inDriver"
                                else -> "Padrão"
                            }
                        },
                        label = { Text(plt) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            Text("Modalidade", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                }
            }

            OutlinedTextField(
                value = value,
                onValueChange = { value = it },
                label = { Text("Valor Ofertado (R$)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedIndicatorColor = MaterialTheme.colorScheme.primary
                )
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = distance,
                    onValueChange = { distance = it },
                    label = { Text("Distância (KM)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = duration,
                    onValueChange = { duration = it },
                    label = { Text("Tempo (min)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }
            
            // Fuel info configuration
            Text("Configurações do Veículo", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = fuelPrice,
                    onValueChange = { fuelPrice = it },
                    label = { Text("Combustível (R$)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
                OutlinedTextField(
                    value = consumption,
                    onValueChange = { consumption = it },
                    label = { Text("Consumo (KM/L)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            Button(
                onClick = {
                    val v = value.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val dist = distance.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val dur = duration.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val fp = fuelPrice.replace(",", ".").toDoubleOrNull() ?: 0.0
                    val cons = consumption.replace(",", ".").toDoubleOrNull() ?: 0.0

                    val ride = viewModel.analyzeRide(
                        category = "$platform $category",
                        rideType = "Normal",
                        period = "Dia",
                        value = v,
                        distanceKm = dist,
                        durationMinutes = dur,
                        fuelType = "Gasolina",
                        fuelPrice = fp,
                        vehicleConsumption = cons
                    )

                    resultStatus = ride.status
                    resultDetails = "${ride.valuePerKm.toCurrency()} / KM\n${ride.valuePerMinute.toCurrency()} / Minuto\nCusto Deslocamento: ${ride.displacementCost.toCurrency()}"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(top = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Analisar Viabilidade", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            
            if (resultStatus != null) {
                Button(
                    onClick = {
                        val v = value.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val dist = distance.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val dur = duration.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val fp = fuelPrice.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val cons = consumption.replace(",", ".").toDoubleOrNull() ?: 0.0

                        val ride = viewModel.analyzeRide(
                            category = "$platform $category",
                            rideType = "Normal",
                            period = "Dia",
                            value = v,
                            distanceKm = dist,
                            durationMinutes = dur,
                            fuelType = GiroPreferences.getFuelType(context),
                            fuelPrice = fp,
                            vehicleConsumption = cons
                        )
                        
                        viewModel.insert(ride)
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Aceitar e Salvar", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            
            Footer()
        }
    }
}
