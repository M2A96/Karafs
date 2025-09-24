package ir.miare.androidcodechallenge.feature.list.impl.domain.model

// Sort options
enum class SortOption(val displayName: String) {
    NAME_ASC("Name A-Z"),
    NAME_DESC("Name Z-A"),
    GOALS_HIGH_TO_LOW("Goals: High to Low"),
    GOALS_LOW_TO_HIGH("Goals: Low to High"),
    TEAM_ASC("Team A-Z"),
    TEAM_DESC("Team Z-A")
}