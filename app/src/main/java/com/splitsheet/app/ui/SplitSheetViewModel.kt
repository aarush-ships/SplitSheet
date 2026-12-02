package com.splitsheet.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.splitsheet.app.data.PrefsStore
import com.splitsheet.app.data.SeedData
import com.splitsheet.app.data.SplitSheetDatabase
import com.splitsheet.app.data.toDomain
import com.splitsheet.app.data.toEntity
import com.splitsheet.app.engine.ExportEngine
import com.splitsheet.app.engine.QuickParseEngine
import com.splitsheet.app.engine.SettlementEngine
import com.splitsheet.app.engine.SplitEngine
import com.splitsheet.app.model.AuditEntry
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Ledger
import com.splitsheet.app.model.LedgerViewTab
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.RecurrenceRule
import com.splitsheet.app.model.Settlement
import com.splitsheet.app.model.SplitAllocation
import com.splitsheet.app.model.SplitType
import com.splitsheet.app.model.ThemeMode
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class SplitSheetViewModel(
    private val db: SplitSheetDatabase,
    private val prefs: PrefsStore
) : ViewModel() {

    private data class LedgerBundle(
        val members: List<Member> = emptyList(),
        val expenses: List<Expense> = emptyList(),
        val settlements: List<Settlement> = emptyList()
    )

    private val controls = MutableStateFlow(UiControls())
    private val undoStack = ArrayDeque<UndoSnapshot>(25)

    private val ledgersFlow: Flow<List<Ledger>> =
        db.ledgerDao().observeAll().map { rows -> rows.map { it.toDomain() } }

    private val activeLedgerFlow: Flow<Ledger?> = combine(ledgersFlow, prefs.activeLedgerId) { list, id ->
        list.firstOrNull { it.id == id } ?: list.firstOrNull()
    }

    private val bundleFlow: Flow<LedgerBundle> = activeLedgerFlow.flatMapLatest { ledger ->
        if (ledger == null) flowOf(LedgerBundle())
        else combine(
            db.memberDao().observeByLedger(ledger.id).map { it.map { e -> e.toDomain() } },
            db.expenseDao().observeByLedger(ledger.id).map { it.map { e -> e.toDomain() } },
            db.settlementDao().observeByLedger(ledger.id).map { it.map { e -> e.toDomain() } }
        ) { members, expenses, settlements -> LedgerBundle(members, expenses, settlements) }
    }

    val uiState: StateFlow<SplitSheetUiState> = combine(
        ledgersFlow,
        activeLedgerFlow,
        bundleFlow,
        combine(prefs.themeMode, prefs.hiddenColumns) { t, c -> t to c },
        controls
    ) { ledgers, activeLedger, data, (theme, hiddenCols), ui ->
        val filtered = filterExpenses(data.expenses, data.members, ui.activeTab, ui.searchQuery, ui.filterPersonId)
        val balances = SettlementEngine.computeNetBalances(data.members, data.expenses, data.settlements)
        val transfers = SettlementEngine.simplifyDebts(balances)
        val now = LocalDate.now()
        val monthStart = now.withDayOfMonth(1).toEpochDay()
        val monthEnd = now.withDayOfMonth(now.lengthOfMonth()).toEpochDay()
        val currentUid = data.members.firstOrNull { it.isCurrentUser }?.id ?: data.members.firstOrNull()?.id.orEmpty()
        val summary = SettlementEngine.computeMonthlySummary(data.expenses, monthStart, monthEnd, currentUid)
        val validIds = data.expenses.map { it.id }.toSet()

        SplitSheetUiState(
            ledgers = ledgers,
            activeLedger = activeLedger,
            members = data.members,
            expenses = data.expenses,
            filteredExpenses = filtered,
            settlements = data.settlements,
            balances = balances,
            transfers = transfers,
            monthlySummary = summary,
            activeTab = ui.activeTab,
            searchQuery = ui.searchQuery,
            filterPersonId = ui.filterPersonId,
            selectedExpenseIds = ui.selectedExpenseIds.intersect(validIds),
            hiddenColumns = hiddenCols,
            themeMode = theme,
            inspectedExpenseId = ui.inspectedExpenseId?.takeIf { it in validIds },
            showSettleSheet = ui.showSettleSheet,
            showSettingsSheet = ui.showSettingsSheet,
            showRecurringDialog = ui.showRecurringDialog,
            canUndo = ui.canUndo,
            snackbarMessage = ui.snackbarMessage
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SplitSheetUiState())

    init {
        viewModelScope.launch { SeedData.seedIfEmpty(db, prefs) }
    }

    fun selectLedger(ledgerId: String) = viewModelScope.launch {
        prefs.setActiveLedgerId(ledgerId)
        controls.update { it.copy(selectedExpenseIds = emptySet(), inspectedExpenseId = null, filterPersonId = null, searchQuery = "") }
    }

    fun createLedger(name: String, currency: CurrencyCode = CurrencyCode.INR) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val id = UUID.randomUUID().toString()
            db.withTransaction {
                db.ledgerDao().upsert(Ledger(id, clean, currency, "", now, now).toEntity())
                db.memberDao().upsert(Member(UUID.randomUUID().toString(), id, "You", 0, "", true).toEntity())
            }
            prefs.setActiveLedgerId(id)
            notify("Created \"$clean\"")
        }
    }

    fun updateLedgerCurrency(currency: CurrencyCode) {
        val ledger = uiState.value.activeLedger ?: return
        viewModelScope.launch {
            db.ledgerDao().upsert(ledger.copy(currency = currency, updatedAtMs = System.currentTimeMillis()).toEntity())
        }
    }

    fun addMember(name: String, upiId: String = "", colorIdx: Int = uiState.value.members.size) {
        val ledgerId = uiState.value.activeLedger?.id ?: return
        val clean = name.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            pushUndo("add member")
            db.memberDao().upsert(Member(UUID.randomUUID().toString(), ledgerId, clean, colorIdx, upiId.trim(), false).toEntity())
            notify("Added $clean")
        }
    }

    fun updateMember(member: Member) = viewModelScope.launch {
        pushUndo("update member")
        db.memberDao().upsert(member.toEntity())
    }

    fun removeMember(memberId: String) = viewModelScope.launch {
        pushUndo("remove member")
        db.memberDao().deleteById(memberId)
        if (controls.value.filterPersonId == memberId) controls.update { it.copy(filterPersonId = null) }
    }

    fun quickAddExpense(input: String) {
        val state = uiState.value
        val ledgerId = state.activeLedger?.id ?: return
        val clean = input.trim()
        if (clean.isEmpty() || state.members.isEmpty()) return

        val draft = QuickParseEngine.parse(clean, state.members, state.currentUserId)
        val memberIds = state.members.map { it.id }
        val payerId = draft.paidByMemberId ?: state.currentUserId
        val allocs = SplitEngine.computeSplit(
            amountMinor = draft.amountMinor,
            splitType = draft.splitType,
            memberIds = memberIds,
            weights = draft.shareWeights,
            iouDebtorId = draft.iouDebtorId,
            payerId = payerId
        )
        val now = System.currentTimeMillis()
        val exp = Expense(
            id = UUID.randomUUID().toString(),
            ledgerId = ledgerId,
            title = draft.title,
            dateEpochDay = LocalDate.now().toEpochDay(),
            amountMinor = draft.amountMinor,
            paidByMemberId = payerId,
            category = draft.category,
            status = ExpenseStatus.PENDING,
            splitType = draft.splitType,
            allocations = allocs,
            auditLog = listOf(AuditEntry(now, "Quick-added")),
            updatedAtMs = now
        )
        viewModelScope.launch {
            pushUndo("add expense")
            db.expenseDao().upsert(exp.toEntity())
            notify("Added \"${exp.title}\"")
        }
    }

    fun addBlankExpense() {
        val state = uiState.value
        val ledgerId = state.activeLedger?.id ?: return
        val now = System.currentTimeMillis()
        val id = UUID.randomUUID().toString()
        val allocs = SplitEngine.computeSplit(0L, SplitType.EQUAL, state.members.map { it.id }, payerId = state.currentUserId)
        val exp = Expense(
            id = id,
            ledgerId = ledgerId,
            title = "Untitled Expense",
            dateEpochDay = LocalDate.now().toEpochDay(),
            amountMinor = 0L,
            paidByMemberId = state.currentUserId,
            allocations = allocs,
            auditLog = listOf(AuditEntry(now, "Created")),
            updatedAtMs = now
        )
        viewModelScope.launch {
            pushUndo("new expense")
            db.expenseDao().upsert(exp.toEntity())
            controls.update { it.copy(inspectedExpenseId = id) }
        }
    }

    fun upsertExpense(expense: Expense) = viewModelScope.launch {
        pushUndo("edit expense")
        db.expenseDao().upsert(expense.copy(updatedAtMs = System.currentTimeMillis()).toEntity())
    }

    fun deleteExpense(expenseId: String) = viewModelScope.launch {
        pushUndo("delete expense")
        db.expenseDao().deleteById(expenseId)
        controls.update { it.copy(inspectedExpenseId = it.inspectedExpenseId?.takeUnless { id -> id == expenseId }) }
        notify("Deleted expense")
    }

    fun updateExpenseStatus(id: String, status: ExpenseStatus) = mutateExpense(id, "status") { e, now ->
        e.copy(
            status = status,
            paidMinor = if (status == ExpenseStatus.SETTLED) e.amountMinor else e.paidMinor,
            auditLog = e.auditLog + AuditEntry(now, "Status → ${status.label}"),
            updatedAtMs = now
        )
    }

    fun updateExpenseCategory(id: String, category: ExpenseCategory) = mutateExpense(id, "category") { e, now ->
        e.copy(category = category, auditLog = e.auditLog + AuditEntry(now, "Category → ${category.label}"), updatedAtMs = now)
    }

    fun updateExpensePayer(id: String, payerId: String) = mutateExpense(id, "payer") { e, now ->
        val name = uiState.value.members.firstOrNull { it.id == payerId }?.name ?: payerId
        e.copy(paidByMemberId = payerId, auditLog = e.auditLog + AuditEntry(now, "Paid by → $name"), updatedAtMs = now)
    }

    fun updateExpenseSplit(id: String, splitType: SplitType, allocations: List<SplitAllocation>) = mutateExpense(id, "split") { e, now ->
        e.copy(splitType = splitType, allocations = allocations, auditLog = e.auditLog + AuditEntry(now, "Split → ${splitType.label}"), updatedAtMs = now)
    }

    fun togglePin(id: String) = mutateExpense(id, "pin") { e, now ->
        e.copy(isPinned = !e.isPinned, updatedAtMs = now)
    }

    fun toggleSelectExpense(id: String) = controls.update { c ->
        val next = c.selectedExpenseIds.toMutableSet()
        if (!next.add(id)) next.remove(id)
        c.copy(selectedExpenseIds = next)
    }

    fun toggleSelectAll() = controls.update { c ->
        val visible = uiState.value.filteredExpenses.map { it.id }.toSet()
        val next = if (visible.isNotEmpty() && c.selectedExpenseIds.containsAll(visible)) emptySet() else visible
        c.copy(selectedExpenseIds = next)
    }

    fun clearSelection() = controls.update { it.copy(selectedExpenseIds = emptySet()) }

    fun bulkSetStatus(status: ExpenseStatus) {
        val ids = controls.value.selectedExpenseIds.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            pushUndo("bulk status")
            db.expenseDao().updateStatusBulk(ids, status)
            clearSelection()
            notify("Marked ${ids.size} as ${status.label}")
        }
    }

    fun bulkSetCategory(category: ExpenseCategory) {
        val ids = controls.value.selectedExpenseIds.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            pushUndo("bulk category")
            db.expenseDao().updateCategoryBulk(ids, category)
            clearSelection()
            notify("Updated ${ids.size} rows")
        }
    }

    fun bulkDeleteSelected() {
        val ids = controls.value.selectedExpenseIds.toList()
        if (ids.isEmpty()) return
        viewModelScope.launch {
            pushUndo("delete ${ids.size}")
            db.expenseDao().deleteByIds(ids)
            clearSelection()
            notify("Deleted ${ids.size} expenses")
        }
    }

    fun undoLastAction() {
        val snap = undoStack.removeLastOrNull() ?: return
        viewModelScope.launch {
            db.withTransaction {
                db.memberDao().clearForLedger(snap.ledgerId)
                db.expenseDao().clearForLedger(snap.ledgerId)
                db.settlementDao().clearForLedger(snap.ledgerId)
                if (snap.members.isNotEmpty()) db.memberDao().upsertAll(snap.members.map { it.toEntity() })
                if (snap.expenses.isNotEmpty()) db.expenseDao().upsertAll(snap.expenses.map { it.toEntity() })
                if (snap.settlements.isNotEmpty()) db.settlementDao().upsertAll(snap.settlements.map { it.toEntity() })
            }
            controls.update { it.copy(selectedExpenseIds = emptySet(), canUndo = undoStack.isNotEmpty(), snackbarMessage = "Undid ${snap.label}") }
        }
    }

    fun recordSettlement(fromId: String, toId: String, amountMinor: Long, note: String, linkedIds: List<String> = emptyList()) {
        val ledgerId = uiState.value.activeLedger?.id ?: return
        if (amountMinor <= 0L || fromId == toId) return
        viewModelScope.launch {
            pushUndo("settlement")
            val s = Settlement(UUID.randomUUID().toString(), ledgerId, fromId, toId, amountMinor, LocalDate.now().toEpochDay(), linkedIds, note.trim())
            db.settlementDao().upsert(s.toEntity())
            if (linkedIds.isNotEmpty()) db.expenseDao().updateStatusBulk(linkedIds, ExpenseStatus.SETTLED)
            notify("Settlement recorded")
        }
    }

    fun deleteSettlement(id: String) = viewModelScope.launch {
        pushUndo("delete settlement")
        db.settlementDao().deleteById(id)
        notify("Settlement removed")
    }

    fun cloneRecurringExpenses(clones: List<Expense>) {
        if (clones.isEmpty()) return
        viewModelScope.launch {
            pushUndo("recurring clone")
            db.expenseDao().upsertAll(clones.map { it.toEntity() })
            notify("Generated ${clones.size} recurring bills")
        }
    }

    fun exportJson(): String {
        val s = uiState.value
        val ledger = s.activeLedger ?: return "{}"
        return ExportEngine.toJsonBackup(ledger, s.members, s.expenses, s.settlements)
    }

    fun exportCsv(): String {
        val s = uiState.value
        val cur = s.activeLedger?.currency ?: CurrencyCode.INR
        return ExportEngine.toCsv(s.filteredExpenses, s.members.associateBy { it.id }, cur)
    }

    fun exportNotionMarkdown(): String {
        val s = uiState.value
        val ledger = s.activeLedger ?: return ""
        return ExportEngine.toNotionMarkdown(ledger.name, s.filteredExpenses, s.members.associateBy { it.id }, ledger.currency)
    }

    suspend fun importJsonBackup(json: String): Result<Unit> {
        val parsed = ExportEngine.fromJsonBackup(json)
        val b = parsed.getOrElse { return Result.failure(it) }
        pushUndo("import backup")
        db.withTransaction {
            db.ledgerDao().upsert(b.ledger.toEntity())
            db.memberDao().clearForLedger(b.ledger.id)
            db.expenseDao().clearForLedger(b.ledger.id)
            db.settlementDao().clearForLedger(b.ledger.id)
            db.memberDao().upsertAll(b.members.map { it.toEntity() })
            db.expenseDao().upsertAll(b.expenses.map { it.toEntity() })
            db.settlementDao().upsertAll(b.settlements.map { it.toEntity() })
        }
        prefs.setActiveLedgerId(b.ledger.id)
        return Result.success(Unit)
    }

    fun clearAllSampleData() {
        val ledgerId = uiState.value.activeLedger?.id ?: return
        viewModelScope.launch {
            pushUndo("clear ledger")
            db.withTransaction {
                db.expenseDao().clearForLedger(ledgerId)
                db.settlementDao().clearForLedger(ledgerId)
            }
            controls.update { it.copy(selectedExpenseIds = emptySet(), inspectedExpenseId = null) }
            notify("Cleared expenses and settlements")
        }
    }

    fun setActiveTab(tab: LedgerViewTab) = controls.update { it.copy(activeTab = tab) }
    fun setSearchQuery(q: String) = controls.update { it.copy(searchQuery = q) }
    fun setFilterPerson(id: String?) = controls.update { it.copy(filterPersonId = id) }
    fun inspectExpense(id: String?) = controls.update { it.copy(inspectedExpenseId = id) }
    fun setShowSettleSheet(show: Boolean) = controls.update { it.copy(showSettleSheet = show) }
    fun setShowSettingsSheet(show: Boolean) = controls.update { it.copy(showSettingsSheet = show) }
    fun setShowRecurringDialog(show: Boolean) = controls.update { it.copy(showRecurringDialog = show) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun toggleColumn(key: String) = viewModelScope.launch { prefs.toggleColumn(key) }
    fun notify(msg: String) = controls.update { it.copy(snackbarMessage = msg) }
    fun consumeSnackbar() = controls.update { it.copy(snackbarMessage = null) }

    private fun mutateExpense(id: String, label: String, fn: (Expense, Long) -> Expense) {
        val cur = uiState.value.expenses.firstOrNull { it.id == id } ?: return
        viewModelScope.launch {
            pushUndo(label)
            db.expenseDao().upsert(fn(cur, System.currentTimeMillis()).toEntity())
        }
    }

    private fun pushUndo(label: String) {
        val s = uiState.value
        val ledgerId = s.activeLedger?.id ?: return
        if (undoStack.size >= 25) undoStack.removeFirst()
        undoStack.addLast(UndoSnapshot(ledgerId, s.members, s.expenses, s.settlements, label))
        controls.update { it.copy(canUndo = true) }
    }

    private fun filterExpenses(
        expenses: List<Expense>,
        members: List<Member>,
        tab: LedgerViewTab,
        query: String,
        personId: String?
    ): List<Expense> {
        val q = query.trim().lowercase()
        val memberNames = members.associate { it.id to it.name.lowercase() }
        return expenses.filter { e ->
            val tabOk = when (tab) {
                LedgerViewTab.ALL -> true
                LedgerViewTab.UNSETTLED -> e.status == ExpenseStatus.PENDING || e.status == ExpenseStatus.PARTIAL || e.status == ExpenseStatus.FLAGGED
                LedgerViewTab.RECURRING -> e.recurrence != RecurrenceRule.NONE
                LedgerViewTab.FLAGGED -> e.status == ExpenseStatus.FLAGGED
                LedgerViewTab.BY_PERSON -> personId == null || e.paidByMemberId == personId || e.allocations.any { it.memberId == personId && it.computedMinor > 0L }
                LedgerViewTab.SETTLEMENTS -> true
            }
            val queryOk = q.isEmpty() ||
                e.title.lowercase().contains(q) ||
                e.category.label.lowercase().contains(q) ||
                e.notes.lowercase().contains(q) ||
                (memberNames[e.paidByMemberId]?.contains(q) == true)
            tabOk && queryOk
        }
    }

    companion object {
        fun factory(db: SplitSheetDatabase, prefs: PrefsStore): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T = SplitSheetViewModel(db, prefs) as T
            }
    }
}
