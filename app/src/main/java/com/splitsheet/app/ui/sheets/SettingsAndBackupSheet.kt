package com.splitsheet.app.ui.sheets

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.ThemeMode
import com.splitsheet.app.ui.components.MemberAvatar
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAndBackupSheet(
    themeMode: ThemeMode,
    currency: CurrencyCode,
    ledgerName: String,
    members: List<Member>,
    onThemeModeChange: (ThemeMode) -> Unit,
    onCurrencyChange: (CurrencyCode) -> Unit,
    onAddMember: (name: String, upiId: String) -> Unit,
    onRemoveMember: (String) -> Unit,
    onExportJson: () -> String,
    onExportCsv: () -> String,
    onExportMarkdown: () -> String,
    onImportJson: suspend (String) -> Result<Unit>,
    onClearSampleData: () -> Unit,
    onMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSplitSheetColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var newName by remember { mutableStateOf("") }
    var newUpi by remember { mutableStateOf("") }
    var confirmClear by remember { mutableStateOf(false) }

    val slug = remember(ledgerName) { ledgerName.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "splitsheet" } }
    val stamp = remember { LocalDate.now().toString() }

    val jsonOut = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val ok = runCatching { writeSafText(context, uri, onExportJson()) }.isSuccess
            onMessage(if (ok) "JSON backup saved" else "Backup failed")
        }
    }
    val csvOut = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            val ok = runCatching { writeSafText(context, uri, onExportCsv()) }.isSuccess
            onMessage(if (ok) "CSV exported" else "CSV export failed")
        }
    }
    val mdOut = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/markdown")) { uri ->
        if (uri != null) scope.launch {
            val ok = runCatching { writeSafText(context, uri, onExportMarkdown()) }.isSuccess
            onMessage(if (ok) "Notion Markdown saved" else "Export failed")
        }
    }
    val jsonIn = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val payload = runCatching { readSafText(context, uri) }.getOrNull()
            if (payload == null) { onMessage("Could not read file"); return@launch }
            val res = onImportJson(payload)
            onMessage(if (res.isSuccess) "Backup restored" else "Invalid backup JSON")
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = colors.canvas) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Settings & backup", style = MaterialTheme.typography.headlineSmall, color = colors.ink)

            Text("Appearance", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m ->
                    val sel = m == themeMode
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) colors.ink else colors.surface,
                        border = BorderStroke(0.5.dp, colors.hairline),
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { onThemeModeChange(m) }
                    ) {
                        Text(m.label, style = MaterialTheme.typography.labelMedium, color = if (sel) colors.canvas else colors.secondary, modifier = Modifier.padding(vertical = 9.dp, horizontal = 12.dp))
                    }
                }
            }

            Text("Currency", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CurrencyCode.entries.forEach { c ->
                    val sel = c == currency
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) colors.accent else colors.surface,
                        border = BorderStroke(0.5.dp, colors.hairline),
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { onCurrencyChange(c) }
                    ) {
                        Text("${c.symbol} ${c.name}", style = MaterialTheme.typography.labelSmall, color = if (sel) Color.White else colors.ink, modifier = Modifier.padding(vertical = 9.dp, horizontal = 8.dp))
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)

            Text("Members (${members.size})", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            members.forEach { m ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    MemberAvatar(m, size = 28.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(if (m.isCurrentUser) "${m.name} (You)" else m.name, style = MaterialTheme.typography.bodyMedium, color = colors.ink)
                        if (m.upiId.isNotBlank()) Text(m.upiId, style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                    }
                    if (!m.isCurrentUser && members.size > 1) {
                        IconButton(onClick = { onRemoveMember(m.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = colors.negative, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = newName, onValueChange = { newName = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.weight(1f))
                OutlinedTextField(value = newUpi, onValueChange = { newUpi = it }, label = { Text("UPI ID") }, singleLine = true, modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    if (newName.isNotBlank()) {
                        onAddMember(newName.trim(), newUpi.trim())
                        newName = ""
                        newUpi = ""
                    }
                }) { Icon(Icons.Rounded.Add, contentDescription = "Add member", tint = colors.accent) }
            }

            HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)

            Text("Export & backup", style = MaterialTheme.typography.labelMedium, color = colors.secondary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { jsonOut.launch("$slug-backup-$stamp.json") }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.Download, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("JSON")
                }
                OutlinedButton(onClick = { jsonIn.launch(arrayOf("application/json", "text/plain", "*/*")) }, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.FileUpload, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Restore")
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { csvOut.launch("$slug-$stamp.csv") }, modifier = Modifier.weight(1f)) { Text("Export CSV") }
                OutlinedButton(onClick = { mdOut.launch("$slug-$stamp.md") }, modifier = Modifier.weight(1f)) { Text("Notion .md") }
            }

            OutlinedButton(
                onClick = { confirmClear = true },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.negative),
                modifier = Modifier.fillMaxWidth()
            ) { Text("Clear sample data") }

            Spacer(Modifier.height(10.dp))
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear ledger data?") },
            text = { Text("Removes all expenses and settlements in this ledger. You can undo right after.") },
            confirmButton = {
                Button(onClick = { confirmClear = false; onClearSampleData() }, colors = ButtonDefaults.buttonColors(containerColor = colors.negative, contentColor = Color.White)) { Text("Clear") }
            },
            dismissButton = { TextButton(onClick = { confirmClear = false }) { Text("Cancel") } }
        )
    }
}

private suspend fun writeSafText(context: Context, uri: Uri, text: String) = withContext(Dispatchers.IO) {
    context.contentResolver.openOutputStream(uri, "wt")?.use { out ->
        out.write(text.toByteArray(Charsets.UTF_8))
        out.flush()
    } ?: error("Cannot write stream")
}

private suspend fun readSafText(context: Context, uri: Uri): String = withContext(Dispatchers.IO) {
    context.contentResolver.openInputStream(uri)?.use { it.bufferedReader(Charsets.UTF_8).readText() } ?: error("Cannot read stream")
}
