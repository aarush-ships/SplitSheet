package com.splitsheet.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.splitsheet.app.model.LedgerViewTab
import com.splitsheet.app.ui.theme.LocalSplitSheetColors

private val OptionalColumns = listOf(
    "notes" to "Notes",
    "paymentMethod" to "Payment method",
    "netImpact" to "Your net impact"
)

@Composable
fun ViewTabsBar(
    activeTab: LedgerViewTab,
    searchQuery: String,
    hiddenColumns: Set<String>,
    onSelectTab: (LedgerViewTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleColumn: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSplitSheetColors.current
    var searchOpen by remember { mutableStateOf(searchQuery.isNotEmpty()) }
    var colMenuOpen by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LedgerViewTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) colors.ink else colors.surface,
                        border = BorderStroke(0.5.dp, if (selected) colors.ink else colors.hairline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectTab(tab) }
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) colors.canvas else colors.secondary,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = {
                    searchOpen = !searchOpen
                    if (!searchOpen) onSearchQueryChange("")
                },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                    contentDescription = "Search expenses",
                    tint = colors.secondary,
                    modifier = Modifier.size(19.dp)
                )
            }

            Box {
                IconButton(onClick = { colMenuOpen = true }, modifier = Modifier.size(36.dp)) {
                    Icon(Icons.Rounded.ViewColumn, contentDescription = "Columns", tint = colors.secondary, modifier = Modifier.size(19.dp))
                }
                DropdownMenu(expanded = colMenuOpen, onDismissRequest = { colMenuOpen = false }) {
                    OptionalColumns.forEach { (key, label) ->
                        val visible = key !in hiddenColumns
                        DropdownMenuItem(
                            text = { Text(label) },
                            trailingIcon = if (visible) {
                                { Icon(Icons.Rounded.Check, null, tint = colors.accent, modifier = Modifier.size(16.dp)) }
                            } else null,
                            onClick = { onToggleColumn(key) }
                        )
                    }
                }
            }
        }

        if (searchOpen) {
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.surface,
                border = BorderStroke(0.5.dp, colors.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Search, null, tint = colors.muted, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text("Filter by title, person, category, or note...", style = MaterialTheme.typography.bodySmall, color = colors.muted)
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.ink),
                            cursorBrush = SolidColor(colors.accent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
