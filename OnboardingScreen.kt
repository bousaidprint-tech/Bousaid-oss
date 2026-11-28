package com.bousaid.os.features.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bousaid.os.core.locale.AppLanguage
import com.bousaid.os.data.datastore.BousaidSettings
import com.bousaid.os.design.components.BousaidCard

@Composable
fun OnboardingScreen(
    settings: BousaidSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onComplete: () -> Unit
) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("BOUSAID OS · 1.0 Alpha", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Transform your Android smartphone into a calm, privacy-respecting Islamic home launcher.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            BousaidCard {
                Text("1. Choose Language", style = MaterialTheme.typography.titleMedium)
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

            BousaidCard {
                Text("2. Activate Home Launcher", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Select BOUSAID OS as your default Home app. You can switch back to your original launcher anytime in Settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(onClick = onRequestDefaultLauncher, modifier = Modifier.fillMaxWidth()) {
                    Text("Set BOUSAID OS as Default Launcher")
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onComplete, modifier = Modifier.fillMaxWidth()) {
                Text("Enter BOUSAID OS Home")
            }
        }
    }
}
