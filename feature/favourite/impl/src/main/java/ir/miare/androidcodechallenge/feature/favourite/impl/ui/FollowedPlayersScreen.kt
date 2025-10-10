package ir.miare.androidcodechallenge.feature.favourite.impl.ui


import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.miare.androidcodechallenge.core.design.theme.MiareTheme
import ir.miare.androidcodechallenge.core.di.viewmodel.miareViewModel
import ir.miare.androidcodechallenge.feature.favourite.impl.R


@Composable
fun FollowedPlayersRoute(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FollowedPlayersViewModel = miareViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is FollowedPlayersUiEvent.ShowSnackbar -> {
                    // Handle snackbar - pass to parent or show here
                }
                is FollowedPlayersUiEvent.NavigateToPlayerDetails -> {
                    // Handle navigation to player details
                }
            }
        }
    }

    FollowedPlayersScreen(
        uiState = uiState,
        onUnfollowPlayer = viewModel::onUnfollowPlayer,
        onItemClick = viewModel::onItemClick,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

// ============================================================================
// Main Screen
// ============================================================================

@Composable
internal fun FollowedPlayersScreen(
    uiState: FollowedPlayersUiState,
    onUnfollowPlayer: (String) -> Unit,
    onItemClick: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column {
        FollowedPlayersTopBar(
            onNavigateBack = onNavigateBack,
            followedCount = if (uiState is FollowedPlayersUiState.Success) {
                uiState.totalFollowedCount
            } else 0
        )
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colorScheme.background)
        ) {
            when (uiState) {
                FollowedPlayersUiState.Loading -> FollowedPlayersLoading()
                is FollowedPlayersUiState.Success -> FollowedPlayersContent(
                    players = uiState.players,
                    onUnfollowPlayer = onUnfollowPlayer,
                    onItemClick = onItemClick
                )
                FollowedPlayersUiState.Empty -> FollowedPlayersEmpty()
                is FollowedPlayersUiState.Error -> FollowedPlayersError(uiState.message)
            }
        }
    }
}

// ============================================================================
// Top Bar
// ============================================================================

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun FollowedPlayersTopBar(
    onNavigateBack: () -> Unit,
    followedCount: Int,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = stringResource(R.string.title_followed_players),
                    color = colorScheme.onBackground,
                )
                if (followedCount > 0) {
                    Text(
                        text = "$followedCount ${if (followedCount == 1) "player" else "players"}",
                        style = typography.bodySmall,
                        color = colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }
        },
        navigationIcon = {
            IconButton(onNavigateBack) {
                Icon(
                    painter = painterResource(ir.miare.androidcodechallenge.core.design.R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = colorScheme.onBackground
                )
            }
        },
        modifier = modifier,
    )
}

// ============================================================================
// Content - Simplified to just show player names
// ============================================================================

@Composable
private fun FollowedPlayersContent(
    players: List<FollowedPlayerUiModel>,
    onUnfollowPlayer: (String) -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
    ) {
        items(players) { player ->
            SimpleFollowedPlayerItem(
                player = player,
                onUnfollowPlayer = onUnfollowPlayer,
                onItemClick = onItemClick,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

// ============================================================================
// Simple Player Item - No league/team info needed
// ============================================================================

@Composable
private fun SimpleFollowedPlayerItem(
    player: FollowedPlayerUiModel,
    onUnfollowPlayer: (String) -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = { onItemClick(player.name) },
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Player name
            Text(
                text = player.name,
                style = typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            // Unfollow button (green heart)
            IconButton(
                onClick = { onUnfollowPlayer(player.name) },
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = Color(0xFF4CAF50).copy(alpha = 0.2f),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(ir.miare.androidcodechallenge.core.design.R.drawable.ic_favorite_filled),
                    contentDescription = "Unfollow",
                    tint = Color(0xFF4CAF50)
                )
            }
        }
    }
}

// ============================================================================
// Loading State
// ============================================================================

@Composable
private fun FollowedPlayersLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

// ============================================================================
// Empty State
// ============================================================================

@Composable
private fun FollowedPlayersEmpty() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(ir.miare.androidcodechallenge.core.design.R.drawable.ic_favorite),
                contentDescription = null,
                tint = colorScheme.onSurfaceVariant,
                modifier = Modifier.size(80.dp)
            )
            Text(
                text = "No Followed Players",
                style = typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onSurface,
                modifier = Modifier.padding(top = 16.dp)
            )
            Text(
                text = "Follow players from the players list to see them here",
                style = typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

// ============================================================================
// Error State
// ============================================================================

@Composable
private fun FollowedPlayersError(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = message,
            style = typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.error,
            textAlign = TextAlign.Center,
            modifier = Modifier.align(Alignment.Center),
        )
    }
}

// ============================================================================
// Preview
// ============================================================================

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun FollowedPlayersScreenPreview() {
    MiareTheme {
        val samplePlayers = listOf(
            FollowedPlayerUiModel(name = "Cristiano Ronaldo", isFollowed = true),
            FollowedPlayerUiModel(name = "Lionel Messi", isFollowed = true),
            FollowedPlayerUiModel(name = "Kylian Mbappé", isFollowed = true),
            FollowedPlayerUiModel(name = "Erling Haaland", isFollowed = true),
            FollowedPlayerUiModel(name = "Mohamed Salah", isFollowed = true)
        )

        FollowedPlayersScreen(
            uiState = FollowedPlayersUiState.Success(
                players = samplePlayers,
                totalFollowedCount = samplePlayers.size
            ),
            onUnfollowPlayer = {},
            onItemClick = {},
            onNavigateBack = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun FollowedPlayersEmptyPreview() {
    MiareTheme {
        FollowedPlayersScreen(
            uiState = FollowedPlayersUiState.Empty,
            onUnfollowPlayer = {},
            onItemClick = {},
            onNavigateBack = {}
        )
    }
}