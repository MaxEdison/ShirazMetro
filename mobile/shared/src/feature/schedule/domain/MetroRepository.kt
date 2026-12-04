package com.alirahimi.shirazmetro.feature.schedule.domain

import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.EmptyResult
import com.alirahimi.shirazmetro.core.domain.Result
import kotlinx.coroutines.flow.Flow

interface MetroRepository {
    fun getStations(): Flow<Result<MetroNetwork, DataError>>
    fun getSchedule(query: ScheduleQuery): Flow<Result<TripSchedule, DataError>>
    suspend fun getSavedSelection(): SavedSelection
    suspend fun saveSelection(selection: SavedSelection): EmptyResult<DataError.Local>
}
