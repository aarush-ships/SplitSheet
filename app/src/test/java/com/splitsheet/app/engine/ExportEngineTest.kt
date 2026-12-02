package com.splitsheet.app.engine

import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.Ledger
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.Settlement
import com.splitsheet.app.model.SplitAllocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExportEngineTest {
    private val ledger = Ledger("l1", "Goa Trip | 2026", CurrencyCode.INR)
    private val alex = Member("m1", "l1", "Alex", 0, "", true)
    private val riya = Member("m2", "l1", "Riya", 1, "", false)
    private val exp = Expense("e1", "l1", "Dinner, \"Shack\" | Beach", 20_400L, 124_050L, "m1", ExpenseCategory.DINING, allocations = listOf(SplitAllocation("m1", 1.0, 62_025L), SplitAllocation("m2", 1.0, 62_025L)))

    @Test
    fun jsonRoundTripAndValidation() {
        val json = ExportEngine.toJsonBackup(ledger, listOf(alex, riya), listOf(exp), listOf(Settlement("s1", "l1", "m2", "m1", 10_000L, 20_401L)), 1L)
        val restored = ExportEngine.fromJsonBackup(json).getOrThrow()
        assertEquals(ledger, restored.ledger)
        assertTrue(ExportEngine.fromJsonBackup("""{"schemaVersion":1,"extra":true}""").isFailure)
    }

    @Test
    fun csvAndMarkdownEscapeCorrectly() {
        val map = mapOf("m1" to alex, "m2" to riya)
        val csv = ExportEngine.toCsv(listOf(exp), map, CurrencyCode.INR)
        assertTrue(csv.contains("\"Dinner, \"\"Shack\"\" | Beach\""))
        val md = ExportEngine.toNotionMarkdown(ledger.name, listOf(exp), map, CurrencyCode.INR)
        assertTrue(md.startsWith("# Goa Trip \\| 2026"))
        assertTrue(md.contains("**Total**"))
    }
}
