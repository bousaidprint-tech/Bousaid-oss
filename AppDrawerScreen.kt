package com.bousaid.os.home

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bousaid.os.applications.InstalledAppsRepository
import com.bousaid.os.applications.LaunchableApp
import com.bousaid.os.data.db.BlockedAppEntity
import com.bousaid.os.data.db.BousaidDatabase
import com.bousaid.os.design.components.BousaidCard
import com.bousaid.os.design.components.BousaidTopBar
import kotlinx.coroutines.launch

@Composable
fun AppDrawerScreen(
    database: BousaidDatabase,
    onBack: () -> Unit,
    onOpenProtection: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var apps by remember { mutableStateOf<List<LaunchableApp>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    val blockedApps by database.protectionDao().observeBlockedApps().collectAsState(initial = emptyList())

    LaunchedEffect(Unit) {
        apps = InstalledAppsRepository.loadInstalledApps(context)
    }

    val filtered = remember(apps, search) {
        if (search.isBlank()) apps
        else apps.filter { it.label.contains(search, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            BousaidTopBar(
                title = "Applications (${filtered.size})",
                onBack = onBack,
                trailing = { TextButton(onClick = onOpenProtection) { Text("Protection") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Search installed applications...") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filtered, key = { it.packageName }) { app ->
                    val isBlocked = blockedApps.any { it.packageName == app.packageName && it.isBlockedCompletely }
                    BousaidCard(
                        modifier = Modifier.clickable(enabled = !isBlocked) {
                            InstalledAppsRepository.launchApp(context, app.packageName)
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label)
                                Text(app.packageName)
                            }
                            TextButton(onClick = {
                                scope.launch {
                                    if (isBlocked) {
                                        database.protectionDao().removeBlockedApp(app.packageName)
                                    } else {
                                        database.protectionDao().upsertBlockedApp(
                                            BlockedAppEntity(app.packageName, app.label, isBlockedCompletely = true)
                                        )
                                    }
                                }
                            }) {
                                Text(if (isBlocked) "Blocked" else "Allow")
                            }
                        }
                    }
                }
            }
        }
    }
}
