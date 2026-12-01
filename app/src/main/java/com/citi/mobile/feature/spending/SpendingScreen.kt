package com.citi.mobile.feature.spending

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.citi.mobile.data.money
import com.citi.mobile.ui.components.CitiCard
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiLogoBlue
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiOnDarkMuted
import com.citi.mobile.ui.theme.CitiOutline
import com.citi.mobile.ui.theme.CitiPositive
import com.citi.mobile.ui.theme.CitiPositiveTint
import com.citi.mobile.ui.theme.CitiSurface
import com.citi.mobile.ui.theme.CitiWarning
import com.citi.mobile.ui.theme.CitiWarningTint

@Composable
fun SpendingScreen(onBack: () -> Unit) {
    var month by rememberSaveable { mutableStateOf(SpendingMonth.NOVEMBER) }
    var expanded by rememberSaveable(month) { mutableStateOf<String?>(null) }
    val summary = remember(month) { spendingSummary(month) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            CitiTopBar(title = "Spending", onNavigate = onBack) {
                MonthPicker(month, onSelect = { month = it })
                Spacer(Modifier.width(8.dp))
            }
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp),
            ) {
                Spacer(Modifier.height(8.dp))
                SpendingHero(summary)
                Row(
                    Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("By category", style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp), color = CitiInk)
                    Text("vs. last month", style = MaterialTheme.typography.labelMedium, color = CitiInkMuted)
                }
                CitiCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        summary.rows.forEachIndexed { index, row ->
                            CategoryRowItem(
                                row = row,
                                previousLabel = summary.month.previousLabel,
                                monthLabel = summary.month.label,
                                expanded = expanded == row.name,
                                onToggle = { expanded = if (expanded == row.name) null else row.name },
                            )
                            if (index < summary.rows.lastIndex) HorizontalDivider(color = CitiDivider)
                        }
                    }
                }
                Text(
                    "Tap a category to compare it with ${summary.month.previousLabel}.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CitiInkMuted,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun MonthPicker(month: SpendingMonth, onSelect: (SpendingMonth) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(
            onClick = { open = true },
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, CitiOutline),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 14.dp, end = 10.dp),
            modifier = Modifier.height(40.dp),
        ) {
            Text(month.label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp), color = CitiInk)
            Spacer(Modifier.width(4.dp))
            Icon(
                Icons.Filled.KeyboardArrowDown,
                contentDescription = "Choose month",
                tint = CitiInk,
                modifier = Modifier.size(18.dp).rotate(if (open) 180f else 0f),
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = CitiSurface) {
            SpendingMonth.entries.forEach { m ->
                DropdownMenuItem(
                    text = {
                        Text(
                            m.label,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (m == month) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (m == month) CitiBlue else CitiInk,
                        )
                    },
                    trailingIcon = {
                        if (m == month) Icon(Icons.Filled.Check, contentDescription = null, tint = CitiBlue)
                    },
                    onClick = {
                        onSelect(m)
                        open = false
                    },
                )
            }
        }
    }
}

@Composable
private fun SpendingHero(summary: SpendingSummary) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.linearGradient(listOf(CitiNavy, CitiLogoBlue)))
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text("You spent in ${summary.month.label}", style = MaterialTheme.typography.labelMedium, color = CitiOnDarkMuted)
        Text(
            money(summary.total),
            style = MaterialTheme.typography.displayMedium.copy(fontSize = 40.sp, letterSpacing = (-1).sp),
            color = CitiSurface,
        )
        val (pillBg, pillFg) = if (summary.spentLess) CitiPositiveTint to CitiPositive else CitiWarningTint to CitiWarning
        Text(
            summary.differenceLabel,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            color = pillFg,
            modifier = Modifier
                .clip(RoundedCornerShape(10.dp))
                .background(pillBg)
                .padding(horizontal = 10.dp, vertical = 6.dp),
        )
        Row(
            Modifier
                .padding(top = 4.dp)
                .fillMaxWidth()
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .semantics { contentDescription = "Spending split by category" },
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            summary.rows.filter { it.share > 0f }.forEach { row ->
                Box(Modifier.weight(row.share).fillMaxHeight().background(row.color))
            }
        }
    }
}

private fun Color.tint(): Color = copy(alpha = 0.12f).compositeOver(CitiSurface)

@Composable
private fun CategoryRowItem(
    row: CategoryRow,
    previousLabel: String,
    monthLabel: String,
    expanded: Boolean,
    onToggle: () -> Unit,
) {
    val progress by animateFloatAsState(row.share, label = "share")
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .animateContentSize()
            .padding(vertical = 14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(row.color.tint()),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(14.dp).clip(CircleShape).background(row.color))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(row.name, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp), color = CitiInk)
                    Text(money(row.amount), style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp), color = CitiInk)
                }
                ShareBar(progress, row.color)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${row.sharePercent}% of spending", style = MaterialTheme.typography.bodySmall, color = CitiInkMuted)
                    Text("${money(row.previous)} last mo.", style = MaterialTheme.typography.bodySmall, color = CitiInkMuted)
                }
            }
        }
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            CategoryDetail(row, monthLabel, previousLabel)
        }
    }
}

@Composable
private fun ShareBar(fraction: Float, color: Color) {
    Box(
        Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(CitiDivider),
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .fillMaxHeight()
                .clip(RoundedCornerShape(3.dp))
                .background(color),
        )
    }
}

@Composable
private fun CategoryDetail(row: CategoryRow, monthLabel: String, previousLabel: String) {
    val max = maxOf(row.amount, row.previous).takeIf { it > 0 } ?: 1.0
    val change = row.change
    val (icon, tint, text) = when {
        kotlin.math.abs(change) < 0.005 -> Triple(Icons.AutoMirrored.Filled.TrendingFlat, CitiInkMuted, "Same as $previousLabel")
        change < 0 -> Triple(
            Icons.AutoMirrored.Filled.TrendingDown,
            CitiPositive,
            "${money(change)} less than $previousLabel" + (row.changePercent?.let { " (${-it}% lower)" } ?: ""),
        )
        else -> Triple(
            Icons.AutoMirrored.Filled.TrendingUp,
            CitiWarning,
            "${money(change)} more than $previousLabel" + (row.changePercent?.let { " ($it% higher)" } ?: ""),
        )
    }
    Column(
        Modifier
            .padding(top = 14.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(row.color.copy(alpha = 0.06f).compositeOver(CitiSurface))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            "${row.name} was ${row.sharePercent}% of your $monthLabel spending",
            style = MaterialTheme.typography.labelMedium,
            color = CitiInk,
        )
        CompareBar(monthLabel, row.amount, (row.amount / max).toFloat(), row.color)
        CompareBar(previousLabel, row.previous, (row.previous / max).toFloat(), row.color.copy(alpha = 0.4f).compositeOver(CitiSurface))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, style = MaterialTheme.typography.labelMedium, color = tint, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CompareBar(label: String, amount: Double, fraction: Float, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = CitiInkMuted, modifier = Modifier.width(76.dp))
        Box(Modifier.weight(1f).height(8.dp)) {
            Box(
                Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(color),
            )
        }
        Text(
            money(amount),
            style = MaterialTheme.typography.bodySmall,
            color = CitiInk,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(76.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End,
        )
    }
}
