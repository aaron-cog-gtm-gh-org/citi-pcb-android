package com.citi.mobile.feature.card

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.ScreenStub


// TODO: implement mockup screen "Card controls".
@Composable
fun CardControlsScreen(onBack: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            CitiTopBar(title = "Card controls", onNavigate = onBack)
            ScreenStub("Card controls", listOf("Back" to onBack))
        }
    }
}
