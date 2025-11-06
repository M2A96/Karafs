package ir.miare.androidcodechallenge.feature.favourite.impl.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import ir.miare.androidcodechallenge.feature.favourite.api.navigation.TodayRouteRequest
import ir.miare.androidcodechallenge.feature.favourite.impl.ui.TodayRoute

@RequiresApi(Build.VERSION_CODES.O)
fun NavGraphBuilder.todayScreen(
    onNavigateBack: () -> Unit,
) {
    composable<TodayRouteRequest> {
        TodayRoute()
    }
}