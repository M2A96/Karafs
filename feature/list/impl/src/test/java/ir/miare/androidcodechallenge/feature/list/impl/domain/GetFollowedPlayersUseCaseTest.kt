package ir.miare.androidcodechallenge.feature.list.impl.domain

import app.cash.turbine.test
import ir.miare.androidcodechallenge.feature.list.impl.repository.PlayersRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class GetFollowedPlayersUseCaseTest {

    private lateinit var repository: PlayersRepository
    private lateinit var useCase: GetFollowedPlayersUseCase

    @Before
    fun setup() {
        repository = mock()
        useCase = GetFollowedPlayersUseCase(repository)
    }

    @Test
    fun `invoke returns flow of followed player ids`() = runTest {
        // Given
        val followedPlayers = setOf("player1", "player2")
        whenever(repository.getFollowedPlayersFlow()).thenReturn(flowOf(followedPlayers))

        // When
        val result = useCase.invoke()

        // Then
        result.test {
            val players = awaitItem()
            assertEquals(followedPlayers, players)
            awaitComplete()
        }
    }
}