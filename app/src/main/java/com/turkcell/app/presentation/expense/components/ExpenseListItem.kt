package com.turkcell.app.presentation.expense.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.turkcell.app.R
import com.turkcell.app.domain.model.Expense
import com.turkcell.app.domain.model.ExpenseCategory
import com.turkcell.app.ui.theme.AppTheme
import com.turkcell.app.util.MoneyFormatter

/** Tek bir harcamayı gösteren, durum tutmayan liste satırı. */
@Composable
fun ExpenseListItem(
    expense: Expense,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val formattedAmount = remember(expense.amountInKurus) {
        MoneyFormatter.format(expense.amountInKurus)
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 4.dp, bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = expense.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = expense.category.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = formattedAmount,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
            )
            IconButton(onClick = onDeleteClick) {
                Icon(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = stringResource(R.string.delete_expense, expense.name),
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExpenseListItemPreview() {
    AppTheme {
        ExpenseListItem(
            expense = Expense("1", "Market alışverişi", 85_075, ExpenseCategory.SHOPPING, 0L),
            onDeleteClick = {},
        )
    }
}
