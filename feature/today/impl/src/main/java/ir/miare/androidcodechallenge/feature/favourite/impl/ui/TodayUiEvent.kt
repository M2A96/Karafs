package ir.miare.androidcodechallenge.feature.favourite.impl.ui

sealed interface TodayUiEvent {
    data class ShowSnackbar(val message: String) : TodayUiEvent
    data class ShowUndoSnackbar(val message: String) : TodayUiEvent
}