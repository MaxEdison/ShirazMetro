package com.alirahimi.shirazmetro.feature.about.presentation

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import com.alirahimi.shirazmetro.core.presentation.toPersianDigits
import com.alirahimi.shirazmetro.feature.about.domain.Contributor

@Immutable
data class ContributorUi(
    val login: String,
    val initial: String,
    val avatarUrl: String,
    val profileUrl: String,
    val commitsText: String,
)

fun Contributor.toContributorUi(): ContributorUi = ContributorUi(
    login = login,
    initial = login.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
    avatarUrl = avatarUrl,
    profileUrl = profileUrl,
    commitsText = contributions.toPersianDigits(),
)

@Stable
data class AboutState(
    val contributors: List<ContributorUi> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
)

sealed interface AboutAction {
    data object OnRetryContributors : AboutAction
}
