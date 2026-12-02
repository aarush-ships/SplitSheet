package com.splitsheet.app.engine

import com.splitsheet.app.model.SplitType
import com.splitsheet.app.model.SubItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SplitEngineTest {
    @Test
    fun equalSplitDistributesRemainderDeterministically() {
        val allocs = SplitEngine.computeSplit(10_000L, SplitType.EQUAL, listOf("m3", "m1", "m2"))
        assertEquals(10_000L, allocs.sumOf { it.computedMinor })
        val byId = allocs.associate { it.memberId to it.computedMinor }
        assertEquals(mapOf("m1" to 3_334L, "m2" to 3_333L, "m3" to 3_333L), byId)
    }

    @Test
    fun exactSplitValidatesTotals() {
        assertTrue(SplitEngine.validateExact(10_000L, mapOf("m1" to 4_500L, "m2" to 5_500L)).isSuccess)
        assertTrue(SplitEngine.validateExact(10_000L, mapOf("m1" to 4_500L, "m2" to 5_499L)).isFailure)
    }

    @Test
    fun percentAndSharesPreserveExactSum() {
        val pct = SplitEngine.computeSplit(10_001L, SplitType.PERCENT, listOf("m1", "m2", "m3"), weights = mapOf("m1" to 33.33, "m2" to 33.33, "m3" to 33.34))
        assertEquals(10_001L, pct.sumOf { it.computedMinor })

        val shares = SplitEngine.computeSplit(10_000L, SplitType.SHARES, listOf("m1", "m2", "m3"), weights = mapOf("m1" to 2.0, "m2" to 1.0, "m3" to 1.5))
        assertEquals(10_000L, shares.sumOf { it.computedMinor })
    }

    @Test
    fun iouAssignsFullAmountToDebtor() {
        val allocs = SplitEngine.computeSplit(25_000L, SplitType.IOU, listOf("m1", "m2"), iouDebtorId = "m2", payerId = "m1")
        assertEquals(25_000L, allocs.first { it.memberId == "m2" }.computedMinor)
        assertEquals(0L, allocs.first { it.memberId == "m1" }.computedMinor)
    }

    @Test
    fun itemizedSplitProratesTaxAndTipExactly() {
        val items = listOf(
            SubItem("i1", "Pizza", 6_000L, listOf("m1", "m2")),
            SubItem("i2", "Pasta", 4_000L, listOf("m2")),
            SubItem("i3", "Salad", 2_000L, listOf("m3"))
        )
        val allocs = SplitEngine.computeItemizedSplit(items, taxMinor = 1_201L, tipMinor = 1_500L, allMemberIds = listOf("m1", "m2", "m3"))
        assertEquals(14_701L, allocs.sumOf { it.computedMinor })
    }
}
