package ir.miare.androidcodechallenge.feature.list.impl.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squareup.anvil.annotations.ContributesMultibinding
import ir.miare.androidcodechallenge.core.di.common.CompositeErrorMapper
import ir.miare.androidcodechallenge.core.di.scope.MainScreenScope
import ir.miare.androidcodechallenge.core.di.viewmodel.ViewModelKey
import ir.miare.androidcodechallenge.core.domain.model.League
import ir.miare.androidcodechallenge.core.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.core.domain.model.Player
import ir.miare.androidcodechallenge.core.domain.model.SortOption
import ir.miare.androidcodechallenge.core.tooling.extension.coroutines.eventsFlow
import ir.miare.androidcodechallenge.feature.favourite.api.navigation.FavouritesRouteRequest
import ir.miare.androidcodechallenge.feature.list.impl.domain.FollowPlayerUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.GetFollowedPlayersUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.GetLeagueSummariesUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.UnfollowPlayerUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayersListConfig(
    val defaultSortOption: SortOption = SortOption.NAME_ASC,
    val pageSize: Int = 2
)

/**
 * ViewModel responsible for managing players list data with follow functionality
 * Players are grouped by leagues and can be sorted across all leagues
 */
@ContributesMultibinding(
    scope = MainScreenScope::class,
    boundType = ViewModel::class
)
@ViewModelKey(PlayersViewModel::class)
class PlayersViewModel @Inject constructor(
    private val getLeagueSummariesUseCase: GetLeagueSummariesUseCase,
    private val followPlayerUseCase: FollowPlayerUseCase,
    private val unfollowPlayerUseCase: UnfollowPlayerUseCase,
    private val getFollowedPlayersUseCase: GetFollowedPlayersUseCase,
    private val errorMapper: CompositeErrorMapper,
) : ViewModel() {

    private val config = PlayersListConfig()
    private val currentSort = MutableStateFlow(config.defaultSortOption)

    // Pagination state
    private val currentPage = MutableStateFlow(0)
    private val allLeagues = MutableStateFlow<List<LeagueSummary>>(emptyList())
    private val _isLoadingMore = MutableStateFlow(false)
    private val hasMoreData = MutableStateFlow(true)

    val uiState: StateFlow<PlayersUiState>

    private val _events = viewModelScope.eventsFlow<PlayersListUiEvent>()
    val events: Flow<PlayersListUiEvent> = _events

    init {
        uiState = combine(
            allLeagues,
            getFollowedPlayersFlow(),
            currentSort,
            _isLoadingMore,
            hasMoreData
        ) { leagueSummaries, followedPlayers, sortOption, loading, hasMore ->
            Log.d("PlayersViewModel", "Combining flows - Followed: $followedPlayers, Leagues: ${leagueSummaries.size}, Loading: $loading")

            if (leagueSummaries.isEmpty() && !loading) {
                // Return loading state until first page is loaded
                PlayersUiState.Loading
            } else {
                val uiModels = leagueSummaries.map { it.toUiModel(followedPlayers) }
                val sortedLeagues = sortLeagueSummaries(uiModels, sortOption)
                PlayersUiState.Success(
                    leagues = sortedLeagues,
                    sortOption = sortOption,
                    isLoadingMore = loading,
                    hasMoreData = hasMore
                )
            }
        }
            .onEach { state ->
                if (state is PlayersUiState.Success) {
                    val followedCount = state.leagues.flatMap { it.players }.count { it.isFollowed }
                    Log.d("PlayersViewModel", "UI State updated - Followed players: $followedCount, Total leagues: ${state.leagues.size}, isLoadingMore: ${state.isLoadingMore}, hasMoreData: ${state.hasMoreData}")
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                PlayersUiState.Loading,
            )

        // Load first page after state flow is set up
        loadNextPage()
    }

    /**
     * Loads the next page of league summaries
     * Prevents multiple simultaneous loads and respects hasMoreData flag
     */
    fun loadNextPage() {
        // Check if already loading or no more data
        if (_isLoadingMore.value) {
            Log.d("PlayersViewModel", "Already loading, skipping")
            return
        }

        if (!hasMoreData.value) {
            Log.d("PlayersViewModel", "No more data, skipping")
            return
        }

        viewModelScope.launch {
            // Set loading flag FIRST to prevent race condition
            _isLoadingMore.value = true
            Log.d("PlayersViewModel", "Loading page: ${currentPage.value}")

            try {
                getLeagueSummariesUseCase(
                    page = currentPage.value,
                    pageSize = config.pageSize
                )
                    .onSuccess { paginatedLeagues ->
                        Log.d("PlayersViewModel", "Loaded ${paginatedLeagues.data.size} leagues, hasMore: ${paginatedLeagues.hasMore}, total: ${paginatedLeagues.totalCount}")

                        // Append new data to existing list
                        val updatedList = allLeagues.value + paginatedLeagues.data
                        allLeagues.value = updatedList

                        // Update pagination state
                        hasMoreData.value = paginatedLeagues.hasMore
                        if (paginatedLeagues.hasMore) {
                            currentPage.value += 1
                        }
                    }
                    .onFailure { throwable ->
                        Log.e("PlayersViewModel", "Error loading page ${currentPage.value}", throwable)
                        handleError(throwable)
                    }
            } finally {
                // Always reset loading flag
                _isLoadingMore.value = false
            }
        }
    }

    private fun getFollowedPlayersFlow(): Flow<Set<String>> =
        getFollowedPlayersUseCase
            .invoke()
            .onEach { result ->
                Log.d("PlayersViewModel", "Followed players flow result: $result")
            }
            .map { result ->
                result.getOrElse { throwable ->
                    Log.e("PlayersViewModel", "Error getting followed players", throwable)
                    handleError(throwable)
                    emptySet()
                }
            }

    private fun LeagueSummary.toUiModel(followedPlayers: Set<String>): LeagueSummaryUiModel {
        return LeagueSummaryUiModel(
            league = league.toUiModel(),
            players = players.map { it.toUiModel(followedPlayers.contains(it.name)) }
        )
    }

    private fun League.toUiModel(): LeagueUiModel {
        return LeagueUiModel(
            name = name,
            country = country,
            rank = rank,
            totalMatches = totalMatches
        )
    }

    private fun Player.toUiModel(isFollowed: Boolean): PlayerUiModel {
        return PlayerUiModel(
            name = name,
            teamName = team.name,
            totalGoals = "$totalGoal goals",
            isFollowed = isFollowed
        )
    }

    private fun sortLeagueSummaries(
        leagueSummaries: List<LeagueSummaryUiModel>,
        sortOption: SortOption
    ): List<LeagueSummaryUiModel> {
        return leagueSummaries.map { summary ->
            summary.copy(
                players = sortPlayers(summary.players, sortOption)
            )
        }
    }

    private fun sortPlayers(players: List<PlayerUiModel>, sortOption: SortOption): List<PlayerUiModel> {
        return when (sortOption) {
            SortOption.NAME_ASC -> players.sortedBy { it.name }
            SortOption.NAME_DESC -> players.sortedByDescending { it.name }
            SortOption.GOALS_HIGH_TO_LOW -> players.sortedByDescending {
                it.totalGoals.filter { char -> char.isDigit() }.toIntOrNull() ?: 0
            }
            SortOption.GOALS_LOW_TO_HIGH -> players.sortedBy {
                it.totalGoals.filter { char -> char.isDigit() }.toIntOrNull() ?: 0
            }
            SortOption.TEAM_ASC -> players.sortedBy { it.teamName }
            SortOption.TEAM_DESC -> players.sortedByDescending { it.teamName }
        }
    }

    fun onFollowToggle(playerName: String) {
        Log.d("PlayersViewModel", "onFollowToggle called for: $playerName")
        viewModelScope.launch {
            val currentState = uiState.value
            if (currentState is PlayersUiState.Success) {
                val player = currentState.leagues
                    .flatMap { it.players }
                    .find { it.name == playerName }

                if (player != null) {
                    Log.d("PlayersViewModel", "Player found: $playerName, isFollowed: ${player.isFollowed}")

                    val result = if (player.isFollowed) {
                        Log.d("PlayersViewModel", "Unfollowing: $playerName")
                        unfollowPlayerUseCase.invoke(playerName)
                    } else {
                        Log.d("PlayersViewModel", "Following: $playerName")
                        followPlayerUseCase.invoke(playerName)
                    }

                    result.onSuccess {
                        Log.d("PlayersViewModel", "Follow/Unfollow successful for: $playerName")
                    }

                    result.onFailure { throwable ->
                        Log.e("PlayersViewModel", "Follow/Unfollow failed for: $playerName", throwable)
                        handleError(throwable)
                    }
                } else {
                    Log.e("PlayersViewModel", "Player not found: $playerName")
                }
            } else {
                Log.e("PlayersViewModel", "UI state is not Success: ${currentState::class.simpleName}")
            }
        }
    }

    fun onSortChanged(sortOption: SortOption) {
        currentSort.value = sortOption
    }

    fun onItemClick(playerName: String) {
        Log.d("PlayersViewModel", "onItemClick: clicked on $playerName")
    }

    fun onFavouritesClick() {
        viewModelScope.launch {
            _events.emit(PlayersListUiEvent.NavigateToFollowedPlayers(
                FavouritesRouteRequest
            ))
        }
    }

    private fun handleError(throwable: Throwable) {
        viewModelScope.launch {
            _events.emit(PlayersListUiEvent.ShowSnackbar(errorMapper.getErrorMessage(throwable)))
        }
    }
}