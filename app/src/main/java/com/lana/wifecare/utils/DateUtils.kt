package com.lana.wifecare.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

object DateUtils {
    private val strictIsoFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
        .withResolverStyle(ResolverStyle.STRICT)

    /**
     * Validates that [dateStr] is a valid calendar date in `yyyy-MM-dd` format.
     * When [allowBlank] is true, an empty/blank string is considered valid.
     */
    fun isValidDate(dateStr: String, allowBlank: Boolean = false): Boolean {
        val trimmed = dateStr.trim()
        if (trimmed.isEmpty()) return allowBlank
        return runCatching {
            LocalDate.parse(trimmed, strictIsoFormatter)
        }.isSuccess
    }

    /**
     * Formats an ISO `yyyy-MM-dd` string to a friendly Vietnamese display string (e.g. `17/11/2001`).
     * Returns [dateStr] unchanged if blank or unparseable.
     */
    fun formatDisplayDate(dateStr: String): String {
        val trimmed = dateStr.trim()
        if (trimmed.isEmpty()) return ""
        return runCatching {
            val date = LocalDate.parse(trimmed, strictIsoFormatter)
            "${date.dayOfMonth} tháng ${date.monthValue}, ${date.year}"
        }.getOrDefault(trimmed)
    }
}

