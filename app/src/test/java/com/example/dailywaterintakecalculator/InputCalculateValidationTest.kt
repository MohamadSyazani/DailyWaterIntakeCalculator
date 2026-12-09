package com.example.dailywaterintakecalculator

import com.example.dailywaterintakecalculator.InputCalculateActivity.ValidationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InputCalculateValidationTest {

    @Test
    fun validWeightAndLevel_isValid() {
        val result = InputCalculateActivity.validateInput("68", "Moderate")
        assertEquals(ValidationResult.Valid(68.0, "Moderate"), result)
    }

    @Test
    fun decimalWeight_withComma_isAccepted() {
        val result = InputCalculateActivity.validateInput("68,5", "Low")
        assertEquals(ValidationResult.Valid(68.5, "Low"), result)
    }

    @Test
    fun emptyWeight_isInvalid() {
        val result = InputCalculateActivity.validateInput("  ", "High")
        assertEquals(R.string.toast_empty_weight, (result as ValidationResult.Invalid).toastMessage)
    }

    @Test
    fun zeroOrNegativeWeight_isInvalid() {
        listOf("0", "-5", ".", "0.0").forEach {
            val result = InputCalculateActivity.validateInput(it, "High")
            assertTrue("$it should be invalid", result is ValidationResult.Invalid)
        }
    }

    @Test
    fun missingActivityLevel_isInvalid() {
        val result = InputCalculateActivity.validateInput("70", null) as ValidationResult.Invalid
        assertEquals(R.string.toast_select_activity, result.toastMessage)
    }
}
