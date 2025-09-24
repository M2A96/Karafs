package ir.miare.androidcodechallenge.feature.list.impl.domain.usecase

import ir.miare.androidcodechallenge.feature.list.impl.domain.model.Player
import kotlinx.coroutines.flow.Flow

interface PlayersUseCase {
    /**
     * Use cases for player data and follow functionality
     */
    interface GetPlayersUseCase {
        suspend operator fun invoke(unit: Unit): Result<List<Player>>
    }
    
    interface FollowPlayerUseCase {
        suspend operator fun invoke(playerName: String): Result<Unit>
    }
    
    interface UnfollowPlayerUseCase {
        suspend operator fun invoke(playerName: String): Result<Unit>
    }
    
    interface GetFollowedPlayersUseCase {
        operator fun invoke(unit: Unit): Flow<Result<Set<String>>>
    }
}