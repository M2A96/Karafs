//package ir.miare.androidcodechallenge.feature.list.impl.ui.followed
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.squareup.anvil.annotations.ContributesMultibinding
//import ir.miare.androidcodechallenge.core.di.common.CompositeErrorMapper
//import ir.miare.androidcodechallenge.core.di.scope.MainScreenScope
//import ir.miare.androidcodechallenge.core.di.viewmodel.ViewModelKey
//import ir.miare.androidcodechallenge.feature.list.impl.domain.usecase.PlayersUseCase
//import ir.miare.androidcodechallenge.feature.list.impl.ui.PlayerUiModel
//import kotlinx.coroutines.flow.*
//import kotlinx.coroutines.launch
//import javax.inject.Inject
//
///**
// * ViewModel responsible for managing followed players list
// */
//@ContributesMultibinding(
//    scope = MainScreenScope::class,
//    boundType = ViewModel::class
//)
//@ViewModelKey(FollowedPlayersViewModel::class)
//class FollowedPlayersViewModel @Inject constructor(
//    private val getPlayersUseCase: PlayersUseCase.GetPlayersUseCase,
//    private val followPlayerUseCase: PlayersUseCase.FollowPlayerUseCase,
//    private val unfollowPlayerUseCase: PlayersUseCase.UnfollowPlayerUseCase,
//    private val getFollowedPlayersUseCase: PlayersUseCase.GetFollowedPlayersUseCase,
//    private val errorMapper: CompositeErrorMapper,
//) : ViewModel() {
//
//    private val _uiState = MutableStateFlow<FollowedPlayersUiState>(FollowedPlayersUiState.Loading)
//    val uiState: StateFlow<FollowedPlayersUiState> = _uiState
//
//    init {
//        loadFollowedPlayers()
//    }
//
//    fun loadFollowedPlayers() {
//        viewModelScope.launch {
//            combine(
//                flowOf(Unit).map {
//                    getPlayersUseCase.invoke(Unit).getOrElse { throwable ->
//                        handleError(throwable)
//                        emptyList()
//                    }
//                },
//                getFollowedPlayersUseCase.invoke(Unit).map { result ->
//                    result.getOrElse { throwable ->
//                        handleError(throwable)
//                        emptySet()
//                    }
//                }
//            ) { allPlayers, followedPlayerNames ->
//                val followedPlayers = allPlayers.filter { player ->
//                    followedPlayerNames.contains(player.name)
//                }
//                if (followedPlayers.isEmpty()) {
//                    _uiState.value = FollowedPlayersUiState.Empty
//                } else {
//                    _uiState.value = FollowedPlayersUiState.Success(
//                        players = followedPlayers.map { it.toUiModel(true) }
//                    )
//                }
//            }.catch { throwable ->
//                handleError(throwable)
//            }.collect()
//        }
//    }
//
//    fun onFollowToggle(playerName: String) {
//        viewModelScope.launch {
//            val result = unfollowPlayerUseCase.invoke(playerName)
//            result.onFailure { throwable ->
//                handleError(throwable)
//            }
//            // Reload the list after unfollowing
//            loadFollowedPlayers()
//        }
//    }
//
//    private fun Player.toUiModel(isFollowed: Boolean): PlayerUiModel = PlayerUiModel(
//        name = name,
//        teamName = team.name,
//        teamLogoUrl = team.logoUrl,
//        totalGoals = "$totalGoal goals",
//        isFollowed = isFollowed
//    )
//
//    private fun handleError(throwable: Throwable) {
//        _uiState.value = FollowedPlayersUiState.Error(
//            message = errorMapper.getErrorMessage(throwable)
//        )
//    }
//}