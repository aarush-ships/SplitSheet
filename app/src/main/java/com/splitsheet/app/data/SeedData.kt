package com.splitsheet.app.data

import androidx.room.withTransaction
import com.splitsheet.app.model.AuditEntry
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.RecurrenceRule
import com.splitsheet.app.model.SplitAllocation
import com.splitsheet.app.model.SplitType
import com.splitsheet.app.model.SubItem
import java.time.LocalDate
import kotlinx.coroutines.flow.first

object SeedData {
    const val DEMO_LEDGER_ID = "ledger_apt_4b"
    const val YOU_ID = "mem_you"
    const val RIYA_ID = "mem_riya"
    const val SAM_ID = "mem_sam"

    suspend fun seedIfEmpty(db: SplitSheetDatabase, prefs: PrefsStore): String? {
        if (prefs.hasSeeded.first() || db.ledgerDao().count() > 0) {
            return prefs.activeLedgerId.first()
        }
        val now = System.currentTimeMillis()
        val today = LocalDate.now().toEpochDay()

        val ledger = LedgerEntity(
            id = DEMO_LEDGER_ID,
            name = "Apartment 4B",
            currency = CurrencyCode.INR,
            description = "Monthly rent, utilities, and shared house runs",
            createdAtMs = now - 14L * 86_400_000L,
            updatedAtMs = now
        )

        val members = listOf(
            MemberEntity(YOU_ID, DEMO_LEDGER_ID, "You", 0, "you@okaxis", isCurrentUser = true),
            MemberEntity(RIYA_ID, DEMO_LEDGER_ID, "Riya", 1, "riya.sharma@okhdfcbank", isCurrentUser = false),
            MemberEntity(SAM_ID, DEMO_LEDGER_ID, "Sam", 2, "sam.verma@ybl", isCurrentUser = false)
        )

        val expenses = listOf(
            ExpenseEntity(
                id = "exp_rent", ledgerId = DEMO_LEDGER_ID, title = "Monthly Rent",
                dateEpochDay = today - 10, amountMinor = 3_600_000L, paidByMemberId = YOU_ID,
                category = ExpenseCategory.RENT, status = ExpenseStatus.SETTLED, splitType = SplitType.EQUAL,
                allocations = listOf(
                    SplitAllocation(YOU_ID, 1.0, 1_200_000L, true),
                    SplitAllocation(RIYA_ID, 1.0, 1_200_000L, true),
                    SplitAllocation(SAM_ID, 1.0, 1_200_000L, true)
                ),
                subItems = emptyList(), isPinned = true, recurrence = RecurrenceRule.MONTHLY,
                notes = "Paid landlord via NEFT", paymentMethod = "NEFT", paidMinor = 3_600_000L,
                auditLog = listOf(AuditEntry(now - 9L * 86_400_000L, "Marked Settled")), updatedAtMs = now
            ),
            ExpenseEntity(
                id = "exp_elec", ledgerId = DEMO_LEDGER_ID, title = "Electricity Bill",
                dateEpochDay = today - 7, amountMinor = 246_000L, paidByMemberId = RIYA_ID,
                category = ExpenseCategory.UTILITIES, status = ExpenseStatus.PENDING, splitType = SplitType.EQUAL,
                allocations = listOf(
                    SplitAllocation(YOU_ID, 1.0, 82_000L, false),
                    SplitAllocation(RIYA_ID, 1.0, 82_000L, true),
                    SplitAllocation(SAM_ID, 1.0, 82_000L, false)
                ),
                subItems = emptyList(), recurrence = RecurrenceRule.MONTHLY,
                notes = "November meter cycle", paymentMethod = "UPI",
                auditLog = listOf(AuditEntry(now - 7L * 86_400_000L, "Added by Riya")), updatedAtMs = now
            ),
            ExpenseEntity(
                id = "exp_wifi", ledgerId = DEMO_LEDGER_ID, title = "ACT Fibernet 300Mbps",
                dateEpochDay = today - 6, amountMinor = 117_900L, paidByMemberId = YOU_ID,
                category = ExpenseCategory.SUBSCRIPTIONS, status = ExpenseStatus.PARTIAL, splitType = SplitType.EQUAL,
                allocations = listOf(
                    SplitAllocation(YOU_ID, 1.0, 39_300L, true),
                    SplitAllocation(RIYA_ID, 1.0, 39_300L, false),
                    SplitAllocation(SAM_ID, 1.0, 39_300L, true)
                ),
                subItems = emptyList(), recurrence = RecurrenceRule.MONTHLY,
                notes = "Sam transferred his share; Riya pending", paymentMethod = "UPI", paidMinor = 78_600L,
                auditLog = listOf(AuditEntry(now - 5L * 86_400_000L, "Sam settled ₹393.00")), updatedAtMs = now
            ),
            ExpenseEntity(
                id = "exp_groceries", ledgerId = DEMO_LEDGER_ID, title = "Zepto Weekly Groceries",
                dateEpochDay = today - 4, amountMinor = 184_500L, paidByMemberId = RIYA_ID,
                category = ExpenseCategory.GROCERIES, status = ExpenseStatus.PENDING, splitType = SplitType.EXACT,
                allocations = listOf(
                    SplitAllocation(YOU_ID, 1.0, 60_000L, false),
                    SplitAllocation(RIYA_ID, 1.0, 64_500L, true),
                    SplitAllocation(SAM_ID, 1.0, 60_000L, false)
                ),
                subItems = listOf(
                    SubItem("sub_1", "Veggies & dal", 72_000L, listOf(YOU_ID, RIYA_ID, SAM_ID)),
                    SubItem("sub_2", "Milk, curd & bread", 45_000L, listOf(YOU_ID, RIYA_ID, SAM_ID)),
                    SubItem("sub_3", "Cold brew & snacks", 42_000L, listOf(YOU_ID, SAM_ID)),
                    SubItem("sub_4", "Almond milk", 25_500L, listOf(RIYA_ID))
                ),
                notes = "Itemized by receipt lines", paymentMethod = "Card",
                auditLog = listOf(AuditEntry(now - 4L * 86_400_000L, "Added 4 itemized lines")), updatedAtMs = now
            ),
            ExpenseEntity(
                id = "exp_pizza", ledgerId = DEMO_LEDGER_ID, title = "Friday Pizza Night",
                dateEpochDay = today - 3, amountMinor = 135_000L, paidByMemberId = SAM_ID,
                category = ExpenseCategory.DINING, status = ExpenseStatus.PENDING, splitType = SplitType.SHARES,
                allocations = listOf(
                    SplitAllocation(YOU_ID, 2.0, 60_000L, false),
                    SplitAllocation(RIYA_ID, 1.0, 30_000L, false),
                    SplitAllocation(SAM_ID, 1.5, 45_000L, true)
                ),
                subItems = emptyList(), notes = "2 : 1 : 1.5 slice split", paymentMethod = "UPI",
                auditLog = listOf(AuditEntry(now - 3L * 86_400_000L, "Added by Sam")), updatedAtMs = now
            ),
            ExpenseEntity(
                id = "exp_plumber", ledgerId = DEMO_LEDGER_ID, title = "Kitchen Sink Plumber",
                dateEpochDay = today - 2, amountMinor = 95_000L, paidByMemberId = SAM_ID,
                category = ExpenseCategory.HOME, status = ExpenseStatus.FLAGGED, splitType = SplitType.EQUAL,
                allocations = listOf(
                    SplitAllocation(YOU_ID, 1.0, 31_667L, false),
                    SplitAllocation(RIYA_ID, 1.0, 31_667L, false),
                    SplitAllocation(SAM_ID, 1.0, 31_666L, true)
                ),
                subItems = emptyList(), notes = "Check if landlord should cover valve replacement", paymentMethod = "Cash",
                auditLog = listOf(AuditEntry(now - 2L * 86_400_000L, "Flagged for landlord review")), updatedAtMs = now
            ),
            ExpenseEntity(
                id = "exp_cab_iou", ledgerId = DEMO_LEDGER_ID, title = "Airport Cab Cash",
                dateEpochDay = today - 1, amountMinor = 42_000L, paidByMemberId = YOU_ID,
                category = ExpenseCategory.TRAVEL, status = ExpenseStatus.PENDING, splitType = SplitType.IOU,
                allocations = listOf(
                    SplitAllocation(YOU_ID, 0.0, 0L, true),
                    SplitAllocation(RIYA_ID, 0.0, 0L, true),
                    SplitAllocation(SAM_ID, 1.0, 42_000L, false)
                ),
                subItems = emptyList(), notes = "Spotted Sam cash at the gate", paymentMethod = "Cash",
                auditLog = listOf(AuditEntry(now - 86_400_000L, "Logged 100% IOU for Sam")), updatedAtMs = now
            ),
            ExpenseEntity(
                id = "exp_router", ledgerId = DEMO_LEDGER_ID, title = "TP-Link Dual-Band Router",
                dateEpochDay = today, amountMinor = 289_900L, paidByMemberId = YOU_ID,
                category = ExpenseCategory.HOME, status = ExpenseStatus.REIMBURSABLE, splitType = SplitType.EQUAL,
                allocations = listOf(
                    SplitAllocation(YOU_ID, 1.0, 96_634L, true),
                    SplitAllocation(RIYA_ID, 1.0, 96_633L, false),
                    SplitAllocation(SAM_ID, 1.0, 96_633L, false)
                ),
                subItems = emptyList(), notes = "Invoice sent to owner; deduct from next rent", paymentMethod = "Card",
                auditLog = listOf(AuditEntry(now, "Marked Reimbursable")), updatedAtMs = now
            )
        )

        val settlement = SettlementEntity(
            id = "settle_1",
            ledgerId = DEMO_LEDGER_ID,
            fromMemberId = SAM_ID,
            toMemberId = YOU_ID,
            amountMinor = 39_300L,
            dateEpochDay = today - 5,
            linkedExpenseIds = listOf("exp_wifi"),
            note = "ACT Fibernet share via UPI"
        )

        db.withTransaction {
            db.ledgerDao().upsert(ledger)
            db.memberDao().upsertAll(members)
            db.expenseDao().upsertAll(expenses)
            db.settlementDao().upsert(settlement)
        }
        prefs.setActiveLedgerId(DEMO_LEDGER_ID)
        prefs.markSeeded()
        return DEMO_LEDGER_ID
    }
}
