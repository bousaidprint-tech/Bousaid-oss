package com.bousaid.os.islamic.qibla

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bousaid.os.data.datastore.BousaidSettings
import com.bousaid.os.design.components.BousaidCard
import com.bousaid.os.design.components.BousaidTopBar
import kotlin.math.roundToInt

@Composable
fun QiblaScreen(
    settings: BousaidSettings,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    val qiblaBearing = remember(settings.latitude, settings.longitude) {
        QiblaCalculator.bearingDegrees(settings.latitude, settings.longitude).toFloat()
    }

    DisposableEffect(context) {
        val listener = QiblaSensorListener(context) { azimuth = it }
        sensorAvailable = listener.start()
        onDispose { listener.stop() }
    }

    val primary = MaterialTheme.colorScheme.primary
    val gold = MaterialTheme.colorScheme.secondary
    val outline = MaterialTheme.colorScheme.outline

    Scaffold(
        topBar = { BousaidTopBar(title = "Qibla Compass · ${settings.cityName}", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Canvas(modifier = Modifier.size(240.dp)) {
                val radius = size.minDimension / 2f
                drawCircle(color = outline, radius = radius, style = androidx.compose.ui.graphics.drawscope.Stroke(4f))

                rotate(degrees = qiblaBearing - azimuth) {
                    drawLine(
                        color = primary,
                        start = center,
                        end = Offset(center.x, center.y - radius * 0.78f),
                        strokeWidth = 10f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(
                        color = gold,
                        radius = 12f,
                        center = Offset(center.x, center.y - radius * 0.82f)
                    )
                }
            }

            BousaidCard {
                Text(
                    text = "Qibla Bearing: ${qiblaBearing.roundToInt()}° from True North",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (sensorAvailable) {
                        "Device Heading: ${azimuth.roundToInt()}° · Align arrow straight ahead"
                    } else {
                        "Magnetometer sensor unavailable on this emulator/device. Follow ${qiblaBearing.roundToInt()}° from True North."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
