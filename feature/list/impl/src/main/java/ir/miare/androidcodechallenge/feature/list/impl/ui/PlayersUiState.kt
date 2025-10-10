package ir.miare.androidcodechallenge.feature.list.impl.ui

import ir.miare.androidcodechallenge.feature.list.impl.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.SortOption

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


sealed class PlayersUiState {
    object Loading : PlayersUiState()
    data class Success(
        val leagues: List<LeagueSummaryUiModel>,
        val sortOption: SortOption
    ) : PlayersUiState()
    data class Error(val message: String) : PlayersUiState()
}
