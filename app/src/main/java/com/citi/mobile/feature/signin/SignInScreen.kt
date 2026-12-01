package com.citi.mobile.feature.signin

import android.app.Activity
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.citi.mobile.data.MockBank
import com.citi.mobile.ui.components.CitiLogo
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiOnDarkMuted
import com.citi.mobile.ui.theme.CitiSky
import com.citi.mobile.ui.theme.CitiSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalTime

private const val SIGN_IN_DELAY_MS = 1200L

@Composable
fun SignInScreen(onSignIn: () -> Unit) {
    var userId by rememberSaveable { mutableStateOf(MockBank.customer.userId) }
    var password by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var rememberMe by rememberSaveable { mutableStateOf(true) }
    var loading by remember { mutableStateOf(false) }
    val greeting = remember { SignInRules.greeting(LocalTime.now().hour) }
    val canSubmit = SignInRules.canSubmit(userId, password, loading)

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val focus = LocalFocusManager.current
    fun toast(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }
    fun submit() {
        if (!canSubmit) return
        focus.clearFocus()
        loading = true
    }

    LaunchedEffect(loading) {
        if (loading) {
            delay(SIGN_IN_DELAY_MS)
            loading = false
            onSignIn()
        }
    }

    LightStatusBarIcons(light = false)

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(CitiNavy),
    ) {
        DecorativeRings(Modifier.align(Alignment.TopEnd))
        val minHeight = maxHeight
        Column(
            Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                Modifier
                    .heightIn(min = minHeight)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(start = 28.dp, end = 28.dp, top = 40.dp, bottom = 24.dp),
            ) {
                CitiLogo(onDark = true, height = 40.dp)
                Spacer(Modifier.height(48.dp))
                Text(
                    "$greeting\nSign in to Citi.",
                    color = CitiSurface,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 32.sp, lineHeight = 38.sp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Your accounts, cards and payments in one place.",
                    color = CitiOnDarkMuted,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                )
                Spacer(Modifier.height(36.dp))

                DarkField(
                    label = "User ID",
                    value = userId,
                    onValueChange = { userId = it.trim() },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                        autoCorrectEnabled = false,
                    ),
                    keyboardActions = KeyboardActions(onNext = { focus.moveFocus(FocusDirection.Down) }),
                )
                Spacer(Modifier.height(16.dp))
                DarkField(
                    label = "Password",
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Enter your password",
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    trailing = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = CitiOnDarkMuted,
                            )
                        }
                    },
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 44.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Checkbox) { rememberMe = !rememberMe }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = null,
                            modifier = Modifier.size(20.dp),
                            colors = CheckboxDefaults.colors(
                                checkedColor = CitiBlue,
                                uncheckedColor = CitiOnDarkMuted,
                                checkmarkColor = CitiSurface,
                            ),
                        )
                        Spacer(Modifier.size(10.dp))
                        Text("Remember me", color = CitiSurface, style = MaterialTheme.typography.bodyMedium)
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        "Forgot password?",
                        color = CitiSky,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(role = Role.Button) {
                                toast("We\u2019ll text a reset link to the phone ending in ${MockBank.customer.phoneLast4}.")
                            }
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                    )
                }
                Spacer(Modifier.height(16.dp))
                SignInButton(enabled = canSubmit, loading = loading, onClick = ::submit)

                Spacer(Modifier.weight(1f).heightIn(min = 32.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickTile(Icons.Outlined.Fingerprint, "Fingerprint", Modifier.weight(1f)) {
                        toast("Fingerprint sign-in isn\u2019t set up on this device yet.")
                    }
                    QuickTile(Icons.Outlined.LocationOn, "Find ATM", Modifier.weight(1f)) {
                        toast("Nearest fee-free Citi ATM: 0.4 mi away.")
                    }
                    QuickTile(Icons.Outlined.ChatBubbleOutline, "Contact us", Modifier.weight(1f)) {
                        toast("Citi Customer Service is available 24/7.")
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(
                    "Citibank, N.A. Member FDIC \u00b7 Equal Housing Lender",
                    color = CitiOnDarkMuted,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        SnackbarHost(
            snackbar,
            Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = CitiSurface,
                contentColor = CitiInk,
                shape = MaterialTheme.shapes.medium,
            )
        }
    }
}

/** Two offset rings in Citi blue, echoing the arc in the Citi logo. */
@Composable
private fun DecorativeRings(modifier: Modifier = Modifier) {
    Canvas(
        modifier
            .offset(x = 120.dp, y = (-80).dp)
            .size(340.dp),
    ) {
        val stroke = 56.dp.toPx()
        val radius = (size.minDimension - stroke) / 2f
        drawCircle(CitiBlue.copy(alpha = 0.22f), radius = radius, style = Stroke(stroke))
        drawCircle(
            CitiSky.copy(alpha = 0.10f),
            radius = radius * 0.62f,
            center = Offset(size.width * 0.38f, size.height * 0.62f),
            style = Stroke(2.dp.toPx()),
        )
    }
}

@Composable
private fun DarkField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailing: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val shape = RoundedCornerShape(14.dp)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = CitiOnDarkMuted, style = MaterialTheme.typography.labelMedium)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            interactionSource = interaction,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            cursorBrush = SolidColor(CitiSurface),
            textStyle = TextStyle(
                fontFamily = MaterialTheme.typography.bodyLarge.fontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = CitiSurface,
            ),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(shape)
                        .background(Color.White.copy(alpha = if (focused) 0.12f else 0.08f))
                        .border(
                            BorderStroke(
                                if (focused) 1.5.dp else 1.dp,
                                if (focused) CitiSky else Color.White.copy(alpha = 0.22f),
                            ),
                            shape,
                        )
                        .padding(start = 16.dp, end = if (trailing != null) 4.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder.isNotEmpty()) {
                            Text(
                                placeholder,
                                color = Color.White.copy(alpha = 0.45f),
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                        inner()
                    }
                    trailing?.invoke()
                }
            },
        )
    }
}

@Composable
private fun SignInButton(enabled: Boolean, loading: Boolean, onClick: () -> Unit) {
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
            disabledContainerColor = if (loading) CitiBlue else Color.White.copy(alpha = 0.12f),
            disabledContentColor = if (loading) CitiSurface else Color.White.copy(alpha = 0.45f),
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(
                color = CitiSurface,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.size(12.dp))
            Text("Signing in\u2026", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
        } else {
            Text("Sign in", style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp))
        }
    }
}

@Composable
private fun QuickTile(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier
            .heightIn(min = 76.dp)
            .clip(shape)
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
    ) {
        Icon(icon, contentDescription = null, tint = CitiSurface, modifier = Modifier.size(24.dp))
        Text(label, color = CitiSurface, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp))
    }
}

/** Sets status bar icon color while this screen is shown, restoring the previous value after. */
@Composable
internal fun LightStatusBarIcons(light: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(light) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars
        controller?.isAppearanceLightStatusBars = light
        onDispose { if (previous != null) controller.isAppearanceLightStatusBars = previous }
    }
}
