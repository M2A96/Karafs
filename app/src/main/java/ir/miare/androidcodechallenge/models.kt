package ir.miare.androidcodechallenge

import java.io.Serializable


data class FakeData(
    var league: League,
    var players: List<Player>
)

data class League(
     val name: String,
     val country: String,
     val rank: Int,
     val totalMatches: Int,
)

data class Player(
     val name: String,
     val team: Team,
     val totalGoal: Int
) : Serializable

data class Team(
     val name: String,
     val rank: Int
) : Serializable
