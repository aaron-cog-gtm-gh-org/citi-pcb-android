package com.citi.mobile.feature.verify

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.ScreenStub


// TODO: implement mockup screen "2-step verification".
@Composable
fun VerifyScreen(onBack: () -> Unit, onVerified: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            CitiTopBar(title = "2-step verification", onNavigate = onBack)
            ScreenStub("2-step verification", listOf("Continue" to onVerified))
        }
    }
}
