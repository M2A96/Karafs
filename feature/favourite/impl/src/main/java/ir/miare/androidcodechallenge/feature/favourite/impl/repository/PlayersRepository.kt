package ir.miare.androidcodechallenge.feature.favourite.impl.repository

import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.data.local.file.FileDataProvider
import ir.miare.androidcodechallenge.core.data.local.preferences.PreferencesDataStore
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.core.repository.model.LeagueSummaryDto
import ir.miare.androidcodechallenge.core.tooling.extension.local.readJsonAsKotlinx
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

interface PlayersRepository {
    fun getFollowedPlayersFlow(): Flow<Set<String>>
    suspend fun followPlayer(playerName: String)
    suspend fun unfollowPlayer(playerName: String)
    suspend fun getLeagueSummaries(fileName: String): Result<List<LeagueSummaryDto>>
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
}