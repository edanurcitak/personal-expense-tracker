package com.turkcell.app.data.repository

import com.turkcell.app.data.sample.SampleExpenses
import com.turkcell.app.domain.model.Expense
import com.turkcell.app.domain.model.ExpenseCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InMemoryExpenseRepositoryTest {

    private val samples = SampleExpenses.create(nowMillis = 1_000_000_000L)
    private val repository = InMemoryExpenseRepository(samples)
    private val coffee = Expense("coffee", "Kahve", 4_550, ExpenseCategory.FOOD, 1_000_000_000L)

    @Test
    fun `varsayilan repository bostur`() {
        assertTrue(InMemoryExpenseRepository().expenses.value.isEmpty())
    }

    @Test
    fun `ornek kayitlarin kimlikleri benzersizdir`() {
        assertEquals(samples.size, samples.map { it.id }.toSet().size)
    }

    @Test
    fun `eklenen harcama listede yer alir`() {
        repository.addExpense(coffee)

        assertEquals(samples + coffee, repository.expenses.value)
    }

    @Test
    fun `kimlikle bulma dogru kaydi, kayit yoksa null dondurur`() {
        assertEquals("Öğle yemeği", repository.getExpenseById("sample-2")?.name)
        assertNull(repository.getExpenseById("yok"))
    }

    @Test
    fun `silme yalnizca verilen kimlikteki kaydi kaldirir`() {
        repository.deleteExpense("sample-2")

        assertNull(repository.getExpenseById("sample-2"))
        assertEquals(samples.filterNot { it.id == "sample-2" }, repository.expenses.value)
    }

    @Test
    fun `olmayan kimligi silmek listeyi degistirmez`() {
        repository.deleteExpense("yok")

        assertEquals(samples, repository.expenses.value)
    }
}
