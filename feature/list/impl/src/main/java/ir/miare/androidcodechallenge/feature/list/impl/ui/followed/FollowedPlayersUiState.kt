//package ir.miare.androidcodechallenge.feature.list.impl.ui.followed
//
//import ir.miare.androidcodechallenge.feature.list.impl.ui.PlayerUiModel
//
///**
// * Represents the UI state for the followed players screen
// */
//sealed class FollowedPlayersUiState {
//    /**
//     * Loading state when data is being fetched
//     */
//    object Loading : FollowedPlayersUiState()
//
//    /**
//     * Success state with list of followed players
//     */
//    data class Success(
//        val players: List<PlayerUiModel>
//    ) : FollowedPlayersUiState()
//
//    /**
//     * Empty state when there are no followed players
//     */
//    object Empty : FollowedPlayersUiState()
//
//    /**
//     * Error state when there's an error fetching data
//     */
//    data class Error(
//        val message: String
//    ) : FollowedPlayersUiState()
//}