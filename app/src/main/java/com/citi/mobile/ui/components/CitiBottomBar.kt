package com.citi.mobile.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiBlueTint
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiSurface

enum class BottomTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Outlined.Home),
    PAY("Pay & move", Icons.Outlined.SwapHoriz),
    INSIGHTS("Insights", Icons.Outlined.Insights),
    PROFILE("Profile", Icons.Outlined.Person),
}

@Composable
fun CitiBottomBar(selected: BottomTab, onSelect: (BottomTab) -> Unit) {
    NavigationBar(containerColor = CitiSurface, tonalElevation = 0.dp) {
        BottomTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == selected,
                onClick = { onSelect(tab) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = CitiBlue,
                    selectedTextColor = CitiBlue,
                    indicatorColor = CitiBlueTint,
                    unselectedIconColor = CitiInkMuted,
                    unselectedTextColor = CitiInkMuted,
                ),
            )
        }
    }
}
