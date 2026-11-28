package com.fhamid.takatrack.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fhamid.takatrack.data.Ledger
import com.fhamid.takatrack.domain.BudgetProgress
import com.fhamid.takatrack.domain.BudgetState
import com.fhamid.takatrack.domain.Category
import com.fhamid.takatrack.domain.Money
import com.fhamid.takatrack.domain.Summaries
import com.fhamid.takatrack.domain.TxType
import java.time.YearMonth

@Composable
fun BudgetsScreen(
    ledger: Ledger,
    month: YearMonth,
    onSet: (Category, Long) -> Unit,
    onRemove: (Category) -> Unit,
    contentPadding: PaddingValues,
) {
    val s = LocalStrings.current
    val progress = Summaries.budgets(ledger.transactions, ledger.budgets, month)
    var editing by remember { mutableStateOf<Category?>(null) }
    var adding by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = contentPadding.calculateTopPadding() + 8.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(s.month(month), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(s.budgetsIntro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (progress.isEmpty()) item { EmptyState(s.noBudgets) }
        items(progress, key = { it.budget.category.name }) { p -> BudgetCard(p) { editing = p.budget.category } }
        item {
            Button(onClick = { adding = true }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("＋  " + s.addBudget) }
        }
    }

    if (adding || editing != null) {
        BudgetDialog(
            initial = editing,
            initialLimit = ledger.budgets.firstOrNull { it.category == editing }?.limit,
            taken = ledger.budgets.map { it.category }.toSet(),
            onDismiss = { adding = false; editing = null },
            onSave = { c, l -> onSet(c, l); adding = false; editing = null },
            onRemove = editing?.let { c -> { onRemove(c); editing = null } },
        )
    }
}

@Composable
private fun BudgetCard(p: BudgetProgress, onClick: () -> Unit) {
    val s = LocalStrings.current
    val color = when (p.state) {
        BudgetState.OK -> Brand.of(p.budget.category)
        BudgetState.NEAR_LIMIT -> Brand.Warning
        BudgetState.OVER -> Brand.Expense
    }
    SectionCard(Modifier.clickable(onClick = onClick)) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                CategoryBadge(Brand.of(p.budget.category), p.budget.category.emoji, 38.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.category(p.budget.category), fontWeight = FontWeight.Bold)
                    Text(s.spentOf(p.spent, p.budget.limit), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    if (p.remaining >= 0) s.left(p.remaining) else s.over(-p.remaining),
                    color = color, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(12.dp))
            ProgressBar(p.fraction, color)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BudgetDialog(
    initial: Category?,
    initialLimit: Long?,
    taken: Set<Category>,
    onDismiss: () -> Unit,
    onSave: (Category, Long) -> Unit,
    onRemove: (() -> Unit)?,
) {
    val s = LocalStrings.current
    var category by remember { mutableStateOf(initial ?: Category.forType(TxType.EXPENSE).firstOrNull { it !in taken } ?: Category.FOOD) }
    var amount by remember { mutableStateOf(initialLimit?.let { (it / 100).toString() } ?: "") }
    val parsed = Money.parse(amount)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) s.addBudget else s.category(initial)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (initial == null) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Category.forType(TxType.EXPENSE).forEach { c ->
                            FilterChip(category == c, { category = c }, label = { Text("${c.emoji} ${s.category(c)}") })
                        }
                    }
                }
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it }, label = { Text(s.monthlyLimit) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
                    isError = amount.isNotEmpty() && parsed == null,
                )
            }
        },
        confirmButton = { TextButton(onClick = { parsed?.let { onSave(category, it) } }, enabled = parsed != null) { Text(s.save) } },
        dismissButton = {
            Row {
                if (onRemove != null) TextButton(onClick = onRemove) { Text(s.delete, color = Brand.Expense) }
                TextButton(onClick = onDismiss) { Text(s.cancel) }
            }
        },
    )
}
