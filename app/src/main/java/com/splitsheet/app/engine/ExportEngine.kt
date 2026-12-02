package com.splitsheet.app.engine

import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.Ledger
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.Settlement
import java.time.LocalDate
import kotlin.math.abs
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class LedgerBackup(
    val schemaVersion: Int = ExportEngine.CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long,
    val ledger: Ledger,
    val members: List<Member>,
    val expenses: List<Expense>,
    val settlements: List<Settlement>
)

object ExportEngine {
    const val CURRENT_SCHEMA_VERSION = 1

    private val strictJson = Json {
        ignoreUnknownKeys = false
        isLenient = false
        encodeDefaults = true
        prettyPrint = true
    }

    fun toJsonBackup(
        ledger: Ledger,
        members: List<Member>,
        expenses: List<Expense>,
        settlements: List<Settlement>,
        exportedAtEpochMs: Long = System.currentTimeMillis()
    ): String = strictJson.encodeToString(
        LedgerBackup(CURRENT_SCHEMA_VERSION, exportedAtEpochMs, ledger, members, expenses, settlements)
    )

    fun fromJsonBackup(json: String): Result<LedgerBackup> = runCatching {
        require(json.isNotBlank()) { "Backup JSON is blank" }
        val backup = strictJson.decodeFromString<LedgerBackup>(json)
        validateBackup(backup)
        backup
    }

    fun toCsv(expenses: List<Expense>, members: Map<String, Member>, currency: CurrencyCode): String = buildString {
        appendCsvRow("Date", "Title", "Category", "Paid By", "Split", "Status", "Amount (${currency.name})", "Notes")
        expenses.forEach { exp ->
            appendCsvRow(
                LocalDate.ofEpochDay(exp.dateEpochDay).toString(),
                exp.title,
                exp.category.label,
                members[exp.paidByMemberId]?.name ?: exp.paidByMemberId,
                exp.splitType.label,
                exp.status.label,
                formatPlain(exp.amountMinor),
                exp.notes
            )
        }
    }

    fun toNotionMarkdown(ledgerName: String, expenses: List<Expense>, members: Map<String, Member>, currency: CurrencyCode): String = buildString {
        val total = expenses.sumOf { it.amountMinor }
        appendLine("# ${escapeMd(ledgerName)}")
        appendLine()
        appendLine("| Date | Expense | Category | Paid By | Split | Status | Amount |")
        appendLine("| --- | --- | --- | --- | --- | --- | ---: |")
        expenses.forEach { exp ->
            val payer = members[exp.paidByMemberId]?.name ?: exp.paidByMemberId
            appendLine(
                "| ${LocalDate.ofEpochDay(exp.dateEpochDay)} | ${escapeMd(exp.title)} | ${exp.category.label} | ${escapeMd(payer)} | ${exp.splitType.label} | ${exp.status.label} | ${currency.formatMinor(exp.amountMinor)} |"
            )
        }
        append("| **Total** | | | | | | **${currency.formatMinor(total)}** |")
    }

    private fun validateBackup(b: LedgerBackup) {
        require(b.schemaVersion in 1..CURRENT_SCHEMA_VERSION) { "Unsupported schema version: ${b.schemaVersion}" }
        require(b.ledger.id.isNotBlank() && b.ledger.name.isNotBlank()) { "Invalid ledger metadata" }
        val ids = b.members.map { it.id }.toSet()
        require(ids.size == b.members.size) { "Duplicate member IDs" }
        require(b.members.all { it.id.isNotBlank() && it.name.isNotBlank() }) { "Blank member fields" }
        b.expenses.forEach { exp ->
            require(exp.id.isNotBlank() && exp.amountMinor >= 0L) { "Invalid expense: ${exp.id}" }
            require(exp.paidByMemberId in ids) { "Unknown payer ${exp.paidByMemberId}" }
            require(exp.allocations.all { it.memberId in ids }) { "Unknown member in allocations" }
        }
        b.settlements.forEach { s ->
            require(s.amountMinor > 0L && s.fromMemberId in ids && s.toMemberId in ids && s.fromMemberId != s.toMemberId) {
                "Invalid settlement: ${s.id}"
            }
        }
    }

    private fun StringBuilder.appendCsvRow(vararg fields: String) {
        fields.forEachIndexed { idx, f ->
            if (idx > 0) append(',')
            val needsQuote = f.any { it == ',' || it == '"' || it == '\r' || it == '\n' }
            append(if (needsQuote) "\"${f.replace("\"", "\"\"")}\"" else f)
        }
        append("\r\n")
    }

    private fun escapeMd(s: String): String = s.replace("\r\n", " ").replace("\n", " ").replace("|", "\\|").trim()

    private fun formatPlain(minor: Long): String {
        val sign = if (minor < 0) "-" else ""
        val absVal = abs(minor)
        return "$sign${absVal / 100}.${(absVal % 100).toString().padStart(2, '0')}"
    }
}
