package com.example.filmlistan

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable
import androidx.navigation.toRoute
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalUriHandler

@Serializable
object ListRoute

@Serializable
data class DetailRoute(val serieId: Int)

@Composable
fun AppNav(viewModel: SerielistanViewModel = viewModel()) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ListRoute
    ){
        composable<ListRoute> {
            SerielistanScreen(
                viewModel = viewModel,
                onSerieClick = { id ->
                    navController.navigate(DetailRoute(serieId = id))
                }
            )
        }
        composable<DetailRoute> { backStackEntry ->

            val route = backStackEntry.toRoute<DetailRoute>()
            val serie = viewModel.getSerieById(route.serieId)

            if (serie != null) {
                SerieDetailScreen(
                    serie = serie,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SerieDetailScreen(
    serie: TvSerie,
    onBack: () -> Unit
) {
    val uriHandler = LocalUriHandler.current

    Scaffold(
        containerColor = CinemaBackground,
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text(
                            "← Tillbaka",
                            color = CinemaGold
                        )
                    }
                },
                actions = {
                    Text(
                        text = "TV-SERIE INFORMATION",
                        color = CinemaGold,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CinemaBackground
                )
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Series information
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SerieBild(tvSerie = serie)

                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = serie.titel,
                        color = CinemaGold,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "${serie.ar} · ${serie.genre}",
                        color = CinemaGold
                    )

                    Text(
                        text = if (serie.sedd) "Sett" else "Vill se",
                        color = CinemaGold
                    )
                }
            }

            // Description
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CinemaCard
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Om serien", color = CinemaGold)

                    Text(
                        text = serie.beskrivning,
                        color = CinemaText
                    )
                }
            }

            // Streaming services
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CinemaCard
                )
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("Streama serien", color = CinemaGold)


                    serie.streamingTjanster.forEach { streaming ->

                        val streamingUrl = when (streaming) {
                            "Netflix" -> "https://www.netflix.com/"
                            "Disney+" -> "https://www.disneyplus.com/"
                            "Viaplay" -> "https://viaplay.se/"
                            "TV4 Play" -> "https://www.tv4play.se/"
                            "SkyShowtime" -> "https://www.skyshowtime.com/se"
                            "Prime Video",
                            "MGM+ via Prime Video" -> "https://www.primevideo.com/"
                            "HBO Max" -> "https://www.max.com/se/sv"
                            else -> null
                        }

                        Text(
                            text = "• $streaming",
                            color = if (streamingUrl != null) CinemaGold else CinemaText,
                            modifier = if (streamingUrl != null) {
                                Modifier.clickable {
                                    uriHandler.openUri(streamingUrl)
                                }
                            } else {
                                Modifier
                            }
                        )
                    }

                }
            }

            // Related content
            if (serie.relateratInnehall.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = CinemaCard
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Relaterat innehåll",
                            color = CinemaGold
                        )

                        serie.relateratInnehall.forEach { innehall ->

                            val infoUrl = innehall.infoUrl

                            Column {
                                Text(
                                    text = "${innehall.titel} (${innehall.ar}) – ${innehall.typ}",
                                    color = CinemaText
                                )

                                if (infoUrl != null) {
                                    Text(
                                        text = "Mer information ↗",
                                        color = CinemaGold,
                                        modifier = Modifier.clickable {
                                            uriHandler.openUri(infoUrl)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

