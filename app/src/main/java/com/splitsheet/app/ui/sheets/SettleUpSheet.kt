package com.splitsheet.app.ui.sheets

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.splitsheet.app.engine.SettlementEngine
import com.splitsheet.app.engine.UpiEngine
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.Settlement
import com.splitsheet.app.model.TransferSuggestion
import com.splitsheet.app.ui.components.MemberAvatar
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.TabularAmountStyle
import java.math.BigDecimal
import java.math.RoundingMode

private enum class SettleTab(val label: String) { ALL("Settle All"), SELECTED("Selected Only"), PARTIAL("Custom Partial") }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettleUpSheet(
    ledgerName: String,
    currency: CurrencyCode,
    members: List<Member>,
    expenses: List<Expense>,
    settlements: List<Settlement>,
    selectedExpenseIds: Set<String>,
    onRecordSettlement: (fromId: String, toId: String, amountMinor: Long, note: String, linkedIds: List<String>) -> Unit,
    onDeleteSettlement: (String) -> Unit,
    onMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSplitSheetColors.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val memberMap = remember(members) { members.associateBy { it.id } }

    var tab by remember { mutableStateOf(if (selectedExpenseIds.isNotEmpty()) SettleTab.SELECTED else SettleTab.ALL) }
    var qrUri by remember { mutableStateOf<Pair<String, String>?>(null) }

    val transfers: List<TransferSuggestion> = remember(tab, members, expenses, settlements, selectedExpenseIds) {
        when (tab) {
            SettleTab.ALL -> SettlementEngine.simplifyDebts(SettlementEngine.computeNetBalances(members, expenses, settlements))
            SettleTab.SELECTED -> SettlementEngine.simplifyDebts(SettlementEngine.computeNetBalances(members, expenses, emptyList(), selectedExpenseIds))
            SettleTab.PARTIAL -> emptyList()
        }
    }

    var customFrom by remember(members) { mutableStateOf(members.firstOrNull()?.id.orEmpty()) }
    var customTo by remember(members) { mutableStateOf(members.getOrNull(1)?.id ?: members.firstOrNull()?.id.orEmpty()) }
    var customAmt by remember { mutableStateOf("") }
    var customNote by remember { mutableStateOf("") }

    fun openUpi(payee: Member, amountMinor: Long) {
        val uriStr = runCatching { UpiEngine.buildUpiUri(payee.upiId, payee.name, amountMinor, "SplitSheet $ledgerName") }.getOrNull()
        if (uriStr == null) {
            onMessage("Invalid UPI ID for ${payee.name}")
            return
        }
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(uriStr)))
        } catch (_: ActivityNotFoundException) {
            onMessage("No UPI app installed — use QR or copy summary")
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.canvas
    ) {
        Column(modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text("Settle up", style = MaterialTheme.typography.headlineSmall, color = colors.ink)
            Text(ledgerName, style = MaterialTheme.typography.bodySmall, color = colors.secondary)
            Spacer(Modifier.height(14.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                val tabs = buildList {
                    add(SettleTab.ALL)
                    if (selectedExpenseIds.isNotEmpty()) add(SettleTab.SELECTED)
                    add(SettleTab.PARTIAL)
                }
                tabs.forEach { t ->
                    val sel = t == tab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) colors.ink else colors.surface,
                        border = BorderStroke(0.5.dp, colors.hairline),
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { tab = t }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(t.label, style = MaterialTheme.typography.labelSmall, color = if (sel) colors.canvas else colors.secondary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(modifier = Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (tab == SettleTab.PARTIAL) {
                    item {
                        Surface(shape = RoundedCornerShape(14.dp), color = colors.surface, border = BorderStroke(1.dp, colors.hairline)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("From", style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    members.forEach { m ->
                                        val sel = m.id == customFrom
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (sel) colors.accent else colors.canvas,
                                            border = BorderStroke(0.5.dp, colors.hairline),
                                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { customFrom = m.id }
                                        ) { Text(m.name, style = MaterialTheme.typography.labelSmall, color = if (sel) Color.White else colors.ink, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
                                    }
                                }
                                Text("To", style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    members.forEach { m ->
                                        val sel = m.id == customTo
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (sel) colors.accent else colors.canvas,
                                            border = BorderStroke(0.5.dp, colors.hairline),
                                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { customTo = m.id }
                                        ) { Text(m.name, style = MaterialTheme.typography.labelSmall, color = if (sel) Color.White else colors.ink, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) }
                                    }
                                }
                                OutlinedTextField(
                                    value = customAmt,
                                    onValueChange = { customAmt = it },
                                    label = { Text("Amount (${currency.symbol})") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = customNote,
                                    onValueChange = { customNote = it },
                                    label = { Text("Note (optional)") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                val minor = runCatching { BigDecimal(customAmt.trim()).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact() }.getOrDefault(0L)
                                Button(
                                    enabled = minor > 0L && customFrom != customTo,
                                    onClick = {
                                        onRecordSettlement(customFrom, customTo, minor, customNote.ifBlank { "Partial settlement" }, emptyList())
                                        customAmt = ""
                                        customNote = ""
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Record partial payment") }
                            }
                        }
                    }
                } else if (transfers.isEmpty()) {
                    item {
                        Surface(shape = RoundedCornerShape(14.dp), color = colors.surface, border = BorderStroke(1.dp, colors.hairline), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("All settled up", style = MaterialTheme.typography.titleSmall, color = colors.ink)
                                Text("Zero pending transfers in this view.", style = MaterialTheme.typography.bodySmall, color = colors.secondary)
                            }
                        }
                    }
                } else {
                    items(transfers, key = { "${it.fromMemberId}_${it.toMemberId}_${it.amountMinor}" }) { t ->
                        val from = memberMap[t.fromMemberId]
                        val to = memberMap[t.toMemberId]
                        Surface(shape = RoundedCornerShape(14.dp), color = colors.surface, border = BorderStroke(1.dp, colors.hairline), modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    if (from != null) MemberAvatar(from, size = 30.dp)
                                    Text("${from?.name ?: "Member"} → ${to?.name ?: "Member"}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium, color = colors.ink, modifier = Modifier.weight(1f))
                                    Text(currency.formatMinor(t.amountMinor), style = TabularAmountStyle.copy(fontWeight = FontWeight.SemiBold), color = colors.ink)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            val linked = if (tab == SettleTab.SELECTED) selectedExpenseIds.toList() else emptyList()
                                            onRecordSettlement(t.fromMemberId, t.toMemberId, t.amountMinor, "Settled via SplitSheet", linked)
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Check, null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text("Mark Paid", style = MaterialTheme.typography.labelMedium)
                                    }
                                    if (to != null && to.upiId.isNotBlank()) {
                                        OutlinedButton(onClick = { openUpi(to, t.amountMinor) }, shape = RoundedCornerShape(10.dp), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, null, modifier = Modifier.size(14.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("UPI", style = MaterialTheme.typography.labelMedium)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                runCatching { UpiEngine.buildUpiUri(to.upiId, to.name, t.amountMinor, "SplitSheet $ledgerName") }
                                                    .onSuccess { qrUri = "${to.name} · ${currency.formatMinor(t.amountMinor)}" to it }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                        ) { Icon(Icons.Rounded.QrCode2, contentDescription = "UPI QR", modifier = Modifier.size(18.dp)) }
                                    }
                                }
                            }
                        }
                    }
                }

                if (settlements.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(4.dp))
                        Text("Recorded settlements (${settlements.size})", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
                    }
                    items(settlements, key = { it.id }) { s ->
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${memberMap[s.fromMemberId]?.name ?: "?"} → ${memberMap[s.toMemberId]?.name ?: "?"}", style = MaterialTheme.typography.bodySmall, color = colors.ink)
                                if (s.note.isNotBlank()) Text(s.note, style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                            }
                            Text(currency.formatMinor(s.amountMinor), style = TabularAmountStyle, color = colors.positive)
                            IconButton(onClick = { onDeleteSettlement(s.id) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = colors.muted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)
            Spacer(Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val text = UpiEngine.formatWhatsAppSummary(ledgerName, transfers, memberMap, currency)
                    clipboard.setText(AnnotatedString(text))
                    onMessage("WhatsApp summary copied")
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(46.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Copy WhatsApp Summary")
            }
            Spacer(Modifier.height(10.dp))
        }
    }

    qrUri?.let { (caption, uri) ->
        val matrix = remember(uri) { UpiEngine.generateQrMatrix(uri, 256) }
        Dialog(onDismissRequest = { qrUri = null }) {
            Surface(shape = RoundedCornerShape(20.dp), color = colors.canvas, border = BorderStroke(1.dp, colors.hairline)) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(caption, style = MaterialTheme.typography.titleSmall, color = colors.ink)
                    Spacer(Modifier.height(14.dp))
                    if (matrix != null) {
                        Box(modifier = Modifier.size(220.dp).background(Color.White, RoundedCornerShape(12.dp)).padding(12.dp)) {
                            Canvas(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
                                val cellW = size.width / matrix.width
                                val cellH = size.height / matrix.height
                                for (y in 0 until matrix.height) {
                                    for (x in 0 until matrix.width) {
                                        if (matrix[x, y]) {
                                            drawRect(Color.Black, Offset(x * cellW, y * cellH), Size(cellW + 0.5f, cellH + 0.5f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { qrUri = null }) { Text("Close") }
                }
            }
        }
    }
}
