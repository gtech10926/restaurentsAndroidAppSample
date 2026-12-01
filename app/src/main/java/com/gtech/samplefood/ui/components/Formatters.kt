package com.gtech.samplefood.ui.components

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val indiaLocale: Locale = Locale.forLanguageTag("en-IN")
private val rupeeFormat = NumberFormat.getNumberInstance(indiaLocale)

/** Formats whole rupees using Indian digit grouping, e.g. ₹1,24,999. */
fun rupees(amount: Int): String = (if (amount < 0) "−₹" else "₹") + rupeeFormat.format(kotlin.math.abs(amount))

fun formatDateTime(millis: Long): String = SimpleDateFormat("d MMM yyyy, h:mm a", indiaLocale).format(Date(millis))
fun formatDate(millis: Long): String = SimpleDateFormat("d MMM yyyy", indiaLocale).format(Date(millis))
fun formatTime(millis: Long): String = SimpleDateFormat("h:mm a", indiaLocale).format(Date(millis))

fun relativeTime(millis: Long, now: Long = System.currentTimeMillis()): String {
    val minutes = (now - millis) / 60_000
    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "$minutes min ago"
        minutes < 24 * 60 -> "${minutes / 60} hr ago"
        minutes < 48 * 60 -> "Yesterday"
        else -> formatDate(millis)
    }
}

/** "1 item", "3 items". */
fun countLabel(count: Int, singular: String, plural: String = singular + "s"): String =
    "$count ${if (count == 1) singular else plural}"
