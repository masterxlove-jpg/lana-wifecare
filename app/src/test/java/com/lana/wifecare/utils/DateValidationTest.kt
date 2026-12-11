package com.lana.wifecare.utils

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DateValidationTest {
    @Test
    fun isValidDate_acceptsValidIsoDates() {
        assertTrue(DateUtils.isValidDate("2024-11-17"))
        assertTrue(DateUtils.isValidDate("2024-02-29")) // leap year
        assertTrue(DateUtils.isValidDate(" 2001-05-01 "))
    }

    @Test
    fun isValidDate_rejectsInvalidFormatsAndImpossibleDates() {
        assertFalse(DateUtils.isValidDate("17/11/2024"))
        assertFalse(DateUtils.isValidDate("2023-02-29")) // non-leap year
        assertFalse(DateUtils.isValidDate("2024-13-01"))
        assertFalse(DateUtils.isValidDate("abc"))
        assertFalse(DateUtils.isValidDate("", allowBlank = false))
    }

    @Test
    fun isValidDate_respectsAllowBlank() {
        assertTrue(DateUtils.isValidDate("", allowBlank = true))
        assertTrue(DateUtils.isValidDate("   ", allowBlank = true))
    }
}
