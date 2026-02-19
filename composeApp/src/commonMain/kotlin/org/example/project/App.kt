package org.example.project

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import news.News
import news.NewsFeedSimulator

private val BlueWhite = lightColorScheme(
    primary = Color(0xFF1565C0),
    onPrimary = Color.White,
    secondary = Color(0xFF1E88E5),
    onSecondary = Color.White,
    background = Color(0xFFF6FAFF),
    onBackground = Color(0xFF0B1B3A),
    surface = Color.White,
    onSurface = Color(0xFF0B1B3A),
    outline = Color(0xFFBBDEFB)
)

@Composable
fun App() {
    val simulator = remember { NewsFeedSimulator() }
    val readCount by simulator.readCount.collectAsState()
    val scope = rememberCoroutineScope()

    var selectedCategory by remember { mutableStateOf("All") }
    var searchText by remember { mutableStateOf("") }

    val allNews = remember { mutableStateListOf<News>() }

    var detailOpen by remember { mutableStateOf(false) }
    var detailText by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        simulator.newsStream()
            .collect { news ->
                if (allNews.size >= 80) allNews.removeAt(0) // simpan lebih banyak
                allNews.add(news)
            }
    }

    val shownList by remember {
        derivedStateOf {
            val q = searchText.trim()
            val base = allNews.toList()

            // filter kategori
            val byCategory =
                if (selectedCategory == "All") base
                else base.filter { it.category == selectedCategory }

            // filter search
            if (q.isBlank()) byCategory
            else byCategory.filter {
                it.title.contains(q, ignoreCase = true) ||
                        it.category.contains(q, ignoreCase = true)
            }
        }
    }

    MaterialTheme(colorScheme = BlueWhite) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(Modifier.fillMaxSize()) {

                // Header biru
                Surface(color = MaterialTheme.colorScheme.primary) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "News Feed App",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Read count: $readCount",
                                color = MaterialTheme.colorScheme.onPrimary,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        AssistChip(
                            onClick = { /* kosong */ },
                            label = { Text(selectedCategory) }
                        )
                    }
                }

                Column(
                    Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Search bar
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        label = { Text("Cari berita… (contoh: Food / Sports / Tech)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CategoryButton("All", selectedCategory) { selectedCategory = "All" }
                        CategoryButton("Tech", selectedCategory) { selectedCategory = "Tech" }
                        CategoryButton("Sports", selectedCategory) { selectedCategory = "Sports" }
                        CategoryButton("Food", selectedCategory) { selectedCategory = "Food" }
                    }

                    Text(
                        "Daftar berita (${shownList.size}) — klik 'Baca detail'",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    LazyColumn(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(shownList.reversed(), key = { it.id }) { news ->
                            OutlinedCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            news.category,
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "#${news.id}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        news.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )

                                    Spacer(Modifier.height(6.dp))

                                    Text(
                                        simulator.formatNews(news),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )

                                    Spacer(Modifier.height(10.dp))

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                val detail = simulator.fetchNewsDetail(news)
                                                simulator.markAsRead()
                                                detailText =
                                                    simulator.formatNews(news) + "\n\n" + detail.content
                                                detailOpen = true
                                            }
                                        }
                                    ) {
                                        Text("Baca detail")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (detailOpen) {
                AlertDialog(
                    onDismissRequest = { detailOpen = false },
                    confirmButton = {
                        TextButton(onClick = { detailOpen = false }) { Text("Tutup") }
                    },
                    title = { Text("Detail Berita") },
                    text = { Text(detailText) }
                )
            }
        }
    }
}

@Composable
private fun CategoryButton(
    title: String,
    selected: String,
    onClick: () -> Unit
) {
    val isSelected = title == selected
    if (isSelected) {
        Button(onClick = onClick) { Text(title) }
    } else {
        OutlinedButton(onClick = onClick) { Text(title) }
    }
}
