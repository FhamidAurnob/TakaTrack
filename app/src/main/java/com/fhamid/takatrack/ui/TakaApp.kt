package com.fhamid.takatrack.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import com.fhamid.takatrack.data.AppLanguage

private enum class Tab(val icon: String) { HOME("🏠"), HISTORY("🧾"), BUDGETS("🎯"), SETTINGS("⚙️") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TakaApp(vm: LedgerViewModel, sharedText: String?, onSharedTextConsumed: () -> Unit) {
    val ledger by vm.ledger.collectAsState()
    val loaded by vm.loaded.collectAsState()
    val month by vm.month.collectAsState()
    val strings = remember(ledger.settings.language) { Strings(bangla = ledger.settings.language == AppLanguage.BN) }

    var tab by rememberSaveable { mutableStateOf(Tab.HOME) }
    var draft by remember { mutableStateOf<Draft?>(null) }
    var smsText by remember { mutableStateOf<String?>(null) }

    // Text shared from the Messages app ("Share" on a bKash SMS) opens the paste sheet directly.
    LaunchedEffect(sharedText) {
        if (sharedText != null) { smsText = sharedText; onSharedTextConsumed() }
    }

    TakaTheme(ledger.settings.theme) {
        CompositionLocalProvider(LocalStrings provides strings) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                if (tab == Tab.HOME) "৳ " + strings.appName else title(tab, strings),
                                fontWeight = FontWeight.ExtraBold, fontSize = 22.sp,
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    )
                },
                floatingActionButton = {
                    if (tab == Tab.HOME || tab == Tab.HISTORY) {
                        ExtendedFloatingActionButton(
                            onClick = { draft = Draft(id = null) },
                            shape = RoundedCornerShape(20.dp),
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) { Text("＋  " + strings.add, fontWeight = FontWeight.Bold) }
                    }
                },
                bottomBar = {
                    NavigationBar {
                        Tab.entries.forEach { t ->
                            NavigationBarItem(
                                selected = tab == t, onClick = { tab = t },
                                icon = { Text(t.icon, fontSize = 20.sp) },
                                label = { Text(title(t, strings)) },
                            )
                        }
                    }
                },
            ) { padding ->
                if (!loaded) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("৳", fontSize = 48.sp) }
                    return@Scaffold
                }
                when (tab) {
                    Tab.HOME -> HomeScreen(
                        ledger, month, vm::shiftMonth,
                        onPasteSms = { smsText = "" },
                        onOpen = { draft = Draft.of(it) },
                        onSeeAll = { tab = Tab.HISTORY },
                        contentPadding = padding,
                    )
                    Tab.HISTORY -> HistoryScreen(ledger.transactions, onOpen = { draft = Draft.of(it) }, contentPadding = padding)
                    Tab.BUDGETS -> BudgetsScreen(ledger, month, vm::setBudget, vm::removeBudget, padding)
                    Tab.SETTINGS -> SettingsScreen(
                        ledger.settings, ledger.transactions, vm::setLanguage, vm::setTheme,
                        onLoadSample = { vm.loadSample(); tab = Tab.HOME }, onClearAll = vm::clearAll, contentPadding = padding,
                    )
                }
            }

            smsText?.let { text ->
                PasteSmsSheet(
                    initialText = text,
                    isDuplicate = vm::hasTrxId,
                    onUse = { parsed -> smsText = null; draft = Draft.of(parsed, strings) },
                    onDismiss = { smsText = null },
                )
            }

            draft?.let { d ->
                TransactionSheet(
                    draft = d,
                    newId = vm::newId,
                    onSave = { vm.upsert(it); draft = null },
                    onDelete = { vm.delete(it); draft = null },
                    onDismiss = { draft = null },
                )
            }
        }
    }
}

private fun title(tab: Tab, s: Strings) = when (tab) {
    Tab.HOME -> s.home
    Tab.HISTORY -> s.history
    Tab.BUDGETS -> s.budgets
    Tab.SETTINGS -> s.settings
}
