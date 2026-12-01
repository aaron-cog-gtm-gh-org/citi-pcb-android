package com.citi.mobile.ui.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.citi.mobile.ui.theme.CitiNavy

/**
 * Uses light status-bar icons while this screen (with a navy header) is resumed and restores
 * the previous appearance when it pauses, so the next destination starts from the default.
 */
@Composable
fun LightStatusBarIcons() {
    val view = LocalView.current
    val lifecycleOwner = LocalLifecycleOwner.current
    if (view.isInEditMode) return
    DisposableEffect(view, lifecycleOwner) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        var previous: Boolean? = null
        fun apply() {
            if (controller == null || previous != null) return
            previous = controller.isAppearanceLightStatusBars
            controller.isAppearanceLightStatusBars = false
        }
        fun restore() {
            previous?.let { controller?.isAppearanceLightStatusBars = it }
            previous = null
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> apply()
                Lifecycle.Event.ON_PAUSE -> restore()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            restore()
        }
    }
}

/** Navy strip behind the status bar so scrolled content doesn't show through it. */
@Composable
fun BoxScope.StatusBarScrim(color: Color = CitiNavy) {
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxWidth()
            .windowInsetsTopHeight(WindowInsets.statusBars)
            .background(color),
    )
}
