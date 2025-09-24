package ir.miare.androidcodechallenge.feature.list.impl.data.repository.model

import kotlinx.serialization.Serializable

@Serializable
data class PlayerDto(
    val name: String,
    val totalGoal: Int,
    val team: TeamDto
)
