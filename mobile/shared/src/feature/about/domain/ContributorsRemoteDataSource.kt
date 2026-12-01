package com.alirahimi.shirazmetro.feature.about.domain

import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.Result

interface ContributorsRemoteDataSource {
    suspend fun fetchContributors(): Result<List<Contributor>, DataError.Network>
}
