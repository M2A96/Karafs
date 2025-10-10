package ir.miare.androidcodechallenge.feature.list.impl.ui

sealed interface PlayersListUiEvent {
    data class ShowSnackbar(val message: String) : PlayersListUiEvent
    data class NavigateToPlayerDetails(val playerId: String) : PlayersListUiEvent
}