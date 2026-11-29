package com.salatipro.presentation.qibla

import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.salatipro.presentation.MainViewModel
import com.salatipro.presentation.components.SalatiCard
import com.salatipro.presentation.components.StatusPill
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun QiblaScreen(viewModel: MainViewModel) {
    val reading by viewModel.compassReading.collectAsState()
    val settings by viewModel.settings.collectAsState()
    var showCalibrationDialog by remember { mutableStateOf(false) }

    val qiblaBearing = remember(settings.selectedCity) { viewModel.qiblaBearing() }
    val distanceKm = remember(settings.selectedCity) { viewModel.distanceToKaabaKm() }
    val relativeAngle = ((qiblaBearing - reading.azimuthDegrees + 360.0) % 360.0).toFloat()
    val isAligned = abs(((relativeAngle + 180f) % 360f) - 180f) <= 5f

    val accuracyLabel = when (reading.accuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة عالية"
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة متوسطة"
        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "دقة منخفضة — يُنصح بالمعايرة"
        else -> "غير معاير"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("اتجاه القبلة", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            IconButton(onClick = { showCalibrationDialog = true }) {
                Icon(Icons.Rounded.Info, contentDescription = "معايرة البوصلة")
            }
        }

        Spacer(Modifier.height(8.dp))

        SalatiCard {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text(settings.selectedCity.arabicName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "زاوية القبلة: ${qiblaBearing.roundToInt()}° • المسافة إلى مكة: ${distanceKm.roundToInt()} كم",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { viewModel.detectCurrentLocation() }) {
                    Icon(Icons.Rounded.MyLocation, contentDescription = "تحديث الموقع", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        if (!reading.sensorAvailable) {
            SalatiCard {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.Explore, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(8.dp))
                    Text("مستشعر البوصلة غير متوفر في هذا الجهاز", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "يمكنك الاعتماد على زاوية القبلة المحسوبة رياضياً (${qiblaBearing.roundToInt()}° من الشمال الحقيقي).",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            StatusPill(
                text = if (isAligned) "أنت متجه نحو القبلة" else accuracyLabel,
                containerColor = if (isAligned) Color(0xFF0F6D4F) else MaterialTheme.colorScheme.primaryContainer,
                contentColor = if (isAligned) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
            )

            Spacer(Modifier.height(20.dp))

            val primaryColor = MaterialTheme.colorScheme.primary
            val ringColor = MaterialTheme.colorScheme.outline
            Box(modifier = Modifier.size(270.dp), contentAlignment = Alignment.Center) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f - 12f
                    val center = Offset(size.width / 2f, size.height / 2f)

                    drawCircle(color = ringColor.copy(alpha = 0.35f), radius = radius, center = center, style = Stroke(width = 8f))
                    drawCircle(color = primaryColor.copy(alpha = 0.12f), radius = radius - 18f, center = center)

                    // North Dial Rotation
                    rotate(degrees = -reading.azimuthDegrees, pivot = center) {
                        drawLine(
                            color = Color(0xFFEF4444),
                            start = Offset(center.x, center.y - radius + 6f),
                            end = Offset(center.x, center.y - radius + 28f),
                            strokeWidth = 8f,
                            cap = StrokeCap.Round
                        )
                    }

                    // Qibla Needle
                    rotate(degrees = relativeAngle, pivot = center) {
                        drawLine(
                            color = if (isAligned) Color(0xFF10B981) else primaryColor,
                            start = Offset(center.x, center.y + 24f),
                            end = Offset(center.x, center.y - radius + 24f),
                            strokeWidth = 12f,
                            cap = StrokeCap.Round
                        )
                        drawCircle(
                            color = Color(0xFFD4AF37),
                            radius = 12f,
                            center = Offset(center.x, center.y - radius + 24f)
                        )
                    }
                    drawCircle(color = primaryColor, radius = 10f, center = center)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "اتجاه الهاتف الحالي: ${reading.azimuthDegrees.roundToInt()}°",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "أبقِ الهاتف أفقياً وبعيداً عن المعادن والمغناطيس",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showCalibrationDialog) {
        AlertDialog(
            onDismissRequest = { showCalibrationDialog = false },
            title = { Text("معايرة البوصلة") },
            text = {
                Text("حرّك هاتفك في الهواء على شكل رقم (8) باللغة الإنجليزية عدة مرات بعيداً عن الأجهزة الإلكترونية أو المعادن لتحسين دقة المستشعر المغناطيسي.")
            },
            confirmButton = {
                TextButton(onClick = { showCalibrationDialog = false }) { Text("حسناً") }
            }
        )
    }
}
