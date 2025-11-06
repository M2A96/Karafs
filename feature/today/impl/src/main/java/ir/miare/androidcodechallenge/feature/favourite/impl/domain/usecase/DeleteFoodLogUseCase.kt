package ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase

import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.favourite.impl.repository.FoodLogRepository
import javax.inject.Inject

interface DeleteFoodLogUseCase {
    suspend operator fun invoke(id: String): Result<Unit>
}

@ContributesBinding(AppScope::class)
class DeleteFoodLogUseCaseImpl @Inject constructor(
    private val foodLogRepository: FoodLogRepository
): DeleteFoodLogUseCase {
    override suspend fun invoke(id: String) : Result<Unit>{
        return foodLogRepository.deleteFoodLog(id)
    }
}

