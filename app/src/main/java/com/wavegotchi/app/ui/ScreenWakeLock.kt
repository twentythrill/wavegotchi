package com.wavegotchi.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView

@Composable
fun KeepScreenAwake() {
    val view = LocalView.current

    DisposableEffect(view) {
        val previousState = view.keepScreenOn
        view.keepScreenOn = true

        onDispose {
            view.keepScreenOn = previousState
        }
    }
}
