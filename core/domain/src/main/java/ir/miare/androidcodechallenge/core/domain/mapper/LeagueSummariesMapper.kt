package ir.miare.androidcodechallenge.core.domain.mapper

import ir.miare.androidcodechallenge.core.domain.model.League
import ir.miare.androidcodechallenge.core.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.core.domain.model.Player
import ir.miare.androidcodechallenge.core.domain.model.Team
import ir.miare.androidcodechallenge.core.repository.model.LeagueDto
import ir.miare.androidcodechallenge.core.repository.model.LeagueSummaryDto
import ir.miare.androidcodechallenge.core.repository.model.PlayerDto
import ir.miare.androidcodechallenge.core.repository.model.TeamDto

fun LeagueSummaryDto.toDomain() = LeagueSummary(
    players = players.map { it.toDomain() },
    league = league.toDomain()
)

fun PlayerDto.toDomain() = Player(
    name = name,
    totalGoal = totalGoal,
    team = team.toDomain()
)

fun TeamDto.toDomain() = Team(
    name = name,
    rank = rank
)

fun LeagueDto.toDomain() = League(
    name = name,
    country = country,
    rank = rank,
    totalMatches = totalMatches
)