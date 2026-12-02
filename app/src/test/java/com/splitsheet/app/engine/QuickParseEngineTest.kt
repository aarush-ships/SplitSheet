package com.splitsheet.app.engine

import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.SplitType
import org.junit.Assert.assertEquals
import org.junit.Test

class QuickParseEngineTest {
    private val members = listOf(
        Member("m1", "l1", "Alex", 0, "", true),
        Member("m2", "l1", "Riya", 1, "", false),
        Member("m3", "l1", "Sam", 2, "", false)
    )

    @Test
    fun parsesEqualDinnerWithHashtag() {
        val d = QuickParseEngine.parse("Dinner 1240 paid by Riya 50/50 #dining", members, "m1")
        assertEquals("Dinner", d.title)
        assertEquals(124_000L, d.amountMinor)
        assertEquals("m2", d.paidByMemberId)
        assertEquals(SplitType.EQUAL, d.splitType)
        assertEquals(ExpenseCategory.DINING, d.category)
    }

    @Test
    fun parsesRatioAndIouWithCurrency() {
        val rent = QuickParseEngine.parse("Rent 18,000.50 by Sam 2:1 #rent", members.take(2) + members[2], "m1")
        assertEquals(1_800_050L, rent.amountMinor)
        assertEquals(SplitType.SHARES, rent.splitType)

        val cab = QuickParseEngine.parse("Airport cab ₹420 iou Sam #travel", members, "m1")
        assertEquals(42_000L, cab.amountMinor)
        assertEquals(SplitType.IOU, cab.splitType)
        assertEquals("m3", cab.iouDebtorId)
    }
}
