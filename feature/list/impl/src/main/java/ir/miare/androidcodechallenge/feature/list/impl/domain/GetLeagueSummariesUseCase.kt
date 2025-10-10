package ir.miare.androidcodechallenge.feature.list.impl.domain

import com.squareup.anvil.annotations.ContributesBinding
import ir.miare.androidcodechallenge.core.di.scope.AppScope
import ir.miare.androidcodechallenge.core.domain.mapper.toDomain
import ir.miare.androidcodechallenge.core.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.feature.list.impl.repository.PlayersRepository
import javax.inject.Inject

private const val fileName = "data.json"

data class PaginatedLeagueSummaries(
    val data: List<LeagueSummary>,
    val hasMore: Boolean,
    val totalCount: Int
)

interface GetLeagueSummariesUseCase {
    suspend operator fun invoke(
        page: Int,
        pageSize: Int = 10
    ): Result<PaginatedLeagueSummaries>
}

@ContributesBinding(AppScope::class)
class GetLeagueSummariesUseCaseImpl @Inject constructor(
    private val playersRepository: PlayersRepository
) : GetLeagueSummariesUseCase {
    override suspend fun invoke(
        page: Int,
        pageSize: Int,
    ): Result<PaginatedLeagueSummaries> {
        return playersRepository.getLeagueSummariesPaginated(
            fileName = fileName,
            page = page,
            pageSize = pageSize
        ).map { paginatedResult ->
            // Map repository PaginatedResult to domain PaginatedLeagueSummaries
            PaginatedLeagueSummaries(
                data = paginatedResult.data.map { it.toDomain() },
                hasMore = paginatedResult.hasMore,
                totalCount = paginatedResult.totalCount
            )
        }
    }
}