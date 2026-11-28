package com.bousaid.os.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bousaid.os.core.locale.AppLanguage
import com.bousaid.os.core.permissions.PermissionManager
import com.bousaid.os.data.datastore.BousaidSettings
import com.bousaid.os.design.components.BousaidCard
import com.bousaid.os.design.components.BousaidTopBar

@Composable
fun SettingsHubScreen(
    settings: BousaidSettings,
    isDefaultLauncher: Boolean,
    onBack: () -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleDarkTheme: (Boolean) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onOpenSystemHomeSettings: () -> Unit,
    onRerunOnboarding: () -> Unit
) {
    val context = LocalContext.current
    val compat = remember { PermissionManager.checkCompatibility(context) }

    Scaffold(
        topBar = { BousaidTopBar(title = "BOUSAID OS Settings", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                BousaidCard {
                    Text("Default Home Launcher", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (isDefaultLauncher) "BOUSAID OS is currently your default Home Launcher."
                        else "BOUSAID OS is not yet set as your default Home Launcher.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = onRequestDefaultLauncher, modifier = Modifier.weight(1f)) {
                            Text("Set Default")
                        }
                        OutlinedButton(onClick = onOpenSystemHomeSettings, modifier = Modifier.weight(1f)) {
                            Text("Switch Launcher")
                        }
                    }
                }
            }

            item {
                BousaidCard {
                    Text("Language & RTL Interface", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AppLanguage.entries.forEach { lang ->
                            OutlinedButton(
                                onClick = { onSelectLanguage(lang) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(lang.displayName)
                            }
                        }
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
                        Text("Dark Theme", style = MaterialTheme.typography.titleMedium)
                        Switch(checked = settings.darkTheme, onCheckedChange = onToggleDarkTheme)
                    }
                }
            }

            item {
                BousaidCard {
                    Text("Device Compatibility Check", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("System: ${compat.androidVersionLabel} (API ${compat.apiLevel})")
                    Text("Android 10+ Target Met: ${compat.meetsMinAndroid10}")
                    Text("Qibla Magnetometer Sensor: ${compat.hasMagnetometerForQibla}")
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = onRerunOnboarding, modifier = Modifier.fillMaxWidth()) {
                        Text("Re-run Setup Wizard")
                    }
                }
            }
        }
    }
}
