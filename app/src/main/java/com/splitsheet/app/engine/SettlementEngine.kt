package com.splitsheet.app.engine

import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.Settlement
import com.splitsheet.app.model.TransferSuggestion
import java.math.BigInteger
import java.util.PriorityQueue

data class MonthlySummary(
    val totalSharedMinor: Long,
    val userShareMinor: Long,
    val pendingCount: Int,
    val flaggedCount: Int,
    val unsettledTotalMinor: Long
)

object SettlementEngine {
    private val excludedFromBalance = setOf(ExpenseStatus.WAIVED, ExpenseStatus.REIMBURSABLE, ExpenseStatus.SETTLED)
    private val excludedFromShared = setOf(ExpenseStatus.WAIVED, ExpenseStatus.REIMBURSABLE)

    fun computeNetBalances(
        members: List<Member>,
        expenses: List<Expense>,
        settlements: List<Settlement>,
        filterExpenseIds: Set<String>? = null
    ): Map<String, Long> {
        val balances = LinkedHashMap<String, Long>(members.size)
        members.forEach { balances[it.id] = 0L }

        for (exp in expenses) {
            if (filterExpenseIds != null && exp.id !in filterExpenseIds) continue
            val (effectivePaid, effectiveAllocs) = effectiveExpenseSplit(exp) ?: continue
            balances[exp.paidByMemberId] = (balances[exp.paidByMemberId] ?: 0L) + effectivePaid
            for ((memberId, shareMinor) in effectiveAllocs) {
                balances[memberId] = (balances[memberId] ?: 0L) - shareMinor
            }
        }

        if (filterExpenseIds == null) {
            for (s in settlements) {
                if (s.amountMinor <= 0L) continue
                balances[s.fromMemberId] = (balances[s.fromMemberId] ?: 0L) + s.amountMinor
                balances[s.toMemberId] = (balances[s.toMemberId] ?: 0L) - s.amountMinor
            }
        }
        return balances
    }

    fun simplifyDebts(balances: Map<String, Long>): List<TransferSuggestion> {
        val cmp = compareByDescending<Pair<String, Long>> { it.second }.thenBy { it.first }
        val creditors = PriorityQueue(cmp)
        val debtors = PriorityQueue(cmp)

        for ((id, net) in balances) {
            when {
                net > 0L -> creditors.add(id to net)
                net < 0L -> debtors.add(id to -net)
            }
        }

        val transfers = mutableListOf<TransferSuggestion>()
        while (creditors.isNotEmpty() && debtors.isNotEmpty()) {
            val (credId, credit) = creditors.poll()!!
            val (debtId, debt) = debtors.poll()!!
            val amt = minOf(credit, debt)
            transfers.add(TransferSuggestion(fromMemberId = debtId, toMemberId = credId, amountMinor = amt))
            if (credit > amt) creditors.add(credId to (credit - amt))
            if (debt > amt) debtors.add(debtId to (debt - amt))
        }
        return transfers
    }

    fun computeExpenseImpactForMember(expense: Expense, memberId: String): Long {
        val (effectivePaid, effectiveAllocs) = effectiveExpenseSplit(expense) ?: return 0L
        val paid = if (expense.paidByMemberId == memberId) effectivePaid else 0L
        val share = effectiveAllocs[memberId] ?: 0L
        return paid - share
    }

    fun computeMonthlySummary(
        expenses: List<Expense>,
        yearMonthStartEpochDay: Long,
        yearMonthEndEpochDay: Long,
        currentUserId: String
    ): MonthlySummary {
        var totalShared = 0L
        var userShare = 0L
        var pending = 0
        var flagged = 0
        var unsettled = 0L

        for (exp in expenses) {
            if (exp.dateEpochDay !in yearMonthStartEpochDay..yearMonthEndEpochDay) continue
            if (exp.status !in excludedFromShared) {
                totalShared += exp.amountMinor
                userShare += exp.allocations.firstOrNull { it.memberId == currentUserId }?.computedMinor ?: 0L
            }
            when (exp.status) {
                ExpenseStatus.PENDING -> { pending++; unsettled += exp.amountMinor }
                ExpenseStatus.FLAGGED -> { flagged++; unsettled += exp.amountMinor }
                ExpenseStatus.PARTIAL -> unsettled += (exp.amountMinor - exp.paidMinor).coerceAtLeast(0L)
                ExpenseStatus.SETTLED, ExpenseStatus.WAIVED, ExpenseStatus.REIMBURSABLE -> Unit
            }
        }
        return MonthlySummary(totalShared, userShare, pending, flagged, unsettled)
    }

    private fun effectiveExpenseSplit(expense: Expense): Pair<Long, Map<String, Long>>? {
        if (expense.status in excludedFromBalance || expense.allocations.isEmpty()) return null
        val allocMap = expense.allocations.associate { it.memberId to it.computedMinor }

        if (expense.status == ExpenseStatus.PARTIAL) {
            val remaining = (expense.amountMinor - expense.paidMinor).coerceAtLeast(0L)
            if (remaining == 0L) return null
            val unsettledMap = expense.allocations.filter { !it.isSettled }.associate { it.memberId to it.computedMinor }
            val source = unsettledMap.ifEmpty { allocMap }
            val scaled = scaleAllocations(source, remaining)
            return if (scaled.isEmpty()) null else remaining to scaled
        }
        if (expense.amountMinor <= 0L) return null
        return expense.amountMinor to allocMap
    }

    private fun scaleAllocations(allocs: Map<String, Long>, targetMinor: Long): Map<String, Long> {
        val positive = allocs.filterValues { it > 0L }
        val total = positive.values.sum()
        if (targetMinor <= 0L || total <= 0L) return emptyMap()
        if (total == targetMinor) return positive

        val targetBig = BigInteger.valueOf(targetMinor)
        val totalBig = BigInteger.valueOf(total)
        data class Part(val id: String, var amt: Long, val rem: BigInteger)

        val parts = positive.entries.map { (id, share) ->
            val (q, r) = targetBig.multiply(BigInteger.valueOf(share)).divideAndRemainder(totalBig)
            Part(id, q.toLong(), r)
        }
        val leftover = (targetMinor - parts.sumOf { it.amt }).toInt()
        if (leftover > 0) {
            parts.sortedWith(compareByDescending<Part> { it.rem }.thenBy { it.id })
                .take(leftover)
                .forEach { it.amt += 1L }
        }
        return LinkedHashMap<String, Long>(parts.size).apply { parts.forEach { put(it.id, it.amt) } }
    }
}
