package ir.miare.androidcodechallenge.feature.list.impl.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squareup.anvil.annotations.ContributesMultibinding
import ir.miare.androidcodechallenge.core.di.common.CompositeErrorMapper
import ir.miare.androidcodechallenge.core.di.scope.MainScreenScope
import ir.miare.androidcodechallenge.core.di.viewmodel.ViewModelKey
import ir.miare.androidcodechallenge.core.tooling.extension.coroutines.eventsFlow
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.League
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.Player
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.SortOption
import ir.miare.androidcodechallenge.feature.list.impl.domain.usecase.FollowPlayerUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.usecase.GetFollowedPlayersUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.usecase.GetLeagueSummariesUseCase
import ir.miare.androidcodechallenge.feature.list.impl.domain.usecase.UnfollowPlayerUseCase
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
    val defaultSortOption: SortOption = SortOption.NAME_ASC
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

    val uiState: StateFlow<PlayersUiState>

    private val _events = viewModelScope.eventsFlow<PlayersListUiEvent>()
    val events: Flow<PlayersListUiEvent> = _events

    init {
        uiState = combine(
            getLeagueSummariesFlow(),
            getFollowedPlayersFlow(),
            currentSort
        ) { leagueSummaries, followedPlayers, sortOption ->
            Log.d("PlayersViewModel", "Combining flows - Followed: $followedPlayers")
            val uiModels = leagueSummaries.map { it.toUiModel(followedPlayers) }
            val sortedLeagues = sortLeagueSummaries(uiModels, sortOption)
            PlayersUiState.Success(
                leagues = sortedLeagues,
                sortOption = sortOption
            )
        }
            .onEach { state ->
                if (state is PlayersUiState.Success) {
                    val followedCount = state.leagues.flatMap { it.players }.count { it.isFollowed }
                    Log.d("PlayersViewModel", "UI State updated - Followed players: $followedCount")
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                PlayersUiState.Loading,
            )
    }

    private fun getLeagueSummariesFlow() = flowOf(Unit)
        .map {
            getLeagueSummariesUseCase
                .invoke()
                .getOrElse { throwable ->
                    handleError(throwable)
                    emptyList()
                }
        }

    private fun getFollowedPlayersFlow(): Flow<Set<String>> = getFollowedPlayersUseCase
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
        viewModelScope.launch {
            _events.emit(PlayersListUiEvent.NavigateToPlayerDetails(playerName))
        }
    }

    private fun handleError(throwable: Throwable) {
        viewModelScope.launch {
            _events.emit(PlayersListUiEvent.ShowSnackbar(errorMapper.getErrorMessage(throwable)))
        }
    }
}
