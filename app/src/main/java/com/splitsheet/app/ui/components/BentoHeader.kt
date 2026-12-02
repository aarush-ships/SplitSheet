package com.splitsheet.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.splitsheet.app.engine.MonthlySummary
import com.splitsheet.app.model.CurrencyCode
import com.splitsheet.app.model.ExpenseStatus
import com.splitsheet.app.model.Member
import com.splitsheet.app.model.TransferSuggestion
import com.splitsheet.app.ui.theme.LocalSplitSheetColors
import com.splitsheet.app.ui.theme.TabularAmountStyle

@Composable
fun BentoHeader(
    currency: CurrencyCode,
    currentUserId: String,
    members: List<Member>,
    balances: Map<String, Long>,
    transfers: List<TransferSuggestion>,
    monthlySummary: MonthlySummary,
    onSettleUpClick: () -> Unit,
    onFilterPending: () -> Unit,
    onFilterFlagged: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalSplitSheetColors.current
    val memberMap = members.associateBy { it.id }
    val userNet = balances[currentUserId] ?: 0L

    val balanceHeadline = when {
        transfers.isEmpty() || userNet == 0L -> "All settled up"
        userNet > 0L -> {
            val topDebtor = transfers.firstOrNull { it.toMemberId == currentUserId }
            val who = topDebtor?.let { memberMap[it.fromMemberId]?.name }
            if (who != null && transfers.count { it.toMemberId == currentUserId } == 1) {
                "$who owes you"
            } else {
                "You are owed"
            }
        }
        else -> {
            val topCreditor = transfers.firstOrNull { it.fromMemberId == currentUserId }
            val who = topCreditor?.let { memberMap[it.toMemberId]?.name }
            if (who != null && transfers.count { it.fromMemberId == currentUserId } == 1) {
                "You owe $who"
            } else {
                "You owe"
            }
        }
    }

    val netColor = when {
        userNet > 0L -> colors.positive
        userNet < 0L -> colors.negative
        else -> colors.ink
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.width(236.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Net balance", style = MaterialTheme.typography.bodySmall, color = colors.secondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (userNet == 0L) currency.formatMinor(0L) else currency.formatMinor(kotlin.math.abs(userNet)),
                    style = TabularAmountStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
                    color = netColor,
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = balanceHeadline,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = onSettleUpClick,
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.accent, contentColor = Color.White),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text("Settle Up", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.width(196.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("This month", style = MaterialTheme.typography.bodySmall, color = colors.secondary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = currency.formatMinor(monthlySummary.totalSharedMinor),
                    style = TabularAmountStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    maxLines = 1
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Your share: ${currency.formatMinor(monthlySummary.userShareMinor)}",
                    style = TabularAmountStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Normal),
                    color = colors.secondary,
                    maxLines = 1
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.hairline),
            modifier = Modifier.width(196.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Action queue", style = MaterialTheme.typography.bodySmall, color = colors.secondary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(
                        status = ExpenseStatus.PENDING,
                        labelOverride = "${monthlySummary.pendingCount} Pending",
                        onClick = onFilterPending
                    )
                    StatusPill(
                        status = ExpenseStatus.FLAGGED,
                        labelOverride = "${monthlySummary.flaggedCount} Flagged",
                        onClick = onFilterFlagged
                    )
                }
            }
        }
    }
}
