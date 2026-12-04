package com.alirahimi.shirazmetro.feature.schedule.domain

import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.EmptyResult
import com.alirahimi.shirazmetro.core.domain.Result

interface MetroLocalDataSource {
    suspend fun getCachedStations(): Result<MetroNetwork, DataError.Local>
    suspend fun saveStations(network: MetroNetwork): EmptyResult<DataError.Local>
    suspend fun getCachedSchedule(query: ScheduleQuery): Result<TripSchedule, DataError.Local>
    suspend fun saveSchedule(schedule: TripSchedule): EmptyResult<DataError.Local>
    suspend fun clearSchedules(): EmptyResult<DataError.Local>
    suspend fun getSavedSelection(): SavedSelection
    suspend fun saveSelection(selection: SavedSelection): EmptyResult<DataError.Local>
}
