package io.m2a96.github.karafas.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import io.m2a96.github.karafas.core.database.model.FoodLog
import kotlinx.coroutines.flow.Flow

@Dao
interface FoodLogDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertOrIgnoreNewFoodLog(foodLog: FoodLog)

    @Update
    suspend fun updateFoodLog(foodLog: FoodLog)

    @Delete
    suspend fun deleteFoodLog(foodLog: FoodLog)

    @Query("DELETE FROM food_logs WHERE id = :id")
    suspend fun deleteFoodLogById(id: String)

    @Query("SELECT * FROM food_logs WHERE id = :id")
    suspend fun getFoodLogById(id: String): FoodLog?

    @Query("SELECT * FROM food_logs WHERE epochDay = :epochDay")
    fun getFoodLogByDay(epochDay: Long): Flow<List<FoodLog>>
}