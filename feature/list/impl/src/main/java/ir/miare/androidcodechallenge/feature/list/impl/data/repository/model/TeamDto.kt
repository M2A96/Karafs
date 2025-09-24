package ir.miare.androidcodechallenge.feature.list.impl.data.repository.model

import kotlinx.serialization.Serializable

@Serializable
data class TeamDto(
    val name: String,
    val rank: Int
)
