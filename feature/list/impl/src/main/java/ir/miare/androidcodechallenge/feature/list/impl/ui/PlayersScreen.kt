package ir.miare.androidcodechallenge.feature.list.impl.ui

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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.msh91.arcyto.details.impl.R
import ir.miare.androidcodechallenge.core.design.theme.MiareTheme
import ir.miare.androidcodechallenge.core.di.viewmodel.miareViewModel
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.SortOption

@Composable
fun PlayersRoute(
    onNavigateBack: () -> Unit,
    onNavigateToFollowedPlayers: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayersViewModel = miareViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is PlayersListUiEvent.ShowSnackbar -> {
                    // Handle snackbar - pass to parent or show here
                }
                is PlayersListUiEvent.NavigateToPlayerDetails -> {
                    // Handle navigation to player details
                }
            }
        }
    }

    PlayersScreen(
        uiState = uiState,
        onFollowToggle = viewModel::onFollowToggle,
        onSortChanged = viewModel::onSortChanged,
        onItemClick = viewModel::onItemClick,
        onNavigateToFollowedPlayers = onNavigateToFollowedPlayers,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

@Composable
internal fun PlayersScreen(
    uiState: PlayersUiState,
    onFollowToggle: (String) -> Unit,
    onSortChanged: (SortOption) -> Unit,
    onItemClick: (String) -> Unit,
    onNavigateToFollowedPlayers: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column {
        PlayersTopBar(
            onNavigateBack = onNavigateBack,
            onNavigateToFollowedPlayers = onNavigateToFollowedPlayers
        )
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(colorScheme.background)
        ) {
            when (uiState) {
                PlayersUiState.Loading -> PlayersListLoading()
                is PlayersUiState.Success -> PlayersContent(
                    uiState = uiState,
                    onFollowToggle = onFollowToggle,
                    onSortChanged = onSortChanged,
                    onItemClick = onItemClick
                )
                is PlayersUiState.Error -> PlayersScreenError(uiState.message)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun PlayersTopBar(
    onNavigateBack: () -> Unit,
    onNavigateToFollowedPlayers: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = {
            Text(
                text = stringResource(R.string.title_players),
                color = colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        },
        navigationIcon = {
            IconButton(onNavigateBack) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = "Back",
                    tint = colorScheme.onBackground
                )
            }
        },
        actions = {
            IconButton(onClick = onNavigateToFollowedPlayers) {
                Icon(
                    painter = painterResource(R.drawable.ic_favorite_filled),
                    contentDescription = "Followed Players",
                    tint = colorScheme.primary
                )
            }
        },
        modifier = modifier,
    )
}

@Composable
private fun PlayersContent(
    uiState: PlayersUiState.Success,
    onFollowToggle: (String) -> Unit,
    onSortChanged: (SortOption) -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Sort dropdown
        SortDropdown(
            selectedSort = uiState.sortOption,
            onSortChanged = onSortChanged,
            modifier = Modifier.padding(16.dp)
        )

        // Leagues with players list
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(uiState.leagues) { leagueSummary ->
                LeagueWithPlayersItem(
                    leagueSummary = leagueSummary,
                    onFollowToggle = onFollowToggle,
                    onItemClick = onItemClick,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortDropdown(
    selectedSort: SortOption,
    onSortChanged: (SortOption) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            readOnly = true,
            value = selectedSort.displayName,
            onValueChange = { },
            label = { Text("Sort by") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            SortOption.entries.forEach { sortOption ->
                DropdownMenuItem(
                    text = { Text(sortOption.displayName) },
                    onClick = {
                        onSortChanged(sortOption)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun LeagueWithPlayersItem(
    leagueSummary: LeagueSummaryUiModel,
    onFollowToggle: (String) -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // League header
            LeagueHeader(
                league = leagueSummary.league,
                modifier = Modifier.fillMaxWidth()
            )

            // Players list
            leagueSummary.players.forEach { player ->
                PlayerItem(
                    player = player,
                    onFollowToggle = onFollowToggle,
                    onItemClick = onItemClick,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun LeagueHeader(
    league: LeagueUiModel,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                color = colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.medium
            )
            .padding(12.dp)
    ) {
        Text(
            text = league.name,
            style = typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colorScheme.onPrimaryContainer
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = league.country,
                style = typography.bodyMedium,
                color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )

            Text(
                text = "Rank: ${league.rank}",
                style = typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }

        Text(
            text = "Total Matches: ${league.totalMatches}",
            style = typography.bodySmall,
            color = colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun PlayerItem(
    player: PlayerUiModel,
    onFollowToggle: (String) -> Unit,
    onItemClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = { onItemClick(player.name) },
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Player info
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp)
            ) {
                Text(
                    text = player.name,
                    style = typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    text = player.teamName,
                    style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${player.totalGoals} goals",
                    style = typography.bodySmall,
                    color = colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            // Follow button
            IconButton(
                onClick = { onFollowToggle(player.name) },
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (player.isFollowed) {
                            colorScheme.primaryContainer
                        } else {
                            colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        },
                        shape = CircleShape
                    )
            ) {
                Icon(
                    painter = painterResource(
                        if (player.isFollowed) R.drawable.ic_favorite_filled
                        else R.drawable.ic_favorite
                    ),
                    contentDescription = if (player.isFollowed) "Unfollow" else "Follow",
                    tint = if (player.isFollowed) colorScheme.primary else colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PlayersListLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun PlayersScreenError(message: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = message,
            style = typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorScheme.primary,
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
fun PlayersScreenPreview() {
    MiareTheme {
        val sampleLeagues = listOf(
            LeagueSummaryUiModel(
                league = LeagueUiModel(
                    name = "Premier League",
                    country = "England",
                    rank = 1,
                    totalMatches = 380
                ),
                players = listOf(
                    PlayerUiModel(
                        name = "Erling Haaland",
                        totalGoals = "36",
                        teamName = "Manchester City",
                        isFollowed = true
                    ),
                    PlayerUiModel(
                        name = "Harry Kane",
                        totalGoals = "30",
                        teamName = "Tottenham Hotspur",
                        isFollowed = false
                    ),
                    PlayerUiModel(
                        name = "Mohamed Salah",
                        totalGoals = "25",
                        teamName = "Liverpool",
                        isFollowed = true
                    )
                )
            ),
            LeagueSummaryUiModel(
                league = LeagueUiModel(
                    name = "La Liga",
                    country = "Spain",
                    rank = 2,
                    totalMatches = 380
                ),
                players = listOf(
                    PlayerUiModel(
                        name = "Robert Lewandowski",
                        totalGoals = "28",
                        teamName = "Barcelona",
                        isFollowed = false
                    ),
                    PlayerUiModel(
                        name = "Karim Benzema",
                        totalGoals = "23",
                        teamName = "Real Madrid",
                        isFollowed = true
                    )
                )
            )
        )

        PlayersScreen(
            uiState = PlayersUiState.Success(
                leagues = sampleLeagues,
                sortOption = SortOption.GOALS_HIGH_TO_LOW
            ),
            onFollowToggle = {},
            onSortChanged = {},
            onItemClick = {},
            onNavigateToFollowedPlayers = {},
            onNavigateBack = {}
        )
    }
}