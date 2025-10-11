package ir.miare.androidcodechallenge.feature.list.impl.domain

import ir.miare.androidcodechallenge.feature.list.impl.repository.PlayersRepository
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

class FollowPlayerUseCaseTest {

    private lateinit var repository: PlayersRepository
    private lateinit var useCase: FollowPlayerUseCase

    @Before
    fun setup() {
        repository = mock()
        useCase = FollowPlayerUseCase(repository)
    }

    @Test
    fun `invoke calls repository followPlayer`() = runTest {
        // Given
        val playerId = "player1"

        // When
        useCase.invoke(playerId)

        // Then
        verify(repository).followPlayer(playerId)
    }
}