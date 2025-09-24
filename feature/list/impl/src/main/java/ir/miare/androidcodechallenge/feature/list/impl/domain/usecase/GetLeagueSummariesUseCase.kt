package ir.miare.androidcodechallenge.feature.list.impl.domain.usecase

import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.feature.list.impl.data.mapper.toDomain
import ir.miare.androidcodechallenge.feature.list.impl.data.repository.PlayersRepository
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.LeagueSummary
import javax.inject.Inject

private const val fileName = "data.json"

interface GetLeagueSummariesUseCase {
    suspend operator fun invoke(): Result<List<LeagueSummary>>
}

@ContributesBinding(AppScope::class)
class GetLeagueSummariesUseCaseImpl @Inject constructor(
    private val playersRepository: PlayersRepository
): GetLeagueSummariesUseCase {
    override suspend fun invoke(): Result<List<LeagueSummary>> {
        return playersRepository.getLeagueSummaries(fileName).map { dtos -> dtos.map { it.toDomain() } }
    }
}

