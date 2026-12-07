package com.turkcell.app.data.repository

import com.turkcell.app.domain.model.Expense
import kotlinx.coroutines.flow.StateFlow

/**
 * Harcama verisinin tek doğruluk kaynağı.
 *
 * Sunum katmanı yalnızca bu arayüze bağımlıdır; kalıcı depolamaya (ör. Room)
 * geçişte yalnızca implementasyon değişir.
 */
interface ExpenseRepository {

    /** Tüm harcamaların güncel listesi. Sıralama/filtre sunum katmanında yapılır. */
    val expenses: StateFlow<List<Expense>>

    /** Verilen kimliğe sahip harcamayı döndürür. Kayıt yoksa null döner. */
    fun getExpenseById(id: String): Expense?

    fun addExpense(expense: Expense)

    /** Verilen kimliğe sahip harcamayı siler. Kayıt yoksa hiçbir şey yapmaz. */
    fun deleteExpense(id: String)
}
