package com.splitsheet.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.splitsheet.app.engine.SplitEngine
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.SplitAllocation
import com.splitsheet.app.model.SplitType
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.TabularAmountStyle
import java.math.BigDecimal
import java.math.RoundingMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusPickerSheet(current: ExpenseStatus, onSelect: (ExpenseStatus) -> Unit, onDismiss: () -> Unit) {
    val colors = LocalSplitSheetColors.current
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.canvas) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("Status", style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Spacer(Modifier.height(12.dp))
            ExpenseStatus.entries.forEachIndexed { idx, s ->
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onSelect(s); onDismiss() }.padding(horizontal = 8.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatusPill(s)
                    if (s == current) Icon(Icons.Rounded.Check, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                }
                if (idx < ExpenseStatus.entries.lastIndex) HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerSheet(current: ExpenseCategory, onSelect: (ExpenseCategory) -> Unit, onDismiss: () -> Unit) {
    val colors = LocalSplitSheetColors.current
    val rows = remember { ExpenseCategory.entries.chunked(2) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.canvas) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Category", style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Spacer(Modifier.height(4.dp))
            rows.forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { cat ->
                        val sel = cat == current
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (sel) colors.surface else colors.canvas,
                            border = BorderStroke(if (sel) 1.dp else 0.5.dp, if (sel) colors.accent else colors.hairline),
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { onSelect(cat); onDismiss() }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                CategoryPill(cat)
                                if (sel) Icon(Icons.Rounded.Check, null, tint = colors.accent, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayerPickerSheet(members: List<Member>, currentPayerId: String, onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    val colors = LocalSplitSheetColors.current
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.canvas) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("Paid by", style = MaterialTheme.typography.titleMedium, color = colors.ink)
            Spacer(Modifier.height(12.dp))
            members.forEachIndexed { idx, m ->
                val sel = m.id == currentPayerId
                Row(
                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { onSelect(m.id); onDismiss() }.padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MemberAvatar(m, size = 30.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(if (m.isCurrentUser) "${m.name} (You)" else m.name, style = MaterialTheme.typography.bodyMedium, fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal, color = colors.ink, modifier = Modifier.weight(1f))
                    if (sel) Icon(Icons.Rounded.Check, null, tint = colors.accent, modifier = Modifier.size(18.dp))
                }
                if (idx < members.lastIndex) HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitRulePickerSheet(
    amountMinor: Long,
    currency: CurrencyCode,
    members: List<Member>,
    payerId: String,
    initialSplitType: SplitType,
    initialAllocations: List<SplitAllocation>,
    onConfirm: (SplitType, List<SplitAllocation>) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSplitSheetColors.current
    var activeType by remember { mutableStateOf(initialSplitType) }
    val equalChecks = remember {
        mutableStateMapOf<String, Boolean>().apply {
            val active = initialAllocations.filter { it.computedMinor > 0L }.map { it.memberId }.toSet()
            members.forEach { put(it.id, active.isEmpty() || it.id in active) }
        }
    }
    val numericInputs = remember {
        mutableStateMapOf<String, String>().apply {
            val byId = initialAllocations.associateBy { it.memberId }
            members.forEach { m ->
                val v = when (initialSplitType) {
                    SplitType.EXACT -> (byId[m.id]?.computedMinor ?: 0L).let { if (it > 0L) "${it / 100}.${(it % 100).toString().padStart(2, '0')}" else "" }
                    SplitType.PERCENT, SplitType.SHARES -> (byId[m.id]?.shareValue ?: 1.0).toString()
                    else -> "1"
                }
                put(m.id, v)
            }
        }
    }
    var iouDebtorId by remember {
        mutableStateOf(
            initialAllocations.maxByOrNull { it.computedMinor }?.memberId
                ?: members.firstOrNull { it.id != payerId }?.id
                ?: members.firstOrNull()?.id.orEmpty()
        )
    }

    val preview: List<SplitAllocation> = remember(activeType, amountMinor, equalChecks.toMap(), numericInputs.toMap(), iouDebtorId) {
        when (activeType) {
            SplitType.EQUAL -> {
                val ids = members.filter { equalChecks[it.id] == true }.map { it.id }
                SplitEngine.computeSplit(amountMinor, SplitType.EQUAL, ids, payerId = payerId)
            }
            SplitType.EXACT -> {
                val exacts = members.associate { it.id to parseDecimalMinor(numericInputs[it.id].orEmpty()) }
                SplitEngine.computeSplit(amountMinor, SplitType.EXACT, members.map { it.id }, exactAmounts = exacts, payerId = payerId)
            }
            SplitType.PERCENT, SplitType.SHARES -> {
                val w = members.associate { it.id to (numericInputs[it.id]?.toDoubleOrNull() ?: 0.0) }
                SplitEngine.computeSplit(amountMinor, activeType, members.map { it.id }, weights = w, payerId = payerId)
            }
            SplitType.IOU -> SplitEngine.computeSplit(amountMinor, SplitType.IOU, members.map { it.id }, iouDebtorId = iouDebtorId, payerId = payerId)
        }
    }

    val exactRemaining = amountMinor - preview.sumOf { it.computedMinor }
    val valid = when (activeType) {
        SplitType.EXACT -> exactRemaining == 0L
        SplitType.EQUAL -> equalChecks.values.any { it }
        else -> preview.isNotEmpty()
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.canvas) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Split rule", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                Text(currency.formatMinor(amountMinor), style = TabularAmountStyle.copy(fontWeight = FontWeight.SemiBold), color = colors.ink)
            }

            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SplitType.entries.forEach { t ->
                    val sel = t == activeType
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) colors.accent else colors.surface,
                        border = BorderStroke(0.5.dp, if (sel) colors.accent else colors.hairline),
                        modifier = Modifier.clip(RoundedCornerShape(10.dp)).clickable { activeType = t }
                    ) {
                        Text(t.label, style = MaterialTheme.typography.labelMedium, color = if (sel) Color.White else colors.secondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
            }

            if (activeType == SplitType.EXACT && exactRemaining != 0L) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (exactRemaining > 0L) "Remaining: ${currency.formatMinor(exactRemaining)}" else "Over by: ${currency.formatMinor(-exactRemaining)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.negative
                    )
                    TextButton(onClick = {
                        val equal = SplitEngine.computeSplit(amountMinor, SplitType.EQUAL, members.map { it.id }, payerId = payerId)
                        equal.forEach { a -> numericInputs[a.memberId] = "${a.computedMinor / 100}.${(a.computedMinor % 100).toString().padStart(2, '0')}" }
                    }) { Text("Split evenly") }
                }
            }

            val previewMap = preview.associateBy { it.memberId }
            members.forEach { m ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        if (activeType == SplitType.EQUAL) {
                            Checkbox(checked = equalChecks[m.id] == true, onCheckedChange = { equalChecks[m.id] = it })
                        }
                        MemberAvatar(m, size = 26.dp)
                        Text(m.name, style = MaterialTheme.typography.bodyMedium, color = colors.ink)
                    }
                    when (activeType) {
                        SplitType.EQUAL -> Text(currency.formatMinor(previewMap[m.id]?.computedMinor ?: 0L), style = TabularAmountStyle, color = colors.secondary)
                        SplitType.IOU -> TextButton(onClick = { iouDebtorId = m.id }) {
                            Text(if (iouDebtorId == m.id) "Owes 100%" else "Select", color = if (iouDebtorId == m.id) colors.accentText else colors.secondary)
                        }
                        else -> OutlinedTextField(
                            value = numericInputs[m.id].orEmpty(),
                            onValueChange = { numericInputs[m.id] = it },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.width(108.dp)
                        )
                    }
                }
            }

            Button(
                enabled = valid,
                onClick = { onConfirm(activeType, preview); onDismiss() },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) { Text("Apply split") }
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun parseDecimalMinor(raw: String): Long =
    runCatching { BigDecimal(raw.trim()).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact() }.getOrDefault(0L)
