package ir.miare.androidcodechallenge.feature.favourite.impl.ui


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.squareup.anvil.annotations.ContributesMultibinding
import ir.miare.androidcodechallenge.core.di.common.CompositeErrorMapper
import ir.miare.androidcodechallenge.core.di.scope.MainScreenScope
import ir.miare.androidcodechallenge.core.di.viewmodel.ViewModelKey
import ir.miare.androidcodechallenge.core.tooling.extension.coroutines.eventsFlow
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.GetFollowedPlayersUseCase
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.UnfollowPlayerUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FollowedPlayersConfig(
    val emptyStateMessage: String = "No followed players yet"
)

/**
 * ViewModel responsible for managing followed players list
 * Only shows players that are currently followed
 */
@ContributesMultibinding(
    scope = MainScreenScope::class,
    boundType = ViewModel::class
)
@ViewModelKey(FollowedPlayersViewModel::class)
class FollowedPlayersViewModel @Inject constructor(
    private val getFollowedPlayersUseCase: GetFollowedPlayersUseCase,
    private val unfollowPlayerUseCase: UnfollowPlayerUseCase,
    private val errorMapper: CompositeErrorMapper,
) : ViewModel() {

    private val config = FollowedPlayersConfig()

    val uiState: StateFlow<FollowedPlayersUiState>

    private val _events = viewModelScope.eventsFlow<FollowedPlayersUiEvent>()
    val events: Flow<FollowedPlayersUiEvent> = _events

    init {
        uiState = getFollowedPlayersFlow()
            .map { followedPlayers ->
                if (followedPlayers.isEmpty()) {
                    FollowedPlayersUiState.Empty
                } else {
                    val playerUiModels = followedPlayers.map { playerName ->
                        FollowedPlayerUiModel(
                            name = playerName,
                            isFollowed = true
                        )
                    }.sortedBy { it.name } // Sort alphabetically

                    FollowedPlayersUiState.Success(
                        players = playerUiModels,
                        totalFollowedCount = playerUiModels.size
                    )
                }
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                FollowedPlayersUiState.Loading,
            )
    }

    private fun getFollowedPlayersFlow(): Flow<Set<String>> = getFollowedPlayersUseCase
        .invoke()
        .map { result ->
            result.getOrElse { throwable ->
                handleError(throwable)
                emptySet()
            }
        }

    fun onUnfollowPlayer(playerName: String) {
        viewModelScope.launch {
            val result = unfollowPlayerUseCase.invoke(playerName)

            result.onFailure { throwable ->
                handleError(throwable)
            }
        }
    }

    fun onItemClick(playerName: String) {
        viewModelScope.launch {
            _events.emit(FollowedPlayersUiEvent.NavigateToPlayerDetails(playerName))
        }
    }

    private fun handleError(throwable: Throwable) {
        viewModelScope.launch {
            _events.emit(FollowedPlayersUiEvent.ShowSnackbar(errorMapper.getErrorMessage(throwable)))
        }
    }
}
