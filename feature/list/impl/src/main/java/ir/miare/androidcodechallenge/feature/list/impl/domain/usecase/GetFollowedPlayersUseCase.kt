package ir.miare.androidcodechallenge.feature.list.impl.domain.usecase

import ir.miare.androidcodechallenge.feature.list.impl.data.repository.PlayersRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetFollowedPlayersUseCase @Inject constructor(
    private val playersRepository: PlayersRepository
) : PlayersUseCase.GetFollowedPlayersUseCase {

    // CHANGED: Return the Flow directly from repository
    override operator fun invoke(): Flow<Result<Set<String>>> {
        return playersRepository.getFollowedPlayersFlow()
            .map { followedPlayers ->
                Result.success(followedPlayers)
            }
            .catch { e ->
                emit(Result.failure(e))
            }
            .flowOn(Dispatchers.IO)
    }
}