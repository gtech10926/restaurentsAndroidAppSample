package com.gtech.samplefood.ui.components

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Switches status-bar icons to light while a screen with a dark/photo header is visible. */
@Composable
fun LightStatusBarIcons(enabled: Boolean = true) {
    val view = LocalView.current
    if (view.isInEditMode) return
    DisposableEffect(enabled) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = !enabled
        onDispose { controller?.isAppearanceLightStatusBars = true }
    }
}
