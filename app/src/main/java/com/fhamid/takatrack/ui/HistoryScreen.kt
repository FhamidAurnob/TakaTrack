package com.fhamid.takatrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.fhamid.takatrack.domain.Transaction
import com.fhamid.takatrack.domain.TxType

@Composable
fun HistoryScreen(transactions: List<Transaction>, onOpen: (Transaction) -> Unit, contentPadding: PaddingValues) {
    val s = LocalStrings.current
    var filter by rememberSaveable { mutableStateOf<TxType?>(null) }
    var query by rememberSaveable { mutableStateOf("") }

    val shown = transactions.filter { tx ->
        (filter == null || tx.type == filter) &&
            (query.isBlank() || tx.note.contains(query, ignoreCase = true) || s.category(tx.category).contains(query, ignoreCase = true))
    }
    val byDay = shown.groupBy { it.date }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = contentPadding.calculateTopPadding() + 8.dp, bottom = contentPadding.calculateBottomPadding() + 96.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text("🔍  " + s.searchHint) }, singleLine = true,
                shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth(),
            )
        }
        item {
            Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(filter == null, { filter = null }, label = { Text(s.all) })
                FilterChip(filter == TxType.EXPENSE, { filter = TxType.EXPENSE }, label = { Text(s.expense) })
                FilterChip(filter == TxType.INCOME, { filter = TxType.INCOME }, label = { Text(s.income) })
            }
        }
        if (shown.isEmpty()) item { EmptyState(s.nothingYet) }
        byDay.forEach { (day, txs) ->
            item(key = "h$day") {
                val net = txs.sumOf { if (it.type == TxType.INCOME) it.amount else -it.amount }
                Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 2.dp)) {
                    Text(s.day(day), Modifier.weight(1f), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(s.money(net), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(txs, key = { it.id }) { TransactionRow(it) { onOpen(it) } }
        }
    }
}
