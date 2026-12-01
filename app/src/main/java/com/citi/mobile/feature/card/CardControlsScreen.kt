package com.citi.mobile.feature.card

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contactless
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.citi.mobile.data.MockBank
import com.citi.mobile.ui.components.CitiLogo
import com.citi.mobile.ui.components.CitiPrimaryButton
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiBlueTint
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiInkSubtle
import com.citi.mobile.ui.theme.CitiLogoBlue
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiOnDarkMuted
import com.citi.mobile.ui.theme.CitiOutline
import com.citi.mobile.ui.theme.CitiRed
import com.citi.mobile.ui.theme.CitiSky
import com.citi.mobile.ui.theme.CitiSurface
import com.citi.mobile.ui.theme.CitiWarning
import com.citi.mobile.ui.theme.CitiWarningBorder
import com.citi.mobile.ui.theme.CitiWarningTint

private val ChipLight = Color(0xFFE9D9A8)
private val ChipDark = Color(0xFFBFA25A)
private val LockedCardTop = Color(0xFF4A5068)
private val LockedCardBottom = Color(0xFF2B3047)

@Composable
fun CardControlsScreen(onBack: () -> Unit) {
    var state by remember { mutableStateOf(CardControlsState()) }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize()) {
                CitiTopBar(title = MockBank.card.name, onNavigate = onBack)
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 32.dp),
                ) {
                    CreditCardVisual(state)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionTile(
                            label = state.lockLabel,
                            icon = if (state.locked) Icons.Outlined.LockOpen else Icons.Outlined.Lock,
                            active = state.locked,
                            onClick = { state = state.toggleLock() },
                            modifier = Modifier.weight(1f),
                        )
                        ActionTile(
                            label = state.detailsLabel,
                            icon = if (state.showDetails) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            active = false,
                            onClick = { state = state.toggleDetails() },
                            modifier = Modifier.weight(1f),
                        )
                        ActionTile(
                            label = "Report lost",
                            icon = Icons.Outlined.ReportProblem,
                            active = false,
                            onClick = { state = state.openReport() },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(Modifier.height(24.dp))
                    Text("Where it works", style = MaterialTheme.typography.titleMedium, fontSize = 17.sp)
                    Spacer(Modifier.height(10.dp))
                    WhiteGroup {
                        if (state.locked) {
                            Row(
                                Modifier.padding(top = 12.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Outlined.Lock, null, tint = CitiInkMuted, modifier = Modifier.size(14.dp))
                                Text(
                                    if (state.cancelled) "A replacement card is on its way" else "Unlock your card to change these settings",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CitiInkMuted,
                                )
                            }
                        }
                        MockBank.cardSettings.forEachIndexed { i, setting ->
                            SettingRow(
                                label = setting.label,
                                hint = setting.hint,
                                checked = state.isOn(setting),
                                enabled = !state.locked,
                                onToggle = { state = state.flip(setting.id) },
                            )
                            if (i < MockBank.cardSettings.lastIndex) HorizontalDivider(color = CitiDivider)
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                        Text(
                            "Monthly spending limit",
                            style = MaterialTheme.typography.titleMedium,
                            fontSize = 17.sp,
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            CardControlsState.wholeDollars(state.limit),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    WhiteGroup(Modifier.padding(vertical = 12.dp)) {
                        SpendingLimitSlider(
                            limit = state.limit,
                            enabled = !state.cancelled,
                            onChange = { state = state.withLimit(it) },
                        )
                        Row(Modifier.fillMaxWidth()) {
                            Text(
                                CardControlsState.wholeDollars(MockBank.CARD_LIMIT_MIN),
                                style = MaterialTheme.typography.bodySmall,
                                color = CitiInkMuted,
                            )
                            Text(
                                "${CardControlsState.wholeDollars(MockBank.CARD_MONTH_SPENT)} spent",
                                style = MaterialTheme.typography.bodySmall,
                                color = CitiInkMuted,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                CardControlsState.wholeDollars(MockBank.CARD_LIMIT_MAX),
                                style = MaterialTheme.typography.bodySmall,
                                color = CitiInkMuted,
                            )
                        }
                        if (state.limitBelowSpent) {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CitiWarningTint)
                                    .border(1.dp, CitiWarningBorder, RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Outlined.Info, null, tint = CitiWarning, modifier = Modifier.size(18.dp))
                                Text(
                                    "You've already spent more than this limit this month. New purchases will be declined.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CitiInk,
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = state.reported,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(16.dp),
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(CitiNavy)
                        .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "Card cancelled. Replacement on its way.",
                        color = CitiSurface,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = { state = state.dismissReported() }) {
                        Text("OK", color = CitiSky, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (state.reporting) {
        ReportLostSheet(
            onConfirm = { state = state.confirmReport() },
            onDismiss = { state = state.closeReport() },
        )
    }
}

@Composable
private fun CreditCardVisual(state: CardControlsState) {
    val cardAlpha by animateFloatAsState(if (state.cancelled) 0.55f else 1f, label = "cardAlpha")
    val top by animateColorAsState(if (state.locked) LockedCardTop else CitiNavy, label = "cardTop")
    val bottom by animateColorAsState(if (state.locked) LockedCardBottom else CitiBlue, label = "cardBottom")
    val mid by animateColorAsState(if (state.locked) LockedCardBottom else CitiLogoBlue, label = "cardMid")
    val shape = RoundedCornerShape(22.dp)

    Box(
        Modifier
            .fillMaxWidth()
            .height(210.dp)
            .alpha(cardAlpha)
            .clip(shape)
            .background(Brush.linearGradient(listOf(top, mid, bottom), start = Offset.Zero, end = Offset.Infinite)),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val r = size.height * 0.85f
            drawCircle(
                color = Color.White.copy(alpha = 0.07f),
                radius = r,
                center = Offset(size.width + r * 0.15f, size.height + r * 0.1f),
                style = Stroke(width = 40.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = r * 0.55f,
                center = Offset(size.width + r * 0.15f, size.height + r * 0.1f),
                style = Stroke(width = 18.dp.toPx()),
            )
        }
        Column(Modifier.fillMaxSize().padding(22.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                CitiLogo(onDark = true, height = 26.dp)
                Spacer(Modifier.weight(1f))
                Text(
                    "DOUBLE CASH",
                    color = CitiSky,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.2.sp,
                )
            }
            Row(Modifier.padding(top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(width = 42.dp, height = 31.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Brush.linearGradient(listOf(ChipLight, ChipDark))),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val line = ChipDark.copy(alpha = 0.7f)
                        val w = size.width
                        val h = size.height
                        drawLine(line, Offset(0f, h / 3), Offset(w, h / 3), 1.dp.toPx())
                        drawLine(line, Offset(0f, 2 * h / 3), Offset(w, 2 * h / 3), 1.dp.toPx())
                        drawLine(line, Offset(w / 2, 0f), Offset(w / 2, h), 1.dp.toPx())
                    }
                }
                Spacer(Modifier.width(12.dp))
                Icon(
                    Icons.Outlined.Contactless,
                    contentDescription = null,
                    tint = CitiSurface.copy(alpha = 0.85f),
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            Text(
                state.cardNumber,
                color = CitiSurface,
                fontFamily = FontFamily.Monospace,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                CardMeta(MockBank.customer.fullName.uppercase())
                CardMeta("EXP ${state.expiry}")
                CardMeta("CVV ${state.cvv}")
            }
        }
        if (state.locked) {
            Row(
                Modifier
                    .fillMaxSize()
                    .background(CitiNavy.copy(alpha = 0.55f)),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.Lock, null, tint = CitiSurface, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (state.cancelled) "Card cancelled" else "Card locked",
                    color = CitiSurface,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

@Composable
private fun CardMeta(text: String) {
    Text(text, color = CitiOnDarkMuted, fontSize = 12.sp, letterSpacing = 0.4.sp)
}

@Composable
private fun ActionTile(
    label: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(if (active) CitiBlue else CitiSurface, label = "tileBg")
    val fg = if (active) CitiSurface else CitiInk
    Column(
        modifier
            .heightIn(min = 72.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .border(1.dp, if (active) CitiBlue else CitiDivider, RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
    ) {
        Icon(icon, contentDescription = null, tint = if (active) CitiSurface else CitiBlue, modifier = Modifier.size(22.dp))
        Text(label, color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun WhiteGroup(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CitiSurface)
            .border(1.dp, CitiDivider, RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .then(modifier),
    ) { content() }
}

@Composable
private fun SettingRow(
    label: String,
    hint: String,
    checked: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable(enabled = enabled, role = Role.Switch, onClick = onToggle)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall, fontSize = 15.sp)
            Text(hint, style = MaterialTheme.typography.bodySmall, color = CitiInkMuted)
        }
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = CitiSurface,
                checkedTrackColor = CitiBlue,
                checkedBorderColor = CitiBlue,
                uncheckedThumbColor = CitiSurface,
                uncheckedTrackColor = CitiOutline,
                uncheckedBorderColor = CitiOutline,
                disabledUncheckedThumbColor = CitiSurface,
                disabledUncheckedTrackColor = CitiDivider,
                disabledUncheckedBorderColor = CitiDivider,
            ),
        )
    }
}

@Composable
private fun SpendingLimitSlider(limit: Double, enabled: Boolean, onChange: (Double) -> Unit) {
    val min = MockBank.CARD_LIMIT_MIN
    val max = MockBank.CARD_LIMIT_MAX
    val spentFraction = ((MockBank.CARD_MONTH_SPENT - min) / (max - min)).toFloat()
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // Thumb radius inset so the marker aligns with the slider's track.
        val inset = 10.dp
        val trackWidth = maxWidth - inset * 2
        Slider(
            value = limit.toFloat(),
            onValueChange = { onChange(it.toDouble()) },
            enabled = enabled,
            valueRange = min.toFloat()..max.toFloat(),
            steps = CardControlsState.sliderSteps,
            colors = SliderDefaults.colors(
                thumbColor = CitiBlue,
                activeTrackColor = CitiBlue,
                inactiveTrackColor = CitiBlueTint,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
        )
        Box(
            Modifier
                .align(Alignment.CenterStart)
                .offset(x = inset + trackWidth * spentFraction - 1.dp)
                .size(width = 2.dp, height = 18.dp)
                .clip(RoundedCornerShape(1.dp))
                .background(CitiInkSubtle),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportLostSheet(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CitiSurface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text("Report card lost or stolen?", style = MaterialTheme.typography.headlineSmall, fontSize = 22.sp)
            Text(
                "We'll cancel card •••• ${MockBank.card.last4} right away and mail a replacement in 3–5 business days. " +
                    "Recurring charges will move to the new card.",
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 15.sp,
                color = CitiInkMuted,
            )
            CitiPrimaryButton(
                text = "Cancel card and send new one",
                onClick = onConfirm,
                containerColor = CitiRed,
            )
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("Not now", color = CitiBlue, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
