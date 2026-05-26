@file:Suppress("DEPRECATION")
package com.example.util

import java.text.NumberFormat
import java.util.Locale

fun Double.toCurrency(): String {
    val locale = Locale("pt", "BR")
    val format = NumberFormat.getCurrencyInstance(locale)
    return format.format(this)
}

fun Float.toCurrency(): String {
    val locale = Locale("pt", "BR")
    val format = NumberFormat.getCurrencyInstance(locale)
    return format.format(this.toDouble())
}
