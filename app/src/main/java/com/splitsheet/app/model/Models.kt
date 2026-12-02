package com.splitsheet.app.model

import kotlin.math.abs
import kotlinx.serialization.Serializable

@Serializable
enum class CurrencyCode(val symbol: String, val displayName: String) {
    INR("₹", "Indian Rupee"),
    USD("$", "US Dollar"),
    EUR("€", "Euro"),
    GBP("£", "British Pound");

    fun formatMinor(amountMinor: Long): String {
        val sign = if (amountMinor < 0L) "-" else ""
        val major = abs(amountMinor / 100L)
        val minor = abs(amountMinor % 100L)
        val grouped = formatGrouped(major, indianGrouping = this == INR)
        return "$sign$symbol$grouped.${minor.toString().padStart(2, '0')}"
    }

    private fun formatGrouped(major: Long, indianGrouping: Boolean): String {
        val digits = major.toString()
        if (digits.length <= 3) return digits
        val lastThree = digits.takeLast(3)
        val prefix = digits.dropLast(3)
        val step = if (indianGrouping) 2 else 3
        val groupedPrefix = prefix.reversed().chunked(step).joinToString(",").reversed()
        return "$groupedPrefix,$lastThree"
    }
}

@Serializable
enum class ExpenseStatus(val label: String) {
    PENDING("Pending"),
    SETTLED("Settled"),
    PARTIAL("Partial"),
    FLAGGED("Flagged"),
    REIMBURSABLE("Reimbursable"),
    WAIVED("Waived")
}

@Serializable
enum class SplitType(val label: String) {
    EQUAL("50/50"),
    EXACT("Exact"),
    PERCENT("Percent"),
    SHARES("Shares"),
    IOU("100% IOU")
}

@Serializable
enum class ExpenseCategory(val label: String) {
    GROCERIES("Groceries"),
    DINING("Dining"),
    RENT("Rent"),
    TRAVEL("Travel"),
    UTILITIES("Utilities"),
    SUBSCRIPTIONS("Subscriptions"),
    HOME("Home"),
    FUN("Fun")
}

@Serializable
enum class RecurrenceRule(val label: String) {
    NONE("None"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

enum class LedgerViewTab(val label: String) {
    ALL("All"),
    UNSETTLED("Unsettled"),
    RECURRING("Recurring"),
    FLAGGED("Flagged"),
    BY_PERSON("By Person"),
    SETTLEMENTS("Settlements")
}

@Serializable
enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

@Serializable
data class Ledger(
    val id: String,
    val name: String,
    val currency: CurrencyCode = CurrencyCode.INR,
    val description: String = "",
    val createdAtMs: Long = 0L,
    val updatedAtMs: Long = 0L,
    val isArchived: Boolean = false
)

@Serializable
data class Member(
    val id: String,
    val ledgerId: String,
    val name: String,
    val avatarColorIndex: Int = 0,
    val upiId: String = "",
    val isCurrentUser: Boolean = false
)

@Serializable
data class SplitAllocation(
    val memberId: String,
    val shareValue: Double = 1.0,
    val computedMinor: Long = 0L,
    val isSettled: Boolean = false
)

@Serializable
data class SubItem(
    val id: String,
    val label: String,
    val amountMinor: Long,
    val memberIds: List<String> = emptyList()
)

@Serializable
data class AuditEntry(
    val timestampEpochMs: Long,
    val message: String
)

@Serializable
data class Expense(
    val id: String,
    val ledgerId: String,
    val title: String,
    val dateEpochDay: Long,
    val amountMinor: Long,
    val paidByMemberId: String,
    val category: ExpenseCategory = ExpenseCategory.GROCERIES,
    val status: ExpenseStatus = ExpenseStatus.PENDING,
    val splitType: SplitType = SplitType.EQUAL,
    val allocations: List<SplitAllocation> = emptyList(),
    val subItems: List<SubItem> = emptyList(),
    val taxMinor: Long = 0L,
    val tipMinor: Long = 0L,
    val isPinned: Boolean = false,
    val recurrence: RecurrenceRule = RecurrenceRule.NONE,
    val receiptPath: String? = null,
    val notes: String = "",
    val paymentMethod: String = "",
    val paidMinor: Long = 0L,
    val auditLog: List<AuditEntry> = emptyList(),
    val updatedAtMs: Long = 0L
)

@Serializable
data class Settlement(
    val id: String,
    val ledgerId: String,
    val fromMemberId: String,
    val toMemberId: String,
    val amountMinor: Long,
    val dateEpochDay: Long,
    val linkedExpenseIds: List<String> = emptyList(),
    val note: String = ""
)

@Serializable
data class TransferSuggestion(
    val fromMemberId: String,
    val toMemberId: String,
    val amountMinor: Long
)
