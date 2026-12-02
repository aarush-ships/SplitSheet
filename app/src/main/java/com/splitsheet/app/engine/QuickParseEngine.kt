package com.splitsheet.app.engine

import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.SplitType
import java.math.BigDecimal
import java.math.RoundingMode

data class ParsedExpenseDraft(
    val title: String,
    val amountMinor: Long,
    val paidByMemberId: String?,
    val splitType: SplitType,
    val category: ExpenseCategory,
    val shareWeights: Map<String, Double>,
    val iouDebtorId: String? = null
)

object QuickParseEngine {
    private val hashtagRe = Regex("""#([A-Za-z][A-Za-z0-9_-]*)""")
    private val fiftyFiftyRe = Regex("""\b50\s*/\s*50\b""")
    private val ratioRe = Regex("""\b(\d+(?:\.\d+)?(?::\d+(?:\.\d+)?)+)\b""")
    private val iouRe = Regex("""\biou\s+([A-Za-z][A-Za-z0-9_'-]*)\b""", RegexOption.IGNORE_CASE)
    private val paidByRe = Regex("""\b(?:paid\s+)?by\s+([A-Za-z][A-Za-z0-9_'-]*)\b""", RegexOption.IGNORE_CASE)
    private val currencyAmtRe = Regex("""[₹$€£]\s*(\d{1,3}(?:,\d{3})+|\d+)(?:\.(\d{1,2}))?|(\d{1,3}(?:,\d{3})+|\d+)(?:\.(\d{1,2}))?\s*[₹$€£]""")
    private val plainAmtRe = Regex("""\b(\d{1,3}(?:,\d{3})+|\d+)(?:\.(\d{1,2}))?\b""")

    private val aliases = mapOf(
        "dining" to ExpenseCategory.DINING, "food" to ExpenseCategory.DINING, "dinner" to ExpenseCategory.DINING,
        "lunch" to ExpenseCategory.DINING, "coffee" to ExpenseCategory.DINING, "pizza" to ExpenseCategory.DINING,
        "groceries" to ExpenseCategory.GROCERIES, "grocery" to ExpenseCategory.GROCERIES,
        "rent" to ExpenseCategory.RENT, "utilities" to ExpenseCategory.UTILITIES, "bills" to ExpenseCategory.UTILITIES,
        "wifi" to ExpenseCategory.SUBSCRIPTIONS, "subscriptions" to ExpenseCategory.SUBSCRIPTIONS, "subs" to ExpenseCategory.SUBSCRIPTIONS,
        "travel" to ExpenseCategory.TRAVEL, "cab" to ExpenseCategory.TRAVEL, "uber" to ExpenseCategory.TRAVEL,
        "home" to ExpenseCategory.HOME, "fun" to ExpenseCategory.FUN, "movies" to ExpenseCategory.FUN
    )

    fun parse(input: String, members: List<Member>, defaultPayerId: String? = members.firstOrNull { it.isCurrentUser }?.id ?: members.firstOrNull()?.id): ParsedExpenseDraft {
        var text = input.trim()

        val category = hashtagRe.find(text)?.let { m ->
            text = text.removeRange(m.range)
            resolveCategory(m.groupValues[1])
        } ?: ExpenseCategory.GROCERIES

        var splitType = SplitType.EQUAL
        var ratios = emptyList<Double>()

        fiftyFiftyRe.find(text)?.let { m ->
            text = text.removeRange(m.range)
            splitType = SplitType.EQUAL
        }

        ratioRe.find(text)?.let { m ->
            text = text.removeRange(m.range)
            val parsed = m.groupValues[1].split(':').mapNotNull { it.toDoubleOrNull() }.filter { it > 0.0 }
            if (parsed.size >= 2) {
                splitType = SplitType.SHARES
                ratios = parsed
            }
        }

        var paidById = defaultPayerId
        var iouDebtorId: String? = null

        iouRe.find(text)?.let { m ->
            text = text.removeRange(m.range)
            splitType = SplitType.IOU
            iouDebtorId = resolveMemberId(m.groupValues[1], members)
        }

        paidByRe.find(text)?.let { m ->
            text = text.removeRange(m.range)
            paidById = resolveMemberId(m.groupValues[1], members) ?: paidById
        }

        val amountMinor = extractAmountMinor(text)?.let { (amt, range) ->
            text = text.removeRange(range)
            amt
        } ?: 0L

        val title = text.replace(Regex("""[₹$€£]"""), " ").replace(Regex("""\s+"""), " ").trim().ifEmpty { "Expense" }

        val weights = when (splitType) {
            SplitType.SHARES -> {
                val ordered = if (paidById != null) members.sortedByDescending { it.id == paidById } else members
                ordered.zip(ratios).associate { (mem, w) -> mem.id to w }
            }
            SplitType.IOU -> {
                val debtor = iouDebtorId ?: members.firstOrNull { it.id != paidById }?.id
                if (debtor != null) mapOf(debtor to 1.0) else emptyMap()
            }
            else -> members.associate { it.id to 1.0 }
        }

        return ParsedExpenseDraft(title, amountMinor, paidById, splitType, category, weights, iouDebtorId)
    }

    private fun extractAmountMinor(text: String): Pair<Long, IntRange>? {
        currencyAmtRe.find(text)?.let { m ->
            val whole = m.groupValues[1].ifEmpty { m.groupValues[3] }
            val frac = m.groupValues[2].ifEmpty { m.groupValues[4] }
            return toMinor(whole, frac) to m.range
        }
        plainAmtRe.find(text)?.let { m -> return toMinor(m.groupValues[1], m.groupValues[2]) to m.range }
        return null
    }

    private fun toMinor(whole: String, frac: String): Long {
        val clean = whole.replace(",", "")
        val norm = if (frac.isEmpty()) clean else "$clean.$frac"
        return BigDecimal(norm).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact()
    }

    private fun resolveCategory(tag: String): ExpenseCategory {
        val key = tag.lowercase()
        return aliases[key]
            ?: ExpenseCategory.entries.firstOrNull { it.name.equals(key, ignoreCase = true) }
            ?: ExpenseCategory.GROCERIES
    }

    private fun resolveMemberId(token: String, members: List<Member>): String? {
        val q = token.trim()
        return members.firstOrNull { it.name.equals(q, ignoreCase = true) }?.id
            ?: members.firstOrNull { it.name.startsWith(q, ignoreCase = true) }?.id
    }
}
