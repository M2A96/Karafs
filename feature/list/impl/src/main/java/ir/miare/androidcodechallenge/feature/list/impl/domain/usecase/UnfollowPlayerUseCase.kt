package ir.miare.androidcodechallenge.feature.list.impl.domain.usecase

import ir.miare.androidcodechallenge.feature.list.impl.data.repository.PlayersRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UnfollowPlayerUseCase @Inject constructor(
    private val playersRepository: PlayersRepository
) : PlayersUseCase.UnfollowPlayerUseCase {
    override suspend operator fun invoke(playerName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            playersRepository.unfollowPlayer(playerName)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}