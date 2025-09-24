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
import androidx.compose.material3.TextButton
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
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.League
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.LeagueSummary
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.Player
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.SortOption
import ir.miare.androidcodechallenge.feature.list.impl.domain.model.Team

// Route Composable
@Composable
fun PlayersRoute(
    onNavigateBack: () -> Unit,
    onNavigateToFollowedPlayers: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlayersViewModel = miareViewModel(),
) {
    LaunchedEffect(Unit) {
//        viewModel.loadPlayers()
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PlayersScreen(
        uiState = uiState,
        onFollowToggle = viewModel::onFollowToggle,
        onSortChanged = viewModel::onSortChanged,
        onPageChanged = { page, sortOption -> /* viewModel.loadPage(page, sortOption) */},
        onNavigateToFollowedPlayers = onNavigateToFollowedPlayers,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    )
}

// Main Screen Composable
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PlayersScreen(
    uiState: PlayersUiState,
    onFollowToggle: (String) -> Unit,
    onSortChanged: (SortOption) -> Unit,
    onPageChanged: (Int, SortOption) -> Unit,
    onNavigateToFollowedPlayers: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column {
        PlayersTopBar(
            onNavigateBack,
            onNavigateToFollowedPlayers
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
                    onPageChanged = onPageChanged
                )
                is PlayersUiState.Error -> PlayersScreenError(uiState.message)
            }
        }
    }
}

// Top Bar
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

// Content
@Composable
private fun PlayersContent(
    uiState: PlayersUiState.Success,
    onFollowToggle: (String) -> Unit,
    onSortChanged: (SortOption) -> Unit,
    onPageChanged: (Int, SortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Sort dropdown
        SortDropdown(
            selectedSort = uiState.sortOption,
            onSortChanged = onSortChanged,
            modifier = Modifier.padding(16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            items(uiState.leagues) { leagueSummary ->
                LeagueWithPlayersItem(
                    leagueSummary = leagueSummary,
                    onFollowToggle = onFollowToggle,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
        }
    }
}

// Sort Dropdown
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
            SortOption.values().forEach { sortOption ->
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

// League with Players Item
@Composable
private fun LeagueWithPlayersItem(
    leagueSummary: LeagueSummary,
    onFollowToggle: (String) -> Unit,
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
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }
    }
}

// League Header
@Composable
private fun LeagueHeader(
    league: League,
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

// Player Item
@Composable
private fun PlayerItem(
    player: Player,
    onFollowToggle: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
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
                text = player.team.name,
                style = typography.bodyMedium,
                color = colorScheme.onSurfaceVariant
            )
            Text(
                text = "${player.totalGoal} goals",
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
                .background(colorScheme.surfaceVariant.copy(alpha = 0.3f), CircleShape)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_favorite),
                contentDescription = "Follow",
                tint = colorScheme.primary
            )
        }
    }
}

// Pagination Controls
@Composable
private fun PaginationControls(
    currentPage: Int,
    totalPages: Int,
    hasNextPage: Boolean,
    onPageChanged: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Previous button
        TextButton(
            onClick = { onPageChanged(currentPage - 1) },
            enabled = currentPage > 1
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = "Previous page"
            )
            Text("Previous")
        }

        // Page indicator
        Text(
            text = "Page $currentPage of $totalPages",
            style = typography.bodyMedium,
            color = colorScheme.onBackground
        )

        // Next button
        TextButton(
            onClick = { onPageChanged(currentPage + 1) },
            enabled = hasNextPage
        ) {
            Text("Next")
            Icon(
                painter = painterResource(R.drawable.ic_favorite_filled),
                contentDescription = "Next page"
            )
        }
    }
}

// Loading State
@Composable
private fun PlayersListLoading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

// Error State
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

// Preview
@Preview(showBackground = true)
@Composable
fun PlayersScreenPreview() {
    MiareTheme {
        val sampleLeagues = listOf(
            LeagueSummary(
                league = League(
                    name = "Premier League",
                    country = "England",
                    rank = 1,
                    totalMatches = 380
                ),
                players = listOf(
                    Player(
                        name = "Erling Haaland",
                        totalGoal = 36,
                        team = Team("Manchester City", 1)
                    ),
                    Player(
                        name = "Harry Kane",
                        totalGoal = 30,
                        team = Team("Tottenham Hotspur", 4)
                    ),
                    Player(
                        name = "Mohamed Salah",
                        totalGoal = 25,
                        team = Team("Liverpool", 2)
                    )
                )
            ),
            LeagueSummary(
                league = League(
                    name = "La Liga",
                    country = "Spain",
                    rank = 2,
                    totalMatches = 380
                ),
                players = listOf(
                    Player(
                        name = "Robert Lewandowski",
                        totalGoal = 28,
                        team = Team("Barcelona", 1)
                    ),
                    Player(
                        name = "Karim Benzema",
                        totalGoal = 23,
                        team = Team("Real Madrid", 2)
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
            onPageChanged = { _, _ -> },
            {},
            {}
        )
    }
}
