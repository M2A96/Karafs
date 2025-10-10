package ir.miare.androidcodechallenge.feature.favourite.impl.ui

sealed class FollowedPlayersUiEvent {
    data class ShowSnackbar(val message: String) : FollowedPlayersUiEvent()
    data class NavigateToPlayerDetails(val playerId: String) : FollowedPlayersUiEvent()
}