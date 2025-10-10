package ir.miare.androidcodechallenge.feature.list.impl.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import ir.miare.androidcodechallenge.feature.favourite.api.navigation.FavouritesRouteRequest
import ir.miare.androidcodechallenge.feature.list.api.ListRouteRequest
import ir.miare.androidcodechallenge.feature.list.impl.ui.PlayersRoute

fun NavGraphBuilder.playersListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToFollowedPlayers: (FavouritesRouteRequest) -> Unit,
) {
    composable<ListRouteRequest> {
        PlayersRoute(
            onNavigateBack = onNavigateBack,
            onNavigateToFollowedPlayers = onNavigateToFollowedPlayers,
        )
    }
}