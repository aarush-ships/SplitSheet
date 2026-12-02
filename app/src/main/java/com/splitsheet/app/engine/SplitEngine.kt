package com.splitsheet.app.engine

import com.splitsheet.app.model.SplitAllocation
import com.splitsheet.app.model.SplitType
import com.splitsheet.app.model.SubItem
import java.math.BigDecimal
import java.math.BigInteger

object SplitEngine {

    fun computeSplit(
        amountMinor: Long,
        splitType: SplitType,
        memberIds: List<String>,
        weights: Map<String, Double> = emptyMap(),
        exactAmounts: Map<String, Long> = emptyMap(),
        iouDebtorId: String? = null,
        payerId: String? = null
    ): List<SplitAllocation> {
        val sortedIds = memberIds.distinct().sorted()
        if (sortedIds.isEmpty()) return emptyList()

        val shares: Map<String, Long> = when (splitType) {
            SplitType.EQUAL -> splitEqual(amountMinor, sortedIds)
            SplitType.EXACT -> sortedIds.associateWith { exactAmounts[it] ?: 0L }
            SplitType.PERCENT, SplitType.SHARES -> splitProportionalDouble(amountMinor, sortedIds, weights)
            SplitType.IOU -> splitIou(amountMinor, sortedIds, iouDebtorId, payerId)
        }

        return sortedIds.map { id ->
            val shareVal = when (splitType) {
                SplitType.PERCENT, SplitType.SHARES -> weights[id] ?: 0.0
                SplitType.IOU -> if ((shares[id] ?: 0L) != 0L) 1.0 else 0.0
                else -> 1.0
            }
            SplitAllocation(
                memberId = id,
                shareValue = shareVal,
                computedMinor = shares[id] ?: 0L,
                isSettled = id == payerId || (shares[id] ?: 0L) == 0L
            )
        }
    }

    fun validateExact(amountMinor: Long, exactAmounts: Map<String, Long>): Result<Unit> {
        if (amountMinor < 0L) return Result.failure(IllegalArgumentException("Amount must be non-negative"))
        if (exactAmounts.values.any { it < 0L }) return Result.failure(IllegalArgumentException("Exact amounts must be non-negative"))
        val total = exactAmounts.values.sum()
        if (total != amountMinor) {
            return Result.failure(IllegalArgumentException("Exact sum ($total) != total ($amountMinor)"))
        }
        return Result.success(Unit)
    }

    fun computeItemizedSplit(
        subItems: List<SubItem>,
        taxMinor: Long,
        tipMinor: Long,
        allMemberIds: List<String>,
        payerId: String? = null
    ): List<SplitAllocation> {
        val sortedIds = (allMemberIds + subItems.flatMap { it.memberIds }).distinct().sorted()
        if (sortedIds.isEmpty()) return emptyList()

        val subtotals = sortedIds.associateWith { 0L }.toMutableMap()
        for (item in subItems) {
            val participants = item.memberIds.distinct().sorted().ifEmpty { sortedIds }
            for ((memberId, share) in splitEqual(item.amountMinor, participants)) {
                subtotals[memberId] = (subtotals[memberId] ?: 0L) + share
            }
        }

        val extrasMinor = taxMinor + tipMinor
        val extraShares = if (extrasMinor == 0L) {
            sortedIds.associateWith { 0L }
        } else {
            val weightMap = sortedIds.associateWith { BigInteger.valueOf((subtotals[it] ?: 0L).coerceAtLeast(0L)) }
            distributeLargestRemainder(extrasMinor, sortedIds, weightMap)
        }

        return sortedIds.map { id ->
            val total = (subtotals[id] ?: 0L) + (extraShares[id] ?: 0L)
            SplitAllocation(
                memberId = id,
                shareValue = 1.0,
                computedMinor = total,
                isSettled = id == payerId || total == 0L
            )
        }
    }

    private fun splitEqual(amountMinor: Long, sortedIds: List<String>): Map<String, Long> {
        if (sortedIds.isEmpty()) return emptyMap()
        if (amountMinor < 0L) return splitEqual(-amountMinor, sortedIds).mapValues { -it.value }
        val count = sortedIds.size.toLong()
        val base = amountMinor / count
        val rem = (amountMinor % count).toInt()
        return sortedIds.mapIndexed { idx, id -> id to (base + if (idx < rem) 1L else 0L) }.toMap()
    }

    private fun splitIou(amountMinor: Long, sortedIds: List<String>, iouDebtorId: String?, payerId: String?): Map<String, Long> {
        val debtor = when {
            iouDebtorId != null && iouDebtorId in sortedIds -> iouDebtorId
            payerId != null -> sortedIds.firstOrNull { it != payerId } ?: sortedIds.first()
            else -> sortedIds.first()
        }
        return sortedIds.associateWith { id -> if (id == debtor) amountMinor else 0L }
    }

    private fun splitProportionalDouble(amountMinor: Long, sortedIds: List<String>, weights: Map<String, Double>): Map<String, Long> {
        val decs = sortedIds.associateWith { id ->
            val raw = weights[id]
            if (raw != null && raw.isFinite() && raw > 0.0) BigDecimal.valueOf(raw) else BigDecimal.ZERO
        }
        val maxScale = decs.values.maxOfOrNull { it.scale() }?.coerceAtLeast(0) ?: 0
        val scaled = decs.mapValues { it.value.movePointRight(maxScale).toBigIntegerExact() }
        return distributeLargestRemainder(amountMinor, sortedIds, scaled)
    }

    private fun distributeLargestRemainder(
        amountMinor: Long,
        sortedIds: List<String>,
        weights: Map<String, BigInteger>
    ): Map<String, Long> {
        if (sortedIds.isEmpty()) return emptyMap()
        if (amountMinor < 0L) return distributeLargestRemainder(-amountMinor, sortedIds, weights).mapValues { -it.value }
        val totalWeight = sortedIds.fold(BigInteger.ZERO) { acc, id ->
            acc.add(weights[id]?.takeIf { it > BigInteger.ZERO } ?: BigInteger.ZERO)
        }
        if (totalWeight == BigInteger.ZERO) return splitEqual(amountMinor, sortedIds)

        val amountBig = BigInteger.valueOf(amountMinor)
        val floors = LinkedHashMap<String, Long>(sortedIds.size)
        val rems = ArrayList<Pair<String, BigInteger>>(sortedIds.size)
        var floorSum = 0L

        for (id in sortedIds) {
            val w = weights[id]?.takeIf { it > BigInteger.ZERO } ?: BigInteger.ZERO
            val (q, r) = amountBig.multiply(w).divideAndRemainder(totalWeight)
            val floor = q.toLong()
            floors[id] = floor
            floorSum += floor
            rems.add(id to r)
        }

        val leftover = (amountMinor - floorSum).toInt()
        if (leftover > 0) {
            rems.sortWith(compareByDescending<Pair<String, BigInteger>> { it.second }.thenBy { it.first })
            for (i in 0 until leftover) {
                val id = rems[i].first
                floors[id] = (floors[id] ?: 0L) + 1L
            }
        }
        return floors
    }
}
