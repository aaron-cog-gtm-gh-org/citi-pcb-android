package com.citi.mobile.feature.verify

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.citi.mobile.data.MockBank
import com.citi.mobile.ui.theme.CitiBackground
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiBlueTint
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiOutline
import com.citi.mobile.ui.theme.CitiPositive
import com.citi.mobile.ui.theme.CitiPositiveTint
import com.citi.mobile.ui.theme.CitiSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val VERIFY_DELAY_MS = 900L

@Composable
fun VerifyScreen(onBack: () -> Unit, onVerified: () -> Unit) {
    var code by rememberSaveable { mutableStateOf("") }
    var trustDevice by rememberSaveable { mutableStateOf(true) }
    var secondsLeft by rememberSaveable { mutableIntStateOf(RESEND_SECONDS) }
    var resendCount by rememberSaveable { mutableIntStateOf(0) }
    var submitting by remember { mutableStateOf(false) }
    val complete = OtpCode.isComplete(code)
    val phone = OtpCode.maskedPhone(MockBank.customer.phoneLast4)

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(resendCount) {
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft--
        }
    }
    LaunchedEffect(submitting) {
        if (submitting) {
            delay(VERIFY_DELAY_MS)
            onVerified()
        }
    }

    fun press(key: KeypadKey) {
        if (submitting) return
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        code = OtpCode.apply(code, key)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(CitiSurface),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.offset(x = (-12).dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = CitiInk)
            }
            Spacer(Modifier.height(16.dp))
            Box(
                Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(CitiBlueTint),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Lock, contentDescription = null, tint = CitiBlue, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text("Confirm it\u2019s you", style = MaterialTheme.typography.headlineLarge, color = CitiNavy)
            Spacer(Modifier.height(8.dp))
            Text(
                "Enter the 6-digit code we texted to the phone ending in $phone.",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 22.sp),
                color = CitiInkMuted,
            )
            Spacer(Modifier.height(28.dp))
            CodeBoxes(code)
            Spacer(Modifier.height(14.dp))

            Box(Modifier.height(28.dp), contentAlignment = Alignment.CenterStart) {
                if (complete) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = CitiPositive,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.size(6.dp))
                        Text(
                            "Code verified",
                            style = MaterialTheme.typography.titleSmall,
                            color = CitiPositive,
                        )
                    }
                } else {
                    ResendLine(
                        secondsLeft = secondsLeft,
                        onResend = {
                            secondsLeft = RESEND_SECONDS
                            resendCount++
                            scope.launch {
                                snackbar.currentSnackbarData?.dismiss()
                                snackbar.showSnackbar("New code sent to the phone ending in $phone.")
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(role = Role.Checkbox) { trustDevice = !trustDevice }
                    .padding(vertical = 4.dp, horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = trustDevice,
                    onCheckedChange = null,
                    modifier = Modifier.size(20.dp),
                    colors = CheckboxDefaults.colors(
                        checkedColor = CitiBlue,
                        uncheckedColor = CitiOutline,
                        checkmarkColor = CitiSurface,
                    ),
                )
                Spacer(Modifier.size(10.dp))
                Text("Trust this device for 30 days", style = MaterialTheme.typography.bodyMedium, color = CitiInk)
            }

            Spacer(Modifier.weight(1f))

            ContinueButton(enabled = complete && !submitting, loading = submitting, onClick = { submitting = true })
            Spacer(Modifier.height(16.dp))
            Keypad(onKey = ::press)
        }

        SnackbarHost(
            snackbar,
            Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = CitiNavy,
                contentColor = CitiSurface,
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

@Composable
private fun CodeBoxes(code: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Verification code, ${code.length} of $OTP_LENGTH digits entered" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(OTP_LENGTH) { index ->
            val state = OtpCode.boxState(index, code)
            val border by animateColorAsState(
                when (state) {
                    OtpBoxState.ACTIVE -> CitiBlue
                    OtpBoxState.FILLED -> CitiBlue.copy(alpha = 0.4f)
                    OtpBoxState.VERIFIED -> CitiPositive
                    OtpBoxState.EMPTY -> CitiDivider
                },
                label = "otpBorder",
            )
            val fill by animateColorAsState(
                when (state) {
                    OtpBoxState.FILLED -> CitiBackground
                    OtpBoxState.VERIFIED -> CitiPositiveTint
                    else -> CitiSurface
                },
                label = "otpFill",
            )
            val shape = RoundedCornerShape(14.dp)
            Box(
                Modifier
                    .weight(1f)
                    .height(58.dp)
                    .clip(shape)
                    .background(fill)
                    .border(2.dp, border, shape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    code.getOrNull(index)?.toString().orEmpty(),
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 26.sp),
                    color = CitiNavy,
                )
            }
        }
    }
}

@Composable
private fun ResendLine(secondsLeft: Int, onResend: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Didn\u2019t get it? ", style = MaterialTheme.typography.bodyMedium, color = CitiInkMuted)
        if (secondsLeft > 0) {
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
                        append("Resend in ${OtpCode.formatCountdown(secondsLeft)}")
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                color = CitiInkMuted,
            )
        } else {
            Text(
                "Resend code",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = CitiBlue,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(role = Role.Button, onClick = onResend)
                    .padding(horizontal = 2.dp),
            )
        }
    }
}

@Composable
private fun ContinueButton(enabled: Boolean, loading: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = CitiBlue,
            contentColor = CitiSurface,
            disabledContainerColor = if (loading) CitiBlue else CitiDivider,
            disabledContentColor = if (loading) CitiSurface else CitiInkMuted,
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(color = CitiSurface, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
            Spacer(Modifier.size(12.dp))
            Text("Verifying\u2026", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
        } else {
            Text("Continue", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
        }
    }
}

@Composable
private fun Keypad(onKey: (KeypadKey) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OtpCode.keypad.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { key -> KeypadButton(key, Modifier.weight(1f)) { onKey(key) } }
            }
        }
    }
}

@Composable
private fun KeypadButton(key: KeypadKey, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val isDigit = key is KeypadKey.Digit
    Box(
        modifier
            .height(60.dp)
            .clip(shape)
            .background(if (isDigit) CitiBackground else Color.Transparent)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        when (key) {
            is KeypadKey.Digit -> Text(
                key.value.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Medium),
                color = CitiInk,
            )
            KeypadKey.Clear -> Text(
                "Clear",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                color = CitiInk,
            )
            KeypadKey.Delete -> Icon(
                Icons.AutoMirrored.Outlined.Backspace,
                contentDescription = "Delete digit",
                tint = CitiInk,
            )
        }
    }
}
