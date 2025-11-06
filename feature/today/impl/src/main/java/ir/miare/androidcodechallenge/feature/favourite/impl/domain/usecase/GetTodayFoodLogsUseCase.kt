package ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase

import android.os.Build
import androidx.annotation.RequiresApi
import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.model.FoodLog
import ir.miare.androidcodechallenge.feature.favourite.impl.repository.FoodLogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Get all food logs for today based on Asia/Tehran timezone
 */
interface GetTodayFoodLogsUseCase {
    suspend operator fun invoke() :Flow<Result<List<FoodLog>>>
}

@ContributesBinding(AppScope::class)
class GetTodayFoodLogsUseCaseImpl @Inject constructor(
    private val foodLogRepository: FoodLogRepository
): GetTodayFoodLogsUseCase {

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getTodayEpochDay(): Long {
        // TODO: Implement with Asia/Tehran timezone
        // For now using system default
        return java.time.LocalDate.now().toEpochDay()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun invoke(): Flow<Result<List<FoodLog>>> {
        val todayEpochDay = getTodayEpochDay()
        return foodLogRepository.getFoodLogsByDay(todayEpochDay)
    }
}