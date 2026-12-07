package com.turkcell.app.presentation.expense

import com.turkcell.app.domain.model.Expense
import com.turkcell.app.domain.model.ExpenseCategory
import com.turkcell.app.domain.model.SortOption
import com.turkcell.app.domain.validation.AmountError
import com.turkcell.app.domain.validation.CategoryError
import com.turkcell.app.domain.validation.NameError

/**
 * Harcama ekranının tek ve değişmez durumu. Tutarlar kuruş cinsindendir.
 *
 * @property visibleExpenses Filtre ve sıralama uygulanmış liste.
 * @property totalAmountInKurus Filtreden bağımsız genel toplam.
 * @property filteredTotalInKurus Filtrelenmiş toplam; filtre yoksa null.
 * @property selectedCategory Etkin filtre; null ise tüm kayıtlar görünür.
 */
data class ExpenseState(
    val visibleExpenses: List<Expense> = emptyList(),
    val totalAmountInKurus: Long = 0L,
    val filteredTotalInKurus: Long? = null,
    val selectedCategory: ExpenseCategory? = null,
    val sortOption: SortOption = SortOption.Default,
    val isAddSheetVisible: Boolean = false,
    val form: ExpenseFormState = ExpenseFormState(),
)

/** Ekleme formunun ham girdileri ve alan bazlı hataları. */
data class ExpenseFormState(
    val name: String = "",
    val amountText: String = "",
    val category: ExpenseCategory? = null,
    val nameError: NameError? = null,
    val amountError: AmountError? = null,
    val categoryError: CategoryError? = null,
)

/** Kullanıcının ekranda yapabileceği eylemler. */
sealed interface ExpenseIntent {
    data object OpenAddSheet : ExpenseIntent
    data object DismissAddSheet : ExpenseIntent

    data class NameChanged(val name: String) : ExpenseIntent
    data class AmountChanged(val amountText: String) : ExpenseIntent
    data class FormCategorySelected(val category: ExpenseCategory) : ExpenseIntent
    data object SubmitExpense : ExpenseIntent

    data class DeleteExpense(val id: String) : ExpenseIntent

    /** [category] null ise filtre kaldırılır. */
    data class FilterByCategory(val category: ExpenseCategory?) : ExpenseIntent
    data class SortBy(val option: SortOption) : ExpenseIntent
}

/** State içinde tutulmayan, bir kez işlenen olaylar. */
sealed interface ExpenseEffect {
    data class ShowMessage(val message: String) : ExpenseEffect
}
