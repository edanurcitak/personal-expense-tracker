package com.turkcell.app.data.sample

import com.turkcell.app.domain.model.Expense
import com.turkcell.app.domain.model.ExpenseCategory

/**
 * İlk geliştirme ve test için örnek harcamalar.
 *
 * Kimlikler sabittir; zaman damgaları [nowMillis] değerinden geriye doğru
 * saat aralıklarıyla üretilir. Böylece testlerde deterministik sonuç alınır.
 */
object SampleExpenses {

    private const val HOUR_MILLIS = 60L * 60L * 1000L

    fun create(nowMillis: Long): List<Expense> = listOf(
        Expense("sample-1", "Market alışverişi", 85_075, ExpenseCategory.SHOPPING, nowMillis - 1 * HOUR_MILLIS),
        Expense("sample-2", "Öğle yemeği", 32_000, ExpenseCategory.FOOD, nowMillis - 3 * HOUR_MILLIS),
        Expense("sample-3", "Metro kartı", 20_000, ExpenseCategory.TRANSPORT, nowMillis - 5 * HOUR_MILLIS),
        Expense("sample-4", "Elektrik faturası", 64_990, ExpenseCategory.BILLS, nowMillis - 24 * HOUR_MILLIS),
        Expense("sample-5", "Sinema", 25_000, ExpenseCategory.ENTERTAINMENT, nowMillis - 30 * HOUR_MILLIS),
        Expense("sample-6", "Eczane", 14_750, ExpenseCategory.HEALTH, nowMillis - 48 * HOUR_MILLIS),
    )
}
