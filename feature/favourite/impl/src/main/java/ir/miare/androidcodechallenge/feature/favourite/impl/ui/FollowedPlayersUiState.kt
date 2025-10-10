package ir.miare.androidcodechallenge.feature.favourite.impl.ui


data class PlayerUiModel(
    val name: String,
    val teamName: String,      // Flattened from team.name
    val totalGoals: String,     // Formatted string with "goals" suffix
    val isFollowed: Boolean     // Added for UI state
)

data class LeagueUiModel(
    val name: String,
    val country: String,
    val rank: Int,
    val totalMatches: Int
)

data class LeagueSummaryUiModel(
    val league: LeagueUiModel,
    val players: List<PlayerUiModel>
)
data class FollowedPlayerUiModel(
    val name: String,
    val isFollowed: Boolean = true // Always true in this screen
)

sealed class FollowedPlayersUiState {
    object Loading : FollowedPlayersUiState()
    data class Success(
        val players: List<FollowedPlayerUiModel>,
        val totalFollowedCount: Int
    ) : FollowedPlayersUiState()
    object Empty : FollowedPlayersUiState()
    data class Error(val message: String) : FollowedPlayersUiState()
}