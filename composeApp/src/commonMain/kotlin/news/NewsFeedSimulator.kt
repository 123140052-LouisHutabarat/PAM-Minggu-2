package news

import kotlinx.coroutines.delay
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.isActive

data class News(
    val id: Int,
    val title: String,
    val category: String,
    val timeMillis: Long = currentTimeMillis()
)

data class NewsDetail(
    val id: Int,
    val content: String
)

class NewsFeedSimulator {

    private val _readCount = MutableStateFlow(0)
    val readCount: StateFlow<Int> = _readCount

    private val titlesByCategory = mapOf(
        "Tech" to listOf(
            "AI bantu belajar lebih cepat",
            "Update Android terbaru rilis",
            "Laptop gaming harga turun",
            "Tips keamanan akun online",
            "Aplikasi chat tambah fitur baru"
        ),
        "Sports" to listOf(
            "Tim favorit menang dramatis",
            "Jadwal pertandingan minggu ini",
            "Latihan ringan untuk pemula",
            "Rekor baru tercipta di final",
            "Pemain bintang cedera"
        ),
        "Food" to listOf(
            "Resep nasi goreng sederhana",
            "Jajanan viral minggu ini",
            "Tips hemat belanja makanan",
            "Kuliner pedas favorit banyak orang",
            "Minuman segar untuk siang hari"
        )
    )

    private val categories = titlesByCategory.keys.toList()

    fun newsStream(): Flow<News> = flow {
        var id = 1
        while (currentCoroutineContext().isActive) {
            delay(2000)

            val cat = categories.random()
            val title = titlesByCategory[cat]!!.random()

            emit(
                News(
                    id = id,
                    title = title,
                    category = cat
                )
            )
            id++
        }
    }

    fun markAsRead() {
        _readCount.value = _readCount.value + 1
    }

    fun formatNews(news: News): String {
        val t = simpleClock(news.timeMillis)
        return "[${news.category}] ${news.title} • $t"
    }

    suspend fun fetchNewsDetail(news: News): NewsDetail {
        delay(600)

        val sumber = when (news.category) {
            "Tech" -> "Sumber: portal teknologi (simulasi)"
            "Sports" -> "Sumber: portal olahraga (simulasi)"
            "Politics" -> "Sumber: portal berita (simulasi)"
            "Food" -> "Sumber: resep rumahan (simulasi)"
            else -> "Sumber: tidak diketahui"
        }

        return NewsDetail(
            id = news.id,
            content = "Detail Berita #${news.id}\n" +
                    "Judul: ${news.title}\n" +
                    "Kategori: ${news.category}\n" +
                    "$sumber"
        )
    }

    private fun simpleClock(timeMillis: Long): String {
        val totalSeconds = timeMillis / 1000
        val seconds = totalSeconds % 60
        val minutes = (totalSeconds / 60) % 60
        val hours = (totalSeconds / 3600) % 24
        return "${twoDigits(hours)}:${twoDigits(minutes)}:${twoDigits(seconds)}"
    }

    private fun twoDigits(v: Long): String = if (v < 10) "0$v" else v.toString()
}
