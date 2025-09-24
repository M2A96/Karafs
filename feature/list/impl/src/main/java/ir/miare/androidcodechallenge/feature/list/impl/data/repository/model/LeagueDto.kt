package ir.miare.androidcodechallenge.feature.list.impl.data.repository.model

import kotlinx.serialization.Serializable

@Serializable
data class LeagueDto(
    val name: String,
    val country: String,
    val rank: Int,
    val totalMatches: Int
)
