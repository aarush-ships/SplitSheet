package com.splitsheet.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.splitsheet.app.engine.SettlementEngine
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.RecurrenceRule
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.TabularAmountStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val StickyColWidth = 186.dp
private val DateColWidth = 84.dp
private val CategoryColWidth = 126.dp
private val PaidByColWidth = 118.dp
private val SplitColWidth = 104.dp
private val AmountColWidth = 118.dp
private val StatusColWidth = 126.dp
private val NotesColWidth = 164.dp
private val MethodColWidth = 116.dp
private val ImpactColWidth = 122.dp

private val RowHeight = 54.dp
private val HeaderHeight = 40.dp
private val CellPad = 14.dp
private val DateFmt = DateTimeFormatter.ofPattern("dd MMM", Locale.getDefault())

private data class TableTotals(
    val totalMinor: Long,
    val userShareMinor: Long,
    val unsettledMinor: Long,
    val settledFraction: Float
)

@Composable
fun NotionExpenseTable(
    expenses: List<Expense>,
    membersById: Map<String, Member>,
    currentUserId: String,
    currency: CurrencyCode,
    selectedIds: Set<String>,
    hiddenColumns: Set<String>,
    onOpenInspector: (Expense) -> Unit,
    onToggleSelect: (String) -> Unit,
    onToggleSelectAll: () -> Unit,
    onTogglePin: (Expense) -> Unit,
    onCategoryClick: (Expense) -> Unit,
    onPaidByClick: (Expense) -> Unit,
    onSplitClick: (Expense) -> Unit,
    onStatusClick: (Expense) -> Unit,
    onAddExpense: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSplitSheetColors.current
    val hScroll = rememberScrollState()

    val showNotes = "notes" !in hiddenColumns
    val showMethod = "paymentMethod" !in hiddenColumns
    val showImpact = "netImpact" !in hiddenColumns

    val totals = remember(expenses, currentUserId) {
        var total = 0L
        var share = 0L
        var unsettled = 0L
        var settledCount = 0
        expenses.forEach { e ->
            total += e.amountMinor
            share += e.allocations.firstOrNull { it.memberId == currentUserId }?.computedMinor ?: 0L
            when (e.status) {
                ExpenseStatus.SETTLED -> settledCount++
                ExpenseStatus.PENDING, ExpenseStatus.FLAGGED -> unsettled += e.amountMinor
                ExpenseStatus.PARTIAL -> unsettled += (e.amountMinor - e.paidMinor).coerceAtLeast(0L)
                ExpenseStatus.REIMBURSABLE, ExpenseStatus.WAIVED -> Unit
            }
        }
        val frac = if (expenses.isEmpty()) 0f else settledCount.toFloat() / expenses.size.toFloat()
        TableTotals(total, share, unsettled, frac)
    }

    val allSelected = expenses.isNotEmpty() && selectedIds.size == expenses.size
    val railFraction by animateFloatAsState(totals.settledFraction, tween(300), label = "settledRail")

    Column(modifier = modifier.fillMaxSize().background(colors.canvas)) {
        HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)

        Row(
            modifier = Modifier.fillMaxWidth().height(HeaderHeight).background(colors.header),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.width(StickyColWidth).fillMaxHeight().padding(horizontal = CellPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TableCheckBox(checked = allSelected, enabled = expenses.isNotEmpty(), onClick = onToggleSelectAll)
                Text("Expense", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            }
            VerticalDivider(thickness = 1.dp, color = colors.hairline)
            Row(
                modifier = Modifier.weight(1f).fillMaxHeight().horizontalScroll(hScroll),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderCell("Date", DateColWidth)
                HeaderCell("Category", CategoryColWidth)
                HeaderCell("Paid by", PaidByColWidth)
                HeaderCell("Split", SplitColWidth)
                HeaderCell("Amount", AmountColWidth, Alignment.CenterEnd)
                HeaderCell("Status", StatusColWidth)
                if (showNotes) HeaderCell("Notes", NotesColWidth)
                if (showMethod) HeaderCell("Method", MethodColWidth)
                if (showImpact) HeaderCell("Your net", ImpactColWidth, Alignment.CenterEnd)
            }
        }

        // Signature move: 2dp Split-Proportion Hairline rail embedded in header seam
        Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(colors.hairline)) {
            if (expenses.isNotEmpty() && railFraction > 0f) {
                Box(modifier = Modifier.fillMaxHeight().fillMaxWidth(railFraction).background(colors.positive))
            }
        }

        if (expenses.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text("No expenses in this view", style = MaterialTheme.typography.titleSmall, color = colors.ink)
                    Spacer(Modifier.height(4.dp))
                    Text("Use the quick-add bar above or tap + New Expense below.", style = MaterialTheme.typography.bodySmall, color = colors.secondary)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
                items(expenses, key = { it.id }) { exp ->
                    ExpenseRow(
                        expense = exp,
                        payer = membersById[exp.paidByMemberId],
                        currentUserId = currentUserId,
                        currency = currency,
                        isSelected = exp.id in selectedIds,
                        selectionMode = selectedIds.isNotEmpty(),
                        hScroll = hScroll,
                        showNotes = showNotes,
                        showMethod = showMethod,
                        showImpact = showImpact,
                        onOpen = { onOpenInspector(exp) },
                        onToggleSelect = { onToggleSelect(exp.id) },
                        onTogglePin = { onTogglePin(exp) },
                        onCategoryClick = { onCategoryClick(exp) },
                        onPaidByClick = { onPaidByClick(exp) },
                        onSplitClick = { onSplitClick(exp) },
                        onStatusClick = { onStatusClick(exp) }
                    )
                }
                item(key = "ghost_add_row") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(RowHeight)
                            .clickable(onClick = onAddExpense)
                            .padding(horizontal = CellPad),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.muted, modifier = Modifier.size(16.dp))
                        Text("New Expense", style = MaterialTheme.typography.bodyMedium, color = colors.muted)
                    }
                    HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = colors.hairline)
        Row(
            modifier = Modifier.fillMaxWidth().height(50.dp).background(colors.header),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.width(StickyColWidth).fillMaxHeight().padding(horizontal = CellPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Summary", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = colors.secondary)
                Text("${expenses.size} rows", style = MaterialTheme.typography.labelSmall, color = colors.muted)
            }
            VerticalDivider(thickness = 1.dp, color = colors.hairline)
            Row(
                modifier = Modifier.weight(1f).fillMaxHeight().horizontalScroll(hScroll),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FooterMetric("Total", currency.formatMinor(totals.totalMinor), colors.ink, DateColWidth + CategoryColWidth)
                FooterMetric("Your share", currency.formatMinor(totals.userShareMinor), colors.ink, PaidByColWidth + SplitColWidth)
                FooterMetric(
                    "Unsettled",
                    currency.formatMinor(totals.unsettledMinor),
                    if (totals.unsettledMinor > 0L) colors.warning else colors.positive,
                    AmountColWidth + StatusColWidth
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpenseRow(
    expense: Expense,
    payer: Member?,
    currentUserId: String,
    currency: CurrencyCode,
    isSelected: Boolean,
    selectionMode: Boolean,
    hScroll: ScrollState,
    showNotes: Boolean,
    showMethod: Boolean,
    showImpact: Boolean,
    onOpen: () -> Unit,
    onToggleSelect: () -> Unit,
    onTogglePin: () -> Unit,
    onCategoryClick: () -> Unit,
    onPaidByClick: () -> Unit,
    onSplitClick: () -> Unit,
    onStatusClick: () -> Unit
) {
    val colors = LocalSplitSheetColors.current
    val haptic = LocalHapticFeedback.current
    val dateLabel = remember(expense.dateEpochDay) { LocalDate.ofEpochDay(expense.dateEpochDay).format(DateFmt) }
    val impact = remember(expense, currentUserId) { SettlementEngine.computeExpenseImpactForMember(expense, currentUserId) }

    Column(modifier = Modifier.fillMaxWidth().background(if (isSelected) colors.selectedRow else colors.canvas)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(RowHeight)
                .combinedClickable(
                    onClick = { if (selectionMode) onToggleSelect() else onOpen() },
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggleSelect()
                    }
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.width(StickyColWidth).fillMaxHeight().padding(horizontal = CellPad),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TableCheckBox(checked = isSelected, enabled = true, onClick = onToggleSelect)
                Icon(
                    imageVector = if (expense.isPinned) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                    contentDescription = "Pin",
                    tint = if (expense.isPinned) colors.accent else colors.muted,
                    modifier = Modifier.size(16.dp).clickable(onClick = onTogglePin)
                )
                Text(
                    text = expense.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (expense.isPinned) FontWeight.SemiBold else FontWeight.Normal,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!expense.receiptPath.isNullOrBlank()) {
                    Icon(Icons.Rounded.AttachFile, null, tint = colors.muted, modifier = Modifier.size(13.dp))
                }
                if (expense.recurrence != RecurrenceRule.NONE) {
                    Icon(Icons.Rounded.Repeat, null, tint = colors.muted, modifier = Modifier.size(13.dp))
                }
            }

            VerticalDivider(thickness = 1.dp, color = colors.hairline)

            Row(
                modifier = Modifier.weight(1f).fillMaxHeight().horizontalScroll(hScroll),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DataCell(DateColWidth) {
                    Text(dateLabel, style = TabularAmountStyle.copy(fontWeight = FontWeight.Normal), color = colors.secondary, maxLines = 1)
                }
                DataCell(CategoryColWidth, onClick = onCategoryClick) {
                    CategoryPill(expense.category)
                }
                DataCell(PaidByColWidth, onClick = onPaidByClick) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (payer != null) {
                            MemberAvatar(payer, size = 22.dp)
                            Text(payer.name, style = MaterialTheme.typography.bodySmall, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        } else {
                            Text("—", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                        }
                    }
                }
                DataCell(SplitColWidth, onClick = onSplitClick) {
                    SplitTypePill(expense.splitType)
                }
                DataCell(AmountColWidth, alignment = Alignment.CenterEnd) {
                    Text(
                        text = currency.formatMinor(expense.amountMinor),
                        style = TabularAmountStyle,
                        color = colors.ink,
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
                DataCell(StatusColWidth, onClick = onStatusClick) {
                    StatusPill(expense.status)
                }
                if (showNotes) {
                    DataCell(NotesColWidth, onClick = onOpen) {
                        Text(expense.notes.ifBlank { "—" }, style = MaterialTheme.typography.bodySmall, color = colors.secondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (showMethod) {
                    DataCell(MethodColWidth, onClick = onOpen) {
                        Text(expense.paymentMethod.ifBlank { "—" }, style = MaterialTheme.typography.bodySmall, color = colors.secondary, maxLines = 1)
                    }
                }
                if (showImpact) {
                    val col = when {
                        impact > 0L -> colors.positive
                        impact < 0L -> colors.negative
                        else -> colors.muted
                    }
                    val prefix = if (impact > 0L) "+" else ""
                    DataCell(ImpactColWidth, alignment = Alignment.CenterEnd) {
                        Text("$prefix${currency.formatMinor(impact)}", style = TabularAmountStyle, color = col, maxLines = 1)
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)
    }
}

@Composable
private fun HeaderCell(label: String, width: Dp, alignment: Alignment = Alignment.CenterStart) {
    val colors = LocalSplitSheetColors.current
    Row(modifier = Modifier.width(width).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.weight(1f).padding(horizontal = CellPad), contentAlignment = alignment) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.secondary, maxLines = 1)
        }
        VerticalDivider(thickness = 0.5.dp, color = colors.hairline)
    }
}

@Composable
private fun DataCell(width: Dp, alignment: Alignment = Alignment.CenterStart, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val colors = LocalSplitSheetColors.current
    Row(modifier = Modifier.width(width).fillMaxHeight(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = CellPad),
            contentAlignment = alignment
        ) {
            content()
        }
        VerticalDivider(thickness = 0.5.dp, color = colors.hairline)
    }
}

@Composable
private fun FooterMetric(label: String, value: String, color: Color, width: Dp) {
    val colors = LocalSplitSheetColors.current
    Row(modifier = Modifier.width(width).fillMaxHeight().padding(horizontal = CellPad), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.secondary)
        Text(value, style = TabularAmountStyle.copy(fontWeight = FontWeight.SemiBold), color = color, maxLines = 1)
    }
}

@Composable
private fun TableCheckBox(checked: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = LocalSplitSheetColors.current
    val shape = RoundedCornerShape(5.dp)
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(18.dp)
            .clip(shape)
            .background(if (checked) colors.accent else Color.Transparent)
            .border(1.dp, if (checked) colors.accent else colors.muted, shape)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        if (checked) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
    }
}
