package com.alirahimi.shirazmetro.feature.about.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alirahimi.shirazmetro.core.domain.onFailure
import com.alirahimi.shirazmetro.core.domain.onSuccess
import com.alirahimi.shirazmetro.feature.about.domain.ContributorsRemoteDataSource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AboutViewModel(
    private val contributorsRemoteDataSource: ContributorsRemoteDataSource,
) : ViewModel() {

    private val _state = MutableStateFlow(AboutState())
    val state = _state.asStateFlow()

    init {
        loadContributors()
    }

    fun onAction(action: AboutAction) {
        when (action) {
            AboutAction.OnRetryContributors -> loadContributors()
        }
    }

    private fun loadContributors() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, hasError = false) }
            contributorsRemoteDataSource.fetchContributors()
                .onSuccess { list ->
                    _state.update {
                        it.copy(
                            contributors = list.map { contributor -> contributor.toContributorUi() },
                            isLoading = false,
                            hasError = false,
                        )
                    }
                }
                .onFailure {
                    _state.update {
                        it.copy(
                            isLoading = false,
                            hasError = true,
                        )
                    }
                }
        }
    }
}
