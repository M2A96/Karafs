//package ir.miare.androidcodechallenge.feature.list.impl.ui.followed
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.*
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.ArrowBack
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.res.stringResource
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
//import ir.miare.androidcodechallenge.feature.list.impl.R
//import ir.miare.androidcodechallenge.feature.list.impl.ui.PlayerItem
//
///**
// * Screen that displays the list of followed players
// */
//@Composable
//fun FollowedPlayersScreen(
//    viewModel: FollowedPlayersViewModel = viewModel(),
//    onBackPressed: () -> Unit
//) {
//    val uiState by viewModel.uiState.collectAsState()
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text(text = stringResource(R.string.followed_players)) },
//                navigationIcon = {
//                    IconButton(onClick = onBackPressed) {
//                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
//                    }
//                }
//            )
//        }
//    ) { paddingValues ->
//        Box(modifier = Modifier.padding(paddingValues)) {
//            when (uiState) {
//                is FollowedPlayersUiState.Loading -> {
//                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                        CircularProgressIndicator()
//                    }
//                }
//                is FollowedPlayersUiState.Success -> {
//                    val players = (uiState as FollowedPlayersUiState.Success).players
//                    LazyColumn(
//                        modifier = Modifier.fillMaxSize(),
//                        contentPadding = PaddingValues(16.dp),
//                        verticalArrangement = Arrangement.spacedBy(8.dp)
//                    ) {
//                        items(players) { player ->
//                            PlayerItem(
//                                player = player,
//                                onFollowToggle = { viewModel.onFollowToggle(player.name) }
//                            )
//                        }
//                    }
//                }
//                is FollowedPlayersUiState.Empty -> {
//                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                        Text(
//                            text = stringResource(R.string.no_followed_players),
//                            style = MaterialTheme.typography.h6,
//                            textAlign = TextAlign.Center,
//                            modifier = Modifier.padding(16.dp)
//                        )
//                    }
//                }
//                is FollowedPlayersUiState.Error -> {
//                    val errorMessage = (uiState as FollowedPlayersUiState.Error).message
//                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
//                            Text(
//                                text = errorMessage,
//                                style = MaterialTheme.typography.body1,
//                                textAlign = TextAlign.Center,
//                                modifier = Modifier.padding(16.dp)
//                            )
//                            Button(onClick = { viewModel.loadFollowedPlayers() }) {
//                                Text(text = stringResource(R.string.retry))
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//}