package com.fhamid.takatrack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fhamid.takatrack.data.Ledger
import com.fhamid.takatrack.domain.BudgetState
import com.fhamid.takatrack.domain.Summaries
import com.fhamid.takatrack.domain.Transaction
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(
    ledger: Ledger,
    month: YearMonth,
    onShiftMonth: (Long) -> Unit,
    onPasteSms: () -> Unit,
    onOpen: (Transaction) -> Unit,
    onSeeAll: () -> Unit,
    contentPadding: PaddingValues,
) {
    val s = LocalStrings.current
    val summary = Summaries.month(ledger.transactions, month)
    val daily = Summaries.dailyExpense(ledger.transactions, month)
    val alerts = Summaries.budgets(ledger.transactions, ledger.budgets, month).filter { it.state != BudgetState.OK }
    val recent = ledger.transactions.filter { YearMonth.from(it.date) == month }.take(5)
    val today = LocalDate.now()

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = contentPadding.calculateTopPadding() + 8.dp, bottom = contentPadding.calculateBottomPadding() + 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onShiftMonth(-1) }) { Text("‹", fontSize = 26.sp) }
                Text(s.month(month), Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = { onShiftMonth(1) }, enabled = month < YearMonth.now()) { Text("›", fontSize = 26.sp) }
            }
        }

        // Hero balance card
        item {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brand.heroGradient).padding(22.dp)) {
                Column {
                    Text(s.balance, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelLarge)
                    Text(s.money(summary.balance), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                    summary.savingsRate?.let {
                        Text(s.num("${(it * 100).toInt()}% ") + s.saved, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.height(18.dp))
                    Row {
                        HeroStat("↓ " + s.income, s.money(summary.income), Modifier.weight(1f))
                        HeroStat("↑ " + s.expense, s.money(summary.expense), Modifier.weight(1f))
                    }
                }
            }
        }

        item {
            OutlinedButton(onClick = onPasteSms, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                Text("📩  " + s.pasteSmsTitle)
            }
        }

        if (alerts.isNotEmpty()) {
            item {
                SectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        alerts.forEach { p ->
                            val over = p.state == BudgetState.OVER
                            val color = if (over) Brand.Expense else Brand.Warning
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(if (over) "🚨" else "⚠️")
                                Spacer(Modifier.width(8.dp))
                                Text("${s.category(p.budget.category)}: ${if (over) s.overBudget else s.nearLimit}", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                Text(s.num("${(p.fraction * 100).toInt()}%"), color = color, fontWeight = FontWeight.Bold)
                            }
                            ProgressBar(p.fraction, color)
                        }
                    }
                }
            }
        }

        item {
            SectionCard {
                Column {
                    SectionTitle(s.whereMoneyWent)
                    Spacer(Modifier.height(14.dp))
                    if (summary.byCategory.isEmpty()) {
                        EmptyState(s.noSpending)
                    } else {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            SpendingDonut(summary.byCategory, s.money(summary.expense))
                        }
                        Spacer(Modifier.height(14.dp))
                        summary.byCategory.take(6).forEach { CategoryLegendRow(it) }
                    }
                }
            }
        }

        item {
            SectionCard {
                Column {
                    SectionTitle(s.dailySpending)
                    Spacer(Modifier.height(12.dp))
                    DailyBars(daily, if (month == YearMonth.from(today)) today.dayOfMonth - 1 else null)
                }
            }
        }

        item {
            SectionCard {
                Column {
                    SectionTitle(s.recent) { if (recent.isNotEmpty()) TextButton(onClick = onSeeAll) { Text(s.seeAll) } }
                    if (recent.isEmpty()) EmptyState(s.nothingYet) else recent.forEach { TransactionRow(it) { onOpen(it) } }
                }
            }
        }
    }
}

@Composable
private fun HeroStat(label: String, value: String, modifier: Modifier) {
    Column(modifier) {
        Text(label, color = Color.White.copy(alpha = 0.75f), style = MaterialTheme.typography.labelMedium)
        Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}
