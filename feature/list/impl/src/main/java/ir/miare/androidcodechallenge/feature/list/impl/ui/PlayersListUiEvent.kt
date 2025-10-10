package ir.miare.androidcodechallenge.feature.list.impl.ui

import ir.miare.androidcodechallenge.feature.favourite.api.navigation.FavouritesRouteRequest

sealed interface PlayersListUiEvent {
    data class ShowSnackbar(val message: String) : PlayersListUiEvent
    data class NavigateToFollowedPlayers(val route: FavouritesRouteRequest) : PlayersListUiEvent
}