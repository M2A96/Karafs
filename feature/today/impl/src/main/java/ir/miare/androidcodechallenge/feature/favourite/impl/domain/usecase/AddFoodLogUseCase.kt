package ir.miare.androidcodechallenge.feature.favourite.impl.domain.usecase

import android.os.Build
import androidx.annotation.RequiresApi
import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.model.FoodLog
import ir.miare.androidcodechallenge.feature.favourite.impl.repository.FoodLogRepository
import javax.inject.Inject

interface AddFoodLogUseCase {
    suspend operator fun invoke(
        id: String,
        foodTitle: String,
        unit: String,
        amount: Int
    ): Result<String>
}

@ContributesBinding(AppScope::class)
class AddFoodLogUseCaseImpl @Inject constructor(
    private val foodLogRepository: FoodLogRepository
): AddFoodLogUseCase {
    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun invoke(
        id: String,
        foodTitle: String,
        unit: String,
        amount: Int
    ): Result<String> {
        require(foodTitle.isNotBlank()) { "Food title cannot be blank" }
        require(amount > 0) { "Amount must be positive" }

        val foodLog = FoodLog(
            id = id.ifEmpty { java.util.UUID.randomUUID().toString() },
            epochDay = getTodayEpochDay(),
            foodTitle = foodTitle,
            unit = unit,
            amount = amount,
            createdAt = System.currentTimeMillis()
        )

        return foodLogRepository.insertFoodLog(foodLog)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getTodayEpochDay(): Long {
        return java.time.LocalDate.now().toEpochDay()
    }
}