package ir.miare.androidcodechallenge.feature.favourite.impl.domain

import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.favourite.impl.repository.PlayersRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject

interface GetFollowedPlayersUseCase {
    operator fun invoke(): Flow<Result<Set<String>>>
}

@ContributesBinding(AppScope::class)
class GetFollowedPlayersUseCaseImpl @Inject constructor(
    private val playersRepository: PlayersRepository
) : GetFollowedPlayersUseCase {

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