package ir.miare.androidcodechallenge.feature.list.impl.ui

import app.cash.turbine.test
import ir.miare.androidcodechallenge.core.di.common.CompositeErrorMapper
import ir.miare.androidcodechallenge.core.domain.model.League
import ir.miare.androidcodechallenge.core.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.core.domain.model.Player
import ir.miare.androidcodechallenge.core.domain.model.SortOption
import ir.miare.androidcodechallenge.feature.list.impl.domain.FollowPlayerUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.GetFollowedPlayersUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.GetLeagueSummariesUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.UnfollowPlayerUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@ExperimentalCoroutinesApi
class PlayersViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    
    private lateinit var getLeagueSummariesUseCase: GetLeagueSummariesUseCase
    private lateinit var followPlayerUseCase: FollowPlayerUseCase
    private lateinit var unfollowPlayerUseCase: UnfollowPlayerUseCase
    private lateinit var getFollowedPlayersUseCase: GetFollowedPlayersUseCase
    private lateinit var errorMapper: CompositeErrorMapper
    private lateinit var viewModel: PlayersViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        
        getLeagueSummariesUseCase = mock()
        followPlayerUseCase = mock()
        unfollowPlayerUseCase = mock()
        getFollowedPlayersUseCase = mock()
        errorMapper = mock()
        
        // Default mock behavior
        whenever(getFollowedPlayersUseCase.invoke()).thenReturn(flowOf(emptySet()))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }
    
    @Test
    fun `initial state is Loading`() = runTest {
        // Given
        whenever(getLeagueSummariesUseCase.invoke(any(), any())).thenReturn(flowOf(emptyList()))
        
        // When
        viewModel = createViewModel()
        
        // Then
        viewModel.uiState.test {
            val initialState = awaitItem()
            assertTrue(initialState is PlayersUiState.Loading)
        }
    }
    
    @Test
    fun `loadNextPage loads league summaries`() = runTest {
        // Given
        val mockLeagues = createMockLeagues()
        whenever(getLeagueSummariesUseCase.invoke(any(), any())).thenReturn(flowOf(mockLeagues))
        
        // When
        viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onEvent(PlayersListUiEvent.LoadNextPage)
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(getLeagueSummariesUseCase).invoke(any(), any())
        viewModel.uiState.test {
            val state = awaitItem()
            assertTrue(state is PlayersUiState.Success)
            if (state is PlayersUiState.Success) {
                assertEquals(2, state.leagues.size)
            }
        }
    }
    
    @Test
    fun `follow player updates followed players list`() = runTest {
        // Given
        val mockLeagues = createMockLeagues()
        val playerId = "player1"
        whenever(getLeagueSummariesUseCase.invoke(any(), any())).thenReturn(flowOf(mockLeagues))
        whenever(getFollowedPlayersUseCase.invoke()).thenReturn(flowOf(setOf(playerId)))
        
        // When
        viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onEvent(PlayersListUiEvent.FollowPlayer(playerId))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(followPlayerUseCase).invoke(playerId)
        viewModel.uiState.test {
            val state = awaitItem()
            if (state is PlayersUiState.Success) {
                val followedPlayer = state.leagues.flatMap { it.players }.find { it.id == playerId }
                assertTrue(followedPlayer?.isFollowed == true)
            }
        }
    }
    
    @Test
    fun `unfollow player updates followed players list`() = runTest {
        // Given
        val mockLeagues = createMockLeagues()
        val playerId = "player1"
        whenever(getLeagueSummariesUseCase.invoke(any(), any())).thenReturn(flowOf(mockLeagues))
        whenever(getFollowedPlayersUseCase.invoke()).thenReturn(flowOf(emptySet()))
        
        // When
        viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onEvent(PlayersListUiEvent.UnfollowPlayer(playerId))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        verify(unfollowPlayerUseCase).invoke(playerId)
    }
    
    @Test
    fun `change sort option updates state`() = runTest {
        // Given
        val mockLeagues = createMockLeagues()
        whenever(getLeagueSummariesUseCase.invoke(any(), any())).thenReturn(flowOf(mockLeagues))
        
        // When
        viewModel = createViewModel()
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onEvent(PlayersListUiEvent.ChangeSortOption(SortOption.SCORE_DESC))
        testDispatcher.scheduler.advanceUntilIdle()
        
        // Then
        viewModel.uiState.test {
            val state = awaitItem()
            if (state is PlayersUiState.Success) {
                assertEquals(SortOption.SCORE_DESC, state.sortOption)
            }
        }
    }
    
    private fun createViewModel(): PlayersViewModel {
        return PlayersViewModel(
            getLeagueSummariesUseCase,
            followPlayerUseCase,
            unfollowPlayerUseCase,
            getFollowedPlayersUseCase,
            errorMapper
        )
    }
    
    private fun createMockLeagues(): List<LeagueSummary> {
        val player1 = Player("player1", "Player 1", 90)
        val player2 = Player("player2", "Player 2", 85)
        val player3 = Player("player3", "Player 3", 95)
        val player4 = Player("player4", "Player 4", 88)
        
        return listOf(
            LeagueSummary(
                league = League("league1", "Premier League"),
                players = listOf(player1, player2)
            ),
            LeagueSummary(
                league = League("league2", "La Liga"),
                players = listOf(player3, player4)
            )
        )
    }
}