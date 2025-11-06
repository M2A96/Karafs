package io.m2a96.github.karafas.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "food_logs"
)
data class FoodLog(
    @PrimaryKey
    val id: String,
    val epochDay: Long,
    val foodTitle: String,
    val unit: String,
    val amount: Int,
    val createdAt: Long
)