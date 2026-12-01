package com.alirahimi.shirazmetro.di

import com.alirahimi.shirazmetro.feature.about.data.KtorContributorsRemoteDataSource
import com.alirahimi.shirazmetro.feature.about.domain.ContributorsRemoteDataSource
import com.alirahimi.shirazmetro.feature.about.presentation.AboutViewModel
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val aboutModule = module {
    singleOf(::KtorContributorsRemoteDataSource) { bind<ContributorsRemoteDataSource>() }
    viewModelOf(::AboutViewModel)
}
