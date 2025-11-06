package ir.miare.androidcodechallenge.feature.favourite.impl.ui


sealed interface TodayUiState {
    data object Loading : TodayUiState

    data class Success(
        val foodLogs: List<FoodLogUiModel>,
        val totalCalories: Int
    ) : TodayUiState

    data class Error(val message: String) : TodayUiState
}

data class FoodLogUiModel(
    val id: String,
    val foodTitle: String,
    val unit: String,
    val amount: Int,
    val calories: Int,
    val createdAt: Long,
    val epochDay: Long
)