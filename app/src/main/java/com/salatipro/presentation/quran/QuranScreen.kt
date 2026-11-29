package com.salatipro.presentation.quran

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.domain.model.Ayah
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.SalatiPrimaryButton
import com.salatipro.presentation.components.StatusPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    viewModel: MainViewModel,
    onOpenSurah: (Int) -> Unit
) {
    val surahs by viewModel.surahs.collectAsState()
    val bookmarks by viewModel.bookmarks.collectAsState()
    val favorites by viewModel.favoriteSurahs.collectAsState()
    val progress by viewModel.readingProgress.collectAsState()

    var query by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: All, 1: Favorites, 2: Bookmarks

    val filteredSurahs = remember(surahs, query, selectedTab, favorites) {
        val base = if (selectedTab == 1) surahs.filter { favorites.contains(it.number) } else surahs
        if (query.isBlank()) base
        else base.filter {
            it.arabicName.contains(query, ignoreCase = true) ||
                it.englishName.contains(query, ignoreCase = true) ||
                it.number.toString() == query.trim()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text(
            text = "القرآن الكريم",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(10.dp))

        // Continue Reading Card
        SalatiCard(
            onClick = { onOpenSurah(progress.lastSurahNumber) },
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column {
                    Text("متابعة القراءة", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("سورة ${progress.lastSurahName} • آية ${progress.lastAyahNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }

        Spacer(Modifier.height(10.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("ابحث باسم السورة أو رقمها (1 - 114)...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(16.dp)
        )

        Spacer(Modifier.height(10.dp))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf("السور (114)", "المفضلة", "العلامات").forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(idx, 3)
                ) { Text(label) }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (selectedTab == 2) {
            if (bookmarks.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("لا توجد علامات مرجعية محفوظة بعد", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(bookmarks) { bm ->
                        SalatiCard(onClick = { onOpenSurah(bm.surahNumber) }) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text("سورة ${bm.surahName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("الآية رقم ${bm.ayahNumber}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { viewModel.deleteQuranBookmark(bm) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف")
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filteredSurahs, key = { it.number }) { surah ->
                    val isFav = favorites.contains(surah.number)
                    SalatiCard(onClick = { onOpenSurah(surah.number) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${surah.number}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text("سورة ${surah.arabicName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${surah.revelationType} • ${surah.ayahCount} آية • الجزء ${surah.juzStart}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (surah.hasLocalVerifiedText) {
                                    StatusPill("محلي", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { viewModel.toggleFavoriteSurah(surah.number) }) {
                                    Icon(
                                        if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                        contentDescription = "مفضلة",
                                        tint = if (isFav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SurahReaderScreen(
    surahNumber: Int,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val surahs by viewModel.surahs.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val surah = surahs.find { it.number == surahNumber }

    var ayahs by remember(surahNumber) { mutableStateOf<List<Ayah>>(emptyList()) }
    var isLoading by remember(surahNumber) { mutableStateOf(true) }
    var errorMessage by remember(surahNumber) { mutableStateOf<String?>(null) }
    var reloadTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(surahNumber, reloadTrigger) {
        isLoading = true
        errorMessage = null
        val res = viewModel.loadSurahAyahs(surahNumber)
        res.onSuccess { list ->
            ayahs = list
            surah?.let { viewModel.saveReadingProgress(it.number, 1, it.arabicName) }
        }.onFailure {
            errorMessage = "هذه السورة تتطلب اتصالاً بالإنترنت في المرة الأولى فقط لتحميل النص العثماني الموثّق وحفظه محلياً."
        }
        isLoading = false
    }

    val bgColor = if (settings.quranNightMode) Color(0xFF0B110E) else MaterialTheme.colorScheme.background
    val textColor = if (settings.quranNightMode) Color(0xFFE7F2EC) else MaterialTheme.colorScheme.onBackground

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("سورة ${surah?.arabicName ?: surahNumber}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع") }
                },
                actions = {
                    IconButton(onClick = { viewModel.playQuranSurahAudio(surahNumber) }) {
                        Icon(Icons.Rounded.PlayCircle, contentDescription = "تلاوة")
                    }
                    IconButton(onClick = { viewModel.stopPreview() }) {
                        Icon(Icons.Rounded.StopCircle, contentDescription = "إيقاف")
                    }
                    IconButton(onClick = {
                        viewModel.updateSettings { it.copy(quranNightMode = !it.quranNightMode) }
                    }) {
                        Icon(Icons.Rounded.DarkMode, contentDescription = "وضع القراءة الليلي")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Font size control bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("حجم الخط: ${settings.quranFontSizeSp.toInt()}", color = textColor)
                Row {
                    IconButton(onClick = {
                        viewModel.updateSettings { it.copy(quranFontSizeSp = (it.quranFontSizeSp - 2f).coerceAtLeast(18f)) }
                    }) { Icon(Icons.Rounded.Remove, contentDescription = "تصغير", tint = textColor) }
                    IconButton(onClick = {
                        viewModel.updateSettings { it.copy(quranFontSizeSp = (it.quranFontSizeSp + 2f).coerceAtMost(38f)) }
                    }) { Icon(Icons.Rounded.Add, contentDescription = "تكبير", tint = textColor) }
                }
            }

            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                errorMessage != null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text(errorMessage!!, textAlign = TextAlign.Center, color = textColor)
                        Spacer(Modifier.height(12.dp))
                        SalatiPrimaryButton(text = "إعادة المحاولة", onClick = { reloadTrigger++ })
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        if (surahNumber != 1 && surahNumber != 9) {
                            item {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    textAlign = TextAlign.Center,
                                    fontSize = (settings.quranFontSizeSp + 2).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        items(ayahs, key = { it.ayahNumber }) { ayah ->
                            SalatiCard(
                                containerColor = if (settings.quranNightMode) Color(0xFF141E19) else MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = "${ayah.text}  ﴿${ayah.ayahNumber}﴾",
                                    fontSize = settings.quranFontSizeSp.sp,
                                    lineHeight = (settings.quranFontSizeSp * 1.75f).sp,
                                    color = textColor,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = {
                                        viewModel.saveReadingProgress(surahNumber, ayah.ayahNumber, surah?.arabicName ?: "")
                                        viewModel.addQuranBookmark(surahNumber, ayah.ayahNumber, surah?.arabicName ?: "")
                                    }) {
                                        Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("حفظ علامة")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
