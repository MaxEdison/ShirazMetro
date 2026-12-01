package com.alirahimi.shirazmetro.di

import com.alirahimi.shirazmetro.feature.schedule.presentation.ScheduleViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val schedulePresentationModule = module {
    viewModel {
        ScheduleViewModel(
            repository = get(),
            timeProvider = get(),
        )
    }
}
