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

class OfflineFirstMetroRepository(
    private val remoteDataSource: MetroRemoteDataSource,
    private val localDataSource: MetroLocalDataSource,
    private val timeProvider: MetroTimeProvider,
) : MetroRepository {

    override suspend fun getStations(): Result<MetroNetwork, DataError> {
        return when (val remoteResult = remoteDataSource.fetchStations()) {
            is Result.Success -> {
                localDataSource.saveStations(remoteResult.data)
                remoteResult
            }

            is Result.Error -> {
                when (val cachedResult = localDataSource.getCachedStations()) {
                    is Result.Success -> cachedResult
                    is Result.Error -> remoteResult
                }
            }
        }
    }

    override suspend fun getSchedule(query: ScheduleQuery): Result<TripSchedule, DataError> {
        return when (val remoteResult = remoteDataSource.fetchSchedule(query)) {
            is Result.Success -> {
                val stamped = remoteResult.data.copy(
                    isFromCache = false,
                    cachedAtEpochMillis = timeProvider.currentEpochMillis(),
                )
                localDataSource.saveSchedule(stamped)
                Result.Success(stamped)
            }

            is Result.Error -> {
                when (val cachedResult = localDataSource.getCachedSchedule(query)) {
                    is Result.Success -> cachedResult
                    is Result.Error -> remoteResult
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
}
