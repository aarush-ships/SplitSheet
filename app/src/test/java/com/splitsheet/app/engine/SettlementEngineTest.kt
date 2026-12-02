package com.splitsheet.app.engine

import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.Settlement
import com.splitsheet.app.model.SplitAllocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettlementEngineTest {
    private val alex = Member("m1", "l1", "Alex", 0, "", true)
    private val riya = Member("m2", "l1", "Riya", 1, "", false)
    private val sam = Member("m3", "l1", "Sam", 2, "", false)

    private fun exp(id: String, amt: Long, paidBy: String, allocs: List<SplitAllocation>, status: ExpenseStatus = ExpenseStatus.PENDING, paidMinor: Long = 0L) =
        Expense(id, "l1", "Exp $id", 20_400L, amt, paidBy, ExpenseCategory.DINING, status, allocations = allocs, paidMinor = paidMinor)

    @Test
    fun excludesWaivedReimbursableAndSettled() {
        val alloc = listOf(SplitAllocation("m1", 1.0, 5_000L), SplitAllocation("m2", 1.0, 5_000L))
        val expenses = listOf(
            exp("e1", 10_000L, "m1", alloc, ExpenseStatus.PENDING),
            exp("e2", 10_000L, "m2", alloc, ExpenseStatus.WAIVED),
            exp("e3", 10_000L, "m2", alloc, ExpenseStatus.REIMBURSABLE),
            exp("e4", 10_000L, "m2", alloc, ExpenseStatus.SETTLED)
        )
        val bal = SettlementEngine.computeNetBalances(listOf(alex, riya), expenses, emptyList())
        assertEquals(5_000L, bal["m1"])
        assertEquals(-5_000L, bal["m2"])
    }

    @Test
    fun simplifiesDebtsMinimallyAndZerosAllBalances() {
        val bal = mapOf("m1" to 12_000L, "m2" to 3_000L, "m3" to -5_000L, "m4" to -7_000L, "m5" to -3_000L)
        val transfers = SettlementEngine.simplifyDebts(bal)
        assertTrue(transfers.size <= 4)
        val rem = bal.toMutableMap()
        transfers.forEach { t ->
            rem[t.fromMemberId] = rem.getValue(t.fromMemberId) + t.amountMinor
            rem[t.toMemberId] = rem.getValue(t.toMemberId) - t.amountMinor
        }
        assertTrue(rem.values.all { it == 0L })
    }

    @Test
    fun appliesSettlementRecordsAndFilterIds() {
        val alloc = listOf(SplitAllocation("m1", 1.0, 5_000L), SplitAllocation("m2", 1.0, 5_000L))
        val e1 = exp("e1", 10_000L, "m1", alloc)
        val s1 = Settlement("s1", "l1", "m2", "m1", 2_000L, 20_401L)
        val bal = SettlementEngine.computeNetBalances(listOf(alex, riya), listOf(e1), listOf(s1))
        assertEquals(3_000L, bal["m1"])
        assertEquals(-3_000L, bal["m2"])
    }
}
