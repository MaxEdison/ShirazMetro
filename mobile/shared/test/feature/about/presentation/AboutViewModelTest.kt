package com.alirahimi.shirazmetro.feature.about.presentation

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.Result
import com.alirahimi.shirazmetro.feature.about.domain.Contributor
import com.alirahimi.shirazmetro.feature.about.domain.ContributorsRemoteDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AboutViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loads contributors on init`() = runTest {
        val dataSource = FakeContributorsRemoteDataSource(
            result = Result.Success(
                listOf(
                    Contributor("MaxEdison", "https://avatars.githubusercontent.com/u/1", "https://github.com/MaxEdison", 42),
                    Contributor("AliRahimi", "https://avatars.githubusercontent.com/u/2", "https://github.com/AliRahimi", 18),
                ),
            ),
        )

        val viewModel = AboutViewModel(dataSource)
        val state = viewModel.state.value

        assertThat(state.isLoading).isFalse()
        assertThat(state.hasError).isFalse()
        assertThat(state.contributors.map { it.login }).containsExactly("MaxEdison", "AliRahimi")
    }

    @Test
    fun `shows error on failure and recovers on retry`() = runTest {
        val dataSource = FakeContributorsRemoteDataSource(
            result = Result.Error(DataError.Network.NO_INTERNET),
        )

        val viewModel = AboutViewModel(dataSource)
        assertThat(viewModel.state.value.hasError).isTrue()

        dataSource.result = Result.Success(
            listOf(Contributor("MaxEdison", "https://avatars.githubusercontent.com/u/1", "https://github.com/MaxEdison", 42)),
        )
        viewModel.onAction(AboutAction.OnRetryContributors)

        assertThat(viewModel.state.value.hasError).isFalse()
        assertThat(viewModel.state.value.contributors.map { it.login }).containsExactly("MaxEdison")
    }
}

private class FakeContributorsRemoteDataSource(
    var result: Result<List<Contributor>, DataError.Network>,
) : ContributorsRemoteDataSource {
    override suspend fun fetchContributors(): Result<List<Contributor>, DataError.Network> = result
}
