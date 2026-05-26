@file:Suppress("DEPRECATION")
package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.Ride
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import com.example.util.toCurrency

fun exportConsolidatedPdf(
    context: Context,
    rides: List<Ride>,
    periodTitle: String,
    fixedCostsMonthly: Double,
    maintenanceCostPerKm: Double
) {
    if (rides.isEmpty()) return

    val document = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
    val page = document.startPage(pageInfo)
    val canvas: Canvas = page.canvas

    val paint = Paint()
    
    // Core design accent colors
    val accentColor = 0xFFFF6B00.toInt() // NeonOrange
    val darkBlue = 0xFF005F73.toInt() // PetroleumBlue
    
    // Top Accent line
    paint.color = darkBlue
    canvas.drawRect(40f, 35f, 555f, 40f, paint)

    // Brand Header
    paint.color = accentColor
    paint.textSize = 22f
    paint.isFakeBoldText = true
    canvas.drawText("GIRO DRIVE PRO", 50f, 75f, paint)
    
    paint.color = Color.DKGRAY
    paint.textSize = 10f
    paint.isFakeBoldText = false
    canvas.drawText("Seu dia na direção do lucro.", 50f, 95f, paint)

    // Document Title
    paint.color = Color.BLACK
    paint.textSize = 18f
    paint.isFakeBoldText = true
    canvas.drawText("Relatório Consolidado de Produtividade", 50f, 130f, paint)

    paint.textSize = 12f
    paint.isFakeBoldText = false
    canvas.drawText("Período analisado: $periodTitle", 50f, 150f, paint)

    // Compute metrics
    val totalEarnings = rides.sumOf { it.value }
    val totalFuelCost = rides.sumOf { it.displacementCost }
    val totalKm = rides.sumOf { it.distanceKm }
    val totalDuration = rides.sumOf { it.durationMinutes }
    
    // Fixed and maintenance calculations
    val uniqueDates = rides.map { DateUtil.formatDate(it.timestamp) }.distinct().size
    val activeDays = if (uniqueDates > 0) uniqueDates else 1
    val proRatedFixedCost = (fixedCostsMonthly / 30.0) * activeDays
    val totalMaintenanceCost = totalKm * maintenanceCostPerKm
    val totalOperationalCosts = totalFuelCost + totalMaintenanceCost + proRatedFixedCost
    val realNetProfit = totalEarnings - totalOperationalCosts

    // Metrics Card Box (background)
    paint.color = 0xFFF5F7FA.toInt() // Light shade
    canvas.drawRect(40f, 175f, 555f, 320f, paint)
    
    // Left Block: Financial Details
    paint.color = Color.BLACK
    paint.isFakeBoldText = true
    paint.textSize = 11f
    canvas.drawText("MÉTRICAS FINANCEIRAS", 60f, 200f, paint)

    paint.isFakeBoldText = false
    paint.textSize = 10f
    canvas.drawText("Ganhos Brutos Totais: ${totalEarnings.toCurrency()}", 60f, 222f, paint)
    canvas.drawText("(-) Custos Operacionais: ${totalOperationalCosts.toCurrency()}", 60f, 240f, paint)
    
    // Operational Cost specification
    paint.textSize = 9f
    paint.color = Color.GRAY
    canvas.drawText("• Deslocamento/Combustível: ${totalFuelCost.toCurrency()}", 70f, 255f, paint)
    canvas.drawText("• Manutenção Preventiva: ${totalMaintenanceCost.toCurrency()} (Base: ${maintenanceCostPerKm.toCurrency()}/km)", 70f, 268f, paint)
    canvas.drawText("• Custos Fixos ($activeDays dia(s)): ${proRatedFixedCost.toCurrency()} (Base: ${fixedCostsMonthly.toCurrency()}/mês)", 70f, 281f, paint)

    paint.textSize = 12f
    paint.color = if (realNetProfit >= 0) 0xFF4ADE80.toInt() else Color.RED
    paint.isFakeBoldText = true
    canvas.drawText("LUCRO LÍQUIDO REAL: ${realNetProfit.toCurrency()}", 60f, 305f, paint)

    // Right Block: Operational Stats
    paint.color = Color.BLACK
    paint.textSize = 11f
    canvas.drawText("DISTÂNCIA E TEMPO", 350f, 200f, paint)
    paint.isFakeBoldText = false
    val loc = Locale("pt", "BR")
    canvas.drawText(String.format(loc, "Total de Corridas: %d", rides.size), 350f, 222f, paint)
    canvas.drawText(String.format(loc, "Total KM Rodado: %.1f km", totalKm), 350f, 240f, paint)
    canvas.drawText(String.format(loc, "Tempo de Direção: %.0f minutos", totalDuration), 350f, 258f, paint)
    
    val avgEarningsPerKm = if (totalKm > 0) totalEarnings / totalKm else 0.0
    val avgEarningsPerMin = if (totalDuration > 0) totalEarnings / totalDuration else 0.0
    canvas.drawText("Média por KM: ${avgEarningsPerKm.toCurrency()}", 350f, 276f, paint)
    canvas.drawText("Média por Minuto: ${avgEarningsPerMin.toCurrency()}", 350f, 294f, paint)

    // Table boundary line
    paint.color = Color.LTGRAY
    canvas.drawLine(40f, 340f, 555f, 340f, paint)

    // Table Header
    paint.color = darkBlue
    canvas.drawRect(40f, 355f, 555f, 375f, paint)

    paint.color = Color.WHITE
    paint.isFakeBoldText = true
    paint.textSize = 9f
    canvas.drawText("Categoria", 50f, 368f, paint)
    canvas.drawText("Bruto", 180f, 368f, paint)
    canvas.drawText("Custo Comb.", 250f, 368f, paint)
    canvas.drawText("Distância", 340f, 368f, paint)
    canvas.drawText("Duração", 420f, 368f, paint)
    canvas.drawText("Status", 500f, 368f, paint)

    paint.color = Color.BLACK
    paint.isFakeBoldText = false
    var yOffset = 395f

    for (ride in rides) {
        if (yOffset > 800f) {
            break
        }
        
        // Alternating row background for modern layout aesthetics
        if ((rides.indexOf(ride) % 2) == 1) {
            paint.color = 0xFFFAFAFA.toInt()
            canvas.drawRect(40f, yOffset - 11f, 555f, yOffset + 5f, paint)
        }
        
        paint.color = Color.BLACK
        canvas.drawText(ride.category, 50f, yOffset, paint)
        canvas.drawText(ride.value.toCurrency(), 180f, yOffset, paint)
        canvas.drawText(ride.displacementCost.toCurrency(), 250f, yOffset, paint)
        val loc = Locale("pt", "BR")
        canvas.drawText(String.format(loc, "%.1f km", ride.distanceKm), 340f, yOffset, paint)
        canvas.drawText(String.format(loc, "%.0f min", ride.durationMinutes), 420f, yOffset, paint)
        canvas.drawText(ride.status, 500f, yOffset, paint)
        
        yOffset += 18f
    }

    // Footnotes
    paint.color = Color.GRAY
    paint.textSize = 8f
    canvas.drawText("Giro Drive Pro - Relatório automatizado. Dirija com segurança e maximize seus lucros.", 140f, 825f, paint)

    document.finishPage(page)

    val exportsDir = File(context.cacheDir, "exports")
    if (!exportsDir.exists()) {
        exportsDir.mkdirs()
    }
    
    val file = File(exportsDir, "Relatorio_Consolidado_GiroDrive_${DateUtil.formatFileTimestamp()}.pdf")
    try {
        document.writeTo(FileOutputStream(file))
        document.close()
        
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "application/pdf"
        intent.putExtra(Intent.EXTRA_STREAM, uri)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(Intent.createChooser(intent, "Compartilhar Relatório PDF"))
    } catch (e: Exception) {
        document.close()
        e.printStackTrace()
    }
}
