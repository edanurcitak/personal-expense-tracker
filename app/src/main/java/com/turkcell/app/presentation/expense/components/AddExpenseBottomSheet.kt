package com.turkcell.app.presentation.expense.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.turkcell.app.R
import com.turkcell.app.domain.model.ExpenseCategory
import com.turkcell.app.domain.validation.AmountError
import com.turkcell.app.domain.validation.CategoryError
import com.turkcell.app.domain.validation.NameError
import com.turkcell.app.presentation.expense.ExpenseFormState
import com.turkcell.app.presentation.expense.ExpenseIntent
import com.turkcell.app.ui.theme.AppTheme

/**
 * Harcama ekleme formu. Yalnızca `isAddSheetVisible` true iken çağrılmalıdır.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    form: ExpenseFormState,
    onIntent: (ExpenseIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ModalBottomSheet(
        onDismissRequest = { onIntent(ExpenseIntent.DismissAddSheet) },
        modifier = modifier,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        AddExpenseForm(form = form, onIntent = onIntent)
    }
}

@Composable
private fun AddExpenseForm(
    form: ExpenseFormState,
    onIntent: (ExpenseIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.add_expense),
            style = MaterialTheme.typography.titleLarge,
        )
        OutlinedTextField(
            value = form.name,
            onValueChange = { onIntent(ExpenseIntent.NameChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.expense_name)) },
            isError = form.nameError != null,
            supportingText = form.nameError?.let { error -> { Text(error.message) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )
        OutlinedTextField(
            value = form.amountText,
            onValueChange = { onIntent(ExpenseIntent.AmountChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.expense_amount)) },
            isError = form.amountError != null,
            supportingText = form.amountError?.let { error -> { Text(error.message) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Done,
            ),
        )
        CategorySelector(
            selectedCategory = form.category,
            error = form.categoryError,
            onCategorySelected = { onIntent(ExpenseIntent.FormCategorySelected(it)) },
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        ) {
            TextButton(onClick = { onIntent(ExpenseIntent.DismissAddSheet) }) {
                Text(stringResource(R.string.cancel))
            }
            Button(onClick = { onIntent(ExpenseIntent.SubmitExpense) }) {
                Text(stringResource(R.string.save))
            }
        }
    }
}

@Composable
private fun CategorySelector(
    selectedCategory: ExpenseCategory?,
    error: CategoryError?,
    onCategorySelected: (ExpenseCategory) -> Unit,
) {
    Column {
        Text(
            text = stringResource(R.string.expense_category),
            style = MaterialTheme.typography.labelLarge,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ExpenseCategory.entries.forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category.displayName) },
                )
            }
        }
        if (error != null) {
            Text(
                text = error.message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AddExpenseFormPreview() {
    AppTheme {
        AddExpenseForm(
            form = ExpenseFormState(
                name = "Kahve",
                amountText = "45,50",
                category = ExpenseCategory.FOOD,
            ),
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AddExpenseFormErrorPreview() {
    AppTheme {
        AddExpenseForm(
            form = ExpenseFormState(
                nameError = NameError.BLANK,
                amountError = AmountError.BLANK,
                categoryError = CategoryError.NOT_SELECTED,
            ),
            onIntent = {},
        )
    }
}
