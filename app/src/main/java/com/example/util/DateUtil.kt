package com.example.util

import com.example.data.Ride
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtil {
    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    private val displayFormatter = SimpleDateFormat("dd/MM (EEE)", Locale.getDefault())
    private val fileDateFormatter = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    fun formatDate(timestamp: Long): String {
        return dateFormatter.format(Date(timestamp))
    }

    fun formatFileTimestamp(): String {
        return fileDateFormatter.format(Date())
    }

    fun formatDisplayDate(timestamp: Long): String {
        return displayFormatter.format(Date(timestamp))
    }

    fun getDaysWithRides(rides: List<Ride>): List<Pair<String, String>> {
        return rides.map {
            val dateStr = formatDate(it.timestamp)
            val displayStr = formatDisplayDate(it.timestamp)
            dateStr to displayStr
        }.distinctBy { it.first }
    }

    fun filterRidesByPeriod(rides: List<Ride>, periodType: String, specificDateStr: String? = null): List<Ride> {
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val endOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }

        return when (periodType) {
            "Hoje" -> {
                rides.filter { it.timestamp in startOfToday.timeInMillis..endOfToday.timeInMillis }
            }
            "Ontem" -> {
                val startOfYesterday = (startOfToday.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -1)
                }
                val endOfYesterday = (endOfToday.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -1)
                }
                rides.filter { it.timestamp in startOfYesterday.timeInMillis..endOfYesterday.timeInMillis }
            }
            "Ultimos7Dias" -> {
                val startOf7DaysAgo = (startOfToday.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_YEAR, -6)
                }
                rides.filter { it.timestamp >= startOf7DaysAgo.timeInMillis }
            }
            "MesAtual" -> {
                val startOfThisMonth = (startOfToday.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                rides.filter { it.timestamp >= startOfThisMonth.timeInMillis }
            }
            "Especifico" -> {
                if (specificDateStr == null) rides
                else rides.filter { formatDate(it.timestamp) == specificDateStr }
            }
            "Todos" -> rides
            else -> rides
        }
    }
}
