package com.citi.mobile.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PieChart
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.citi.mobile.data.Account
import com.citi.mobile.data.AccountType
import com.citi.mobile.data.MockBank
import com.citi.mobile.data.balanceMoney
import com.citi.mobile.data.masked
import com.citi.mobile.data.money
import com.citi.mobile.ui.components.LightStatusBarIcons
import com.citi.mobile.ui.components.StatusBarScrim
import com.citi.mobile.ui.components.BottomTab
import com.citi.mobile.ui.components.CitiBottomBar
import com.citi.mobile.ui.components.CitiLogo
import com.citi.mobile.ui.theme.CitiBackground
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiBlueTint
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiOnDarkMuted
import com.citi.mobile.ui.theme.CitiRed
import com.citi.mobile.ui.theme.CitiSky
import com.citi.mobile.ui.theme.CitiSurface
import com.citi.mobile.ui.theme.CitiWarning
import com.citi.mobile.ui.theme.CitiWarningBorder
import com.citi.mobile.ui.theme.CitiWarningTint
import kotlinx.coroutines.launch

private val CardOverlap = 76.dp

@Composable
fun HomeScreen(
    onOpenAccount: (accountId: String) -> Unit,
    onTransfer: () -> Unit,
    onPayBills: () -> Unit,
    onDeposit: () -> Unit,
    onInsights: () -> Unit,
    onTabSelected: (BottomTab) -> Unit,
) {
    LightStatusBarIcons()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notify: (String) -> Unit = { msg ->
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(msg)
        }
    }

    Scaffold(
        containerColor = CitiBackground,
        contentWindowInsets = WindowInsets(0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { CitiBottomBar(selected = BottomTab.HOME, onSelect = onTabSelected) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                HomeHeader(
                    onMenu = { notify("Menu is not available in this demo") },
                    onNotifications = { notify("1 new alert: ${MockBank.billReminder.message}") },
                )
                TotalAvailableCard(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .negativeTopMargin(CardOverlap),
                    onTransfer = onTransfer,
                    onPayBills = onPayBills,
                    onDeposit = onDeposit,
                    onInsights = onInsights,
                )
                Column(
                    Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Accounts",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                            color = CitiInk,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { notify("Account management is not available in this demo") }) {
                            Text("Manage", style = MaterialTheme.typography.titleSmall, color = CitiBlue)
                        }
                    }
                    MockBank.accounts.forEach { account ->
                        AccountRow(account, onClick = { onOpenAccount(account.id) })
                    }
                    BillReminderBanner(onPay = onPayBills)
                }
            }
            StatusBarScrim()
        }
    }
}

@Composable
private fun HomeHeader(onMenu: () -> Unit, onNotifications: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(CitiNavy)
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            HeaderIconButton(
                Icons.Outlined.Menu,
                contentDescription = "Menu",
                onClick = onMenu,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            CitiLogo(onDark = true, height = 26.dp)
            Box(Modifier.align(Alignment.CenterEnd)) {
                HeaderIconButton(
                    Icons.Outlined.Notifications,
                    contentDescription = "Notifications, 1 new",
                    onClick = onNotifications,
                )
                Box(
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 11.dp)
                        .size(9.dp)
                        .border(1.5.dp, CitiNavy, CircleShape)
                        .clip(CircleShape)
                        .background(CitiRed),
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text("Welcome back,", style = MaterialTheme.typography.bodyMedium, color = CitiOnDarkMuted)
            Text(
                MockBank.customer.fullName,
                style = MaterialTheme.typography.headlineLarge,
                color = CitiSurface,
            )
        }
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(44.dp),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = CitiSurface.copy(alpha = 0.1f),
            contentColor = CitiSurface,
        ),
    ) { Icon(icon, contentDescription = contentDescription, modifier = Modifier.size(22.dp)) }
}

@Composable
private fun TotalAvailableCard(
    modifier: Modifier,
    onTransfer: () -> Unit,
    onPayBills: () -> Unit,
    onDeposit: () -> Unit,
    onInsights: () -> Unit,
) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .fillMaxWidth()
            .shadow(16.dp, shape, ambientColor = CitiNavy.copy(alpha = 0.2f), spotColor = CitiNavy.copy(alpha = 0.25f))
            .background(CitiSurface, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Total available",
                style = MaterialTheme.typography.labelMedium,
                color = CitiInkMuted,
                modifier = Modifier.weight(1f),
            )
            Text("Updated ${MockBank.LAST_UPDATED}", style = MaterialTheme.typography.bodySmall, color = CitiInkMuted)
        }
        Text(money(MockBank.totalAvailable), style = MaterialTheme.typography.displayMedium, color = CitiInk)
        Row(Modifier.fillMaxWidth()) {
            QuickAction(Icons.Outlined.SwapHoriz, "Transfer", onTransfer, Modifier.weight(1f))
            QuickAction(Icons.AutoMirrored.Outlined.ReceiptLong, "Pay bills", onPayBills, Modifier.weight(1f))
            QuickAction(Icons.Outlined.DocumentScanner, "Deposit", onDeposit, Modifier.weight(1f))
            QuickAction(Icons.Outlined.PieChart, "Insights", onInsights, Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickAction(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(CitiBlueTint),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription = null, tint = CitiBlue, modifier = Modifier.size(22.dp)) }
        Text(label, style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp), color = CitiInk)
    }
}

@Composable
private fun AccountRow(account: Account, onClick: () -> Unit) {
    val (icon, iconBg, iconFg) = when (account.type) {
        AccountType.CHECKING -> Triple(Icons.Outlined.AccountBalance, CitiNavy, CitiSky)
        AccountType.SAVINGS -> Triple(Icons.Outlined.Savings, CitiBlueTint, CitiBlue)
        AccountType.CREDIT_CARD -> Triple(Icons.Outlined.CreditCard, CitiWarningTint, CitiWarning)
    }
    val isCard = account.type == AccountType.CREDIT_CARD
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CitiSurface)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription = null, tint = iconFg, modifier = Modifier.size(22.dp)) }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(if (isCard) 4.dp else 2.dp)) {
            Text(
                account.name,
                style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
                color = CitiInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isCard) {
                LinearProgressIndicator(
                    progress = { creditUtilization(account) },
                    modifier = Modifier.width(140.dp).height(6.dp).clip(RoundedCornerShape(3.dp)),
                    color = CitiBlue,
                    trackColor = CitiDivider,
                    strokeCap = StrokeCap.Butt,
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
                Text(creditLimitLine(account), style = MaterialTheme.typography.bodySmall, color = CitiInkMuted)
            } else {
                val sub = listOfNotNull(masked(account.last4), account.apy).joinToString(" · ")
                Text(sub, style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = CitiInkMuted)
            }
        }
        Text(
            balanceMoney(if (isCard) -account.balance else account.balance),
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
            color = CitiInk,
        )
    }
}

@Composable
private fun BillReminderBanner(onPay: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CitiWarningTint)
            .border(1.dp, CitiWarningBorder, shape)
            .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = CitiWarning, modifier = Modifier.size(22.dp))
        Text(
            MockBank.billReminder.message,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
            color = CitiInk,
            modifier = Modifier.weight(1f).padding(vertical = 8.dp),
        )
        TextButton(onClick = onPay) {
            Text("Pay", style = MaterialTheme.typography.titleSmall.copy(fontSize = 13.sp), color = CitiWarning)
        }
    }
}

/** Pulls the element up by [amount] so it overlaps the previous sibling. */
private fun Modifier.negativeTopMargin(amount: Dp) = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val offset = amount.roundToPx()
    layout(placeable.width, placeable.height - offset) { placeable.place(0, -offset) }
}
