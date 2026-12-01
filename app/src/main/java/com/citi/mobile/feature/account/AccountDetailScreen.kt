package com.citi.mobile.feature.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.ScreenStub


// TODO: implement mockup screen "Checking detail".
@Composable
fun AccountDetailScreen(accountId: String, onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            CitiTopBar(title = "Checking detail", onNavigate = onBack)
            ScreenStub("Checking detail", listOf("Back" to onBack))
        }
    }
}
