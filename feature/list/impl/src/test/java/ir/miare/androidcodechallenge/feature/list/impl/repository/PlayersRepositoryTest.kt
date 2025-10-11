package ir.miare.androidcodechallenge.feature.list.impl.repository

import androidx.datastore.preferences.core.stringSetPreferencesKey
import app.cash.turbine.test
import ir.miare.androidcodechallenge.core.data.local.file.FileDataProvider
import ir.miare.androidcodechallenge.core.data.local.preferences.PreferencesDataStore
import ir.miare.androidcodechallenge.core.repository.model.LeagueSummaryDto
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class PlayersRepositoryTest {

    private lateinit var preferencesDataStore: PreferencesDataStore
    private lateinit var fileProvider: FileDataProvider
    private lateinit var json: Json
    private lateinit var repository: PlayersRepositoryImpl

    @Before
    fun setup() {
        preferencesDataStore = mock()
        fileProvider = mock()
        json = Json { ignoreUnknownKeys = true }
        
        repository = PlayersRepositoryImpl(
            preferencesDataStore = preferencesDataStore,
            fileProvider = fileProvider,
            json = json
        )
    }

    @Test
    fun `getFollowedPlayersFlow returns flow of followed players`() = runTest {
        // Given
        val followedPlayers = setOf("player1", "player2")
        whenever(preferencesDataStore.getStringsSet(any())).thenReturn(flowOf(followedPlayers))
        
        // When
        val result = repository.getFollowedPlayersFlow()
        
        // Then
        result.test {
            val players = awaitItem()
            assertEquals(followedPlayers, players)
            awaitComplete()
        }
    }
    
    @Test
    fun `followPlayer adds player to followed set`() = runTest {
        // Given
        val currentFollowed = setOf("player1")
        val playerToFollow = "player2"
        val expectedFollowed = setOf("player1", "player2")
        
        whenever(preferencesDataStore.getStringsSet(any())).thenReturn(flowOf(currentFollowed))
        
        // When
        repository.followPlayer(playerToFollow)
        
        // Then
        verify(preferencesDataStore).updateStringsSet(
            stringSetPreferencesKey("followed_players"),
            expectedFollowed
        )
    }
    
    @Test
    fun `unfollowPlayer removes player from followed set`() = runTest {
        // Given
        val currentFollowed = setOf("player1", "player2")
        val playerToUnfollow = "player2"
        val expectedFollowed = setOf("player1")
        
        whenever(preferencesDataStore.getStringsSet(any())).thenReturn(flowOf(currentFollowed))
        
        // When
        repository.unfollowPlayer(playerToUnfollow)
        
        // Then
        verify(preferencesDataStore).updateStringsSet(
            stringSetPreferencesKey("followed_players"),
            expectedFollowed
        )
    }
    
    @Test
    fun `getLeagueSummariesPaginated returns paginated data`() = runTest {
        // Given
        val mockData = listOf(
            LeagueSummaryDto(id = "league1", name = "League 1", players = emptyList()),
            LeagueSummaryDto(id = "league2", name = "League 2", players = emptyList()),
            LeagueSummaryDto(id = "league3", name = "League 3", players = emptyList())
        )
        
        whenever(fileProvider.readJsonAsKotlinx<List<LeagueSummaryDto>>(any(), any())).thenReturn(
            Result.success(mockData)
        )
        
        // When - request first page with size 2
        val result = repository.getLeagueSummariesPaginated("data.json", 0, 2)
        
        // Then
        assertTrue(result.isSuccess)
        val paginatedResult = result.getOrNull()!!
        assertEquals(2, paginatedResult.data.size)
        assertEquals(true, paginatedResult.hasMore)
        assertEquals(3, paginatedResult.totalCount)
        assertEquals("league1", paginatedResult.data[0].id)
        assertEquals("league2", paginatedResult.data[1].id)
        
        // When - request second page with size 2
        val result2 = repository.getLeagueSummariesPaginated("data.json", 1, 2)
        
        // Then
        assertTrue(result2.isSuccess)
        val paginatedResult2 = result2.getOrNull()!!
        assertEquals(1, paginatedResult2.data.size)
        assertEquals(false, paginatedResult2.hasMore)
        assertEquals(3, paginatedResult2.totalCount)
        assertEquals("league3", paginatedResult2.data[0].id)
    }
}