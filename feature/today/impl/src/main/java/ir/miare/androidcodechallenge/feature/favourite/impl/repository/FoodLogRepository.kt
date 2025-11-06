package ir.miare.androidcodechallenge.feature.favourite.impl.repository

import com.squareup.anvil.annotations.ContributesBinding
import io.m2a96.github.karafas.core.database.dao.FoodLogDao
import ir.miare.androidcodechallenge.core.data.local.preferences.PreferencesDataStore
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.favourite.impl.domain.model.FoodLog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

interface FoodLogRepository {
    /**
     * Get all food logs for a specific day
     * @param epochDay The day in epoch format
     * @return Flow of Result containing list of food logs
     */
    fun getFoodLogsByDay(epochDay: Long): Flow<Result<List<FoodLog>>>

    /**
     * Get a single food log by ID
     */
    suspend fun getFoodLogById(id: String): Result<FoodLog?>

    /**
     * Insert a new food log
     * @return Result containing the inserted log ID
     */
    suspend fun insertFoodLog(foodLog: FoodLog): Result<String>

    /**
     * Update an existing food log
     */
    suspend fun updateFoodLog(foodLog: FoodLog): Result<Unit>

    /**
     * Delete a food log by ID
     */
    suspend fun deleteFoodLog(id: String): Result<Unit>
}

/**
 * PlayersRepository implementation that uses the [PreferencesDataStore] to fetch the players info.
 */
@ContributesBinding(AppScope::class)
@Singleton
class FoodLogRepositoryImpl @Inject constructor(
    private val foodLogDao: FoodLogDao,
) : FoodLogRepository {
    override fun getFoodLogsByDay(epochDay: Long): Flow<Result<List<FoodLog>>> {
        return foodLogDao.getFoodLogByDay(epochDay).map { foodLogs ->
            Result.success(foodLogs.map { dbFoodLog ->
                FoodLog(
                    id = dbFoodLog.id,
                    epochDay = dbFoodLog.epochDay,
                    foodTitle = dbFoodLog.foodTitle,
                    unit = dbFoodLog.unit,
                    amount = dbFoodLog.amount,
                    createdAt = dbFoodLog.createdAt
                )
            })
        }
    }

    override suspend fun getFoodLogById(id: String): Result<FoodLog?> {
        return try {
            val dbFoodLog = foodLogDao.getFoodLogById(id)
            Result.success(dbFoodLog?.let {
                FoodLog(
                    id = it.id,
                    epochDay = it.epochDay,
                    foodTitle = it.foodTitle,
                    unit = it.unit,
                    amount = it.amount,
                    createdAt = it.createdAt
                )
            })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun insertFoodLog(foodLog: FoodLog): Result<String> {
        return try {
            val dbFoodLog = io.m2a96.github.karafas.core.database.model.FoodLog(
                id = foodLog.id,
                epochDay = foodLog.epochDay,
                foodTitle = foodLog.foodTitle,
                unit = foodLog.unit,
                amount = foodLog.amount,
                createdAt = foodLog.createdAt
            )
            foodLogDao.insertOrIgnoreNewFoodLog(dbFoodLog)
            Result.success(foodLog.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateFoodLog(foodLog: FoodLog): Result<Unit> {
        return try {
            val dbFoodLog = io.m2a96.github.karafas.core.database.model.FoodLog(
                id = foodLog.id,
                epochDay = foodLog.epochDay,
                foodTitle = foodLog.foodTitle,
                unit = foodLog.unit,
                amount = foodLog.amount,
                createdAt = foodLog.createdAt
            )
            foodLogDao.insertOrIgnoreNewFoodLog(dbFoodLog) // Room's insert will replace if same ID
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteFoodLog(id: String): Result<Unit> {
        return try {
            foodLogDao.deleteFoodLogById(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

}