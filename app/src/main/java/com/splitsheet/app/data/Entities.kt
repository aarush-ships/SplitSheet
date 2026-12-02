package com.splitsheet.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.splitsheet.app.model.AuditEntry
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Ledger
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.RecurrenceRule
import com.splitsheet.app.model.Settlement
import com.splitsheet.app.model.SplitAllocation
import com.splitsheet.app.model.SplitType
import com.splitsheet.app.model.SubItem

@Entity(tableName = "ledgers")
data class LedgerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val currency: CurrencyCode,
    val description: String = "",
    val createdAtMs: Long,
    val updatedAtMs: Long,
    val isArchived: Boolean = false
)

@Entity(
    tableName = "members",
    foreignKeys = [ForeignKey(LedgerEntity::class, ["id"], ["ledgerId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("ledgerId")]
)
data class MemberEntity(
    @PrimaryKey val id: String,
    val ledgerId: String,
    val name: String,
    val avatarColorIndex: Int = 0,
    val upiId: String = "",
    val isCurrentUser: Boolean = false
)

@Entity(
    tableName = "expenses",
    foreignKeys = [ForeignKey(LedgerEntity::class, ["id"], ["ledgerId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("ledgerId"), Index("dateEpochDay"), Index("status")]
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val ledgerId: String,
    val title: String,
    val dateEpochDay: Long,
    val amountMinor: Long,
    val paidByMemberId: String,
    val category: ExpenseCategory,
    val status: ExpenseStatus,
    val splitType: SplitType,
    val allocations: List<SplitAllocation>,
    val subItems: List<SubItem>,
    val taxMinor: Long = 0L,
    val tipMinor: Long = 0L,
    val isPinned: Boolean = false,
    val recurrence: RecurrenceRule = RecurrenceRule.NONE,
    val receiptPath: String? = null,
    val notes: String = "",
    val paymentMethod: String = "",
    val paidMinor: Long = 0L,
    val auditLog: List<AuditEntry> = emptyList(),
    val updatedAtMs: Long
)

@Entity(
    tableName = "settlements",
    foreignKeys = [ForeignKey(LedgerEntity::class, ["id"], ["ledgerId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("ledgerId"), Index("dateEpochDay")]
)
data class SettlementEntity(
    @PrimaryKey val id: String,
    val ledgerId: String,
    val fromMemberId: String,
    val toMemberId: String,
    val amountMinor: Long,
    val dateEpochDay: Long,
    val linkedExpenseIds: List<String> = emptyList(),
    val note: String = ""
)

fun LedgerEntity.toDomain() = Ledger(id, name, currency, description, createdAtMs, updatedAtMs, isArchived)
fun Ledger.toEntity() = LedgerEntity(id, name, currency, description, createdAtMs, updatedAtMs, isArchived)

fun MemberEntity.toDomain() = Member(id, ledgerId, name, avatarColorIndex, upiId, isCurrentUser)
fun Member.toEntity() = MemberEntity(id, ledgerId, name, avatarColorIndex, upiId, isCurrentUser)

fun ExpenseEntity.toDomain() = Expense(
    id, ledgerId, title, dateEpochDay, amountMinor, paidByMemberId, category, status,
    splitType, allocations, subItems, taxMinor, tipMinor, isPinned, recurrence,
    receiptPath, notes, paymentMethod, paidMinor, auditLog, updatedAtMs
)

fun Expense.toEntity() = ExpenseEntity(
    id, ledgerId, title, dateEpochDay, amountMinor, paidByMemberId, category, status,
    splitType, allocations, subItems, taxMinor, tipMinor, isPinned, recurrence,
    receiptPath, notes, paymentMethod, paidMinor, auditLog, updatedAtMs
)

fun SettlementEntity.toDomain() = Settlement(id, ledgerId, fromMemberId, toMemberId, amountMinor, dateEpochDay, linkedExpenseIds, note)
fun Settlement.toEntity() = SettlementEntity(id, ledgerId, fromMemberId, toMemberId, amountMinor, dateEpochDay, linkedExpenseIds, note)
