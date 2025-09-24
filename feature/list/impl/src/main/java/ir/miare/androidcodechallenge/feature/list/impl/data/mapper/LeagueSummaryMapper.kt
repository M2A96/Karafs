package ir.miare.androidcodechallenge.feature.list.impl.data.mapper

import ir.miare.androidcodechallenge.feature.list.impl.data.repository.model.LeagueDto
import ir.miare.androidcodechallenge.feature.list.impl.data.repository.model.LeagueSummaryDto
import ir.miare.androidcodechallenge.feature.list.impl.data.repository.model.PlayerDto
import ir.miare.androidcodechallenge.feature.list.impl.data.repository.model.TeamDto
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.League
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.Player
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.Team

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