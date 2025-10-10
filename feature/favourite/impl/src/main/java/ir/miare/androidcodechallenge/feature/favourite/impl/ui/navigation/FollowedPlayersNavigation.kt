package ir.miare.androidcodechallenge.feature.favourite.impl.ui.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import ir.miare.androidcodechallenge.feature.favourite.api.navigation.FavouritesRouteRequest
import ir.miare.androidcodechallenge.feature.favourite.impl.ui.FollowedPlayersRoute

fun NavGraphBuilder.followedPlayersScreen(
    onNavigateBack: () -> Unit,
) {
    composable<FavouritesRouteRequest> {
        FollowedPlayersRoute(onNavigateBack = onNavigateBack)
    }
}