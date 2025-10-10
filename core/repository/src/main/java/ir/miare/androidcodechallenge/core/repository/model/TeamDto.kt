package ir.miare.androidcodechallenge.core.repository.model

import kotlinx.serialization.Serializable

@Serializable
data class TeamDto(
    val name: String,
    val rank: Int
)
