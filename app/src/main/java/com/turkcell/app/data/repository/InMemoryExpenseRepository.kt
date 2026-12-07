package com.turkcell.app.data.repository

import com.turkcell.app.domain.model.Expense
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Bellek içi repository. Uygulama kapatıldığında veriler kaybolur
 * (ilk sürümün bilinçli kapsam kısıtı).
 *
 * [MutableStateFlow.update] atomik olduğundan eşzamanlı çağrılarda güvenlidir.
 */
class InMemoryExpenseRepository(
    initialExpenses: List<Expense> = emptyList(),
) : ExpenseRepository {

    private val _expenses = MutableStateFlow(initialExpenses)
    override val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    override fun getExpenseById(id: String): Expense? =
        _expenses.value.find { it.id == id }

    override fun addExpense(expense: Expense) {
        _expenses.update { current -> current + expense }
    }

    override fun deleteExpense(id: String) {
        _expenses.update { current -> current.filterNot { it.id == id } }
    }
}
