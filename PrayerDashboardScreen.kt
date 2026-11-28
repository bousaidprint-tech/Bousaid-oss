package com.bousaid.os.islamic.prayer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bousaid.os.R
import com.bousaid.os.core.util.HijriCalendar
import com.bousaid.os.data.datastore.BousaidSettings
import com.bousaid.os.design.components.BousaidCard
import com.bousaid.os.design.components.BousaidTopBar
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PrayerDashboardScreen(
    settings: BousaidSettings,
    onBack: () -> Unit,
    onMethodChanged: (String) -> Unit
) {
    val context = LocalContext.current
    val method = CalculationMethod.fromId(settings.calculationMethod)
    val times = remember(settings.latitude, settings.longitude, method) {
        PrayerTimeCalculator.calculate(
            date = LocalDate.now(),
            latitude = settings.latitude,
            longitude = settings.longitude,
            method = method
        )
    }
    val hijri = remember { HijriCalendar.today() }
    val fmt = remember { DateTimeFormatter.ofPattern("HH:mm") }

    val prayers = listOf(
        stringResource(R.string.prayer_fajr) to times.fajr,
        stringResource(R.string.prayer_sunrise) to times.sunrise,
        stringResource(R.string.prayer_dhuhr) to times.dhuhr,
        stringResource(R.string.prayer_asr) to times.asr,
        stringResource(R.string.prayer_maghrib) to times.maghrib,
        stringResource(R.string.prayer_isha) to times.isha
    )

    Scaffold(
        topBar = {
            BousaidTopBar(
                title = "${settings.cityName} · ${hijri.day} ${hijri.monthNameEn} ${hijri.year}",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BousaidCard {
                    Text(
                        text = method.label,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    prayers.forEachIndexed { index, (name, time) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = name, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = time.format(fmt),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        if (index < prayers.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            AdhanScheduler.scheduleNextPrayer(context, "Fajr", times.fajr)
                            AdhanScheduler.scheduleNextPrayer(context, "Dhuhr", times.dhuhr)
                            AdhanScheduler.scheduleNextPrayer(context, "Asr", times.asr)
                            AdhanScheduler.scheduleNextPrayer(context, "Maghrib", times.maghrib)
                            AdhanScheduler.scheduleNextPrayer(context, "Isha", times.isha)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Schedule Daily Adhan Alarms")
                    }
                }
            }

            items(CalculationMethod.entries) { candidate ->
                BousaidCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(candidate.label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Fajr ${candidate.fajrAngle}° · Isha ${candidate.ishaFixedMinutesAfterMaghrib?.let { "${it}m" } ?: "${candidate.ishaAngle}°"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = { onMethodChanged(candidate.id) }) {
                            Text(if (candidate == method) "Active" else "Select")
                        }
                    }
                }
            }
        }
    }
}
