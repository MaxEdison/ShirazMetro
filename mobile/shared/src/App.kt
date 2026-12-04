package com.alirahimi.shirazmetro

import androidx.compose.runtime.Composable
import com.alirahimi.shirazmetro.feature.about.presentation.AboutFooterRoot
import com.alirahimi.shirazmetro.feature.schedule.presentation.ScheduleRoot
import org.jetbrains.compose.reload.DevelopmentEntryPoint

@Composable
@DevelopmentEntryPoint
fun App() {
    ScheduleRoot(
        footerContent = { AboutFooterRoot() },
    )
}
