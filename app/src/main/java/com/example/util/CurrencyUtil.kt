package com.example.util

import java.text.NumberFormat
import java.util.Locale

object CurrencyUtil {
    private val format = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = 2
        minimumFractionDigits = 0
    }

    fun formatRs(amount: Double): String {
        return "Rs " + format.format(amount)
    }

    fun formatNumber(amount: Double): String {
        return format.format(amount)
    }
}
