package com.splitsheet.app.ui.sheets

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PushPin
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.splitsheet.app.engine.SplitEngine
import com.splitsheet.app.model.AuditEntry
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.RecurrenceRule
import com.splitsheet.app.model.SplitType
import com.splitsheet.app.model.SubItem
import com.splitsheet.app.ui.components.CategoryPill
import com.splitsheet.app.ui.components.StatusPill
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.TabularAmountStyle
import java.io.File
import java.io.FileOutputStream
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Methods = listOf("UPI", "Cash", "Card", "NEFT")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseInspectorSheet(
    expense: Expense,
    members: List<Member>,
    currency: CurrencyCode,
    onSave: (Expense) -> Unit,
    onDelete: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSplitSheetColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(expense.id) { mutableStateOf(expense.title) }
    var amountText by remember(expense.id) { mutableStateOf(minorToInput(expense.amountMinor)) }
    var paidById by remember(expense.id) { mutableStateOf(expense.paidByMemberId) }
    var category by remember(expense.id) { mutableStateOf(expense.category) }
    var status by remember(expense.id) { mutableStateOf(expense.status) }
    var isPinned by remember(expense.id) { mutableStateOf(expense.isPinned) }
    var recurrence by remember(expense.id) { mutableStateOf(expense.recurrence) }
    var method by remember(expense.id) { mutableStateOf(expense.paymentMethod.ifBlank { "UPI" }) }
    var notes by remember(expense.id) { mutableStateOf(expense.notes) }
    var receiptPath by remember(expense.id) { mutableStateOf(expense.receiptPath) }
    var paidMinor by remember(expense.id) { mutableLongStateOf(expense.paidMinor) }
    var partialInput by remember { mutableStateOf("") }

    val subItems = remember(expense.id) { mutableStateListOf<SubItem>().apply { addAll(expense.subItems) } }
    var taxText by remember(expense.id) { mutableStateOf(minorToInput(expense.taxMinor)) }
    var tipText by remember(expense.id) { mutableStateOf(minorToInput(expense.tipMinor)) }
    var lineLabel by remember { mutableStateOf("") }
    var lineAmt by remember { mutableStateOf("") }

    var receiptBmp by remember { mutableStateOf<Bitmap?>(null) }
    var zoomOpen by remember { mutableStateOf(false) }

    LaunchedEffect(receiptPath) {
        receiptBmp = receiptPath?.let { p ->
            withContext(Dispatchers.IO) { File(p).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) } }
        }
    }

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                copyReceiptWebP(context, uri, expense.id)?.let { receiptPath = it }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.canvas
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Expense details", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                Row {
                    IconButton(onClick = { isPinned = !isPinned }) {
                        Icon(Icons.Rounded.PushPin, contentDescription = "Pin", tint = if (isPinned) colors.accent else colors.muted, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = { onDelete(expense.id); onDismiss() }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.negative, modifier = Modifier.size(20.dp))
                    }
                }
            }

            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (${currency.symbol})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = TabularAmountStyle,
                    modifier = Modifier.weight(1f)
                )
                Surface(shape = RoundedCornerShape(10.dp), color = colors.surface, border = BorderStroke(0.5.dp, colors.hairline), modifier = Modifier.align(Alignment.CenterVertically)) {
                    Text(LocalDate.ofEpochDay(expense.dateEpochDay).toString(), style = TabularAmountStyle, color = colors.secondary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp))
                }
            }

            Text("Status", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ExpenseStatus.entries.forEach { s ->
                    StatusPill(
                        status = s,
                        modifier = Modifier.then(if (s == status) Modifier else Modifier),
                        onClick = { status = s }
                    )
                }
            }

            Text("Category", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ExpenseCategory.entries.forEach { c -> CategoryPill(c, onClick = { category = c }) }
            }

            Text("Recurrence & payment method", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                RecurrenceRule.entries.forEach { r ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (recurrence == r) colors.accent else colors.surface,
                        border = BorderStroke(0.5.dp, colors.hairline),
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { recurrence = r }
                    ) {
                        Text(r.label, style = MaterialTheme.typography.labelSmall, color = if (recurrence == r) Color.White else colors.secondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
                Methods.forEach { m ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (method == m) colors.ink else colors.surface,
                        border = BorderStroke(0.5.dp, colors.hairline),
                        modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable { method = m }
                    ) {
                        Text(m, style = MaterialTheme.typography.labelSmall, color = if (method == m) colors.canvas else colors.secondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)

            Text("Partial payment logger", style = MaterialTheme.typography.labelLarge, color = colors.ink)
            val totalNow = parseInputMinor(amountText)
            Text("Paid: ${currency.formatMinor(paidMinor)} / ${currency.formatMinor(totalNow)}", style = TabularAmountStyle, color = colors.secondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = partialInput,
                    onValueChange = { partialInput = it },
                    label = { Text("Add payment") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = {
                    val add = parseInputMinor(partialInput)
                    if (add > 0L) {
                        paidMinor = (paidMinor + add).coerceAtMost(totalNow.coerceAtLeast(paidMinor + add))
                        status = if (totalNow > 0L && paidMinor >= totalNow) ExpenseStatus.SETTLED else ExpenseStatus.PARTIAL
                        partialInput = ""
                    }
                }) { Text("Log") }
            }

            HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)

            Text("Itemized receipt lines (${subItems.size})", style = MaterialTheme.typography.labelLarge, color = colors.ink)
            subItems.forEachIndexed { idx, item ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(item.label, style = MaterialTheme.typography.bodySmall, color = colors.ink, modifier = Modifier.weight(1f))
                    Text(currency.formatMinor(item.amountMinor), style = TabularAmountStyle, color = colors.secondary)
                    IconButton(onClick = { subItems.removeAt(idx) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = colors.muted, modifier = Modifier.size(16.dp))
                    }
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = lineLabel, onValueChange = { lineLabel = it }, label = { Text("Item") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = lineAmt, onValueChange = { lineAmt = it }, label = { Text("Amt") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.width(92.dp))
                IconButton(onClick = {
                    val amt = parseInputMinor(lineAmt)
                    if (lineLabel.isNotBlank() && amt > 0L) {
                        subItems.add(SubItem(UUID.randomUUID().toString(), lineLabel.trim(), amt, members.map { it.id }))
                        lineLabel = ""
                        lineAmt = ""
                    }
                }) { Icon(Icons.Rounded.Add, contentDescription = "Add line", tint = colors.accent) }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = taxText, onValueChange = { taxText = it }, label = { Text("Tax") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                OutlinedTextField(value = tipText, onValueChange = { tipText = it }, label = { Text("Tip") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
            }

            HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Receipt photo", style = MaterialTheme.typography.labelLarge, color = colors.ink)
                TextButton(onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) {
                    Icon(Icons.Rounded.Image, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (receiptPath == null) "Attach" else "Replace")
                }
            }
            receiptBmp?.let { bmp ->
                Box(modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp)).clickable { zoomOpen = true }) {
                    Image(bitmap = bmp.asImageBitmap(), contentDescription = "Receipt", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth())
                }
            }

            OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, minLines = 2, modifier = Modifier.fillMaxWidth())

            if (expense.auditLog.isNotEmpty()) {
                Text("History", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
                expense.auditLog.takeLast(4).forEach { entry ->
                    Text("• ${entry.message}", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                }
            }

            Button(
                onClick = {
                    val taxMinor = parseInputMinor(taxText)
                    val tipMinor = parseInputMinor(tipText)
                    val finalAmount = if (subItems.isNotEmpty()) subItems.sumOf { it.amountMinor } + taxMinor + tipMinor else parseInputMinor(amountText)
                    val memberIds = members.map { it.id }
                    val finalAllocs = if (subItems.isNotEmpty()) {
                        SplitEngine.computeItemizedSplit(subItems.toList(), taxMinor, tipMinor, memberIds, paidById)
                    } else if (finalAmount != expense.amountMinor) {
                        SplitEngine.computeSplit(finalAmount, expense.splitType, memberIds, payerId = paidById)
                    } else {
                        expense.allocations
                    }
                    val now = System.currentTimeMillis()
                    onSave(
                        expense.copy(
                            title = title.trim().ifEmpty { "Expense" },
                            amountMinor = finalAmount,
                            paidByMemberId = paidById,
                            category = category,
                            status = status,
                            allocations = finalAllocs,
                            subItems = subItems.toList(),
                            taxMinor = taxMinor,
                            tipMinor = tipMinor,
                            isPinned = isPinned,
                            recurrence = recurrence,
                            receiptPath = receiptPath,
                            notes = notes.trim(),
                            paymentMethod = method,
                            paidMinor = paidMinor,
                            auditLog = expense.auditLog + AuditEntry(now, "Edited details"),
                            updatedAtMs = now
                        )
                    )
                    onDismiss()
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Save changes", fontWeight = FontWeight.SemiBold) }

            Spacer(Modifier.height(10.dp))
        }
    }

    if (zoomOpen && receiptBmp != null) {
        Dialog(onDismissRequest = { zoomOpen = false }) {
            Surface(shape = RoundedCornerShape(16.dp), color = colors.canvas) {
                Image(bitmap = receiptBmp!!.asImageBitmap(), contentDescription = "Receipt full", contentScale = ContentScale.Fit, modifier = Modifier.fillMaxWidth().padding(8.dp))
            }
        }
    }
}

private suspend fun copyReceiptWebP(context: Context, uri: Uri, expenseId: String): String? = withContext(Dispatchers.IO) {
    runCatching {
        val dir = File(context.filesDir, "receipts").apply { mkdirs() }
        val safeId = expenseId.replace(Regex("[^A-Za-z0-9_-]"), "").ifEmpty { UUID.randomUUID().toString() }
        val target = File(dir, "$safeId.webp")
        val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return@runCatching null
        FileOutputStream(target).use { out ->
            val fmt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Bitmap.CompressFormat.WEBP_LOSSY else @Suppress("DEPRECATION") Bitmap.CompressFormat.WEBP
            bmp.compress(fmt, 80, out)
        }
        target.absolutePath
    }.getOrNull()
}

private fun minorToInput(minor: Long): String = if (minor == 0L) "" else "${minor / 100}.${(minor % 100).toString().padStart(2, '0')}"

private fun parseInputMinor(raw: String): Long =
    runCatching { BigDecimal(raw.trim()).movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact().coerceAtLeast(0L) }.getOrDefault(0L)
