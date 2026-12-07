package com.turkcell.app.presentation.expense

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.turkcell.app.R
import com.turkcell.app.data.sample.SampleExpenses
import com.turkcell.app.presentation.expense.components.AddExpenseBottomSheet
import com.turkcell.app.presentation.expense.components.CategoryFilterBar
import com.turkcell.app.presentation.expense.components.ExpenseListItem
import com.turkcell.app.presentation.expense.components.TotalSummaryCard
import com.turkcell.app.ui.theme.AppTheme
import kotlinx.coroutines.flow.collectLatest

/** Ekranı ViewModel'e bağlar: state'i toplar, tek seferlik olayları işler. */
@Composable
fun ExpenseScreen(
    modifier: Modifier = Modifier,
    viewModel: ExpenseViewModel = viewModel(factory = ExpenseViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            // Yeni mesaj, ekrandaki eski mesajın süresini beklemeden gösterilir.
            viewModel.effects.collectLatest { effect ->
                when (effect) {
                    is ExpenseEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    ExpenseContent(
        state = state,
        snackbarHostState = snackbarHostState,
        onIntent = viewModel::onIntent,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseContent(
    state: ExpenseState,
    snackbarHostState: SnackbarHostState,
    onIntent: (ExpenseIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text(stringResource(R.string.app_name)) }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(ExpenseIntent.OpenAddSheet) }) {
                Icon(
                    painter = painterResource(R.drawable.ic_add),
                    contentDescription = stringResource(R.string.add_expense),
                )
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            // Alt boşluk, son satırın ekle düğmesinin altında kalmasını önler.
            contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "summary") {
                TotalSummaryCard(
                    totalAmountInKurus = state.totalAmountInKurus,
                    filteredTotalInKurus = state.filteredTotalInKurus,
                    selectedCategory = state.selectedCategory,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
            item(key = "filters") {
                CategoryFilterBar(
                    selectedCategory = state.selectedCategory,
                    sortOption = state.sortOption,
                    onCategorySelected = { onIntent(ExpenseIntent.FilterByCategory(it)) },
                    onSortSelected = { onIntent(ExpenseIntent.SortBy(it)) },
                )
            }
            if (state.visibleExpenses.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.empty_expenses),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
            items(state.visibleExpenses, key = { it.id }) { expense ->
                ExpenseListItem(
                    expense = expense,
                    onDeleteClick = { onIntent(ExpenseIntent.DeleteExpense(expense.id)) },
                    modifier = Modifier
                        .animateItem()
                        .padding(horizontal = 16.dp),
                )
            }
        }
    }

    if (state.isAddSheetVisible) {
        AddExpenseBottomSheet(form = state.form, onIntent = onIntent)
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseContentPreview() {
    AppTheme {
        ExpenseContent(
            state = ExpenseState(
                visibleExpenses = SampleExpenses.create(nowMillis = 0L),
                totalAmountInKurus = 241_815,
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseContentEmptyPreview() {
    AppTheme {
        ExpenseContent(
            state = ExpenseState(),
            snackbarHostState = remember { SnackbarHostState() },
            onIntent = {},
        )
    }
}
