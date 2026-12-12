package com.lana.wifecare.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class BackupValidationTest {
    private fun validJson() = """{
      "schemaVersion":2,
      "profile":{"fullName":"Lan","drinkOrder":{},"sizes":{}},
      "cycleData":{"lastPeriodDate":"","cycleLengthDays":0,"periodDurationDays":0,"currentMood":"","notes":""},
      "tasks":[],"anniversaries":[],"wishlist":[],"gifts":[],"diaryEntries":[]
    }""".trimIndent()

    @Test fun validSchemaPasses() {
        assertNotNull(BackupManager.validateJson(validJson()))
    }

    @Test fun malformedJsonFails() {
        assertNull(BackupManager.validateJson("{broken"))
    }

    @Test fun missingFieldFails() {
        assertNull(BackupManager.validateJson(validJson().replace("\"gifts\":[]", "")))
    }

    @Test fun unknownSchemaFails() {
        assertNull(BackupManager.validateJson(validJson().replace("\"schemaVersion\":2", "\"schemaVersion\":999")))
    }
}
