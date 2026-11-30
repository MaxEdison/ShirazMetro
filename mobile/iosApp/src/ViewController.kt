package com.alirahimi.shirazmetro

import androidx.compose.ui.window.ComposeUIViewController
import com.alirahimi.shirazmetro.di.initKoin

fun ViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    },
) {
    App()
}
