package ir.miare.androidcodechallenge.core.repository.model

import kotlinx.serialization.Serializable

@Serializable
data class LeagueSummaryDto (
    val league: LeagueDto,
    val players: List<PlayerDto>
)
