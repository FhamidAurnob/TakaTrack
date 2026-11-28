package com.fhamid.takatrack.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.fhamid.takatrack.data.AppLanguage
import com.fhamid.takatrack.data.Settings
import com.fhamid.takatrack.data.ThemeMode
import com.fhamid.takatrack.domain.Transaction
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: Settings,
    transactions: List<Transaction>,
    onLanguage: (AppLanguage) -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onLoadSample: () -> Unit,
    onClearAll: () -> Unit,
    contentPadding: PaddingValues,
) {
    val s = LocalStrings.current
    val context = LocalContext.current
    var confirmClear by remember { mutableStateOf(false) }

    Column(
        Modifier.verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = contentPadding.calculateTopPadding() + 8.dp, bottom = contentPadding.calculateBottomPadding() + 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SectionCard {
            Column {
                SectionTitle(s.language)
                Spacer(Modifier.height(10.dp))
                val langs = listOf(AppLanguage.EN to "English", AppLanguage.BN to "বাংলা")
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    langs.forEachIndexed { i, (lang, label) ->
                        SegmentedButton(
                            selected = settings.language == lang, onClick = { onLanguage(lang) },
                            shape = SegmentedButtonDefaults.itemShape(i, langs.size),
                        ) { Text(label) }
                    }
                }
            }
        }
        SectionCard {
            Column {
                SectionTitle(s.theme)
                Spacer(Modifier.height(10.dp))
                val modes = listOf(ThemeMode.SYSTEM to s.themeSystem, ThemeMode.LIGHT to s.themeLight, ThemeMode.DARK to s.themeDark)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { i, (mode, label) ->
                        SegmentedButton(
                            selected = settings.theme == mode, onClick = { onTheme(mode) },
                            shape = SegmentedButtonDefaults.itemShape(i, modes.size),
                        ) { Text(label) }
                    }
                }
            }
        }
        SettingsAction("📤", s.exportCsv, s.exportCsvSub, onClick = { shareCsv(context, transactions) })
        SettingsAction("✨", s.loadSample, s.loadSampleSub, onLoadSample)
        SettingsAction("🗑️", s.clearAll, null, { confirmClear = true }, danger = true)
        Text(s.about, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 8.dp))
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text(s.clearAll) },
            text = { Text(s.clearConfirm) },
            confirmButton = { TextButton(onClick = { onClearAll(); confirmClear = false }) { Text(s.delete, color = Brand.Expense) } },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(s.cancel) } },
        )
    }
}

@Composable
private fun SettingsAction(icon: String, title: String, subtitle: String?, onClick: () -> Unit, danger: Boolean = false) {
    SectionCard(Modifier.clickable(onClick = onClick)) {
        Column {
            Text("$icon  $title", fontWeight = FontWeight.SemiBold, color = if (danger) Brand.Expense else Color.Unspecified)
            subtitle?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

private fun shareCsv(context: Context, transactions: List<Transaction>) {
    val csv = buildString {
        appendLine("date,type,amount_bdt,category,method,note,trx_id")
        transactions.forEach { t ->
            val note = "\"" + t.note.replace("\"", "\"\"") + "\""
            appendLine("${t.date},${t.type},${"%.2f".format(t.amount / 100.0)},${t.category},${t.method},$note,${t.trxId.orEmpty()}")
        }
    }
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    val file = File(dir, "taka-track.csv").apply { writeText(csv) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, "Taka Track CSV"))
}
