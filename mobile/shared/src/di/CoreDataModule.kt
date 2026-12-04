package com.alirahimi.shirazmetro.di

import com.alirahimi.shirazmetro.core.data.HttpClientFactory
import com.alirahimi.shirazmetro.core.data.createPlatformDataStore
import com.alirahimi.shirazmetro.core.data.createPlatformHttpEngine
import org.koin.dsl.module

val coreDataModule = module {
    single { HttpClientFactory.createJson() }
    single { createPlatformHttpEngine() }
    single { HttpClientFactory.create(engine = get(), json = get()) }
    single { createPlatformDataStore() }
}
