package org.example

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*

data class News(val id: Int, val title: String, val category: String)
data class NewsDetail(val id: Int, val fullContent: String)
data class FeedItem(
    val id: Int,
    val category: String,
    val title: String,
    val content: String,
    val addedAt: Long = System.currentTimeMillis()
)

class NewsFeedSimulator {

    private val _readCount = MutableStateFlow(0)
    val readCount: StateFlow<Int> = _readCount.asStateFlow()

    private val newsTitles = mapOf(
        "Tech" to listOf(
            "OpenAI Rilis Model Terbaru yang Mampu Menulis Kode Secara Mandiri",
            "Google Umumkan Perangkat AI Wearable Generasi Berikutnya",
            "Startup Lokal Kembangkan Chip AI Hemat Energi Pertama di Asia Tenggara",
            "Apple Integrasikan LLM Langsung ke Chip M-Series Terbaru",
            "Meta Hadirkan Fitur Avatar AI Real-Time di WhatsApp",
            "Ancaman Keamanan Siber Meningkat: Serangan Ransomware Naik 40% di 2025",
            "Qualcomm Perkenalkan Snapdragon 8 Elite 2 untuk Flagship 2026",
            "Microsoft Copilot Kini Bisa Kelola Kalender dan Email Secara Otomatis"
        ),
        "Food" to listOf(
            "5 Restoran Fine Dining di Jakarta yang Wajib Dikunjungi Tahun Ini",
            "Tren Makanan Fermentasi Lokal Mulai Digemari Generasi Muda",
            "Resep Rendang Autentik Minang Kini Masuk Kurikulum Kuliner Internasional",
            "Produk Tempe Indonesia Resmi Diekspor ke 30 Negara di Eropa",
            "Harga Cabai dan Bawang Merah Mulai Stabil Jelang Akhir Tahun",
            "Chef Indonesia Raih Penghargaan Bergengsi di Kompetisi Masak Paris",
            "Inovasi Pangan: Daging Nabati Lokal Siap Bersaing di Pasar Global",
            "Kopi Specialty Flores Semakin Diminati Pasar Specialty Coffee Dunia"
        ),
        "Nature" to listOf(
            "Peneliti Temukan Spesies Ikan Baru di Kedalaman Laut Raja Ampat",
            "Luas Hutan Hujan Kalimantan Bertambah Berkat Program Restorasi Nasional",
            "Badai El Niño 2025 Diprediksi Lebih Intens dari Tahun Sebelumnya",
            "Populasi Orangutan Sumatera Meningkat 12% Berkat Upaya Konservasi",
            "Erupsi Gunung Semeru Kembali Terjadi, Warga Radius 5 KM Dievakuasi",
            "Ekosistem Terumbu Karang Banda Neira Pulih Lebih Cepat dari Dugaan",
            "Fenomena Aurora Australis Terlihat dari Wilayah Selatan Indonesia",
            "Banjir Bandang Terjang Tiga Kabupaten di Sulawesi Tengah"
        ),
        "Finance" to listOf(
            "IHSG Tembus Level 8.000, Investor Asing Kembali Masuk Pasar Modal RI",
            "Bank Indonesia Pertahankan Suku Bunga Acuan di 5,75 Persen",
            "Rupiah Menguat ke Rp15.400 per Dolar AS di Tengah Sentimen Positif Global",
            "OJK Terbitkan Aturan Baru Perlindungan Konsumen Pinjaman Online",
            "Startup Fintech Lokal Berhasil Raih Pendanaan Seri C Senilai 200 Juta USD",
            "Harga Emas Antam Mencapai Rekor Tertinggi Sepanjang Sejarah",
            "Pemerintah Rencana Terbitkan SBN Hijau untuk Danai Proyek Energi Terbarukan",
            "Inflasi Tahunan RI Terjaga di 2,8 Persen, Sesuai Target APBN"
        )
    )

    private val newsContents = mapOf(
        "Tech"    to "Perkembangan teknologi informasi terus bergerak dengan cepat. Para ahli industri memperkirakan dampak signifikan terhadap produktivitas dan efisiensi bisnis di seluruh sektor dalam beberapa tahun mendatang. Inovasi ini diharapkan membuka peluang baru sekaligus menghadirkan tantangan yang perlu diantisipasi.",
        "Food"    to "Dunia kuliner Indonesia terus menunjukkan geliat yang membanggakan. Dengan kekayaan bahan lokal dan keahlian memasak yang diwariskan turun-temurun, Indonesia semakin diakui sebagai salah satu destinasi gastronomi terkemuka di Asia. Para pelaku industri optimistis tren ini akan terus berkembang.",
        "Nature"  to "Kondisi alam dan lingkungan hidup menjadi perhatian serius para ilmuwan dan pemerintah. Data terbaru menunjukkan pentingnya langkah konkret dalam menjaga keseimbangan ekosistem demi keberlanjutan generasi mendatang. Kolaborasi antara masyarakat, pemerintah, dan sektor swasta dinilai krusial.",
        "Finance" to "Dinamika pasar keuangan global dan domestik terus mencerminkan sentimen pelaku ekonomi terhadap berbagai faktor makro. Analis menyarankan investor untuk tetap cermat dalam mengambil keputusan investasi dengan mempertimbangkan risiko jangka pendek dan prospek jangka panjang secara berimbang."
    )

    fun getNewsFlow(): Flow<News> = flow {
        val usedTitles = mutableMapOf<String, MutableList<String>>()
        var id = 1
        while (true) {
            delay(2000)
            val category        = listOf("Tech", "Food", "Nature", "Finance").random()
            val availableTitles = newsTitles[category] ?: emptyList()
            val used            = usedTitles.getOrPut(category) { mutableListOf() }
            val freshTitles     = availableTitles.filter { it !in used }
            val title = if (freshTitles.isNotEmpty()) {
                freshTitles.random().also { used.add(it) }
            } else {
                used.clear()
                availableTitles.random().also { used.add(it) }
            }
            emit(News(id = id, title = title, category = category))
            id++
        }
    }

    suspend fun fetchNewsDetail(newsId: Int, category: String): NewsDetail {
        delay(800)
        val baseContent = newsContents[category]
            ?: "Informasi lebih lanjut sedang dalam proses pengumpulan dari berbagai sumber terpercaya."
        return NewsDetail(
            newsId,
            "$baseContent\n\nLaporan ini dikompilasi dari berbagai sumber terpercaya dan akan terus diperbarui seiring perkembangan situasi. Berita #$newsId."
        )
    }

    fun incrementReadCount() {
        _readCount.value++
    }
}



private val GreenPrimary = Color(0xFF2E7D32)
private val GreenAccent  = Color(0xFF43A047)
private val GreenLight   = Color(0xFFF1F8E9)
private val GreenMuted   = Color(0xFFDCEDC8)
private val ChipSelected = Color(0xFF1B5E20)

private val CategoryColors = mapOf(
    "Tech"    to Color(0xFF1565C0),
    "Food"    to Color(0xFFE65100),
    "Nature"  to Color(0xFF2E7D32),
    "Finance" to Color(0xFF6A1B9A)
)

@Composable
fun App() {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary    = GreenPrimary,
            background = GreenLight,
            surface    = Color.White
        )
    ) {
        val simulator        = remember { NewsFeedSimulator() }
        val readCount        by simulator.readCount.collectAsState()
        val selectedCategory = remember { mutableStateOf("Tech") }
        val newsList         = remember { mutableStateListOf<FeedItem>() }

        var tick      by remember { mutableStateOf(0) }
        var countdown by remember { mutableStateOf(2) }

        // Countdown independen — murni loop 2 detik, tidak bergantung pada filter kategori
        LaunchedEffect(Unit) {
            while (true) {
                countdown = 2
                delay(1000)
                tick++
                countdown = 1
                delay(1000)
                tick++
            }
        }

        LaunchedEffect(selectedCategory.value) {
            newsList.clear()
            simulator.getNewsFlow()
                .filter { it.category == selectedCategory.value }
                .map { news -> news.copy(title = news.title.trim()) }
                .collect { news ->
                    val detail = async { simulator.fetchNewsDetail(news.id, news.category) }.await()
                    newsList.add(
                        0,
                        FeedItem(
                            id       = news.id,
                            category = news.category,
                            title    = news.title,
                            content  = detail.fullContent,
                            addedAt  = System.currentTimeMillis()
                        )
                    )
                    simulator.incrementReadCount()
                }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(GreenLight, Color.White)))
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                HeaderSection(readCount = readCount, countdown = countdown)
                CategorySelector(
                    selectedCategory   = selectedCategory.value,
                    onCategorySelected = { selectedCategory.value = it }
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(newsList, key = { it.id }) { item ->
                        NewsCard(item = item, tick = tick)
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderSection(readCount: Int, countdown: Int) {
    Card(
        shape     = RoundedCornerShape(24.dp),
        colors    = CardDefaults.cardColors(containerColor = GreenPrimary),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(listOf(GreenPrimary, GreenAccent)))
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text          = "📰 News Feed Simulator",
                    style         = MaterialTheme.typography.headlineSmall,
                    color         = Color.White,
                    fontWeight    = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text  = "Sigit Kurnia Hartawan · 123140033",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape    = RoundedCornerShape(12.dp),
                        color    = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier              = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("📖", fontSize = 16.sp)
                            Column {
                                Text(
                                    text       = "$readCount Berita",
                                    style      = MaterialTheme.typography.titleSmall,
                                    color      = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text  = "Dibaca",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                    Surface(
                        shape    = RoundedCornerShape(12.dp),
                        color    = Color.White.copy(alpha = 0.15f),
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            modifier              = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("⏱️", fontSize = 16.sp)
                            Column {
                                Text(
                                    text       = "${countdown}s",
                                    style      = MaterialTheme.typography.titleSmall,
                                    color      = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text  = "Berita berikutnya",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySelector(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf("Tech", "Food", "Nature", "Finance")
    val icons      = mapOf("Tech" to "💻", "Food" to "🍜", "Nature" to "🌿", "Finance" to "📈")

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEach { category ->
            val selected = selectedCategory == category
            FilterChip(
                selected = selected,
                onClick  = { onCategorySelected(category) },
                label    = {
                    Text(
                        text       = "${icons[category]} $category",
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        fontSize   = 13.sp
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ChipSelected,
                    selectedLabelColor     = Color.White,
                    containerColor         = GreenMuted,
                    labelColor             = Color(0xFF33691E)
                ),
                shape = RoundedCornerShape(50)
            )
        }
    }
}

@Composable
fun NewsCard(item: FeedItem, tick: Int) {
    var expanded by remember { mutableStateOf(false) }
    val catColor  = CategoryColors[item.category] ?: GreenPrimary

    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = catColor.copy(alpha = 0.1f)
                ) {
                    Text(
                        text          = item.category.uppercase(),
                        modifier      = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style         = MaterialTheme.typography.labelSmall,
                        color         = catColor,
                        fontWeight    = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp
                    )
                }
                Text(
                    text  = "🕐 just added",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF9E9E9E)
                )
            }

            Spacer(Modifier.height(10.dp))

            Text(
                text       = item.title,
                style      = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                lineHeight = 22.sp,
                color      = Color(0xFF1A1A1A)
            )

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick        = { expanded = !expanded },
                shape          = RoundedCornerShape(12.dp),
                colors         = ButtonDefaults.outlinedButtonColors(contentColor = catColor),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
            ) {
                Text(
                    text       = if (expanded) "▲ Tutup Detail" else "▼ Baca Selengkapnya",
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter   = fadeIn() + expandVertically(),
                exit    = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Divider(color = Color(0xFFEEEEEE), thickness = 1.dp)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text       = item.content,
                        style      = MaterialTheme.typography.bodyMedium,
                        color      = Color(0xFF444444),
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}