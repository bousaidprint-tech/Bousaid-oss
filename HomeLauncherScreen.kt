package com.bousaid.os.home

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.provider.Settings
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bousaid.os.R
import com.bousaid.os.applications.NotificationBridgeService
import com.bousaid.os.core.permissions.PermissionManager
import com.bousaid.os.core.util.HijriCalendar
import com.bousaid.os.data.datastore.BousaidSettings
import com.bousaid.os.design.components.BousaidCard
import com.bousaid.os.islamic.prayer.CalculationMethod
import com.bousaid.os.islamic.prayer.PrayerTimeCalculator
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun HomeLauncherScreen(
    settings: BousaidSettings,
    onOpenDrawer: () -> Unit,
    onOpenPrayer: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenIslamicHub: () -> Unit,
    onOpenProtection: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenLockDashboard: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleRamadanMode: () -> Unit
) {
    val context = LocalContext.current
    var now by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalTime.now()
            delay(15_000L)
        }
    }

    val batteryPct = remember { readBatteryPercent(context) }
    val networkLabel = remember { readNetworkLabel(context) }
    val hijri = remember { HijriCalendar.today() }
    val method = CalculationMethod.fromId(settings.calculationMethod)
    val prayers = remember(settings.latitude, settings.longitude, method) {
        PrayerTimeCalculator.calculate(LocalDate.now(), settings.latitude, settings.longitude, method = method)
    }
    val notifications by NotificationBridgeService.notifications.collectAsState()
    val hasNotifAccess = PermissionManager.hasNotificationAccess(context)

    Scaffold(
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenQuran) { Icon(Icons.Default.Book, contentDescription = "Quran") }
                IconButton(onClick = onOpenQibla) { Icon(Icons.Default.Explore, contentDescription = "Qibla") }
                IconButton(onClick = onOpenDrawer) { Icon(Icons.Default.Apps, contentDescription = "App Drawer") }
                IconButton(onClick = onOpenProtection) { Icon(Icons.Default.Shield, contentDescription = "Protection") }
                IconButton(onClick = onOpenSettings) { Icon(Icons.Default.Settings, contentDescription = "Settings") }
            }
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
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${stringResource(R.string.app_name)} · $networkLabel · $batteryPct%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row {
                        IconButton(onClick = onToggleTheme) {
                            Icon(Icons.Default.DarkMode, contentDescription = "Theme")
                        }
                        IconButton(onClick = onOpenLockDashboard) {
                            Icon(Icons.Default.Lock, contentDescription = "Daily Dashboard")
                        }
                    }
                }
            }

            item {
                BousaidCard {
                    Text(
                        text = now.format(DateTimeFormatter.ofPattern("HH:mm")),
                        style = MaterialTheme.typography.displayLarge
                    )
                    Text(
                        text = "${hijri.day} ${hijri.monthNameEn} ${hijri.year} AH · ${settings.cityName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                BousaidCard(modifier = Modifier.clickable { onOpenPrayer() }) {
                    val fmt = DateTimeFormatter.ofPattern("HH:mm")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Prayer Times", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (settings.ramadanMode) "Ramadan Mode" else method.id,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Fajr ${prayers.fajr.format(fmt)}", style = MaterialTheme.typography.bodyMedium)
                        Text("Dhuhr ${prayers.dhuhr.format(fmt)}", style = MaterialTheme.typography.bodyMedium)
                        Text("Asr ${prayers.asr.format(fmt)}", style = MaterialTheme.typography.bodyMedium)
                        Text("Maghrib ${prayers.maghrib.format(fmt)}", style = MaterialTheme.typography.bodyMedium)
                        Text("Isha ${prayers.isha.format(fmt)}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onOpenIslamicHub, modifier = Modifier.weight(1f)) {
                        Text("Azkar & Hub")
                    }
                    OutlinedButton(onClick = onToggleRamadanMode, modifier = Modifier.weight(1f)) {
                        Text(if (settings.ramadanMode) "Ramadan On" else "Ramadan Off")
                    }
                }
            }

            item {
                BousaidCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Notifications", style = MaterialTheme.typography.titleMedium)
                        Icon(Icons.Default.Notifications, contentDescription = null)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    if (!hasNotifAccess) {
                        Text(
                            "Grant Notification Access to display live device notifications on your BOUSAID home dashboard.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        }) {
                            Text("Enable Notification Bridge")
                        }
                    } else if (notifications.isEmpty()) {
                        Text(
                            "No active notifications.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            items(notifications.take(5)) { item ->
                BousaidCard {
                    Text(item.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        item.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun readBatteryPercent(context: Context): Int {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) (level * 100) / scale else 100
}

private fun readNetworkLabel(context: Context): String {
    val cm = context.getSystemService(ConnectivityManager::class.java) ?: return "Offline"
    val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "Offline"
    return when {
        caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "Wi-Fi"
        caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "Cellular"
        else -> "Online"
    }
}
