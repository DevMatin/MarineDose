package com.marinedose.api

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MarineDoseValidationTest {
    @Test
    fun validatesPumpIndexAgainstFirmwareRange() {
        assertNull(MarineDoseValidation.validatePumpIndex(0))
        assertNull(MarineDoseValidation.validatePumpIndex(7))
        assertNotNull(MarineDoseValidation.validatePumpIndex(-1))
        assertNotNull(MarineDoseValidation.validatePumpIndex(8))
    }

    @Test
    fun validatesPumpIndexAgainstActiveChannels() {
        assertNull(MarineDoseValidation.validatePumpIndex(1, activePumpCount = 2))
        assertNotNull(MarineDoseValidation.validatePumpIndex(2, activePumpCount = 2))
        assertNull(MarineDoseValidation.validatePumpIndex(3, activePumpCount = 4))
        assertNotNull(MarineDoseValidation.validatePumpIndex(4, activePumpCount = 4))
    }

    @Test
    fun acceptsOnlySupportedChannelCounts() {
        listOf(2, 4, 8).forEach { assertNull(MarineDoseValidation.validatePumpCount(it)) }
        listOf(0, 1, 3, 6, 9).forEach { assertNotNull(MarineDoseValidation.validatePumpCount(it)) }
    }

    @Test
    fun validatesPumpNameAgainstStoredFirmwareLength() {
        assertNull(MarineDoseValidation.validatePumpName("Alkalinity"))
        assertNull(MarineDoseValidation.validatePumpName("  Calcium  "))
        assertNotNull(MarineDoseValidation.validatePumpName(""))
        assertNotNull(MarineDoseValidation.validatePumpName("   "))
        assertNotNull(MarineDoseValidation.validatePumpName("12345678901234567890123456789012"))
    }

    @Test
    fun validatesMlValuesAgainstFirmwareRange() {
        assertNull(MarineDoseValidation.validateMl(0.1))
        assertNull(MarineDoseValidation.validateMl(1.0))
        assertNull(MarineDoseValidation.validateMl(7.0))
        assertNull(MarineDoseValidation.validateMl(25.0))
        assertNull(MarineDoseValidation.validateMl(100.0))
        assertNull(MarineDoseValidation.validateMl(250.5))
        assertNull(MarineDoseValidation.validateMl(999.0))
        assertNotNull(MarineDoseValidation.validateMl(0.0))
        assertNotNull(MarineDoseValidation.validateMl(0.09))
        assertNotNull(MarineDoseValidation.validateMl(999.1))
        assertNotNull(MarineDoseValidation.validateMl(1000.0))
        assertNotNull(MarineDoseValidation.validateMl(Double.NaN))
    }

    @Test
    fun validatesScheduleTime() {
        assertNull(MarineDoseValidation.validateScheduleHour(0))
        assertNull(MarineDoseValidation.validateScheduleHour(23))
        assertNotNull(MarineDoseValidation.validateScheduleHour(24))
        assertNull(MarineDoseValidation.validateScheduleMinute(0))
        assertNull(MarineDoseValidation.validateScheduleMinute(59))
        assertNotNull(MarineDoseValidation.validateScheduleMinute(60))
    }

    @Test
    fun validatesCalibrationValues() {
        assertNull(MarineDoseValidation.validateCalibrationGrams(1.0))
        assertNull(MarineDoseValidation.validateCalibrationGrams(6000.0))
        assertNotNull(MarineDoseValidation.validateCalibrationGrams(0.0))
        assertNotNull(MarineDoseValidation.validateCalibrationGrams(6000.1))

        assertNull(MarineDoseValidation.validateCalibrationRateMlPerSec(0.0))
        assertNull(MarineDoseValidation.validateCalibrationRateMlPerSec(100.0))
        assertNotNull(MarineDoseValidation.validateCalibrationRateMlPerSec(-0.1))
        assertNotNull(MarineDoseValidation.validateCalibrationRateMlPerSec(100.1))
    }

    @Test
    fun requiresFullScheduleSetForPumpConfig() {
        val update = PumpConfigUpdate(
            pumpIndex = 0,
            name = "Pump 1",
            enabled = true,
            mlPerSec = 1.0,
            schedules = List(7) {
                ScheduleConfigUpdate(enabled = false, hour = 12, minute = 0, ml = 1.0)
            },
        )

        val errors = MarineDoseValidation.validatePumpConfig(update)

        assertEquals(1, errors.count { it.field == "schedules" })
        assertTrue(errors.any { it.message.contains("Exactly 8") })
    }
}
