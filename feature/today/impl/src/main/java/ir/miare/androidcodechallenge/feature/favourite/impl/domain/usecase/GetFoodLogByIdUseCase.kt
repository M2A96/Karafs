package ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase

import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.model.FoodLog
import ir.miare.androidcodechallenge.feature.favourite.impl.repository.FoodLogRepository
import javax.inject.Inject

interface GetFoodLogByIdUseCase {
    suspend operator fun invoke(id: String): Result<FoodLog?>
}

@ContributesBinding(AppScope::class)
class GetFoodLogByIdUseCaseImpl @Inject constructor(
    private val foodLogRepository: FoodLogRepository
): GetFoodLogByIdUseCase {
    override suspend fun invoke(id: String): Result<FoodLog?> {
        return foodLogRepository.getFoodLogById(id)
    }
}

