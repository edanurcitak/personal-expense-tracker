package com.turkcell.app.domain.validation

import com.turkcell.app.domain.model.ExpenseCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpenseInputValidatorTest {

    @Test
    fun `gecerli girdi kirpilir ve kurusa cevrilir`() {
        val result = ExpenseInputValidator.validate("  Kahve ", "45,50", ExpenseCategory.FOOD)

        assertEquals(ExpenseValidationResult.Valid("Kahve", 4_550, ExpenseCategory.FOOD), result)
    }

    @Test
    fun `desteklenen tutar bicimleri dogru kurusa cevrilir`() {
        val expectedByInput = mapOf(
            "45" to 4_500L,
            "45,5" to 4_550L,
            "45.50" to 4_550L,
            "0,01" to 1L,
            "0.29" to 29L,
            "007" to 700L,
            " 12 " to 1_200L,
            "1000000" to 100_000_000L,
        )

        expectedByInput.forEach { (input, expected) ->
            val result = ExpenseInputValidator.validate("Kahve", input, ExpenseCategory.FOOD)
            assertEquals(
                "Girdi: '$input'",
                ExpenseValidationResult.Valid("Kahve", expected, ExpenseCategory.FOOD),
                result,
            )
        }
    }

    @Test
    fun `gecersiz tutarlar dogru hatayla reddedilir`() {
        val expectedByInput = mapOf(
            "" to AmountError.BLANK,
            "   " to AmountError.BLANK,
            "abc" to AmountError.INVALID_FORMAT,
            "-5" to AmountError.INVALID_FORMAT,
            "45,505" to AmountError.INVALID_FORMAT,
            "1.250,50" to AmountError.INVALID_FORMAT,
            "0" to AmountError.NOT_POSITIVE,
            "0,00" to AmountError.NOT_POSITIVE,
            "1000000,01" to AmountError.TOO_LARGE,
            "99999999999999999999999" to AmountError.TOO_LARGE,
        )

        expectedByInput.forEach { (input, expected) ->
            val result = ExpenseInputValidator.validate("Kahve", input, ExpenseCategory.FOOD)
            assertEquals(
                "Girdi: '$input'",
                ExpenseValidationResult.Invalid(null, expected, null),
                result,
            )
        }
    }

    @Test
    fun `bos ad reddedilir`() {
        val result = ExpenseInputValidator.validate("   ", "45", ExpenseCategory.FOOD)

        assertEquals(ExpenseValidationResult.Invalid(NameError.BLANK, null, null), result)
    }

    @Test
    fun `ad uzunlugu sinirda kabul edilir, siniri asinca reddedilir`() {
        val maxLength = ExpenseInputValidator.MAX_NAME_LENGTH

        val atLimit = ExpenseInputValidator.validate("a".repeat(maxLength), "45", ExpenseCategory.FOOD)
        val overLimit = ExpenseInputValidator.validate("a".repeat(maxLength + 1), "45", ExpenseCategory.FOOD)

        assertTrue(atLimit is ExpenseValidationResult.Valid)
        assertEquals(ExpenseValidationResult.Invalid(NameError.TOO_LONG, null, null), overLimit)
    }

    @Test
    fun `bos formda uc hata birlikte doner`() {
        val result = ExpenseInputValidator.validate("", "", null)

        assertEquals(
            ExpenseValidationResult.Invalid(
                NameError.BLANK,
                AmountError.BLANK,
                CategoryError.NOT_SELECTED,
            ),
            result,
        )
    }
}
