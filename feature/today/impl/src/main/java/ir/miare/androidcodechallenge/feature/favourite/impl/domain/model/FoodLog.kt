package ir.miare.androidcodechallenge.feature.favourite.impl.domain.model

data class FoodLog (
    val id: String,
    val epochDay: Long,
    val foodTitle: String,
    val unit: String,
    val amount: Int,
    val createdAt: Long
)