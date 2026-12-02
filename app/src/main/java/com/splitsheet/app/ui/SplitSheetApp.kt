package com.splitsheet.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.LedgerViewTab
import com.splitsheet.app.ui.components.BentoHeader
import com.splitsheet.app.ui.components.CategoryPickerSheet
import com.splitsheet.app.ui.components.FloatingBulkActionBar
import com.splitsheet.app.ui.components.LedgerSwitcherBar
import com.splitsheet.app.ui.components.MemberAvatar
import com.splitsheet.app.ui.components.NotionExpenseTable
import com.splitsheet.app.ui.components.PayerPickerSheet
import com.splitsheet.app.ui.components.QuickAddBar
import com.splitsheet.app.ui.components.RecurringGeneratorDialog
import com.splitsheet.app.ui.components.SplitRulePickerSheet
import com.splitsheet.app.ui.components.StatusPickerSheet
import com.splitsheet.app.ui.components.ViewTabsBar
import com.splitsheet.app.ui.sheets.ExpenseInspectorSheet
import com.splitsheet.app.ui.sheets.SettleUpSheet
import com.splitsheet.app.ui.sheets.SettingsAndBackupSheet
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.TabularAmountStyle

private enum class InlinePickerKind { STATUS, CATEGORY, PAYER, SPLIT }

@Composable
fun SplitSheetApp(viewModel: SplitSheetViewModel) {
    val state by viewModel.uiState.collectAsState()
    val colors = LocalSplitSheetColors.current
    val snackbar = remember { SnackbarHostState() }
    val currency = state.activeLedger?.currency ?: CurrencyCode.INR
    val membersById = remember(state.members) { state.members.associateBy { it.id } }

    var activePicker by remember { mutableStateOf<Pair<Expense, InlinePickerKind>?>(null) }
    var showNewLedgerDialog by remember { mutableStateOf(false) }
    var newLedgerName by remember { mutableStateOf("") }

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage ?: return@LaunchedEffect
        val res = snackbar.showSnackbar(
            message = msg,
            actionLabel = if (state.canUndo) "Undo" else null,
            duration = SnackbarDuration.Short
        )
        if (res == SnackbarResult.ActionPerformed) viewModel.undoLastAction()
        viewModel.consumeSnackbar()
    }

    Scaffold(
        containerColor = colors.canvas,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding).statusBarsPadding()) {
            Column(modifier = Modifier.fillMaxSize().background(colors.canvas)) {
                LedgerSwitcherBar(
                    ledgers = state.ledgers,
                    activeLedger = state.activeLedger,
                    canUndo = state.canUndo,
                    onSelectLedger = viewModel::selectLedger,
                    onNewLedger = { showNewLedgerDialog = true },
                    onUndo = viewModel::undoLastAction,
                    onOpenRecurring = { viewModel.setShowRecurringDialog(true) },
                    onOpenSettings = { viewModel.setShowSettingsSheet(true) }
                )

                BentoHeader(
                    currency = currency,
                    currentUserId = state.currentUserId,
                    members = state.members,
                    balances = state.balances,
                    transfers = state.transfers,
                    monthlySummary = state.monthlySummary,
                    onSettleUpClick = { viewModel.setShowSettleSheet(true) },
                    onFilterPending = { viewModel.setActiveTab(LedgerViewTab.UNSETTLED) },
                    onFilterFlagged = { viewModel.setActiveTab(LedgerViewTab.FLAGGED) }
                )

                QuickAddBar(
                    members = state.members,
                    currency = currency,
                    onSubmit = viewModel::quickAddExpense
                )

                ViewTabsBar(
                    activeTab = state.activeTab,
                    searchQuery = state.searchQuery,
                    hiddenColumns = state.hiddenColumns,
                    onSelectTab = viewModel::setActiveTab,
                    onSearchQueryChange = viewModel::setSearchQuery,
                    onToggleColumn = viewModel::toggleColumn
                )

                when (state.activeTab) {
                    LedgerViewTab.BY_PERSON -> {
                        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(state.members, key = { it.id }) { m ->
                                val net = state.balances[m.id] ?: 0L
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surface,
                                    border = BorderStroke(1.dp, colors.hairline),
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).clickable {
                                        viewModel.setFilterPerson(if (state.filterPersonId == m.id) null else m.id)
                                        viewModel.setActiveTab(LedgerViewTab.ALL)
                                    }
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        MemberAvatar(m, size = 34.dp)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(if (m.isCurrentUser) "${m.name} (You)" else m.name, style = MaterialTheme.typography.titleSmall, color = colors.ink)
                                            if (m.upiId.isNotBlank()) Text(m.upiId, style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                                        }
                                        val col = when {
                                            net > 0L -> colors.positive
                                            net < 0L -> colors.negative
                                            else -> colors.secondary
                                        }
                                        val prefix = if (net > 0L) "+" else ""
                                        Text("$prefix${currency.formatMinor(net)}", style = TabularAmountStyle.copy(fontWeight = FontWeight.SemiBold), color = col)
                                    }
                                }
                            }
                        }
                    }

                    LedgerViewTab.SETTLEMENTS -> {
                        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (state.settlements.isEmpty()) {
                                item {
                                    Text("No recorded settlements yet.", style = MaterialTheme.typography.bodyMedium, color = colors.secondary, modifier = Modifier.padding(vertical = 24.dp))
                                }
                            } else {
                                items(state.settlements, key = { it.id }) { s ->
                                    Surface(shape = RoundedCornerShape(14.dp), color = colors.surface, border = BorderStroke(1.dp, colors.hairline), modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text("${membersById[s.fromMemberId]?.name ?: "?"} → ${membersById[s.toMemberId]?.name ?: "?"}", style = MaterialTheme.typography.titleSmall, color = colors.ink)
                                                if (s.note.isNotBlank()) Text(s.note, style = MaterialTheme.typography.bodySmall, color = colors.secondary)
                                            }
                                            Text(currency.formatMinor(s.amountMinor), style = TabularAmountStyle.copy(fontWeight = FontWeight.SemiBold), color = colors.positive)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        NotionExpenseTable(
                            expenses = state.filteredExpenses,
                            membersById = membersById,
                            currentUserId = state.currentUserId,
                            currency = currency,
                            selectedIds = state.selectedExpenseIds,
                            hiddenColumns = state.hiddenColumns,
                            onOpenInspector = { viewModel.inspectExpense(it.id) },
                            onToggleSelect = viewModel::toggleSelectExpense,
                            onToggleSelectAll = viewModel::toggleSelectAll,
                            onTogglePin = { viewModel.togglePin(it.id) },
                            onCategoryClick = { activePicker = it to InlinePickerKind.CATEGORY },
                            onPaidByClick = { activePicker = it to InlinePickerKind.PAYER },
                            onSplitClick = { activePicker = it to InlinePickerKind.SPLIT },
                            onStatusClick = { activePicker = it to InlinePickerKind.STATUS },
                            onAddExpense = viewModel::addBlankExpense,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            FloatingBulkActionBar(
                selectedCount = state.selectedExpenseIds.size,
                onMarkSettled = { viewModel.bulkSetStatus(ExpenseStatus.SETTLED) },
                onAssignCategory = viewModel::bulkSetCategory,
                onFlag = { viewModel.bulkSetStatus(ExpenseStatus.FLAGGED) },
                onSettle = { viewModel.setShowSettleSheet(true) },
                onDelete = viewModel::bulkDeleteSelected,
                onClear = viewModel::clearSelection,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    activePicker?.let { (exp, kind) ->
        when (kind) {
            InlinePickerKind.STATUS -> StatusPickerSheet(exp.status, { viewModel.updateExpenseStatus(exp.id, it) }) { activePicker = null }
            InlinePickerKind.CATEGORY -> CategoryPickerSheet(exp.category, { viewModel.updateExpenseCategory(exp.id, it) }) { activePicker = null }
            InlinePickerKind.PAYER -> PayerPickerSheet(state.members, exp.paidByMemberId, { viewModel.updateExpensePayer(exp.id, it) }) { activePicker = null }
            InlinePickerKind.SPLIT -> SplitRulePickerSheet(exp.amountMinor, currency, state.members, exp.paidByMemberId, exp.splitType, exp.allocations, { t, a -> viewModel.updateExpenseSplit(exp.id, t, a) }) { activePicker = null }
        }
    }

    state.inspectedExpense?.let { exp ->
        ExpenseInspectorSheet(
            expense = exp,
            members = state.members,
            currency = currency,
            onSave = viewModel::upsertExpense,
            onDelete = viewModel::deleteExpense,
            onDismiss = { viewModel.inspectExpense(null) }
        )
    }

    if (state.showSettleSheet) {
        SettleUpSheet(
            ledgerName = state.activeLedger?.name ?: "SplitSheet",
            currency = currency,
            members = state.members,
            expenses = state.expenses,
            settlements = state.settlements,
            selectedExpenseIds = state.selectedExpenseIds,
            onRecordSettlement = viewModel::recordSettlement,
            onDeleteSettlement = viewModel::deleteSettlement,
            onMessage = viewModel::notify,
            onDismiss = { viewModel.setShowSettleSheet(false) }
        )
    }

    if (state.showSettingsSheet) {
        SettingsAndBackupSheet(
            themeMode = state.themeMode,
            currency = currency,
            ledgerName = state.activeLedger?.name ?: "SplitSheet",
            members = state.members,
            onThemeModeChange = viewModel::setThemeMode,
            onCurrencyChange = viewModel::updateLedgerCurrency,
            onAddMember = { n, u -> viewModel.addMember(n, u) },
            onRemoveMember = viewModel::removeMember,
            onExportJson = viewModel::exportJson,
            onExportCsv = viewModel::exportCsv,
            onExportMarkdown = viewModel::exportNotionMarkdown,
            onImportJson = viewModel::importJsonBackup,
            onClearSampleData = viewModel::clearAllSampleData,
            onMessage = viewModel::notify,
            onDismiss = { viewModel.setShowSettingsSheet(false) }
        )
    }

    if (state.showRecurringDialog) {
        RecurringGeneratorDialog(
            expenses = state.expenses,
            members = state.members,
            currency = currency,
            onGenerate = viewModel::cloneRecurringExpenses,
            onDismiss = { viewModel.setShowRecurringDialog(false) }
        )
    }

    if (showNewLedgerDialog) {
        AlertDialog(
            onDismissRequest = { showNewLedgerDialog = false },
            title = { Text("New ledger") },
            text = {
                OutlinedTextField(value = newLedgerName, onValueChange = { newLedgerName = it }, label = { Text("Name (e.g., Goa Trip)") }, singleLine = true)
            },
            confirmButton = {
                Button(enabled = newLedgerName.isNotBlank(), onClick = {
                    viewModel.createLedger(newLedgerName)
                    newLedgerName = ""
                    showNewLedgerDialog = false
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showNewLedgerDialog = false }) { Text("Cancel") } }
        )
    }
}
