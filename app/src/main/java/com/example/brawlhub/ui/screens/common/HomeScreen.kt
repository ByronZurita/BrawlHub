package com.yourpackage.ui.screens.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.brawlhub.viewmodels.HomeViewModel
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.style.TextOverflow
import com.example.brawlhub.backendconnection.backendmodels.NewsItem
import androidx.compose.foundation.lazy.items
import com.example.brawlhub.backendconnection.Repository
import com.example.brawlhub.backendconnection.RetrofitClient
import com.example.brawlhub.viewmodels.HomeViewModelFactory
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import coil.request.ImageRequest
import com.example.brawlhub.R

@RequiresApi(Build.VERSION_CODES.O)
fun formatUnixDate(timestamp: String?): String {
    val seconds = timestamp?.toLongOrNull() ?: return ""
    val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
    return Instant.ofEpochSecond(seconds)
        .atZone(ZoneId.systemDefault())
        .format(formatter)
}

@RequiresApi(Build.VERSION_CODES.O)
fun buildImageUrl(dateStr: String?, imgFilename: String?): String {
    if (dateStr == null || imgFilename == null) return ""

    val seconds = dateStr.toLongOrNull() ?: return ""
    val instant = Instant.ofEpochSecond(seconds)
    val year = instant.atZone(ZoneId.systemDefault()).year
    val month = instant.atZone(ZoneId.systemDefault()).monthValue

    val monthStr = month.toString().padStart(2, '0')

    // Remove "min-" prefix from imgFilename
    val cleanFilename = imgFilename.removePrefix("min-")

    return "https://cms.brawlhalla.com/c/uploads/$year/$monthStr/$cleanFilename"
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun NewsCard(newsItem: NewsItem) {
    val context = LocalContext.current
    val imageUrl = buildImageUrl(newsItem.date, newsItem.img)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .clickable {
                newsItem.url?.let { url ->
                    val fullUrl = "https://www.brawlhalla.com$url"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(fullUrl))
                    context.startActivity(intent)
                }
            }
    ) {
        // 🖼️ IMAGE
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(imageUrl)
                .crossfade(true)
                .build(),
            contentDescription = newsItem.title,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f)
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)),
            contentScale = ContentScale.Crop,
            error = painterResource(R.drawable.image_error)
        )


        // 🧾 TEXT BELOW IMAGE
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = newsItem.title?.takeIf { it.isNotBlank() } ?: "Untitled",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = newsItem.feedlabel?.takeIf { it.isNotBlank() }
                    ?: newsItem.content?.takeIf { it.isNotBlank() }
                    ?: "No description available",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = formatUnixDate(newsItem.date),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}


@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun HomeScreen(
    onNavigateToClan: () -> Unit,
    viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory (
            Repository(
                context = LocalContext.current,
                brawlhallaService = RetrofitClient.instance
            )
        )
    )
) {
    val news by viewModel.news.collectAsState()
    val patch by viewModel.patch.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // --- Header Section ---
        item {
            Text(
                text = "Welcome to BrawlHub",
                style = MaterialTheme.typography.headlineLarge
            )

            patch?.let {
                Text(
                    text = "Current Patch: v${it.version} (${it.date})",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onNavigateToClan,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clans")
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Latest News",
                style = MaterialTheme.typography.headlineMedium
            )
        }

        // --- Content Section ---
        when {
            isLoading -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            error != null -> {
                item {
                    Text(
                        text = "Error: $error",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            news.isEmpty() -> {
                item {
                    Text("No news available.")
                }
            }

            else -> {
                items(
                    news,
                    key = { it.id ?: it.title.hashCode() } // Prevent recomposition issues
                ) { newsItem ->
                    NewsCard(newsItem)
                }
            }
        }
    }
}
