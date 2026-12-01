package com.citi.mobile.feature.signin

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.citi.mobile.ui.components.CitiTopBar
import com.citi.mobile.ui.components.ScreenStub


// TODO: implement mockup screen "Sign in".
@Composable
fun SignInScreen(onSignIn: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column {
            CitiTopBar(title = "Sign in", onNavigate = {})
            ScreenStub("Sign in", listOf("Sign in" to onSignIn))
        }
    }
}
