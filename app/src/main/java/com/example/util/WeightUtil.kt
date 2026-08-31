package com.example.util

import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

object WeightUtil {
    const val KG_PER_MANN: Double = 40.0

    /**
     * Converts Mann and additional Kg to total Kg
     * Example: 4 Mann 5 Kg = (4 * 40) + 5 = 165 Kg
     */
    fun toTotalKg(mann: Double, extraKg: Double): Double {
        return (mann * KG_PER_MANN) + extraKg
    }

    /**
     * Converts total Kg to Mann and remaining Kg
     */
    fun fromKg(totalKg: Double): Pair<Int, Double> {
        if (totalKg <= 0) return Pair(0, 0.0)
        val mann = floor(totalKg / KG_PER_MANN).toInt()
        val extraKg = (totalKg % KG_PER_MANN)
        // round extraKg to 2 decimal places if needed
        val roundedExtra = (extraKg * 100.0).roundToInt() / 100.0
        return Pair(mann, roundedExtra)
    }

    /**
     * Formats total Kg into readable "X Mann Y Kg" and "Total: Z Kg"
     * Example: "4 Mann 5 Kg (165 Kg)" or "4 M 5 Kg"
     */
    fun formatMannKg(totalKg: Double, includeKgInParens: Boolean = true): String {
        if (totalKg <= 0) return "0 Mann 0 Kg"
        val (mann, extraKg) = fromKg(totalKg)
        val extraStr = if (extraKg % 1.0 == 0.0) extraKg.toInt().toString() else String.format(Locale.US, "%.1f", extraKg)
        val basic = if (extraKg > 0) "$mann Mann $extraStr Kg" else "$mann Mann"
        return if (includeKgInParens) "$basic (${formatKg(totalKg)} Kg)" else basic
    }

    /**
     * Short format: e.g. "4 M 5 Kg"
     */
    fun formatShortMannKg(totalKg: Double): String {
        val (mann, extraKg) = fromKg(totalKg)
        val extraStr = if (extraKg % 1.0 == 0.0) extraKg.toInt().toString() else String.format(Locale.US, "%.1f", extraKg)
        return if (extraKg > 0) "${mann}M ${extraStr}Kg" else "${mann} Mann"
    }

    fun formatKg(kg: Double): String {
        return if (kg % 1.0 == 0.0) kg.toInt().toString() else String.format(Locale.US, "%.1f", kg)
    }

    /**
     * Calculates total amount from totalKg and rate per Mann (40 Kg)
     * Amount = (Total Kg / 40.0) * RatePerMann
     */
    fun calculateAmount(totalKg: Double, ratePerMann: Double): Double {
        val mannEquivalent = totalKg / KG_PER_MANN
        return (mannEquivalent * ratePerMann * 100.0).roundToInt() / 100.0
    }
}
