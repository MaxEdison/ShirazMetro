package com.alirahimi.shirazmetro.di

import com.alirahimi.shirazmetro.feature.schedule.data.DataStoreMetroLocalDataSource
import com.alirahimi.shirazmetro.feature.schedule.data.KtorMetroRemoteDataSource
import com.alirahimi.shirazmetro.feature.schedule.data.OfflineFirstMetroRepository
import com.alirahimi.shirazmetro.feature.schedule.data.SystemMetroTimeProvider
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLocalDataSource
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroRemoteDataSource
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroRepository
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroTimeProvider
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val scheduleDataModule = module {
    singleOf(::SystemMetroTimeProvider) { bind<MetroTimeProvider>() }
    singleOf(::KtorMetroRemoteDataSource) { bind<MetroRemoteDataSource>() }
    singleOf(::DataStoreMetroLocalDataSource) { bind<MetroLocalDataSource>() }
    singleOf(::OfflineFirstMetroRepository) { bind<MetroRepository>() }
}
