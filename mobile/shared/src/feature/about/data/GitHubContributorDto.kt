package com.alirahimi.shirazmetro.feature.about.data

import com.alirahimi.shirazmetro.feature.about.domain.Contributor
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GitHubContributorDto(
    @SerialName("login") val login: String,
    @SerialName("avatar_url") val avatarUrl: String = "",
    @SerialName("html_url") val htmlUrl: String,
    @SerialName("contributions") val contributions: Int = 0,
)

fun GitHubContributorDto.toContributor(): Contributor {
    val sizedAvatar = if (avatarUrl.isNotEmpty()) {
        val separator = if ('?' in avatarUrl) "&" else "?"
        "$avatarUrl${separator}s=112"
    } else {
        ""
    }
    return Contributor(
        login = login,
        avatarUrl = sizedAvatar,
        profileUrl = htmlUrl,
        contributions = contributions,
    )
}
