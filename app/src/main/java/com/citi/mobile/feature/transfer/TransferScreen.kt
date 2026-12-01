package com.citi.mobile.feature.transfer

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.citi.mobile.data.MockBank
import com.citi.mobile.data.TransferPayee
import com.citi.mobile.data.masked
import com.citi.mobile.data.money
import com.citi.mobile.ui.components.CitiLogo
import com.citi.mobile.ui.components.CitiPrimaryButton
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.InitialBadge
import com.citi.mobile.ui.components.TopBarNav
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiBlueTint
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiError
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiOnDarkMuted
import com.citi.mobile.ui.theme.CitiOutline
import com.citi.mobile.ui.theme.CitiPositive
import com.citi.mobile.ui.theme.CitiPositiveTint
import com.citi.mobile.ui.theme.CitiSurface
import com.citi.mobile.ui.theme.CitiWarning
import com.citi.mobile.ui.theme.CitiWarningTint
import kotlinx.coroutines.delay

private const val SUBMIT_DELAY_MS = 1200L
private const val KEYBOARD_SETTLE_MS = 300L

@Composable
fun TransferScreen(initialPayeeId: String?, onClose: () -> Unit, onDone: () -> Unit) {
    var state by remember { mutableStateOf(TransferState.initial(initialPayeeId)) }

    BackHandler(enabled = state.step != TransferStep.SELECT) {
        when (state.step) {
            TransferStep.REVIEW -> if (!state.submitting) state = state.edit()
            TransferStep.DONE -> onDone()
            TransferStep.SELECT -> Unit
        }
    }

    LaunchedEffect(state.submitting) {
        if (state.submitting) {
            delay(SUBMIT_DELAY_MS)
            state = state.complete()
        }
    }

    LightStatusBarIcons(dark = state.step == TransferStep.DONE)

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        AnimatedContent(
            targetState = state.step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "transferStep",
        ) { step ->
            when (step) {
                TransferStep.SELECT -> SelectStep(
                    state = state,
                    onClose = onClose,
                    onChange = { state = it },
                )
                TransferStep.REVIEW -> ReviewStep(
                    state = state,
                    onEdit = { state = state.edit() },
                    onConfirm = { state = state.confirm() },
                )
                TransferStep.DONE -> DoneStep(
                    state = state,
                    onDone = onDone,
                    onAgain = { state = state.reset(initialPayeeId) },
                )
            }
        }
    }
}

/** Switches status bar icons to white while the navy success screen is shown. */
@Composable
private fun LightStatusBarIcons(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(dark) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars
        if (dark) controller?.isAppearanceLightStatusBars = false
        onDispose { if (previous != null) controller.isAppearanceLightStatusBars = previous }
    }
}

@Composable
private fun StepLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = CitiInkMuted, modifier = Modifier.padding(end = 12.dp))
}

@Composable
private fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = CitiInkMuted, modifier = modifier)
}

private data class PayeeStyle(val background: Color, val foreground: Color)

private fun payeeStyle(id: String) = when (id) {
    MockBank.SAVINGS_ID -> PayeeStyle(CitiPositiveTint, CitiPositive)
    MockBank.CARD_ID -> PayeeStyle(CitiWarningTint, CitiWarning)
    else -> PayeeStyle(CitiBlueTint, CitiBlue)
}

@Composable
private fun SelectStep(state: TransferState, onClose: () -> Unit, onChange: (TransferState) -> Unit) {
    val focus = LocalFocusManager.current
    val checking = MockBank.checking
    Column(Modifier.fillMaxSize().imePadding()) {
        CitiTopBar(title = "Transfer money", onNavigate = onClose, nav = TopBarNav.CLOSE) { StepLabel(state.stepLabel) }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            FieldLabel("From", Modifier.padding(top = 8.dp, bottom = 10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CitiSurface)
                    .border(1.dp, CitiDivider, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InitialBadge("C", background = CitiNavy, foreground = CitiSurface)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("${checking.name} ${masked(checking.last4)}", style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp), color = CitiInk)
                    Text("Available ${money(state.available)}", style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = CitiInkMuted)
                }
            }

            FieldLabel("To", Modifier.padding(top = 16.dp, bottom = 10.dp))
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MockBank.transferPayees.forEach { payee ->
                    PayeeOption(
                        payee = payee,
                        selected = payee.id == state.payeeId,
                        onSelect = {
                            focus.clearFocus()
                            onChange(state.selectPayee(payee.id))
                        },
                    )
                }
            }

            AmountEntry(state, onChange)

            FieldLabel("Frequency", Modifier.padding(top = 20.dp, bottom = 8.dp))
            FrequencyControl(state.frequency) {
                focus.clearFocus()
                onChange(state.selectFrequency(it))
            }
            Spacer(Modifier.height(16.dp))
        }
        Box(Modifier.navigationBarsPadding().padding(16.dp)) {
            CitiPrimaryButton(
                text = "Review transfer",
                enabled = state.canReview,
                onClick = {
                    focus.clearFocus()
                    onChange(state.review())
                },
                modifier = Modifier.height(56.dp),
            )
        }
    }
}

@Composable
private fun PayeeOption(payee: TransferPayee, selected: Boolean, onSelect: () -> Unit) {
    val style = payeeStyle(payee.id)
    val borderColor = if (selected) CitiBlue else CitiDivider
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) CitiBlueTint.copy(alpha = 0.35f) else CitiSurface)
            .border(2.dp, borderColor, RoundedCornerShape(18.dp))
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InitialBadge(payee.initial, background = style.background, foreground = style.foreground)
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(payee.name, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp), color = CitiInk)
            Text(payee.meta, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp), color = CitiInkMuted)
        }
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier.size(22.dp).clip(CircleShape).border(2.dp, if (selected) CitiBlue else CitiOutline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(CitiBlue))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AmountEntry(state: TransferState, onChange: (TransferState) -> Unit) {
    val focus = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var field by remember { mutableStateOf(TextFieldValue(state.amountText, TextRange(state.amountText.length))) }
    if (field.text != state.amountText) {
        field = TextFieldValue(state.amountText, TextRange(state.amountText.length))
    }
    val error = state.error
    val bringIntoView = remember { BringIntoViewRequester() }
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(focused, error) {
        if (focused) {
            delay(KEYBOARD_SETTLE_MS)
            bringIntoView.bringIntoView()
        }
    }
    Column(
        Modifier.fillMaxWidth().bringIntoViewRequester(bringIntoView).padding(top = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        FieldLabel("Amount")
        Row(
            Modifier
                .padding(top = 6.dp)
                .clickable(indication = null, interactionSource = null) { focusRequester.requestFocus() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("$", style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp), color = CitiInkMuted)
            Spacer(Modifier.width(2.dp))
            BasicTextField(
                value = field,
                onValueChange = { v ->
                    val next = state.enterAmount(v.text)
                    field = TextFieldValue(next.amountText, TextRange(next.amountText.length))
                    onChange(next)
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 52.sp,
                    letterSpacing = (-1.5).sp,
                    color = if (error == AmountError.OVER_BALANCE) CitiError else CitiInk,
                    textAlign = TextAlign.Start,
                ),
                cursorBrush = SolidColor(CitiBlue),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focus.clearFocus() }),
                decorationBox = { inner ->
                    Box {
                        if (field.text.isEmpty()) {
                            Text("0.00", style = MaterialTheme.typography.displayLarge.copy(fontSize = 52.sp, letterSpacing = (-1.5).sp), color = CitiOutline)
                        }
                        inner()
                    }
                },
                modifier = Modifier
                    .width(IntrinsicSize.Min)
                    .widthIn(min = 24.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focused = it.isFocused }
                    .semantics { contentDescription = "Amount" },
            )
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MockBank.transferPresets.forEach { preset ->
                PresetChip(
                    label = "$" + "%,d".format(preset.toLong()),
                    selected = state.isPresetSelected(preset),
                    onClick = {
                        focus.clearFocus()
                        onChange(state.pickPreset(preset))
                    },
                )
            }
        }
        AnimatedVisibility(visible = error == AmountError.OVER_BALANCE) {
            Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.ErrorOutline, contentDescription = null, tint = CitiError, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "Amount is more than your available balance",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = CitiError,
                )
            }
        }
    }
}

@Composable
private fun PresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (selected) CitiBlue else CitiOutline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) CitiBlue else CitiSurface,
            contentColor = if (selected) CitiSurface else CitiInk,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp),
        modifier = Modifier.height(40.dp),
    ) {
        Text(label, style = MaterialTheme.typography.titleSmall)
    }
}

@Composable
private fun FrequencyControl(selected: TransferFrequency, onSelect: (TransferFrequency) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CitiDivider)
            .padding(4.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TransferFrequency.entries.forEach { f ->
            val on = f == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (on) CitiSurface else Color.Transparent)
                    .selectable(selected = on, onClick = { onSelect(f) }, role = Role.Tab),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    f.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = if (on) CitiNavy else CitiInkMuted,
                )
            }
        }
    }
}

@Composable
private fun ReviewStep(state: TransferState, onEdit: () -> Unit, onConfirm: () -> Unit) {
    val payee = state.payee()
    val checking = MockBank.checking
    Column(Modifier.fillMaxSize()) {
        CitiTopBar(title = "Review", onNavigate = { if (!state.submitting) onEdit() }) { StepLabel(state.stepLabel) }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
        ) {
            Column(Modifier.fillMaxWidth().padding(top = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("You're sending", style = MaterialTheme.typography.bodyMedium, color = CitiInkMuted)
                Spacer(Modifier.height(4.dp))
                Text(
                    money(state.amount),
                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 48.sp, letterSpacing = (-1.2).sp),
                    color = CitiInk,
                )
            }
            Column(
                Modifier
                    .padding(top = 24.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CitiSurface)
                    .border(1.dp, CitiDivider, RoundedCornerShape(18.dp))
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            ) {
                ReviewRow("From", "${checking.shortName} ${masked(checking.last4)}")
                HorizontalDivider(color = CitiDivider)
                ReviewRow("To", payee.name)
                HorizontalDivider(color = CitiDivider)
                ReviewRow("Frequency", state.frequency.label)
                HorizontalDivider(color = CitiDivider)
                ReviewRow("Arrives", payee.arrives)
                HorizontalDivider(color = CitiDivider)
                ReviewRow("Fee", money(0.0))
            }
        }
        Column(
            Modifier.navigationBarsPadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = CitiInkMuted, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    "By confirming, you authorize Citi to move these funds.",
                    style = MaterialTheme.typography.bodySmall,
                    color = CitiInkMuted,
                    textAlign = TextAlign.Center,
                )
            }
            Button(
                onClick = { if (!state.submitting) onConfirm() },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = CitiBlue, contentColor = CitiSurface),
            ) {
                if (state.submitting) {
                    CircularProgressIndicator(color = CitiSurface, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Sending…", style = MaterialTheme.typography.labelLarge)
                } else {
                    Text("Confirm transfer", style = MaterialTheme.typography.labelLarge)
                }
            }
            TextButton(
                onClick = onEdit,
                enabled = !state.submitting,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("Edit details", style = MaterialTheme.typography.labelLarge, color = if (state.submitting) CitiInkMuted else CitiBlue)
            }
        }
    }
}

@Composable
private fun ReviewRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(fontSize = 15.sp), color = CitiInkMuted)
        Spacer(Modifier.width(16.dp))
        Text(
            value,
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
            color = CitiInk,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DoneStep(state: TransferState, onDone: () -> Unit, onAgain: () -> Unit) {
    val payee = state.payee()
    Column(
        Modifier
            .fillMaxSize()
            .background(CitiNavy)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp)
            .padding(bottom = 16.dp),
    ) {
        Box(Modifier.fillMaxWidth().padding(top = 16.dp), contentAlignment = Alignment.Center) {
            CitiLogo(onDark = true, height = 26.dp)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier.size(88.dp).clip(CircleShape).background(CitiPositiveTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Success", tint = CitiPositive, modifier = Modifier.size(44.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Transfer complete", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 30.sp), color = CitiSurface)
            Spacer(Modifier.height(12.dp))
            Text(
                "${money(state.amount)} is on its way to\n${payee.name}.",
                style = MaterialTheme.typography.bodyLarge,
                color = CitiOnDarkMuted,
                textAlign = TextAlign.Center,
            )
            if (state.frequency != TransferFrequency.ONE_TIME) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Repeats ${state.frequency.label.lowercase()} until you cancel it.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CitiOnDarkMuted,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                "Confirmation ${state.confirmation}",
                style = MaterialTheme.typography.labelMedium,
                color = CitiOnDarkMuted,
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CitiSurface.copy(alpha = 0.1f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
        CitiPrimaryButton(
            text = "Back to accounts",
            onClick = onDone,
            containerColor = CitiSurface,
            contentColor = CitiNavy,
            modifier = Modifier.height(56.dp),
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onAgain, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Make another transfer", style = MaterialTheme.typography.labelLarge, color = CitiSurface)
        }
    }
}

