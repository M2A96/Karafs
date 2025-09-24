package ir.miare.androidcodechallenge.feature.list.impl.ui

interface PlayersListUiEvent {
    data class ShowSnackbar(val message: String) : PlayersListUiEvent
    data class NavigateToPlayerDetails(val name: String) : PlayersListUiEvent
}