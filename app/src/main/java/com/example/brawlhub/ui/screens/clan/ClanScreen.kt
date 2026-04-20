package com.example.brawlhub.ui.screens.clan

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.brawlhub.backendconnection.Repository
import com.example.brawlhub.backendconnection.RetrofitClient
import com.example.brawlhub.backendconnection.backendmodels.ClanSearchResult
import com.example.brawlhub.viewmodels.ClanViewModel
import com.example.brawlhub.viewmodels.ClanViewModelFactory
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
fun formatUnixTimestampToDate(timestamp: Long): String {
    return try {
        val instant = Instant.ofEpochSecond(timestamp)
        val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
            .withZone(ZoneId.systemDefault())
        formatter.format(instant)
    } catch (e: Exception) {
        "Unknown date"
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ClanScreen(
    onBack: () -> Unit,
    onClanClick: (Int) -> Unit,
    viewModel: ClanViewModel = viewModel(
        factory = ClanViewModelFactory(
            Repository(
                context = LocalContext.current,
                brawlhallaService = RetrofitClient.instance
            )
        )
    )
) {
    var query by remember { mutableStateOf("") }

    val clans by viewModel.clans.collectAsState()
    val topClans by viewModel.topClans.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val bookmarkedClans by viewModel.bookmarkedClans.collectAsState()

    // Filter duplicates between sections
    val displayedBookmarked = bookmarkedClans
    val displayedSearch = clans.filter { clan -> bookmarkedClans.none { it.clanId == clan.clanId } }
    val displayedTop = topClans.filter { clan ->
        bookmarkedClans.none { it.clanId == clan.clanId } &&
                clans.none { it.clanId == clan.clanId }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Clans", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // 🔍 Search Section
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Search for a clan...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { viewModel.searchClan(query) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    Text(if (isLoading) "Searching..." else "Search")
                }

                if (isLoading) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                    )
                }
            }

            // ⭐ Bookmarked Clans
            if (displayedBookmarked.isNotEmpty()) {
                item {
                    SectionHeader(title = "Bookmarked Clans")
                }
                itemsIndexed(displayedBookmarked) { _, clan ->
                    ClanItem(
                        clan = clan,
                        isBookmarked = bookmarkedClans.any { it.clanId == clan.clanId },
                        onToggleBookmark = { viewModel.toggleBookmark(it) },
                        onClanClick = onClanClick
                    )
                }
            }

            // 🔎 Search Results
            if (displayedSearch.isNotEmpty()) {
                item { SectionHeader(title = "Search Results") }
                itemsIndexed(displayedSearch) { _, clan ->
                    ClanItem(
                        clan = clan,
                        isBookmarked = bookmarkedClans.any { it.clanId == clan.clanId },
                        onToggleBookmark = { viewModel.toggleBookmark(it) },
                        onClanClick = onClanClick
                    )
                }
            }

            // 🏆 Top Clans
            if (displayedTop.isNotEmpty()) {
                item { SectionHeader(title = "Top Clans") }
                itemsIndexed(displayedTop) { _, clan ->
                    ClanItem(
                        clan = clan,
                        isBookmarked = bookmarkedClans.any { it.clanId == clan.clanId },
                        onToggleBookmark = { viewModel.toggleBookmark(it) },
                        onClanClick = onClanClick
                    )
                }
            }

            // Empty state
            if (displayedBookmarked.isEmpty() && displayedSearch.isEmpty() && displayedTop.isEmpty() && !isLoading) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No clans found.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary
        )
        Divider(
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
            modifier = Modifier.padding(vertical = 8.dp)
        )
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ClanItem(
    clan: ClanSearchResult,
    isBookmarked: Boolean,
    onToggleBookmark: (ClanSearchResult) -> Unit,
    onClanClick: (Int) -> Unit // 👈 NEW
) {
    val tint by animateColorAsState(
        targetValue = if (isBookmarked)
            MaterialTheme.colorScheme.primary
        else
            MaterialTheme.colorScheme.onSurfaceVariant
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp)
            .clickable { onClanClick(clan.clanId) }, // 👈 Navigate when clicked
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = clan.clanName,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("XP: ${clan.clanXp}", style = MaterialTheme.typography.bodyMedium)
                Text("Members: ${clan.playerCount}", style = MaterialTheme.typography.bodyMedium)
                Text(
                    "Created: ${formatUnixTimestampToDate(clan.clanCreateDate)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(
                onClick = { onToggleBookmark(clan) },
                modifier = Modifier.align(Alignment.Top)
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isBookmarked) "Remove Bookmark" else "Add Bookmark",
                    tint = tint
                )
            }
        }
    }
}

