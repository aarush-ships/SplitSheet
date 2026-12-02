package com.splitsheet.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.splitsheet.app.model.Member
import com.splitsheet.app.ui.theme.LocalSplitSheetColors

@Composable
fun MemberAvatar(member: Member, size: Dp = 26.dp, modifier: Modifier = Modifier) {
    val palette = LocalSplitSheetColors.current.avatarColors(member.avatarColorIndex)
    val initials = remember(member.name) {
        val parts = member.name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "${parts.first()[0]}${parts.last()[0]}".uppercase()
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(palette.bg)
            .border(if (size >= 34.dp) 1.5.dp else 1.dp, palette.ring, CircleShape)
    ) {
        Text(
            text = initials,
            color = palette.fg,
            maxLines = 1,
            style = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.SemiBold,
                fontSize = (size.value * 0.40f).sp
            )
        )
    }
}
