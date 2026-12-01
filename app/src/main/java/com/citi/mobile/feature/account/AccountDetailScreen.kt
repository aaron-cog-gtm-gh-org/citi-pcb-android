package com.citi.mobile.feature.account

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.citi.mobile.data.Account
import com.citi.mobile.data.MockBank
import com.citi.mobile.data.Transaction
import com.citi.mobile.data.money
import com.citi.mobile.data.signedMoney
import com.citi.mobile.ui.components.LightStatusBarIcons
import com.citi.mobile.ui.components.StatusBarScrim
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.InitialBadge
import com.citi.mobile.ui.components.SectionLabel
import com.citi.mobile.ui.theme.CitiBackground
import com.citi.mobile.ui.theme.CitiBlue
import com.citi.mobile.ui.theme.CitiBlueTint
import com.citi.mobile.ui.theme.CitiDivider
import com.citi.mobile.ui.theme.CitiInk
import com.citi.mobile.ui.theme.CitiInkMuted
import com.citi.mobile.ui.theme.CitiInkSubtle
import com.citi.mobile.ui.theme.CitiNavy
import com.citi.mobile.ui.theme.CitiNavyLight
import com.citi.mobile.ui.theme.CitiOnDarkMuted
import com.citi.mobile.ui.theme.CitiOutline
import com.citi.mobile.ui.theme.CitiPositive
import com.citi.mobile.ui.theme.CitiPositiveTint
import com.citi.mobile.ui.theme.CitiSurface
import com.citi.mobile.ui.theme.CitiWarning
import com.citi.mobile.ui.theme.CitiWarningTint
import kotlinx.coroutines.launch

@Composable
fun AccountDetailScreen(accountId: String, onBack: () -> Unit) {
    val account = MockBank.accounts.firstOrNull { it.id == accountId } ?: MockBank.checking
    val allTransactions = remember(account.id) { MockBank.transactionsFor(account.id) }

    var filter by rememberSaveable { mutableStateOf(TransactionFilter.ALL) }
    var query by rememberSaveable { mutableStateOf("") }
    var revealed by rememberSaveable { mutableStateOf(false) }

    val groups = remember(allTransactions, filter, query) {
        groupByDay(filterTransactions(allTransactions, filter, query))
    }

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
        snackbarHost = { SnackbarHost(snackbar, Modifier.navigationBarsPadding()) },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                AccountHeader(
                    account = account,
                    revealed = revealed,
                    onToggleReveal = { revealed = !revealed },
                    onBack = onBack,
                    onMenuAction = { notify("$it is not available in this demo") },
                )
                Column(
                    Modifier
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    FilterChips(selected = filter, onSelect = { filter = it })
                    SearchField(query = query, onQueryChange = { query = it })
                    if (groups.isEmpty()) {
                        EmptyState(onClear = {
                            filter = TransactionFilter.ALL
                            query = ""
                        })
                    } else {
                        TransactionList(groups)
                    }
                }
            }
            StatusBarScrim()
        }
    }
}

@Composable
private fun AccountHeader(
    account: Account,
    revealed: Boolean,
    onToggleReveal: () -> Unit,
    onBack: () -> Unit,
    onMenuAction: (String) -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxWidth()
            .background(CitiNavy)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        CitiTopBar(title = account.name, onNavigate = onBack, dark = true) {
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More options", tint = CitiSurface)
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = CitiSurface,
                ) {
                    listOf("Statements", "Account alerts", "Order checks").forEach { label ->
                        DropdownMenuItem(
                            text = { Text(label, style = MaterialTheme.typography.bodyMedium, color = CitiInk) },
                            onClick = {
                                menuOpen = false
                                onMenuAction(label)
                            },
                        )
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Available balance", style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = CitiOnDarkMuted)
            Text(money(account.balance), style = MaterialTheme.typography.displayLarge.copy(fontSize = 40.sp), color = CitiSurface)
            Text(balanceSubtitle(account), style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp), color = CitiOnDarkMuted)
        }
        Row(
            Modifier.padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            InfoTile(
                label = "Account number",
                value = accountNumberDisplay(account.last4, revealed),
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        role = Role.Button,
                        onClickLabel = if (revealed) "Hide account number" else "Show account number",
                        onClick = onToggleReveal,
                    ),
                trailing = {
                    Icon(
                        if (revealed) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = null,
                        tint = CitiOnDarkMuted,
                        modifier = Modifier.size(18.dp),
                    )
                },
            )
            InfoTile(label = "Routing number", value = MockBank.ROUTING_NUMBER, modifier = Modifier.weight(1f))
        }
    }
}

@Composable
private fun InfoTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CitiNavyLight)
            .then(modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = CitiOnDarkMuted)
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp), color = CitiSurface, maxLines = 1)
        }
        trailing?.invoke()
    }
}

@Composable
private fun FilterChips(selected: TransactionFilter, onSelect: (TransactionFilter) -> Unit) {
    Row(
        Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TransactionFilter.entries.forEach { f ->
            val isSelected = f == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(f) },
                label = {
                    Text(
                        f.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    )
                },
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.height(36.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = CitiSurface,
                    labelColor = CitiInk,
                    selectedContainerColor = CitiBlue,
                    selectedLabelColor = CitiSurface,
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = isSelected,
                    borderColor = CitiOutline,
                    selectedBorderColor = CitiBlue,
                ),
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        placeholder = { Text("Search transactions", style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp)) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        trailingIcon = if (query.isNotEmpty()) {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Filled.Close, contentDescription = "Clear search")
                }
            }
        } else null,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = CitiSurface,
            unfocusedContainerColor = CitiSurface,
            focusedBorderColor = CitiBlue,
            unfocusedBorderColor = CitiDivider,
            focusedLeadingIconColor = CitiBlue,
            unfocusedLeadingIconColor = CitiInkMuted,
            focusedPlaceholderColor = CitiInkSubtle,
            unfocusedPlaceholderColor = CitiInkMuted,
            cursorColor = CitiBlue,
            focusedTextColor = CitiInk,
            unfocusedTextColor = CitiInk,
        ),
    )
}

@Composable
private fun TransactionList(groups: List<TransactionGroup>) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CitiSurface)
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        groups.forEachIndexed { gi, group ->
            SectionLabel(group.dayLabel, Modifier.padding(top = 14.dp, bottom = 6.dp))
            group.rows.forEachIndexed { ri, t ->
                TransactionRow(t)
                val last = gi == groups.lastIndex && ri == group.rows.lastIndex
                if (!last) HorizontalDivider(color = CitiDivider.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
private fun TransactionRow(t: Transaction) {
    val moneyIn = t.amount > 0
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        InitialBadge(
            text = transactionInitial(t),
            background = if (moneyIn) CitiPositiveTint else CitiBackground,
            foreground = if (moneyIn) CitiPositive else CitiNavy,
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                t.merchant,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
                color = CitiInk,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (t.pending) PendingPill()
                Text(
                    t.meta.removePrefix("Pending · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = CitiInkMuted,
                )
            }
        }
        Text(
            signedMoney(t.amount),
            style = MaterialTheme.typography.titleSmall.copy(fontSize = 15.sp),
            color = if (moneyIn) CitiPositive else CitiInk,
        )
    }
}

@Composable
private fun PendingPill() {
    Text(
        "Pending",
        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.2.sp),
        color = CitiWarning,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(CitiWarningTint)
            .padding(horizontal = 6.dp, vertical = 1.dp),
    )
}

@Composable
private fun EmptyState(onClear: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(CitiSurface)
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CitiBlueTint),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Outlined.SearchOff, contentDescription = null, tint = CitiBlue, modifier = Modifier.size(28.dp)) }
        Text("No matching transactions", style = MaterialTheme.typography.titleMedium, color = CitiInk)
        Text(
            "Try a different filter or search term.",
            style = MaterialTheme.typography.bodyMedium,
            color = CitiInkMuted,
            textAlign = TextAlign.Center,
        )
        TextButton(onClick = onClear, border = BorderStroke(1.dp, CitiOutline), shape = RoundedCornerShape(20.dp)) {
            Text("Clear filters", style = MaterialTheme.typography.labelLarge, color = CitiBlue)
        }
    }
}
