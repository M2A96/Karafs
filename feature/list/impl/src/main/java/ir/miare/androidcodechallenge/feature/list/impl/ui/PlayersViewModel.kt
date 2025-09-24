package ir.miare.androidcodechallenge.feature.list.impl.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squareup.anvil.annotations.ContributesMultibinding
import ir.miare.androidcodechallenge.core.di.common.CompositeErrorMapper
import ir.miare.androidcodechallenge.core.di.scope.MainScreenScope
import ir.miare.androidcodechallenge.core.di.viewmodel.ViewModelKey
import ir.miare.androidcodechallenge.core.tooling.extension.coroutines.eventsFlow
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.Player
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.SortOption
import ir.miare.androidcodechallenge.feature.list.impl.domain.usecase.GetLeagueSummariesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlayersListConfig(
    val pageSize: Int = 10,
    val defaultSortOption: SortOption = SortOption.NAME_ASC
)

/**
 * ViewModel responsible for managing players list data with pagination and follow functionality
 */
@ContributesMultibinding(
    scope = MainScreenScope::class,
    boundType = ViewModel::class
)
@ViewModelKey(PlayersViewModel::class)
class PlayersViewModel @Inject constructor(
    private val getLeagueSummariesUseCase: GetLeagueSummariesUseCase,
    private val errorMapper: CompositeErrorMapper,
) : ViewModel() {

    private val config = PlayersListConfig()

    private val currentPage = MutableStateFlow(1)
    private val currentSort = MutableStateFlow(config.defaultSortOption)

    val uiState: StateFlow<PlayersUiState>

    private val _events = viewModelScope.eventsFlow<PlayersListUiEvent>()
    val events: Flow<PlayersListUiEvent> = _events

    init {
        uiState = combine(
            getPlayersFlow(),
            currentSort
        ) { leagueSummaries, sortOption ->
            PlayersUiState.Success(
                leagueSummaries,
                sortOption,
            )
        }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                PlayersUiState.Loading,
            )
    }

    private fun getPlayersFlow() = flowOf(Unit)
        .map {
            getLeagueSummariesUseCase
                .invoke()
                .getOrElse { throwable ->
                    handleError(throwable)
                    emptyList()
                }
        }.also {
            Log.d("TESTING", "getPlayersFlow: $it")
        }

    private fun Player.toUiModel(isFollowed: Boolean): PlayerUiModel = PlayerUiModel(
        name = name,
        teamName = team.name,
        teamLogoUrl = "team.logoUrl",
        totalGoals = "$totalGoal goals",
        isFollowed = isFollowed
    )

    private fun sortPlayers(players: List<Player>, sortOption: SortOption): List<Player> {
        return when (sortOption) {
            SortOption.NAME_ASC -> players.sortedBy { it.name }
            SortOption.NAME_DESC -> players.sortedByDescending { it.name }
            SortOption.GOALS_HIGH_TO_LOW -> players.sortedByDescending { it.totalGoal }
            SortOption.GOALS_LOW_TO_HIGH -> players.sortedBy { it.totalGoal }
            SortOption.TEAM_ASC -> players.sortedBy { it.team.name }
            SortOption.TEAM_DESC -> players.sortedByDescending { it.team.name }
        }
    }

    fun onFollowToggle(playerName: String) {
//        viewModelScope.launch {
//            val currentState = uiState.value
//            if (currentState is PlayersUiState.Success) {
//                val player = currentState.players.find { it.name == playerName }
//                if (player != null) {
//                    val result = if (player.isFollowed) {
//                        unfollowPlayerUseCase.invoke(playerName)
//                    } else {
//                        followPlayerUseCase.invoke(playerName)
//                    }
//
//                    result.onFailure { throwable ->
//                        handleError(throwable)
//                    }
//                }
//            }
//        }
    }

    fun onSortChanged(sortOption: SortOption) {
        currentSort.value = sortOption
        currentPage.value = 1 // Reset to first page when sorting changes
    }

    fun onPageChanged(page: Int) {
        currentPage.value = page
    }

    fun onItemClick(item: PlayerUiModel) {
        viewModelScope.launch {
            _events.emit(PlayersListUiEvent.NavigateToPlayerDetails(item.name))
        }
    }

    private fun handleError(throwable: Throwable) {
        viewModelScope.launch {
            _events.emit(PlayersListUiEvent.ShowSnackbar(errorMapper.getErrorMessage(throwable)))
        }
    }
}
