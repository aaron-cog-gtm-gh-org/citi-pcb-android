package com.citi.mobile.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.citi.mobile.R

/** Citi wordmark. Use [onDark] = true on navy/blue backgrounds. */
@Composable
fun CitiLogo(modifier: Modifier = Modifier, onDark: Boolean = false, height: Dp = 28.dp) {
    Image(
        painter = painterResource(if (onDark) R.drawable.citi_logo_white else R.drawable.citi_logo),
        contentDescription = "Citi",
        modifier = modifier.height(height),
    )
}
