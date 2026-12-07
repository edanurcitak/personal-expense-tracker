package com.turkcell.app.presentation.expense.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.turkcell.app.R
import com.turkcell.app.domain.model.ExpenseCategory
import com.turkcell.app.domain.model.SortOption
import com.turkcell.app.ui.theme.AppTheme

/**
 * Kategori filtreleri ve sıralama menüsü.
 *
 * @param onCategorySelected "Tümü" seçildiğinde null ile çağrılır.
 */
@Composable
fun CategoryFilterBar(
    selectedCategory: ExpenseCategory?,
    sortOption: SortOption,
    onCategorySelected: (ExpenseCategory?) -> Unit,
    onSortSelected: (SortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { onCategorySelected(null) },
                    label = { Text(stringResource(R.string.filter_all)) },
                )
            }
            items(ExpenseCategory.entries, key = { it.name }) { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { onCategorySelected(category) },
                    label = { Text(category.displayName) },
                )
            }
        }
        SortMenu(
            sortOption = sortOption,
            onSortSelected = onSortSelected,
            modifier = Modifier
                .align(Alignment.End)
                .padding(horizontal = 8.dp),
        )
    }
}

@Composable
private fun SortMenu(
    sortOption: SortOption,
    onSortSelected: (SortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Menünün açık olması geçici bir görünüm ayrıntısıdır; ekran state'ine taşınmaz.
    var isExpanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        TextButton(onClick = { isExpanded = true }) {
            Text("${stringResource(R.string.sort_label)}: ${sortOption.displayName}")
        }
        DropdownMenu(
            expanded = isExpanded,
            onDismissRequest = { isExpanded = false },
        ) {
            SortOption.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.displayName) },
                    onClick = {
                        isExpanded = false
                        onSortSelected(option)
                    },
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CategoryFilterBarPreview() {
    AppTheme {
        CategoryFilterBar(
            selectedCategory = ExpenseCategory.FOOD,
            sortOption = SortOption.Default,
            onCategorySelected = {},
            onSortSelected = {},
        )
    }
}
