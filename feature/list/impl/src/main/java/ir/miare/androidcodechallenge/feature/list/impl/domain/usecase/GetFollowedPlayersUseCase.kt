package ir.miare.androidcodechallenge.feature.list.impl.domain.usecase

import ir.miare.androidcodechallenge.feature.list.impl.data.repository.PlayersRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetFollowedPlayersUseCase @Inject constructor(
    private val playersRepository: PlayersRepository
) : PlayersUseCase.GetFollowedPlayersUseCase {
    override operator fun invoke(unit: Unit): Flow<Result<Set<String>>> = flow {
        try {
            val followedPlayers = playersRepository.getFollowedPlayers()
            emit(Result.success(followedPlayers))
        } catch (e: Exception) {
            emit(Result.failure(e))
        }
    }.flowOn(Dispatchers.IO)
}