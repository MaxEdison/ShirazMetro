package com.alirahimi.shirazmetro.feature.schedule.data

import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.EmptyResult
import com.alirahimi.shirazmetro.core.domain.Result
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLocalDataSource
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroNetwork
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroRemoteDataSource
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroRepository
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroTimeProvider
import com.alirahimi.shirazmetro.feature.schedule.domain.SavedSelection
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleQuery
import com.alirahimi.shirazmetro.feature.schedule.domain.TripSchedule
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class OfflineFirstMetroRepository(
    private val remoteDataSource: MetroRemoteDataSource,
    private val localDataSource: MetroLocalDataSource,
    private val timeProvider: MetroTimeProvider,
) : MetroRepository {

    override fun getStations(): Flow<Result<MetroNetwork, DataError>> = flow {
        val cached = (localDataSource.getCachedStations() as? Result.Success)?.data
        if (cached != null) {
            emit(Result.Success(cached))
        }

        when (val remoteResult = remoteDataSource.fetchStations()) {
            is Result.Success -> {
                val fresh = remoteResult.data
                if (cached != null && hasNetworkChanged(cached, fresh)) {
                    localDataSource.clearSchedules()
                }
                localDataSource.saveStations(fresh)
                emit(Result.Success(fresh))
            }

            is Result.Error -> {
                if (cached == null) {
                    emit(remoteResult)
                }
            }
        }
    }

    override fun getSchedule(query: ScheduleQuery): Flow<Result<TripSchedule, DataError>> = flow {
        val cached = (localDataSource.getCachedSchedule(query) as? Result.Success)?.data
        if (cached != null) {
            emit(Result.Success(cached))
        }

        when (val remoteResult = remoteDataSource.fetchSchedule(query)) {
            is Result.Success -> {
                val stamped = remoteResult.data.copy(
                    isFromCache = false,
                    cachedAtEpochMillis = timeProvider.currentEpochMillis(),
                )
                localDataSource.saveSchedule(stamped)
                emit(Result.Success(stamped))
            }

            is Result.Error -> {
                if (cached == null) {
                    emit(remoteResult)
                }
            }
        }
    }

    override suspend fun getSavedSelection(): SavedSelection {
        return localDataSource.getSavedSelection()
    }

    override suspend fun saveSelection(selection: SavedSelection): EmptyResult<DataError.Local> {
        return localDataSource.saveSelection(selection)
    }

    private fun hasNetworkChanged(cached: MetroNetwork, fresh: MetroNetwork): Boolean {
        return cached.lines != fresh.lines
    }
}
