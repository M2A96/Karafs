package ir.miare.androidcodechallenge.feature.list.impl.repository

import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.data.local.file.FileDataProvider
import ir.miare.androidcodechallenge.core.data.local.preferences.PreferencesDataStore
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.core.repository.model.LeagueSummaryDto
import ir.miare.androidcodechallenge.core.tooling.extension.local.readJsonAsKotlinx
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

data class PaginatedResult<T>(
    val data: List<T>,
    val hasMore: Boolean,
    val totalCount: Int
)

interface PlayersRepository {
    fun getFollowedPlayersFlow(): Flow<Set<String>>
    suspend fun followPlayer(playerName: String)
    suspend fun unfollowPlayer(playerName: String)
    suspend fun getLeagueSummaries(fileName: String): Result<List<LeagueSummaryDto>>
    suspend fun getLeagueSummariesPaginated(
        fileName: String,
        page: Int,
        pageSize: Int = 10
    ): Result<PaginatedResult<LeagueSummaryDto>>
}

/**
 * PlayersRepository implementation that uses the [PreferencesDataStore] to fetch the players info.
 */
@ContributesBinding(AppScope::class)
@Singleton
class PlayersRepositoryImpl @Inject constructor(
    private val preferencesDataStore: PreferencesDataStore,
    private val fileProvider: FileDataProvider,
    private val json: Json
) : PlayersRepository {

    private var cachedLeagueSummaries: List<LeagueSummaryDto>? = null

    // CHANGED: Return Flow for reactive updates
    override fun getFollowedPlayersFlow(): Flow<Set<String>> {
        return preferencesDataStore.getStringsSet(stringSetPreferencesKey("followed_players"))
            .catch { e ->
                // Emit empty set on error
                emit(emptySet())
            }
    }

    override suspend fun followPlayer(playerName: String) {
        val currentFollowed = preferencesDataStore.getStringsSet(stringSetPreferencesKey("followed_players")).first()
        val updatedFollowed = currentFollowed + playerName
        preferencesDataStore.updateStringsSet(stringSetPreferencesKey("followed_players"), updatedFollowed)
    }

    override suspend fun unfollowPlayer(playerName: String) {
        val currentFollowed = preferencesDataStore.getStringsSet(stringSetPreferencesKey("followed_players")).first()
        val updatedFollowed = currentFollowed - playerName
        preferencesDataStore.updateStringsSet(stringSetPreferencesKey("followed_players"), updatedFollowed)
    }

    override suspend fun getLeagueSummaries(fileName: String): Result<List<LeagueSummaryDto>> {
        return fileProvider.readJsonAsKotlinx<List<LeagueSummaryDto>>(fileName, json)
    }

    override suspend fun getLeagueSummariesPaginated(
        fileName: String,
        page: Int,
        pageSize: Int
    ): Result<PaginatedResult<LeagueSummaryDto>> {
        return try {
//            delay(1000)
            // Load all data once and cache it
            if (cachedLeagueSummaries == null) {
                val result = fileProvider.readJsonAsKotlinx<List<LeagueSummaryDto>>(fileName, json)
                result.getOrNull()?.let { cachedLeagueSummaries = it }
                    ?: return Result.failure(result.exceptionOrNull() ?: Exception("Failed to load data"))
            }

            val allData = cachedLeagueSummaries!!
            val startIndex = page * pageSize
            val endIndex = minOf(startIndex + pageSize, allData.size)

            if (startIndex >= allData.size) {
                // No more data
                Result.success(
                    PaginatedResult(
                        data = emptyList(),
                        hasMore = false,
                        totalCount = allData.size
                    )
                )
            } else {
                val paginatedData = allData.subList(startIndex, endIndex)
                Result.success(
                    PaginatedResult(
                        data = paginatedData,
                        hasMore = endIndex < allData.size,
                        totalCount = allData.size
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}