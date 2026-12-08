package com.example.petcare.ui.petdetail

import com.example.petcare.data.SupplyEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.util.Locale
import kotlin.math.floor

/** How much is left now, given the amount saved at updatedAt and the daily use. */
fun SupplyEntity.leftNow(now: Long = System.currentTimeMillis()): Double {
    val days = (now - updatedAt) / 86_400_000.0
    return (quantityLeft - dailyUse * days).coerceAtLeast(0.0)
}

/** The day the supply runs out, or null when nothing is used per day. */
fun SupplyEntity.runOutDay(
    now: Long = System.currentTimeMillis(),
    zone: ZoneId = ZoneId.systemDefault()
): LocalDate? {
    if (dailyUse <= 0.0) return null
    val daysLeft = floor(leftNow(now) / dailyUse).toLong()
    return Instant.ofEpochMilli(now).atZone(zone).toLocalDate().plusDays(daysLeft)
}

/** 2.40 becomes "2.4", 300.00 becomes "300". Locale.US keeps the digits and the dot stable. */
fun formatAmount(value: Double): String =
    String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')

/** Accepts "2.5" and "2,5". Returns null for empty, text or negative numbers. */
fun parseAmount(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it >= 0.0 }