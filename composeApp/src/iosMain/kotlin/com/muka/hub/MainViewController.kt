package com.muka.hub

import androidx.compose.ui.uikit.OnFocusBehavior
import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController(
    // O teclado é tratado com imePadding() no código comum; sem isto a tela subiria duas vezes.
    configure = { onFocusBehavior = OnFocusBehavior.DoNothing },
) { App() }
