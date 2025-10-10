package ir.miare.androidcodechallenge.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import ir.miare.androidcodechallenge.feature.favourite.impl.ui.navigation.followedPlayersScreen
import ir.miare.androidcodechallenge.feature.list.api.ListRouteRequest
import ir.miare.androidcodechallenge.feature.list.impl.ui.navigation.playersListScreen

@Composable
fun MiareNavHost(
    appState: AppState,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val navController = appState.navController
    NavHost(
        navController = navController,
        startDestination = ListRouteRequest,
        modifier = modifier,
    ) {

        playersListScreen(
            onNavigateBack = {},
            onNavigateToFollowedPlayers = {navController.navigate(it)}
        )

        followedPlayersScreen(
            onNavigateBack = {navController.popBackStack()}
        )
    }
}