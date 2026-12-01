package com.alirahimi.shirazmetro.feature.schedule.domain

import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.Result

interface MetroRemoteDataSource {
    suspend fun fetchStations(): Result<MetroNetwork, DataError.Network>
    suspend fun fetchSchedule(query: ScheduleQuery): Result<TripSchedule, DataError.Network>
}
