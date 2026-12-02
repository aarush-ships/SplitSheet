package com.splitsheet.app.ui

import com.splitsheet.app.engine.MonthlySummary
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.Ledger
import com.splitsheet.app.model.LedgerViewTab
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.Settlement
import com.splitsheet.app.model.ThemeMode
import com.splitsheet.app.model.TransferSuggestion

data class SplitSheetUiState(
    val ledgers: List<Ledger> = emptyList(),
    val activeLedger: Ledger? = null,
    val members: List<Member> = emptyList(),
    val expenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val settlements: List<Settlement> = emptyList(),
    val balances: Map<String, Long> = emptyMap(),
    val transfers: List<TransferSuggestion> = emptyList(),
    val monthlySummary: MonthlySummary = MonthlySummary(0L, 0L, 0, 0, 0L),
    val activeTab: LedgerViewTab = LedgerViewTab.ALL,
    val searchQuery: String = "",
    val filterPersonId: String? = null,
    val selectedExpenseIds: Set<String> = emptySet(),
    val hiddenColumns: Set<String> = setOf("notes", "paymentMethod", "netImpact"),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val inspectedExpenseId: String? = null,
    val showSettleSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showRecurringDialog: Boolean = false,
    val canUndo: Boolean = false,
    val snackbarMessage: String? = null
) {
    val inspectedExpense: Expense?
        get() = inspectedExpenseId?.let { id -> expenses.firstOrNull { it.id == id } }

    val currentUserId: String
        get() = members.firstOrNull { it.isCurrentUser }?.id ?: members.firstOrNull()?.id.orEmpty()
}

internal data class UiControls(
    val activeTab: LedgerViewTab = LedgerViewTab.ALL,
    val searchQuery: String = "",
    val filterPersonId: String? = null,
    val selectedExpenseIds: Set<String> = emptySet(),
    val inspectedExpenseId: String? = null,
    val showSettleSheet: Boolean = false,
    val showSettingsSheet: Boolean = false,
    val showRecurringDialog: Boolean = false,
    val canUndo: Boolean = false,
    val snackbarMessage: String? = null
)

internal data class UndoSnapshot(
    val ledgerId: String,
    val members: List<Member>,
    val expenses: List<Expense>,
    val settlements: List<Settlement>,
    val label: String
)
