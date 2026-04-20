package com.example.brawlhub.ui.screens.clan

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.brawlhub.backendconnection.backendmodels.ClanInfoResponse
import com.example.brawlhub.backendconnection.backendmodels.ClanPlayersResponse
import com.example.brawlhub.viewmodels.ClanDetailViewModel
import com.example.brawlhub.viewmodels.ClanDetailViewModelFactory
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ClanDetailScreen(
    clanId: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val factory = remember { ClanDetailViewModelFactory(context) }
    val viewModel: ClanDetailViewModel = viewModel(factory = factory)

    val clan by viewModel.clanInfo.collectAsState()
    val players by viewModel.players.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val inactivePlayers by viewModel.inactivePlayers.collectAsState()
    var showInactiveOnly by remember { mutableStateOf(false) }

    LaunchedEffect(clanId) {
        viewModel.loadClan(clanId)
        viewModel.loadInactivePlayers(clanId) // Load inactive players from repository
    }


    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(clan?.clan_name ?: "Clan Details") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            clan == null -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Failed to load clan data.", color = Color.Gray)
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = padding,
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFF8F8F8))
                        .padding(16.dp)
                ) {
                    item {
                        ClanInfoSection(clan!!)

                        Spacer(Modifier.height(12.dp))

                        // Update button
                        Button(
                            onClick = { viewModel.refreshClan(clanId) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1976D2))
                        ) {
                            Text("Update Clan", color = Color.White)
                        }

                        Spacer(Modifier.height(16.dp))
                        ClanStatsSection(clan!!)
                        Spacer(Modifier.height(24.dp))
                        Text(
                            text = "Members (${players.size})",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }



                    items(players) { player ->
                        val snapshot = inactivePlayers.find { it.brawlhallaId == player.brawlhallaId }
                        val inactiveDays = snapshot?.inactiveDays

                        PlayerItem(player = player, inactiveDays = inactiveDays)
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ClanInfoSection(clan: ClanInfoResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEEEEEE))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = clan.clan_name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Clan XP: ${clan.clan_xp}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Members: ${clan.nb}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Created: ${
                    Instant.ofEpochSecond(clan.clan_create_date)
                        .atZone(ZoneId.systemDefault())
                        .format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                }",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun ClanStatsSection(clan: ClanInfoResponse) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Clan Performance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem("Winrate", clan.winrate?.toString() ?: "N/A")
                StatItem("Ranked Winrate", clan.winrater?.toString() ?: "N/A")
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem("KOs", clan.kos ?: "N/A")
                StatItem("Falls", clan.falls ?: "N/A")
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem("Damage Dealt", clan.damagedealt ?: "N/A")
                StatItem("Damage Taken", clan.damagetaken ?: "N/A")
            }
        }
    }
}


@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = Color.Gray, style = MaterialTheme.typography.bodySmall)
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun PlayerItem(player: ClanPlayersResponse, inactiveDays: Int? = null) {
    // Determine player activity state
    val (statusText, statusColor) = if (inactiveDays != null && inactiveDays >= 7) {
        "🔴 Inactive (${inactiveDays}d)" to Color.Red
    } else {
        "🟢 Active" to Color(0xFF2E7D32)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = player.name,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // ✅ Show Active / Inactive badge inline with name
                    Text(
                        text = statusText,
                        color = statusColor,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "Rank: ${player.rank}  •  Joined: ${formatUnixTimestampToDate(player.joinDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Text(
                text = "XP: ${player.xp}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
