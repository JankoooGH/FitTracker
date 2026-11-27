package com.example.myapplication.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DateUtils {
    fun getCurrentDateText(): String {
        val locale = Locale("pl", "PL")
        val dayFormat = SimpleDateFormat("EEEE", locale)
        val dateFormat = SimpleDateFormat("dd.MM", locale)
        val now = Date()
        val dayStr = dayFormat.format(now).uppercase(locale)
        val dateStr = dateFormat.format(now)
        return "$dayStr, $dateStr"
    }
}
