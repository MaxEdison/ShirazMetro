package com.alirahimi.shirazmetro.feature.schedule.data

import com.alirahimi.shirazmetro.core.data.safeGet
import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.Result
import com.alirahimi.shirazmetro.core.domain.map
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLine
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroNetwork
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroRemoteDataSource
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleQuery
import com.alirahimi.shirazmetro.feature.schedule.domain.TripSchedule
import io.ktor.client.HttpClient

class KtorMetroRemoteDataSource(
    private val httpClient: HttpClient,
) : MetroRemoteDataSource {

    override suspend fun fetchStations(): Result<MetroNetwork, DataError.Network> {
        val result = httpClient.safeGet<StationsResponseDto>(route = "/stations/stations")
        return when (result) {
            is Result.Error -> result
            is Result.Success -> {
                val network = result.data.toMetroNetwork(isFromCache = false)
                val line1Stations = network.stationsFor(MetroLine.LINE_1)?.stations.orEmpty()
                if (line1Stations.isEmpty()) {
                    Result.Error(DataError.Network.SERIALIZATION)
                } else {
                    Result.Success(network)
                }
            }
        }
    }

    override suspend fun fetchSchedule(
        query: ScheduleQuery,
    ): Result<TripSchedule, DataError.Network> {
        return httpClient.safeGet<ScheduleResponseDto>(
            route = "/schedules/calculate",
            queryParameters = mapOf(
                "startStation" to query.startStation,
                "destinationStation" to query.destinationStation,
                "holiday" to if (query.isHoliday) "yes" else "no",
                "line" to query.line.apiKey,
            ),
        ).map { dto ->
            dto.toTripSchedule(query = query, isFromCache = false)
        }
    }
}
