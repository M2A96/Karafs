package io.m2a96.github.karafas.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import io.m2a96.github.karafas.core.database.dao.FoodLogDao
import io.m2a96.github.karafas.core.database.model.FoodLog

@Database(
    entities = [FoodLog::class],
    version = 1,
    exportSchema = false
)
abstract class KarafsDatabase : RoomDatabase() {
    abstract fun foodLogDao(): FoodLogDao
}