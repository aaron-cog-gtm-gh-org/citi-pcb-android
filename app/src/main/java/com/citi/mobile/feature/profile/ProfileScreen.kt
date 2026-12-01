package com.citi.mobile.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.citi.mobile.data.MockBank
import com.citi.mobile.ui.components.BottomTab
import com.citi.mobile.ui.components.CitiBottomBar
import com.citi.mobile.ui.components.CitiCard
import com.citi.mobile.ui.components.CitiLogo
import com.citi.mobile.ui.components.CitiSecondaryButton
import com.citi.mobile.ui.components.LightStatusBarIcons
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiOnDarkMuted
import com.citi.mobile.ui.theme.CitiRed
import com.citi.mobile.ui.theme.CitiSurface

@Composable
fun ProfileScreen(onTabSelected: (BottomTab) -> Unit, onSignOut: () -> Unit) {
    LightStatusBarIcons()
    val customer = MockBank.customer
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { CitiBottomBar(selected = BottomTab.PROFILE, onSelect = onTabSelected) },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .verticalScroll(rememberScrollState()),
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(CitiNavy)
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
            ) {
                CitiLogo(onDark = true, height = 26.dp)
                Spacer(Modifier.size(24.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape).background(CitiBlue),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            customer.firstName.take(1) + customer.lastName.take(1),
                            color = CitiSurface,
                            style = MaterialTheme.typography.titleLarge,
                        )
                    }
                    Column(Modifier.padding(start = 16.dp)) {
                        Text(customer.fullName, color = CitiSurface, style = MaterialTheme.typography.headlineSmall)
                        Text("Citi Priority client", color = CitiOnDarkMuted, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(Modifier.size(8.dp))
            }
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                CitiCard(Modifier.fillMaxWidth()) {
                    ProfileRow(Icons.Outlined.Lock, "Security & sign-in", "Fingerprint on · 2-step verification on")
                    HorizontalDivider(color = CitiDivider)
                    ProfileRow(Icons.Outlined.Notifications, "Alerts & notifications", "Balance, payment and security alerts")
                    HorizontalDivider(color = CitiDivider)
                    ProfileRow(Icons.Outlined.Description, "Statements & documents", "Paperless on")
                    HorizontalDivider(color = CitiDivider)
                    ProfileRow(Icons.Outlined.SupportAgent, "Help & contact us", "24/7 customer service")
                }
                CitiSecondaryButton("Sign off", onClick = onSignOut, contentColor = CitiRed)
                Text(
                    "Citibank, N.A. Member FDIC · Equal Housing Lender",
                    style = MaterialTheme.typography.bodySmall,
                    color = CitiInkMuted,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
        }
    }
}

@Composable
private fun ProfileRow(icon: ImageVector, title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = CitiBlue)
        Column(Modifier.weight(1f).padding(horizontal = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = CitiInkMuted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CitiInkMuted)
    }
}
