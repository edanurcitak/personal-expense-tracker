package com.turkcell.app.presentation.expense.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.turkcell.app.R
import com.turkcell.app.domain.model.ExpenseCategory
import com.turkcell.app.ui.theme.AppTheme
import com.turkcell.app.util.MoneyFormatter

/**
 * Genel toplamı her zaman, filtrelenmiş toplamı yalnızca filtre etkinken gösterir.
 */
@Composable
fun TotalSummaryCard(
    totalAmountInKurus: Long,
    filteredTotalInKurus: Long?,
    selectedCategory: ExpenseCategory?,
    modifier: Modifier = Modifier,
) {
    val formattedTotal = remember(totalAmountInKurus) {
        MoneyFormatter.format(totalAmountInKurus)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.total_expense),
                style = MaterialTheme.typography.labelLarge,
            )
            Text(
                text = formattedTotal,
                style = MaterialTheme.typography.headlineMedium,
            )
            if (selectedCategory != null && filteredTotalInKurus != null) {
                val formattedFilteredTotal = remember(filteredTotalInKurus) {
                    MoneyFormatter.format(filteredTotalInKurus)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.filtered_total, selectedCategory.displayName),
                    style = MaterialTheme.typography.labelLarge,
                )
                Text(
                    text = formattedFilteredTotal,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TotalSummaryCardPreview() {
    AppTheme {
        TotalSummaryCard(
            totalAmountInKurus = 241_815,
            filteredTotalInKurus = null,
            selectedCategory = null,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TotalSummaryCardFilteredPreview() {
    AppTheme {
        TotalSummaryCard(
            totalAmountInKurus = 241_815,
            filteredTotalInKurus = 32_000,
            selectedCategory = ExpenseCategory.FOOD,
        )
    }
}
