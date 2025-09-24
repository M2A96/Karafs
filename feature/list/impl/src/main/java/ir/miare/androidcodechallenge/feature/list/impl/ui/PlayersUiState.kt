package ir.miare.androidcodechallenge.feature.list.impl.ui

import ir.miare.androidcodechallenge.feature.list.impl.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.SortOption

// UI Models
data class PlayerUiModel(
    val name: String,
    val teamName: String,
    val teamLogoUrl: String?,
    val totalGoals: String,
    val isFollowed: Boolean
)

data class LeagueUiModel(
    val name: String,
    val country: String,
    val rank: Int,
    val totalMatches: Int
)

// UI State
sealed class PlayersUiState {
    object Loading : PlayersUiState()
    data class Success(
        val leagues: List<LeagueSummary>,
        val sortOption: SortOption
    ) : PlayersUiState()
    data class Error(val message: String) : PlayersUiState()
}