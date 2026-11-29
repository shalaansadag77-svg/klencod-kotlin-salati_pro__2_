package com.salatipro.presentation.adhkar

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.StatusPill

@Composable
fun AdhkarScreen(
    viewModel: MainViewModel,
    onOpenTasbih: () -> Unit
) {
    val categories by viewModel.dhikrCategories.collectAsState()
    val allItems by viewModel.allAdhkar.collectAsState()
    val favIds by viewModel.favoriteDhikrIds.collectAsState()

    var selectedCatId by remember { mutableStateOf("morning") }
    val sessionCounts = remember { mutableStateMapOf<String, Int>() }

    val displayed = remember(allItems, selectedCatId, favIds) {
        if (selectedCatId == "favorites") allItems.filter { favIds.contains(it.id) }
        else allItems.filter { it.categoryId == selectedCatId }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("الأذكار والأدعية", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            FilledTonalButton(onClick = onOpenTasbih) {
                Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("المسبحة")
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCatId == "favorites",
                    onClick = { selectedCatId = "favorites" },
                    label = { Text("المفضلة") }
                )
            }
            items(categories) { cat ->
                FilterChip(
                    selected = selectedCatId == cat.id,
                    onClick = { selectedCatId = cat.id },
                    label = { Text(cat.arabicTitle) }
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(displayed, key = { it.id }) { item ->
                val count = sessionCounts[item.id] ?: 0
                val isDone = count >= item.targetCount
                val isFav = favIds.contains(item.id)
                SalatiCard(
                    onClick = { if (!isDone) sessionCounts[item.id] = count + 1 },
                    containerColor = if (isDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    else MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = item.arabicText,
                        style = MaterialTheme.typography.bodyLarge,
                        lineHeight = 30.sp,
                        fontWeight = FontWeight.Medium
                    )
                    if (item.virtue.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = item.virtue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.reference,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusPill(
                                text = "$count / ${item.targetCount}",
                                containerColor = if (isDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (isDone) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { viewModel.toggleFavoriteDhikr(item.id) }) {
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbihScreen(
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val counters by viewModel.tasbihCounters.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val view = LocalView.current

    var selectedIndex by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newGoal by remember { mutableStateOf("33") }

    val active = counters.getOrNull(selectedIndex.coerceIn(0, (counters.size - 1).coerceAtLeast(0)))

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("المسبحة الإلكترونية", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "رجوع") }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = "إضافة ذكر")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(counters.indices.toList()) { idx ->
                    FilterChip(
                        selected = idx == selectedIndex,
                        onClick = { selectedIndex = idx },
                        label = { Text(counters[idx].title) }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            if (active != null) {
                Text(
                    text = active.title,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "الهدف اليومي: ${active.dailyGoal} • الإجمالي التراكمي: ${active.totalAllTime}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(28.dp))

                Box(
                    modifier = Modifier
                        .size(220.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .clickable {
                            if (settings.vibrationEnabled) {
                                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                            }
                            viewModel.incrementTasbih(active)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${active.count}",
                            fontSize = 54.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "اضغط للتسبيح",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
                LinearProgressIndicator(
                    progress = { (active.count.toFloat() / active.dailyGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(0.75f).height(8.dp).clip(RoundedCornerShape(4.dp))
                )

                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { viewModel.resetTasbih(active) }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("تصفير العداد")
                    }
                    if (active.isCustom) {
                        OutlinedButton(onClick = { viewModel.deleteTasbih(active) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("حذف")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("إضافة ذكر مخصص") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("نص الذكر") })
                    OutlinedTextField(value = newGoal, onValueChange = { newGoal = it }, label = { Text("الهدف اليومي") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.addCustomTasbih(newTitle, newGoal.toIntOrNull() ?: 33)
                    newTitle = ""
                    showAddDialog = false
                }) { Text("إضافة") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("إلغاء") }
            }
        )
    }
}
