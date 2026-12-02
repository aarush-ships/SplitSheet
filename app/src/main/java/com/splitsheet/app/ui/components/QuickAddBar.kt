package com.splitsheet.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.splitsheet.app.engine.QuickParseEngine
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.Member
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.TabularAmountStyle

private val DefaultPresets = listOf(
    "Monthly Rent" to "Monthly Rent 24000 #rent",
    "Wi-Fi Bill" to "Wi-Fi Bill 999 #subscriptions",
    "Groceries" to "Groceries 850 #groceries"
)

@Composable
fun QuickAddBar(
    members: List<Member>,
    currency: CurrencyCode,
    onSubmit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSplitSheetColors.current
    var input by remember { mutableStateOf("") }
    val trimmed = input.trim()
    val parsed = remember(trimmed, members) {
        if (trimmed.isNotEmpty()) QuickParseEngine.parse(trimmed, members) else null
    }
    val canSubmit = parsed != null && parsed.title.isNotBlank()

    fun commit() {
        if (!canSubmit) return
        onSubmit(trimmed)
        input = ""
    }

    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 12.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (input.isEmpty()) {
                        Text(
                            text = "Dinner 1240 by Riya 50/50 #dining",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.muted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = input,
                        onValueChange = { input = it },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.ink),
                        cursorBrush = SolidColor(colors.accent),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { commit() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (input.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear",
                        tint = colors.secondary,
                        modifier = Modifier.size(26.dp).clip(CircleShape).clickable { input = "" }.padding(4.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (canSubmit) colors.accent else colors.hairline)
                        .clickable(enabled = canSubmit, onClick = ::commit),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ArrowUpward,
                        contentDescription = "Add expense",
                        tint = if (canSubmit) Color.White else colors.muted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        AnimatedVisibility(visible = parsed != null) {
            parsed?.let { p ->
                val payer = members.firstOrNull { it.id == p.paidByMemberId }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (p.amountMinor > 0L) {
                        Surface(shape = RoundedCornerShape(8.dp), color = colors.surface, border = BorderStroke(0.5.dp, colors.hairline)) {
                            Text(
                                text = currency.formatMinor(p.amountMinor),
                                style = TabularAmountStyle.copy(fontWeight = FontWeight.SemiBold),
                                color = colors.ink,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    if (payer != null) {
                        Surface(shape = RoundedCornerShape(8.dp), color = colors.surface, border = BorderStroke(0.5.dp, colors.hairline)) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                MemberAvatar(payer, size = 16.dp)
                                Spacer(Modifier.width(5.dp))
                                Text(payer.name, style = MaterialTheme.typography.labelSmall, color = colors.ink)
                            }
                        }
                    }
                    CategoryPill(p.category)
                    SplitTypePill(p.splitType)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DefaultPresets.forEach { (label, template) ->
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = colors.surface,
                    border = BorderStroke(0.5.dp, colors.hairline),
                    modifier = Modifier.clip(RoundedCornerShape(999.dp)).clickable { input = template }
                ) {
                    Text(label, style = MaterialTheme.typography.labelSmall, color = colors.secondary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                }
            }
        }
    }
}
