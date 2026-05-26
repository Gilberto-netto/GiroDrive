package com.example.util

import android.content.Context

object GiroPreferences {
    private const val PREFS_NAME = "giro_prefs"
    private const val KEY_MONTHLY_FIXED_COST = "monthly_fixed_cost"
    private const val KEY_MAINTENANCE_COST_PER_KM = "maintenance_cost_per_km"
    private const val KEY_DEFAULT_FUEL_PRICE = "default_fuel_price"
    private const val KEY_DEFAULT_CONSUMPTION = "default_consumption"
    private const val KEY_DAILY_GOAL = "daily_goal"
    private const val KEY_FUEL_TYPE = "fuel_type"
    private const val KEY_LAST_OIL_CHANGE_DATE = "last_oil_change_date"
    private const val KEY_LAST_TIRE_CHANGE_DATE = "last_tire_change_date"

    private val KEY_IS_NAVY_THEME = "is_navy_theme"

    fun getIsNavyTheme(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_IS_NAVY_THEME, false)
    }

    fun setIsNavyTheme(context: Context, value: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_IS_NAVY_THEME, value).apply()
    }

    fun getDailyGoal(context: Context): Double {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_DAILY_GOAL, 150.0f).toDouble()
    }

    fun setDailyGoal(context: Context, value: Double) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putFloat(KEY_DAILY_GOAL, value.toFloat()).apply()
    }

    fun getFuelType(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_FUEL_TYPE, "Gasolina") ?: "Gasolina"
    }

    fun setFuelType(context: Context, value: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_FUEL_TYPE, value).apply()
    }

    fun getLastOilChangeDate(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_OIL_CHANGE_DATE, "") ?: ""
    }

    fun setLastOilChangeDate(context: Context, value: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_OIL_CHANGE_DATE, value).apply()
    }

    fun getLastTireChangeDate(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LAST_TIRE_CHANGE_DATE, "") ?: ""
    }

    fun setLastTireChangeDate(context: Context, value: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_LAST_TIRE_CHANGE_DATE, value).apply()
    }

    fun getMonthlyFixedCost(context: Context): Double {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_MONTHLY_FIXED_COST, 2000.0f).toDouble()
    }

    fun setMonthlyFixedCost(context: Context, value: Double) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putFloat(KEY_MONTHLY_FIXED_COST, value.toFloat()).apply()
    }

    fun getMaintenanceCostPerKm(context: Context): Double {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_MAINTENANCE_COST_PER_KM, 0.15f).toDouble()
    }

    fun setMaintenanceCostPerKm(context: Context, value: Double) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putFloat(KEY_MAINTENANCE_COST_PER_KM, value.toFloat()).apply()
    }

    fun getDefaultFuelPrice(context: Context): Double {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_DEFAULT_FUEL_PRICE, 5.50f).toDouble()
    }

    fun setDefaultFuelPrice(context: Context, value: Double) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putFloat(KEY_DEFAULT_FUEL_PRICE, value.toFloat()).apply()
    }

    fun getDefaultConsumption(context: Context): Double {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getFloat(KEY_DEFAULT_CONSUMPTION, 10.0f).toDouble()
    }

    fun setDefaultConsumption(context: Context, value: Double) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putFloat(KEY_DEFAULT_CONSUMPTION, value.toFloat()).apply()
    }
}
