package ir.miare.androidcodechallenge.feature.favourite.impl.domain

import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.favourite.impl.repository.PlayersRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject


interface UnfollowPlayerUseCase {
    suspend operator fun invoke(playerName: String): Result<Unit>
}

@ContributesBinding(AppScope::class)
class UnfollowPlayerUseCaseImpl @Inject constructor(
    private val playersRepository: PlayersRepository
) : UnfollowPlayerUseCase {
    override suspend operator fun invoke(playerName: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            playersRepository.unfollowPlayer(playerName)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}