package com.citi.mobile.feature.transfer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.ScreenStub


// TODO: implement mockup screen "Transfer money".
@Composable
fun TransferScreen(initialPayeeId: String?, onClose: () -> Unit, onDone: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            CitiTopBar(title = "Transfer money", onNavigate = onClose)
            ScreenStub("Transfer money", listOf("Done" to onDone))
        }
    }
}
