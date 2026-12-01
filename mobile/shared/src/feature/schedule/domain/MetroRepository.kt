package com.alirahimi.shirazmetro.feature.schedule.domain

import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.EmptyResult
import com.alirahimi.shirazmetro.core.domain.Result

interface MetroRepository {
    suspend fun getStations(): Result<MetroNetwork, DataError>
    suspend fun getSchedule(query: ScheduleQuery): Result<TripSchedule, DataError>
    suspend fun getSavedSelection(): SavedSelection
    suspend fun saveSelection(selection: SavedSelection): EmptyResult<DataError.Local>
}
