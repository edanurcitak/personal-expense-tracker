package com.turkcell.app.presentation.expense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.turkcell.app.ExpenseApplication
import com.turkcell.app.data.repository.ExpenseRepository
import com.turkcell.app.domain.model.Expense
import com.turkcell.app.domain.model.sortedByOption
import com.turkcell.app.domain.validation.ExpenseInputValidator
import com.turkcell.app.domain.validation.ExpenseValidationResult
import java.util.UUID
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Harcama ekranının MVI ViewModel'i. Tüm kullanıcı eylemleri [onIntent] ile girer.
 *
 * Form alanları eşzamanlı güncellenir; metin alanına eski değerin geri
 * yazılmaması için state, asenkron bir combine zincirinden üretilmez.
 *
 * @param currentTimeMillis Testlerde sabitlenebilmesi için dışarıdan verilir.
 * @param generateId Testlerde sabitlenebilmesi için dışarıdan verilir.
 */
class ExpenseViewModel(
    private val repository: ExpenseRepository,
    private val currentTimeMillis: () -> Long = System::currentTimeMillis,
    private val generateId: () -> String = { UUID.randomUUID().toString() },
) : ViewModel() {

    private val _state = MutableStateFlow(ExpenseState().withExpenses(repository.expenses.value))
    val state: StateFlow<ExpenseState> = _state.asStateFlow()

    private val _effects = Channel<ExpenseEffect>(Channel.BUFFERED)
    val effects: Flow<ExpenseEffect> = _effects.receiveAsFlow()

    init {
        viewModelScope.launch {
            repository.expenses.collect { expenses ->
                _state.update { it.withExpenses(expenses) }
            }
        }
    }

    fun onIntent(intent: ExpenseIntent) {
        when (intent) {
            ExpenseIntent.OpenAddSheet ->
                _state.update { it.copy(isAddSheetVisible = true, form = ExpenseFormState()) }

            ExpenseIntent.DismissAddSheet -> closeAddSheet()

            is ExpenseIntent.NameChanged ->
                updateForm { it.copy(name = intent.name, nameError = null) }

            is ExpenseIntent.AmountChanged ->
                updateForm { it.copy(amountText = intent.amountText, amountError = null) }

            is ExpenseIntent.FormCategorySelected ->
                updateForm { it.copy(category = intent.category, categoryError = null) }

            ExpenseIntent.SubmitExpense -> submitExpense()

            is ExpenseIntent.DeleteExpense -> deleteExpense(intent.id)

            is ExpenseIntent.FilterByCategory -> _state.update {
                it.copy(selectedCategory = intent.category).withExpenses(repository.expenses.value)
            }

            is ExpenseIntent.SortBy -> _state.update {
                it.copy(sortOption = intent.option).withExpenses(repository.expenses.value)
            }
        }
    }

    private fun submitExpense() {
        val current = _state.value
        // Kaydet düğmesine art arda basıldığında ikinci isteği yok sayar.
        if (!current.isAddSheetVisible) return

        val form = current.form
        when (val result = ExpenseInputValidator.validate(form.name, form.amountText, form.category)) {
            is ExpenseValidationResult.Valid -> {
                repository.addExpense(
                    Expense(
                        id = generateId(),
                        name = result.name,
                        amountInKurus = result.amountInKurus,
                        category = result.category,
                        createdAtMillis = currentTimeMillis(),
                    )
                )
                closeAddSheet()
                _effects.trySend(ExpenseEffect.ShowMessage("Harcama eklendi"))
            }

            is ExpenseValidationResult.Invalid -> updateForm {
                it.copy(
                    nameError = result.nameError,
                    amountError = result.amountError,
                    categoryError = result.categoryError,
                )
            }
        }
    }

    private fun deleteExpense(id: String) {
        // Aynı kayda art arda basıldığında mesajın tekrarlanmasını önler.
        if (repository.expenses.value.none { it.id == id }) return

        repository.deleteExpense(id)
        _effects.trySend(ExpenseEffect.ShowMessage("Harcama silindi"))
    }

    private fun closeAddSheet() {
        _state.update { it.copy(isAddSheetVisible = false, form = ExpenseFormState()) }
    }

    private fun updateForm(transform: (ExpenseFormState) -> ExpenseFormState) {
        _state.update { it.copy(form = transform(it.form)) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = checkNotNull(this[APPLICATION_KEY]) as ExpenseApplication
                ExpenseViewModel(application.container.expenseRepository)
            }
        }
    }
}

/** Görünen listeyi ve toplamları, etkin filtre ve sıralamaya göre yeniden türetir. */
private fun ExpenseState.withExpenses(expenses: List<Expense>): ExpenseState {
    val filtered = selectedCategory
        ?.let { category -> expenses.filter { it.category == category } }
        ?: expenses

    return copy(
        visibleExpenses = filtered.sortedByOption(sortOption),
        totalAmountInKurus = expenses.sumOf { it.amountInKurus },
        filteredTotalInKurus = selectedCategory?.let { filtered.sumOf { it.amountInKurus } },
    )
}
