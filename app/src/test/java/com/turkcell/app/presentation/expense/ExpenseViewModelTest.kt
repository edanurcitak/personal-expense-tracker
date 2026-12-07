package com.turkcell.app.presentation.expense

import com.turkcell.app.data.repository.InMemoryExpenseRepository
import com.turkcell.app.data.sample.SampleExpenses
import com.turkcell.app.domain.model.Expense
import com.turkcell.app.domain.model.ExpenseCategory
import com.turkcell.app.domain.model.SortOption
import com.turkcell.app.domain.validation.AmountError
import com.turkcell.app.domain.validation.CategoryError
import com.turkcell.app.domain.validation.NameError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {

    private val now = 1_000_000_000L
    private val sampleTotal = 241_815L
    private lateinit var repository: InMemoryExpenseRepository
    private lateinit var viewModel: ExpenseViewModel

    private val state get() = viewModel.state.value
    private val visibleIds get() = state.visibleExpenses.map { it.id }

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = InMemoryExpenseRepository(SampleExpenses.create(now))
        viewModel = ExpenseViewModel(
            repository = repository,
            currentTimeMillis = { now },
            generateId = { "new-id" },
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `baslangicta tum kayitlar yeniden eskiye siralanir ve toplam hesaplanir`() {
        assertEquals((1..6).map { "sample-$it" }, visibleIds)
        assertEquals(sampleTotal, state.totalAmountInKurus)
        assertNull(state.filteredTotalInKurus)
        assertNull(state.selectedCategory)
    }

    @Test
    fun `gecerli form kaydedilince liste ve toplam guncellenir, form kapanir`() = runTest {
        val effects = collectEffects()

        submitCoffee()

        assertEquals(
            Expense("new-id", "Kahve", 4_550, ExpenseCategory.FOOD, now),
            state.visibleExpenses.first(),
        )
        assertEquals(sampleTotal + 4_550, state.totalAmountInKurus)
        assertFalse(state.isAddSheetVisible)
        assertEquals(ExpenseFormState(), state.form)
        assertEquals(listOf(ExpenseEffect.ShowMessage("Harcama eklendi")), effects)
    }

    @Test
    fun `bos form kaydedilmez ve hatalar gosterilir`() = runTest {
        val effects = collectEffects()

        viewModel.onIntent(ExpenseIntent.OpenAddSheet)
        viewModel.onIntent(ExpenseIntent.SubmitExpense)

        assertTrue(state.isAddSheetVisible)
        assertEquals(NameError.BLANK, state.form.nameError)
        assertEquals(AmountError.BLANK, state.form.amountError)
        assertEquals(CategoryError.NOT_SELECTED, state.form.categoryError)
        assertEquals(6, repository.expenses.value.size)
        assertTrue(effects.isEmpty())
    }

    @Test
    fun `alan degisince yalnizca o alanin hatasi temizlenir`() {
        viewModel.onIntent(ExpenseIntent.OpenAddSheet)
        viewModel.onIntent(ExpenseIntent.SubmitExpense)

        viewModel.onIntent(ExpenseIntent.NameChanged("K"))

        assertNull(state.form.nameError)
        assertEquals(AmountError.BLANK, state.form.amountError)
        assertEquals(CategoryError.NOT_SELECTED, state.form.categoryError)
    }

    @Test
    fun `art arda kaydetme tek kayit olusturur`() {
        submitCoffee()
        viewModel.onIntent(ExpenseIntent.SubmitExpense)

        assertEquals(7, repository.expenses.value.size)
        assertEquals(ExpenseFormState(), state.form)
    }

    @Test
    fun `form iptal edilince girilenler temizlenir`() {
        viewModel.onIntent(ExpenseIntent.OpenAddSheet)
        viewModel.onIntent(ExpenseIntent.NameChanged("Kahve"))
        viewModel.onIntent(ExpenseIntent.DismissAddSheet)

        assertFalse(state.isAddSheetVisible)
        assertEquals(ExpenseFormState(), state.form)
        assertEquals(6, repository.expenses.value.size)
    }

    @Test
    fun `silme listeyi ve toplami gunceller, tekrar silme mesaj uretmez`() = runTest {
        val effects = collectEffects()

        viewModel.onIntent(ExpenseIntent.DeleteExpense("sample-2"))
        viewModel.onIntent(ExpenseIntent.DeleteExpense("sample-2"))

        assertFalse("sample-2" in visibleIds)
        assertEquals(sampleTotal - 32_000, state.totalAmountInKurus)
        assertEquals(listOf(ExpenseEffect.ShowMessage("Harcama silindi")), effects)
    }

    @Test
    fun `filtre listeyi daraltir, genel toplami degistirmez ve kaldirilabilir`() {
        submitCoffee()

        viewModel.onIntent(ExpenseIntent.FilterByCategory(ExpenseCategory.FOOD))
        assertEquals(listOf("new-id", "sample-2"), visibleIds)
        assertEquals(36_550L, state.filteredTotalInKurus)
        assertEquals(sampleTotal + 4_550, state.totalAmountInKurus)

        viewModel.onIntent(ExpenseIntent.FilterByCategory(null))
        assertEquals(7, state.visibleExpenses.size)
        assertNull(state.filteredTotalInKurus)
    }

    @Test
    fun `kaydi olmayan kategori bos liste ve sifir toplam verir`() {
        viewModel.onIntent(ExpenseIntent.FilterByCategory(ExpenseCategory.OTHER))

        assertTrue(state.visibleExpenses.isEmpty())
        assertEquals(0L, state.filteredTotalInKurus)
    }

    @Test
    fun `siralama secenekleri listeyi dogru siralar`() {
        val byDate = (1..6).map { "sample-$it" }
        val byAmountDesc = listOf(1, 4, 2, 5, 3, 6).map { "sample-$it" }
        val expectedByOption = mapOf(
            SortOption.DATE_DESC to byDate,
            SortOption.DATE_ASC to byDate.reversed(),
            SortOption.AMOUNT_DESC to byAmountDesc,
            SortOption.AMOUNT_ASC to byAmountDesc.reversed(),
        )

        expectedByOption.forEach { (option, expected) ->
            viewModel.onIntent(ExpenseIntent.SortBy(option))
            assertEquals(option.name, expected, visibleIds)
        }
    }

    private fun submitCoffee() {
        viewModel.onIntent(ExpenseIntent.OpenAddSheet)
        viewModel.onIntent(ExpenseIntent.NameChanged("Kahve"))
        viewModel.onIntent(ExpenseIntent.AmountChanged("45,50"))
        viewModel.onIntent(ExpenseIntent.FormCategorySelected(ExpenseCategory.FOOD))
        viewModel.onIntent(ExpenseIntent.SubmitExpense)
    }

    private fun TestScope.collectEffects(): List<ExpenseEffect> {
        val effects = mutableListOf<ExpenseEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.effects.toList(effects)
        }
        return effects
    }
}
