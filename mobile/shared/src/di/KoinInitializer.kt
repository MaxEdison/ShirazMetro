package com.alirahimi.shirazmetro.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.mp.KoinPlatformTools

fun initKoin(appDeclaration: KoinAppDeclaration = {}) {
    if (KoinPlatformTools.defaultContext().getOrNull() != null) return
    startKoin {
        appDeclaration()
        modules(
            coreDataModule,
            scheduleDataModule,
            schedulePresentationModule,
            aboutModule,
        )
    }
}
