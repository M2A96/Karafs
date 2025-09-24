package ir.miare.androidcodechallenge.feature.list.impl.data.repository.model

import kotlinx.serialization.Serializable

@Serializable
data class LeagueSummaryDto (
    val league: LeagueDto,
    val players: List<PlayerDto>
)
