package com.bousaid.os.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bousaid.os.R
import com.bousaid.os.core.util.HijriCalendar
import com.bousaid.os.data.datastore.BousaidSettings
import com.bousaid.os.design.components.BousaidCard
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun LockDashboardOverlay(
    settings: BousaidSettings,
    onDismiss: () -> Unit
) {
    val hijri = remember { HijriCalendar.today() }
    val timeStr = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(36.dp))
            Text(timeStr, style = MaterialTheme.typography.displayLarge)
            Text(
                "${hijri.day} ${hijri.monthNameEn} ${hijri.year} AH · ${settings.cityName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        BousaidCard {
            Text(
                text = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.lock_dashboard_disclaimer),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
            Text("Return to Home")
        }
    }
}
