package com.citi.mobile.feature.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.ScreenStub
import com.citi.mobile.data.MockBank
import com.citi.mobile.ui.components.BottomTab

// TODO: implement mockup screen "Accounts home".
@Composable
fun HomeScreen(
    onOpenAccount: (accountId: String) -> Unit,
    onTransfer: () -> Unit,
    onPayBills: () -> Unit,
    onDeposit: () -> Unit,
    onInsights: () -> Unit,
    onTabSelected: (BottomTab) -> Unit,
) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            CitiTopBar(title = "Accounts home", onNavigate = {})
            ScreenStub("Accounts home", listOf("Checking" to { onOpenAccount(MockBank.CHECKING_ID) }, "Savings" to { onOpenAccount(MockBank.SAVINGS_ID) }, "Double Cash card" to { onOpenAccount(MockBank.CARD_ID) }, "Transfer" to onTransfer, "Pay bills" to onPayBills, "Deposit" to onDeposit, "Insights" to onInsights, "Profile tab" to { onTabSelected(BottomTab.PROFILE) }))
        }
    }
}
