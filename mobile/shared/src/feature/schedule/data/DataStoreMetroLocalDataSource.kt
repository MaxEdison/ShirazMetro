package com.alirahimi.shirazmetro.feature.schedule.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import co.touchlab.kermit.Logger
import com.alirahimi.shirazmetro.core.domain.DataError
import com.alirahimi.shirazmetro.core.domain.EmptyResult
import com.alirahimi.shirazmetro.core.domain.Result
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroLocalDataSource
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroNetwork
import com.alirahimi.shirazmetro.feature.schedule.domain.MetroTimeProvider
import com.alirahimi.shirazmetro.feature.schedule.domain.SavedSelection
import com.alirahimi.shirazmetro.feature.schedule.domain.ScheduleQuery
import com.alirahimi.shirazmetro.feature.schedule.domain.TripSchedule
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json

class DataStoreMetroLocalDataSource(
    private val dataStore: DataStore<Preferences>,
    private val json: Json,
    private val timeProvider: MetroTimeProvider,
) : MetroLocalDataSource {

    override suspend fun getCachedStations(): Result<MetroNetwork, DataError.Local> {
        return try {
            val raw = dataStore.data.first()[KEY_STATIONS_CACHE]
                ?: return Result.Error(DataError.Local.NOT_FOUND)
            val dto = json.decodeFromString<StationsResponseDto>(raw)
            val network = dto.toMetroNetwork(isFromCache = true)
            if (network.lines.isEmpty()) {
                Result.Error(DataError.Local.NOT_FOUND)
            } else {
                Result.Success(network)
            }
        } catch (e: Exception) {
            Logger.withTag("MetroCache").w(e) { "Failed to read cached stations" }
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun saveStations(network: MetroNetwork): EmptyResult<DataError.Local> {
        return try {
            val encoded = json.encodeToString(network.toStationsResponseDto())
            dataStore.edit { prefs ->
                prefs[KEY_STATIONS_CACHE] = encoded
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Logger.withTag("MetroCache").w(e) { "Failed to save stations cache" }
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun getCachedSchedule(
        query: ScheduleQuery,
    ): Result<TripSchedule, DataError.Local> {
        return try {
            val raw = dataStore.data.first()[KEY_SCHEDULES_CACHE]
                ?: return Result.Error(DataError.Local.NOT_FOUND)
            val cacheMap = json.decodeFromString<Map<String, CachedScheduleEntryDto>>(raw)
            val entry = cacheMap[query.cacheKey()]
                ?: return Result.Error(DataError.Local.NOT_FOUND)
            Result.Success(entry.toTripSchedule())
        } catch (e: Exception) {
            Logger.withTag("MetroCache").w(e) { "Failed to read cached schedule" }
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun saveSchedule(schedule: TripSchedule): EmptyResult<DataError.Local> {
        return try {
            val now = timeProvider.currentEpochMillis()
            val entry = schedule.toCachedEntryDto(fallbackEpochMillis = now)
            dataStore.edit { prefs ->
                val existing = prefs[KEY_SCHEDULES_CACHE]
                    ?.let {
                        runCatching {
                            json.decodeFromString<Map<String, CachedScheduleEntryDto>>(
                                it
                            )
                        }.getOrNull()
                    }
                    .orEmpty()
                    .toMutableMap()

                existing[schedule.query.cacheKey()] = entry

                val trimmed = if (existing.size > MAX_CACHED_SCHEDULES) {
                    existing.entries
                        .sortedByDescending { it.value.cachedAtEpochMillis }
                        .take(MAX_CACHED_SCHEDULES)
                        .associate { it.key to it.value }
                } else {
                    existing
                }

                prefs[KEY_SCHEDULES_CACHE] = json.encodeToString(trimmed)
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Logger.withTag("MetroCache").w(e) { "Failed to save schedule cache" }
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun clearSchedules(): EmptyResult<DataError.Local> {
        return try {
            dataStore.edit { prefs ->
                prefs.remove(KEY_SCHEDULES_CACHE)
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Logger.withTag("MetroCache").w(e) { "Failed to clear schedule cache" }
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    override suspend fun getSavedSelection(): SavedSelection {
        return try {
            val raw = dataStore.data.first()[KEY_SAVED_SELECTION] ?: return SavedSelection()
            json.decodeFromString<SavedSelectionDto>(raw).toSavedSelection()
        } catch (e: Exception) {
            Logger.withTag("MetroCache").w(e) { "Failed to read saved selection" }
            SavedSelection()
        }
    }

    override suspend fun saveSelection(selection: SavedSelection): EmptyResult<DataError.Local> {
        return try {
            val encoded = json.encodeToString(selection.toSavedSelectionDto())
            dataStore.edit { prefs ->
                prefs[KEY_SAVED_SELECTION] = encoded
            }
            Result.Success(Unit)
        } catch (e: Exception) {
            Logger.withTag("MetroCache").w(e) { "Failed to save selection" }
            Result.Error(DataError.Local.UNKNOWN)
        }
    }

    private companion object {
        val KEY_STATIONS_CACHE = stringPreferencesKey("cached_stations_v1")
        val KEY_SCHEDULES_CACHE = stringPreferencesKey("cached_schedules_v1")
        val KEY_SAVED_SELECTION = stringPreferencesKey("saved_selection_v1")
        const val MAX_CACHED_SCHEDULES = 30
    }
}
