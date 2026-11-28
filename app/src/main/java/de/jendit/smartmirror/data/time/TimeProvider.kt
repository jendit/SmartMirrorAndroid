package de.jendit.smartmirror.data.time

import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

interface TimeProvider {
    fun getCurrentDateTime(): LocalDateTime
    fun getCurrentDateTimeFormatted(pattern: String): String
}

class SystemTimeProvider : TimeProvider {
    override fun getCurrentDateTime(): LocalDateTime {
        return LocalDateTime.now()
    }

    override fun getCurrentDateTimeFormatted(pattern: String): String {
        val currentDateTime = getCurrentDateTime()
        val formatter = DateTimeFormatter.ofPattern(pattern)
        return currentDateTime.format(formatter)
    }
}