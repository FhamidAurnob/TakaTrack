package com.fhamid.takatrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fhamid.takatrack.domain.Category
import com.fhamid.takatrack.domain.Method
import com.fhamid.takatrack.domain.Money
import com.fhamid.takatrack.domain.ParsedSms
import com.fhamid.takatrack.domain.SmsParser
import com.fhamid.takatrack.domain.Transaction
import com.fhamid.takatrack.domain.TxType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** What the add/edit sheet starts from: an existing transaction, a parsed SMS, or a blank form. */
data class Draft(
    val id: Long?,
    val type: TxType = TxType.EXPENSE,
    val amount: String = "",
    val category: Category = Category.FOOD,
    val method: Method = Method.CASH,
    val date: LocalDate = LocalDate.now(),
    val note: String = "",
    val trxId: String? = null,
) {
    companion object {
        fun of(tx: Transaction) = Draft(tx.id, tx.type, plain(tx.amount), tx.category, tx.method, tx.date, tx.note, tx.trxId)

        fun of(p: ParsedSms, strings: Strings) = Draft(
            id = null, type = p.type, amount = plain(p.total), category = p.category, method = p.method,
            date = p.date ?: LocalDate.now(),
            note = listOfNotNull(
                p.counterparty,
                if (p.fee > 0) "${strings.fee} ${Money.format(p.fee)}" else null,
            ).joinToString(" · "),
            trxId = p.trxId,
        )

        private fun plain(p: Long) = if (p % 100 == 0L) (p / 100).toString() else "%.2f".format(p / 100.0)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionSheet(
    draft: Draft,
    newId: () -> Long,
    onSave: (Transaction) -> Unit,
    onDelete: ((Long) -> Unit)?,
    onDismiss: () -> Unit,
) {
    val s = LocalStrings.current
    var type by remember { mutableStateOf(draft.type) }
    var amount by remember { mutableStateOf(draft.amount) }
    var category by remember { mutableStateOf(draft.category) }
    var method by remember { mutableStateOf(draft.method) }
    var date by remember { mutableStateOf(draft.date) }
    var note by remember { mutableStateOf(draft.note) }
    var pickDate by remember { mutableStateOf(false) }
    val parsed = Money.parse(amount)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(if (draft.id == null) s.add else s.edit, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

            val types = listOf(TxType.EXPENSE to s.expense, TxType.INCOME to s.income)
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                types.forEachIndexed { i, (t, label) ->
                    SegmentedButton(
                        selected = type == t,
                        onClick = { if (type != t) { type = t; category = Category.forType(t).first() } },
                        shape = SegmentedButtonDefaults.itemShape(i, types.size),
                    ) { Text(label) }
                }
            }

            OutlinedTextField(
                value = amount, onValueChange = { amount = it }, label = { Text(s.amount) },
                textStyle = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true,
                isError = amount.isNotEmpty() && parsed == null,
                supportingText = { if (amount.isNotEmpty() && parsed == null) Text(s.invalidAmount) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            )

            Text(s.category, style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Category.forType(type).forEach { c ->
                    FilterChip(category == c, { category = c }, label = { Text("${c.emoji} ${s.category(c)}") })
                }
            }

            Text(s.paidWith, style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Method.entries.forEach { m -> FilterChip(method == m, { method = m }, label = { Text(s.method(m)) }) }
            }

            OutlinedButton(onClick = { pickDate = true }, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Text("📅  ${s.date}: ${s.shortDate(date)}")
            }

            OutlinedTextField(
                value = note, onValueChange = { note = it }, label = { Text(s.note) },
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            )

            Row {
                if (draft.id != null && onDelete != null) {
                    TextButton(onClick = { onDelete(draft.id) }) { Text(s.delete, color = Brand.Expense) }
                }
                Spacer(Modifier.weight(1f))
                Button(
                    enabled = parsed != null,
                    shape = RoundedCornerShape(16.dp),
                    onClick = {
                        parsed?.let {
                            onSave(Transaction(draft.id ?: newId(), type, it, category, method, date, note.trim(), draft.trxId))
                        }
                    },
                ) { Text(s.save, modifier = Modifier.padding(horizontal = 18.dp)) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (pickDate) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { date = Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate() }
                    pickDate = false
                }) { Text(s.ok) }
            },
            dismissButton = { TextButton(onClick = { pickDate = false }) { Text(s.cancel) } },
        ) { DatePicker(state) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasteSmsSheet(
    initialText: String,
    isDuplicate: (String?) -> Boolean,
    onUse: (ParsedSms) -> Unit,
    onDismiss: () -> Unit,
) {
    val s = LocalStrings.current
    val clipboard = LocalClipboardManager.current
    var text by remember { mutableStateOf(initialText) }
    val parsed = remember(text) { SmsParser.parse(text) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(s.pasteSmsTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = text, onValueChange = { text = it }, placeholder = { Text(s.pasteSmsHint) },
                minLines = 4, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            )
            OutlinedButton(onClick = { clipboard.getText()?.text?.let { text = it } }, shape = RoundedCornerShape(16.dp)) {
                Text("📋  " + s.pasteFromClipboard)
            }

            when {
                text.isBlank() -> Unit
                parsed == null -> Text(s.couldNotRead, color = Brand.Expense)
                else -> SectionCard {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row {
                            CategoryBadge(Brand.of(parsed.category), parsed.category.emoji, 36.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("${s.category(parsed.category)} · ${s.method(parsed.method)}", fontWeight = FontWeight.SemiBold)
                                parsed.trxId?.let { Text("TrxID $it", style = MaterialTheme.typography.bodySmall) }
                            }
                            Text(
                                (if (parsed.type == TxType.INCOME) "+" else "−") + s.money(parsed.total),
                                fontWeight = FontWeight.ExtraBold, fontSize = 18.sp,
                                color = if (parsed.type == TxType.INCOME) Brand.Income else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        if (parsed.fee > 0) Text("${s.fee}: ${s.money(parsed.fee)}", style = MaterialTheme.typography.bodySmall)
                        if (isDuplicate(parsed.trxId)) Text("⚠️ " + s.duplicate, color = Brand.Warning, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            Button(
                onClick = { parsed?.let(onUse) }, enabled = parsed != null,
                modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
            ) { Text(s.useThis) }
            Text("🔒 " + s.privacyNote, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
        }
    }
}
