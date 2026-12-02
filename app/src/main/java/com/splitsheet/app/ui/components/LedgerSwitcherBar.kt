package com.splitsheet.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.splitsheet.app.model.Ledger
import com.splitsheet.app.ui.theme.LocalSplitSheetColors

@Composable
fun LedgerSwitcherBar(
    ledgers: List<Ledger>,
    activeLedger: Ledger?,
    canUndo: Boolean,
    onSelectLedger: (String) -> Unit,
    onNewLedger: () -> Unit,
    onUndo: () -> Unit,
    onOpenRecurring: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSplitSheetColors.current
    var menuOpen by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { menuOpen = true }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(
                    text = activeLedger?.name ?: "SplitSheet",
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = "Switch ledger",
                    tint = colors.secondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                ledgers.forEach { ledger ->
                    val active = ledger.id == activeLedger?.id
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = "${ledger.name} (${ledger.currency.symbol})",
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        trailingIcon = if (active) {
                            { Icon(Icons.Rounded.Check, null, tint = colors.accent, modifier = Modifier.size(16.dp)) }
                        } else null,
                        onClick = {
                            menuOpen = false
                            onSelectLedger(ledger.id)
                        }
                    )
                }
                HorizontalDivider(color = colors.hairline)
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Rounded.Add, null, tint = colors.accent, modifier = Modifier.size(18.dp)) },
                    text = { Text("New Ledger", color = colors.accentText, fontWeight = FontWeight.Medium) },
                    onClick = {
                        menuOpen = false
                        onNewLedger()
                    }
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (canUndo) {
                IconButton(onClick = onUndo) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", tint = colors.ink, modifier = Modifier.size(20.dp))
                }
            }
            IconButton(onClick = onOpenRecurring) {
                Icon(Icons.Rounded.Repeat, contentDescription = "Generate recurring", tint = colors.secondary, modifier = Modifier.size(20.dp))
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = colors.secondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}
