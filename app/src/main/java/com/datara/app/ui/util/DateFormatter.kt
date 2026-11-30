package com.datara.app.ui.util

import java.text.SimpleDateFormat
import java.util.Locale

fun formatTanggal(isoDate: String): String {
    return try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = input.parse(isoDate) ?: return isoDate
        SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("id-ID")).format(date)
    } catch (exception: Exception) {
        isoDate
    }
}
