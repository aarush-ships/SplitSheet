package com.splitsheet.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.splitsheet.app.model.ExpenseCategory
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.RecurrenceRule
import com.splitsheet.app.model.SplitType
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.PillColors

private val PillShape = RoundedCornerShape(8.dp)

@Composable
fun StatusPill(
    status: ExpenseStatus,
    modifier: Modifier = Modifier,
    labelOverride: String? = null,
    onClick: (() -> Unit)? = null
) {
    SemanticPill(labelOverride ?: status.label, LocalSplitSheetColors.current.statusPill(status), modifier, onClick = onClick)
}

@Composable
fun SplitTypePill(splitType: SplitType, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    SemanticPill(splitType.label, LocalSplitSheetColors.current.splitTypePill(splitType), modifier, onClick = onClick)
}

@Composable
fun CategoryPill(category: ExpenseCategory, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    SemanticPill(category.label, LocalSplitSheetColors.current.categoryPill(category), modifier, onClick = onClick)
}

@Composable
fun RecurrenceChip(recurrence: RecurrenceRule, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    if (recurrence == RecurrenceRule.NONE) return
    val colors = LocalSplitSheetColors.current
    SemanticPill(recurrence.label, PillColors(colors.surface, colors.secondary), modifier, borderColor = colors.hairline, onClick = onClick)
}

@Composable
private fun SemanticPill(
    label: String,
    colors: PillColors,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(PillShape)
            .background(colors.bg)
            .then(if (borderColor != null) Modifier.border(0.5.dp, borderColor, PillShape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = colors.fg,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
