package com.turkcell.app.domain.validation

import com.turkcell.app.domain.model.ExpenseCategory

enum class NameError(val message: String) {
    BLANK("Harcama adı boş olamaz"),
    TOO_LONG("Harcama adı en fazla ${ExpenseInputValidator.MAX_NAME_LENGTH} karakter olabilir"),
}

enum class AmountError(val message: String) {
    BLANK("Tutar boş olamaz"),
    INVALID_FORMAT("Geçerli bir tutar girin (ör. 45,50)"),
    NOT_POSITIVE("Tutar 0'dan büyük olmalıdır"),
    TOO_LARGE("Tutar en fazla 1.000.000 TL olabilir"),
}

enum class CategoryError(val message: String) {
    NOT_SELECTED("Lütfen bir kategori seçin"),
}

sealed interface ExpenseValidationResult {

    data class Valid(
        val name: String,
        val amountInKurus: Long,
        val category: ExpenseCategory,
    ) : ExpenseValidationResult

    data class Invalid(
        val nameError: NameError?,
        val amountError: AmountError?,
        val categoryError: CategoryError?,
    ) : ExpenseValidationResult
}

/**
 * Harcama formu girdilerini doğrular ve tutarı kuruşa çevirir.
 *
 * Tutar kuralları: ondalık ayırıcı olarak virgül veya nokta kabul edilir,
 * en fazla 2 ondalık basamak, binlik ayırıcı kabul edilmez (ör. "1250,50").
 * Dönüşüm metin üzerinden yapılır; Double kullanılmaz.
 */
object ExpenseInputValidator {

    const val MAX_NAME_LENGTH = 50
    const val MAX_AMOUNT_IN_KURUS = 100_000_000L // 1.000.000,00 TL

    private val AMOUNT_REGEX = Regex("""^(\d+)(?:[.,](\d{1,2}))?$""")

    fun validate(
        name: String,
        amountText: String,
        category: ExpenseCategory?,
    ): ExpenseValidationResult {
        val trimmedName = name.trim()
        val nameError = validateName(trimmedName)
        val amountResult = parseAmount(amountText)
        val categoryError = if (category == null) CategoryError.NOT_SELECTED else null

        return if (nameError == null && amountResult is AmountResult.Success && category != null) {
            ExpenseValidationResult.Valid(trimmedName, amountResult.kurus, category)
        } else {
            ExpenseValidationResult.Invalid(
                nameError = nameError,
                amountError = (amountResult as? AmountResult.Failure)?.error,
                categoryError = categoryError,
            )
        }
    }

    private fun validateName(trimmedName: String): NameError? = when {
        trimmedName.isEmpty() -> NameError.BLANK
        trimmedName.length > MAX_NAME_LENGTH -> NameError.TOO_LONG
        else -> null
    }

    private sealed interface AmountResult {
        data class Success(val kurus: Long) : AmountResult
        data class Failure(val error: AmountError) : AmountResult
    }

    private fun parseAmount(amountText: String): AmountResult {
        val text = amountText.trim()
        if (text.isEmpty()) return AmountResult.Failure(AmountError.BLANK)

        val match = AMOUNT_REGEX.matchEntire(text)
            ?: return AmountResult.Failure(AmountError.INVALID_FORMAT)

        val integerPart = match.groupValues[1].trimStart('0')
        val fractionPart = match.groupValues[2].padEnd(2, '0')

        // Long taşmasını önlemek için uzunluk kontrolü dönüşümden önce yapılır.
        if (integerPart.length > 7) return AmountResult.Failure(AmountError.TOO_LARGE)

        val kurus = (integerPart.toLongOrNull() ?: 0L) * 100 + fractionPart.toLong()
        return when {
            kurus <= 0L -> AmountResult.Failure(AmountError.NOT_POSITIVE)
            kurus > MAX_AMOUNT_IN_KURUS -> AmountResult.Failure(AmountError.TOO_LARGE)
            else -> AmountResult.Success(kurus)
        }
    }
}
