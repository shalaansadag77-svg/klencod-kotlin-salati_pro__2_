package com.salatipro.presentation.home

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.salatipro.core.util.DateTimeUtils
import com.salatipro.domain.model.AlertMode
import com.salatipro.domain.model.PrayerType
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.*

@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigate: (String) -> Unit
) {
    val state by viewModel.homeState.collectAsState()
    val todayTimes = state.todayTimes
    val nextPrayer = state.nextPrayer

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header: Greeting, City, Location Status, Dates
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = DateTimeUtils.greetingForTime(),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${state.hijriDate.formattedArabic()} • ${DateTimeUtils.formatGregorianArabic(state.gregorianDate)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = state.settings.selectedCity.arabicName,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    icon = if (state.settings.useGpsLocation) Icons.Rounded.MyLocation else Icons.Rounded.LocationCity
                )
            }
        }

        // 2. Hero Card: Prominent Next Prayer + Live Countdown + Dynamic Time-of-Day Background
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(timeOfDayHeroBrush())
                    .padding(22.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (nextPrayer?.isTomorrow == true) "الصلاة القادمة (غداً)" else "الصلاة القادمة",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color.White,
                            icon = Icons.Rounded.Schedule
                        )
                        StatusPill(
                            text = if (state.readiness.hasExactAlarmPermission && state.readiness.hasNotificationPermission)
                                "الأذان مفعّل" else "يتطلب إذن التنبيهات",
                            containerColor = Color.White.copy(alpha = 0.16f),
                            contentColor = Color(0xFFA7F3D0),
                            icon = Icons.Rounded.NotificationsActive
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = nextPrayer?.prayerType?.arabicName ?: "—",
                        style = MaterialTheme.typography.displayLarge,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "المتبقي على الأذان",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            Text(
                                text = nextPrayer?.let { DateTimeUtils.formatCountdown(it.remainingMillis) } ?: "00:00:00",
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFA7F3D0)
                            )
                        }
                        if (nextPrayer != null) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "وقت الأذان",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = DateTimeUtils.formatTime(nextPrayer.targetTime),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. System Permission / Alert Readiness Banner (transparent, honest guidance)
        if (!state.readiness.hasNotificationPermission || !state.readiness.hasExactAlarmPermission) {
            item {
                SalatiCard(
                    onClick = { onNavigate("adhan_manager") },
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.NotificationsPaused,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "أكمل إعداد صلاحيات الأذان الدقيق",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "لضمان عمل الأذان في وقته عند إغلاق التطبيق، اضغط لمراجعة صلاحيات الإشعارات والمنبهات الدقيقة.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 4. Quick Shortcuts
        item {
            val shortcuts = listOf(
                Triple("إدارة الأذان", Icons.Rounded.VolumeUp, "adhan_manager"),
                Triple("المسبحة", Icons.Rounded.TouchApp, "tasbih"),
                Triple("الوضع الرمضاني", Icons.Rounded.NightsStay, "ramadan"),
                Triple("التقويم الهجري", Icons.Rounded.CalendarMonth, "calendar"),
                Triple("أسماء الله", Icons.Rounded.AutoAwesome, "asma"),
                Triple("سجل الصلوات", Icons.Rounded.CheckCircle, "prayer_log")
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(shortcuts) { (label, icon, route) ->
                    QuickShortcutChip(label = label, icon = icon, onClick = { onNavigate(route) })
                }
            }
        }

        // 5. Daily Prayer Times Card (5 Obligatory + Sunrise)
        item {
            SalatiSectionHeader(
                title = "مواقيت الصلاة اليوم",
                subtitle = state.settings.calculationMethod.arabicName
            )
            Spacer(Modifier.height(6.dp))
            SalatiCard {
                todayTimes?.allOrdered()?.forEachIndexed { idx, (type, zdt) ->
                    val isNext = nextPrayer?.prayerType == type && !nextPrayer.isTomorrow
                    val alertMode = state.settings.prayerAlerts[type]?.mode ?: AlertMode.OFF
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isNext) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                else Color.Transparent
                            )
                            .clickable { if (type.isObligatory) onNavigate("adhan_manager") }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isNext) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline
                                    )
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = type.arabicName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium,
                                color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = DateTimeUtils.formatTime(zdt),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.SemiBold
                            )
                            if (type.isObligatory) {
                                Spacer(Modifier.width(10.dp))
                                Icon(
                                    imageVector = when (alertMode) {
                                        AlertMode.FULL_ADHAN -> Icons.Rounded.NotificationsActive
                                        AlertMode.SHORT_ALERT -> Icons.Rounded.Notifications
                                        AlertMode.SILENT_NOTIFICATION -> Icons.Rounded.NotificationsNone
                                        AlertMode.OFF -> Icons.Rounded.NotificationsOff
                                    },
                                    contentDescription = alertMode.arabicName,
                                    tint = if (alertMode == AlertMode.OFF)
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                    if (idx < 5) HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
                }
            }
        }

        // 6. Dua of the Day Card
        state.duaOfTheDay?.let { dua ->
            item {
                SalatiSectionHeader(title = "دعاء اليوم")
                Spacer(Modifier.height(4.dp))
                SalatiCard {
                    Text(
                        text = dua.arabicText,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "المصدر: ${dua.reference}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickShortcutChip(label: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(text = label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Medium)
        }
    }
}
