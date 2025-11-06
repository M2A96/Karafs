package ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase

import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.model.FoodLog
import ir.miare.androidcodechallenge.feature.favourite.impl.repository.FoodLogRepository
import javax.inject.Inject

interface UpdateFoodLogUseCase {
    suspend operator fun invoke(foodLog: FoodLog): Result<Unit>
}
@ContributesBinding(AppScope::class)
class UpdateFoodLogUseCaseImpl @Inject constructor(
    private val foodLogRepository: FoodLogRepository
): UpdateFoodLogUseCase {
    override suspend fun invoke(foodLog: FoodLog): Result<Unit> {
       return foodLogRepository.updateFoodLog(foodLog)
    }
}
