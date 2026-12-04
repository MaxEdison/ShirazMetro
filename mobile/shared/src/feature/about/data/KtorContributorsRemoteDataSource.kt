package com.alirahimi.shirazmetro.feature.about.data

import com.alirahimi.shirazmetro.core.data.safeGet
import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.Result
import com.alirahimi.shirazmetro.core.domain.map
import com.alirahimi.shirazmetro.feature.about.domain.Contributor
import com.alirahimi.shirazmetro.feature.about.domain.ContributorsRemoteDataSource
import io.ktor.client.HttpClient

class KtorContributorsRemoteDataSource(
    private val httpClient: HttpClient,
) : ContributorsRemoteDataSource {

    override suspend fun fetchContributors(): Result<List<Contributor>, DataError.Network> {
        return httpClient.safeGet<List<GitHubContributorDto>>(
            route = CONTRIBUTORS_URL,
        ).map { list ->
            list.map { it.toContributor() }
                .sortedByDescending { it.contributions }
        }
    }

    private companion object {
        const val CONTRIBUTORS_URL =
            "https://api.github.com/repos/MaxEdison/ShirazMetro/contributors?per_page=100"
    }
}
