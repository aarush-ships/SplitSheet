package com.splitsheet.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.splitsheet.app.model.AuditEntry
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Expense
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.RecurrenceRule
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.TabularAmountStyle
import java.time.LocalDate
import java.util.UUID

@Composable
fun RecurringGeneratorDialog(
    expenses: List<Expense>,
    members: List<Member>,
    currency: CurrencyCode,
    onGenerate: (List<Expense>) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalSplitSheetColors.current
    val recurring = remember(expenses) { expenses.filter { it.recurrence != RecurrenceRule.NONE } }
    val memberMap = remember(members) { members.associateBy { it.id } }
    val checked = remember(recurring) { mutableStateMapOf<String, Boolean>().apply { recurring.forEach { put(it.id, true) } } }
    val count = checked.values.count { it }

    Dialog(onDismissRequest = onDismiss) {
        Surface(shape = RoundedCornerShape(20.dp), color = colors.canvas, border = BorderStroke(1.dp, colors.hairline), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Generate recurring bills", style = MaterialTheme.typography.titleMedium, color = colors.ink)
                Spacer(Modifier.height(4.dp))
                Text("Clone selected templates into today's date as Pending.", style = MaterialTheme.typography.bodySmall, color = colors.secondary)
                Spacer(Modifier.height(14.dp))

                if (recurring.isEmpty()) {
                    Text("No recurring expenses in this ledger yet.", style = MaterialTheme.typography.bodyMedium, color = colors.secondary, modifier = Modifier.padding(vertical = 16.dp))
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(recurring, key = { it.id }) { item ->
                            val isChecked = checked[item.id] == true
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable { checked[item.id] = !isChecked }.padding(vertical = 4.dp)
                            ) {
                                Checkbox(checked = isChecked, onCheckedChange = { checked[item.id] = it })
                                Spacer(Modifier.width(6.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, style = MaterialTheme.typography.bodyMedium, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${item.recurrence.label} · ${memberMap[item.paidByMemberId]?.name ?: ""}", style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                                }
                                Text(currency.formatMinor(item.amountMinor), style = TabularAmountStyle, color = colors.ink)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 0.5.dp, color = colors.hairline)
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Cancel", color = colors.secondary) }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        enabled = count > 0,
                        onClick = {
                            val now = System.currentTimeMillis()
                            val today = LocalDate.now().toEpochDay()
                            val clones = recurring.filter { checked[it.id] == true }.map { src ->
                                src.copy(
                                    id = UUID.randomUUID().toString(),
                                    dateEpochDay = today,
                                    status = ExpenseStatus.PENDING,
                                    paidMinor = 0L,
                                    allocations = src.allocations.map { it.copy(isSettled = it.memberId == src.paidByMemberId) },
                                    auditLog = listOf(AuditEntry(now, "Cloned from recurring template")),
                                    updatedAtMs = now
                                )
                            }
                            onGenerate(clones)
                            onDismiss()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White)
                    ) { Text("Clone ($count)") }
                }
            }
        }
    }
}
