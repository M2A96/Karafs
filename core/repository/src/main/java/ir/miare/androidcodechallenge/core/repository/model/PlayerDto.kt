package ir.miare.androidcodechallenge.core.repository.model

import kotlinx.serialization.Serializable

@Serializable
data class PlayerDto(
    val name: String,
    val totalGoal: Int,
    val team: TeamDto
)
