package com.turkcell.app.util

import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

/**
 * Kuruş cinsinden tutarları tr-TR para biçimine çevirir (ör. 125050 -> "₺1.250,50").
 *
 * [NumberFormat] thread-safe olmadığı için her çağrıda yeni örnek oluşturulur.
 * Dönüşüm [BigDecimal] ile yapılır; Double kullanılmaz.
 */
object MoneyFormatter {

    private val TURKISH_LOCALE: Locale = Locale.forLanguageTag("tr-TR")

    fun format(amountInKurus: Long): String {
        val formatter = NumberFormat.getCurrencyInstance(TURKISH_LOCALE).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return formatter.format(BigDecimal.valueOf(amountInKurus, 2))
    }
}
