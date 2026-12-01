package com.citi.mobile.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiBlueTint
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiOutline
import com.citi.mobile.ui.theme.CitiSurface

/** Full-width filled pill button in Citi blue. */
@Composable
fun CitiPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = CitiBlue,
    contentColor: Color = CitiSurface,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(26.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = CitiDivider,
            disabledContentColor = CitiInkMuted,
        ),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/** Full-width outlined pill button. */
@Composable
fun CitiSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: Color = CitiBlue,
    borderColor: Color = CitiOutline,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(26.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/** White rounded surface card used for list groups. */
@Composable
fun CitiCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = CardDefaults.cardColors(containerColor = CitiSurface, contentColor = CitiInk)
    val shape = MaterialTheme.shapes.large
    val border = BorderStroke(1.dp, CitiDivider)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = shape, colors = colors, border = border, content = content)
    } else {
        Card(modifier = modifier, shape = shape, colors = colors, border = border, content = content)
    }
}

enum class TopBarNav { BACK, CLOSE, NONE }

/**
 * Simple top bar: back/close icon, title, optional trailing actions.
 * [dark] = true renders white content for use on a navy header.
 */
@Composable
fun CitiTopBar(
    title: String,
    onNavigate: () -> Unit,
    modifier: Modifier = Modifier,
    nav: TopBarNav = TopBarNav.BACK,
    dark: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val fg = if (dark) CitiSurface else CitiInk
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 8.dp)
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        when (nav) {
            TopBarNav.BACK -> IconButton(onClick = onNavigate) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = fg)
            }
            TopBarNav.CLOSE -> IconButton(onClick = onNavigate) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = fg)
            }
            TopBarNav.NONE -> Box(Modifier.size(12.dp))
        }
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = fg,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        actions()
    }
}

/** Rounded-square avatar with a letter or icon, used for accounts and transactions. */
@Composable
fun InitialBadge(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = CitiBlueTint,
    foreground: Color = CitiNavy,
    size: Int = 40,
) {
    Box(
        modifier = modifier
            .size(size.dp)
            .clip(RoundedCornerShape((size / 4).dp))
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = foreground, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
    }
}

/** Uppercase small section label (e.g. "TODAY", "FROM"). */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier, color: Color = CitiInkMuted) {
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = color, modifier = modifier)
}

/** Placeholder body for screens not implemented yet. */
@Composable
fun ScreenStub(name: String, links: List<Pair<String, () -> Unit>>, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(name, style = MaterialTheme.typography.headlineSmall)
        Text("Screen not implemented yet.", style = MaterialTheme.typography.bodyMedium, color = CitiInkMuted)
        links.forEach { (label, action) -> CitiSecondaryButton(label, action) }
    }
}

@Composable
fun Dot(color: Color, size: Int = 8) {
    Box(Modifier.size(size.dp).clip(CircleShape).background(color))
}
