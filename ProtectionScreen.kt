package com.bousaid.os.protection

import android.app.Activity
import android.content.Intent
import android.net.VpnService
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.bousaid.os.R
import com.bousaid.os.core.permissions.PermissionManager
import com.bousaid.os.data.datastore.BousaidPreferences
import com.bousaid.os.data.datastore.BousaidSettings
import com.bousaid.os.data.db.BlockedDomainEntity
import com.bousaid.os.data.db.BousaidDatabase
import com.bousaid.os.design.components.BousaidCard
import com.bousaid.os.design.components.BousaidTopBar
import kotlinx.coroutines.launch

@Composable
fun ProtectionScreen(
    settings: BousaidSettings,
    database: BousaidDatabase,
    preferences: BousaidPreferences,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var unlocked by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }
    var newDomain by remember { mutableStateOf("") }

    val domains by database.protectionDao().observeBlockedDomains().collectAsState(initial = emptyList())
    val vpnRunning by BousaidVpnFilterService.isRunning.collectAsState()

    val vpnPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            context.startForegroundService(Intent(context, BousaidVpnFilterService::class.java))
            scope.launch { preferences.setVpnProtectionEnabled(true) }
        }
    }

    Scaffold(
        topBar = { BousaidTopBar(title = "BOUSAID PROTECTION", onBack = onBack) }
    ) { padding ->
        if (!unlocked) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                BousaidCard {
                    Text("Parental & Protection PIN", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Enter your protection PIN (default: 1234) to modify filters, schedules, or blocklists.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it
                            pinError = false
                        },
                        label = { Text("4-digit PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        isError = pinError,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (preferences.verifyPin(pinInput, settings.pinHash)) {
                                unlocked = true
                            } else {
                                pinError = true
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Unlock Settings")
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    BousaidCard {
                        Text("Transparency & Privacy", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            stringResource(R.string.protection_disclaimer),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                item {
                    BousaidCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Local Safe DNS VPN", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "On-device VpnService filtering adult & unsafe domains",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = vpnRunning,
                                onCheckedChange = { enable ->
                                    if (enable) {
                                        val prep = VpnService.prepare(context)
                                        if (prep != null) {
                                            vpnPermissionLauncher.launch(prep)
                                        } else {
                                            context.startForegroundService(
                                                Intent(context, BousaidVpnFilterService::class.java)
                                            )
                                            scope.launch { preferences.setVpnProtectionEnabled(true) }
                                        }
                                    } else {
                                        context.startService(
                                            Intent(context, BousaidVpnFilterService::class.java).apply {
                                                action = BousaidVpnFilterService.ACTION_STOP
                                            }
                                        )
                                        scope.launch { preferences.setVpnProtectionEnabled(false) }
                                    }
                                }
                            )
                        }
                    }
                }

                item {
                    BousaidCard {
                        Text("System Permissions", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        val hasUsage = PermissionManager.hasUsageStatsPermission(context)
                        val hasGuard = PermissionManager.isAccessibilityGuardEnabled(context)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (hasUsage) "UsageStats Granted" else "Grant UsageStats")
                            }
                            OutlinedButton(
                                onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(if (hasGuard) "App Guard On" else "Enable App Guard")
                            }
                        }
                    }
                }

                item {
                    BousaidCard {
                        Text("Website Blocklist", style = MaterialTheme.typography.titleMedium)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = newDomain,
                                onValueChange = { newDomain = it },
                                placeholder = { Text("example.com") },
                                modifier = Modifier.weight(1f)
                            )
                            Button(onClick = {
                                val cleaned = newDomain.trim().lowercase()
                                if (cleaned.isNotEmpty()) {
                                    scope.launch {
                                        database.protectionDao().upsertDomain(
                                            BlockedDomainEntity(cleaned, "Custom")
                                        )
                                        newDomain = ""
                                    }
                                }
                            }) {
                                Text("Add")
                            }
                        }
                    }
                }

                items(domains) { item ->
                    BousaidCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.domain, style = MaterialTheme.typography.titleMedium)
                                Text(item.category, style = MaterialTheme.typography.bodyMedium)
                            }
                            TextButton(onClick = {
                                scope.launch { database.protectionDao().removeDomain(item.domain) }
                            }) {
                                Text("Remove")
                            }
                        }
                    }
                }
            }
        }
    }
}
