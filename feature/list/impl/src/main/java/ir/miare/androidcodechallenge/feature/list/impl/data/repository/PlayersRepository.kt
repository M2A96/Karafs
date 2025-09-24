package ir.miare.androidcodechallenge.feature.list.impl.data.repository

import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.data.local.file.FileDataProvider
import ir.miare.androidcodechallenge.core.data.local.preferences.PreferencesDataStore
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.core.tooling.extension.local.readJsonAsKotlinx
import ir.miare.androidcodechallenge.feature.list.impl.data.repository.model.LeagueSummaryDto
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

interface PlayersRepository {
    suspend fun getFollowedPlayers(): Set<String>
    suspend fun followPlayer(playerName: String)
    suspend fun unfollowPlayer(playerName: String)
    suspend fun getLeagueSummaries(fileName: String): Result<List<LeagueSummaryDto>>
}

/**
 * HistoricalChartRepository implementation that uses the [PreferencesDataStore] to fetch the players info.
 */
@ContributesBinding(AppScope::class)
@Singleton
class PlayersRepositoryImpl @Inject constructor(
    private val preferencesDataStore: PreferencesDataStore,
    private val fileProvider: FileDataProvider,
    private val json: Json
) : PlayersRepository {

    private val followedPlayersKey = stringSetPreferencesKey("followed_players")

    override suspend fun getFollowedPlayers(): Set<String> {
        return preferencesDataStore.getStringsSet(followedPlayersKey).first()
    }

    override suspend fun followPlayer(playerName: String) {
        val currentFollowed = getFollowedPlayers()
        val updatedFollowed = currentFollowed + playerName
        preferencesDataStore.updateStringsSet(followedPlayersKey, updatedFollowed)
    }

    override suspend fun unfollowPlayer(playerName: String) {
        val currentFollowed = getFollowedPlayers()
        val updatedFollowed = currentFollowed - playerName
        preferencesDataStore.updateStringsSet(followedPlayersKey, updatedFollowed)
    }

    override suspend fun getLeagueSummaries(fileName: String): Result<List<LeagueSummaryDto>> {
        return fileProvider.readJsonAsKotlinx<List<LeagueSummaryDto>>(fileName, json)
    }
}