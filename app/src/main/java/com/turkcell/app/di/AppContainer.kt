package com.turkcell.app.di

import com.turkcell.app.data.repository.ExpenseRepository
import com.turkcell.app.data.repository.InMemoryExpenseRepository
import com.turkcell.app.data.sample.SampleExpenses

/**
 * Uygulama ömrü boyunca yaşayan bağımlılıkları tutar (elle DI).
 */
class AppContainer {

    val expenseRepository: ExpenseRepository by lazy {
        InMemoryExpenseRepository(
            initialExpenses = SampleExpenses.create(nowMillis = System.currentTimeMillis()),
        )
    }
}
