package ir.miare.androidcodechallenge.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import ir.miare.androidcodechallenge.feature.favourite.api.navigation.TodayRouteRequest
import ir.miare.androidcodechallenge.feature.favourite.impl.ui.navigation.todayScreen

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MiareNavHost(
    appState: AppState,
    onShowSnackbar: suspend (String, String?) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val navController = appState.navController
    NavHost(
        navController = navController,
        startDestination = TodayRouteRequest,
        modifier = modifier,
    ) {

        todayScreen(onNavigateBack = {})
    }
}