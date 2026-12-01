package com.citi.mobile.feature.deposit

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.activity.compose.BackHandler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.citi.mobile.data.Account
import com.citi.mobile.data.MockBank
import com.citi.mobile.data.masked
import com.citi.mobile.data.money
import com.citi.mobile.ui.components.CitiPrimaryButton
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.TopBarNav
import com.citi.mobile.ui.theme.CitiBackground
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiBlueTint
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiError
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiInkSubtle
import com.citi.mobile.ui.theme.CitiLogoBlue
import com.citi.mobile.ui.theme.CitiOutline
import com.citi.mobile.ui.theme.CitiPositive
import com.citi.mobile.ui.theme.CitiPositiveTint
import com.citi.mobile.ui.theme.CitiSurface
import com.citi.mobile.ui.theme.CitiWarning
import com.citi.mobile.ui.theme.CitiWarningBorder
import com.citi.mobile.ui.theme.CitiWarningTint
import kotlinx.coroutines.delay

private val CheckPaper = Color(0xFFFBFAF6)
private val CheckPaperBorder = Color(0xFFE3DFD3)
private val CheckInk = Color(0xFFC9C3B1)
private const val PROCESSING_MS = 1400L

@Composable
fun DepositScreen(onClose: () -> Unit, onDone: () -> Unit) {
    var state by remember { mutableStateOf(DepositState()) }

    LaunchedEffect(state.phase) {
        if (state.phase == DepositPhase.PROCESSING) {
            delay(PROCESSING_MS)
            state = state.complete()
        }
    }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        AnimatedContent(targetState = state.phase == DepositPhase.DONE, label = "depositPhase") { done ->
            if (done) {
                DepositSuccess(
                    state = state,
                    onDone = onDone,
                    onAnother = { state = DepositState() },
                )
            } else {
                DepositForm(
                    state = state,
                    onChange = { state = it },
                    onClose = onClose,
                )
            }
        }
    }
}

@Composable
private fun DepositForm(state: DepositState, onChange: (DepositState) -> Unit, onClose: () -> Unit) {
    val processing = state.phase == DepositPhase.PROCESSING
    var confirmDiscard by remember { mutableStateOf(false) }
    BackHandler(enabled = state.hasDraft) { confirmDiscard = true }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            title = { Text("Discard this deposit?") },
            text = { Text("Your check photos and amount won't be saved.") },
            confirmButton = {
                TextButton(onClick = { confirmDiscard = false; onClose() }) {
                    Text("Discard", color = CitiError)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDiscard = false }) { Text("Keep editing", color = CitiBlue) }
            },
            containerColor = CitiSurface,
        )
    }
    Column(Modifier.fillMaxSize().imePadding()) {
        CitiTopBar(
            title = "Deposit a check",
            onNavigate = { if (state.hasDraft) confirmDiscard = true else onClose() },
            nav = TopBarNav.CLOSE,
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 8.dp, bottom = 16.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Text("Photos of your check", style = MaterialTheme.typography.titleSmall, fontSize = 15.sp, modifier = Modifier.weight(1f))
                Text("${state.photoCount} of 2", style = MaterialTheme.typography.labelMedium, color = CitiInkMuted)
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CaptureTile(
                    side = "front",
                    tip = "Tap to use camera",
                    captured = state.front,
                    enabled = !processing,
                    onClick = { onChange(state.toggleFront()) },
                    modifier = Modifier.weight(1f),
                )
                CaptureTile(
                    side = "back",
                    tip = "Endorse first",
                    captured = state.back,
                    enabled = !processing,
                    onClick = { onChange(state.toggleBack()) },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(22.dp))
            Text("Check amount", style = MaterialTheme.typography.titleSmall, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            AmountField(
                value = state.amountText,
                error = state.overLimit,
                enabled = !processing,
                onValueChange = { onChange(state.withAmount(it)) },
            )
            Spacer(Modifier.height(8.dp))
            if (state.overLimit) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.ErrorOutline, null, tint = CitiError, modifier = Modifier.size(14.dp))
                    Text(
                        "Amount is over your daily mobile deposit limit of ${money(MockBank.DAILY_DEPOSIT_LIMIT)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = CitiError,
                    )
                }
            } else {
                Text(
                    "Daily mobile deposit limit: ${money(MockBank.DAILY_DEPOSIT_LIMIT)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = CitiInkMuted,
                )
            }

            Spacer(Modifier.height(18.dp))
            Text("Deposit to", style = MaterialTheme.typography.titleSmall, fontSize = 15.sp)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(MockBank.checking, MockBank.savings).forEach { account ->
                    AccountOption(
                        account = account,
                        selected = account.id == state.accountId,
                        enabled = !processing,
                        onClick = { onChange(state.selectAccount(account.id)) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CitiWarningTint)
                    .border(1.dp, CitiWarningBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Outlined.Info, null, tint = CitiWarning, modifier = Modifier.size(20.dp))
                Text(
                    "Sign the back and write \"For mobile deposit at Citi only.\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = 13.sp,
                    color = CitiInk,
                )
            }
        }
        Box(Modifier.navigationBarsPadding().padding(16.dp)) {
            if (processing) {
                Button(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        disabledContainerColor = CitiBlue,
                        disabledContentColor = CitiSurface,
                    ),
                ) {
                    CircularProgressIndicator(color = CitiSurface, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.size(10.dp))
                    Text("Depositing…", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                CitiPrimaryButton(
                    text = state.ctaLabel,
                    onClick = { onChange(state.submit()) },
                    enabled = state.canSubmit,
                )
            }
        }
    }
}

@Composable
private fun CaptureTile(
    side: String,
    tip: String,
    captured: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .height(150.dp)
            .clip(shape)
            .background(if (captured) CitiBlueTint.copy(alpha = 0.5f) else CitiSurface)
            .then(
                if (captured) Modifier.border(2.dp, CitiBlue.copy(alpha = 0.45f), shape)
                else Modifier.dashedBorder(CitiInkSubtle, 18.dp)
            )
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        if (captured) {
            CheckIllustration(front = side == "front", modifier = Modifier.fillMaxWidth().height(80.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Filled.Check, null, tint = CitiPositive, modifier = Modifier.size(16.dp))
                Text(
                    "${side.replaceFirstChar { it.uppercase() }} · Retake",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CitiPositive,
                )
            }
        } else {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(CitiBlueTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.PhotoCamera, null, tint = CitiBlue, modifier = Modifier.size(24.dp))
            }
            Text("Capture $side", style = MaterialTheme.typography.titleSmall)
            Text(tip, style = MaterialTheme.typography.bodySmall, color = CitiInkMuted)
        }
    }
}

private fun Modifier.dashedBorder(color: Color, radius: androidx.compose.ui.unit.Dp) = drawBehind {
    val stroke = 2.dp.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(radius.toPx()),
        style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
    )
}

/** Stylized check photo drawn in Compose (no real camera in the demo). */
@Composable
private fun CheckIllustration(front: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CheckPaper)
            .border(1.dp, CheckPaperBorder, RoundedCornerShape(8.dp)),
    ) {
        Canvas(Modifier.fillMaxSize().padding(8.dp)) {
            if (front) drawCheckFront() else drawCheckBack()
        }
    }
}

private fun DrawScope.bar(x: Float, y: Float, w: Float, color: Color = CheckInk, h: Float = 3.dp.toPx()) {
    drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(h / 2))
}

private fun DrawScope.drawCheckFront() {
    val w = size.width
    val h = size.height
    bar(0f, 0f, w * 0.38f, CitiLogoBlue.copy(alpha = 0.55f))
    bar(w * 0.72f, 0f, w * 0.28f)
    bar(0f, h * 0.32f, w * 0.62f)
    drawRoundRect(
        CheckInk,
        Offset(w * 0.7f, h * 0.24f),
        Size(w * 0.3f, h * 0.22f),
        CornerRadius(2.dp.toPx()),
        style = Stroke(1.dp.toPx()),
    )
    bar(0f, h * 0.56f, w * 0.82f)
    bar(w * 0.55f, h * 0.76f, w * 0.45f, CitiLogoBlue.copy(alpha = 0.45f), 1.5.dp.toPx())
    bar(0f, h - 3.dp.toPx(), w * 0.7f, CheckInk.copy(alpha = 0.9f), 3.dp.toPx())
}

private fun DrawScope.drawCheckBack() {
    val w = size.width
    val h = size.height
    val left = w * 0.06f
    drawRect(CheckInk.copy(alpha = 0.18f), Offset(0f, 0f), Size(w * 0.42f, h))
    bar(left, h * 0.18f, w * 0.3f, CitiLogoBlue.copy(alpha = 0.6f), 2.dp.toPx())
    bar(left, h * 0.40f, w * 0.26f, CitiLogoBlue.copy(alpha = 0.45f), 2.dp.toPx())
    bar(left, h * 0.62f, w * 0.32f, CitiLogoBlue.copy(alpha = 0.45f), 2.dp.toPx())
    bar(w * 0.52f, h * 0.30f, w * 0.44f, CheckInk, 1.5.dp.toPx())
    bar(w * 0.52f, h * 0.55f, w * 0.44f, CheckInk, 1.5.dp.toPx())
    bar(w * 0.52f, h * 0.80f, w * 0.30f, CheckInk, 1.5.dp.toPx())
}

@Composable
private fun AmountField(value: String, error: Boolean, enabled: Boolean, onValueChange: (String) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    BackHandler(enabled = focused) { focusManager.clearFocus() }
    val amountStyle = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = CitiInk, fontFamily = MaterialTheme.typography.titleLarge.fontFamily)
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(CitiSurface)
            .border(if (error) 2.dp else 1.dp, if (error) CitiError else CitiOutline, shape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("$", style = amountStyle, color = CitiInkMuted)
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text("0.00", style = amountStyle, color = CitiInkSubtle)
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                enabled = enabled,
                singleLine = true,
                textStyle = amountStyle,
                cursorBrush = SolidColor(CitiBlue),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
            )
        }
    }
}

@Composable
private fun AccountOption(
    account: Account,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(if (selected) CitiBlueTint.copy(alpha = 0.45f) else CitiSurface)
            .border(2.dp, if (selected) CitiBlue else CitiDivider, shape)
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Text(
            account.name,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(masked(account.last4), style = MaterialTheme.typography.bodySmall, color = CitiInkMuted)
    }
}

@Composable
private fun DepositSuccess(state: DepositState, onDone: () -> Unit, onAnother: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(CitiSurface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 24.dp),
    ) {
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        ) {
            Box(
                Modifier.size(88.dp).clip(CircleShape).background(CitiPositiveTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Check, null, tint = CitiPositive, modifier = Modifier.size(44.dp))
            }
            Text(
                "Deposit received",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                "${money(state.amount)} to ${state.account.name}. We'll let you know when it clears.",
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 15.sp,
                color = CitiInkMuted,
                textAlign = TextAlign.Center,
            )
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(CitiBackground)
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                SummaryRow("Available", state.availability)
                HorizontalDivider(color = CitiDivider)
                SummaryRow("Reference", DepositState.REFERENCE)
            }
        }
        CitiPrimaryButton(text = "Done", onClick = onDone)
        TextButton(onClick = onAnother, modifier = Modifier.fillMaxWidth().padding(top = 8.dp).height(48.dp)) {
            Text("Deposit another check", color = CitiBlue, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = CitiInkMuted, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}
