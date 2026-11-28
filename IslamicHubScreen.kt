package com.bousaid.os.islamic.hub

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bousaid.os.core.util.HijriCalendar
import com.bousaid.os.data.datastore.BousaidSettings
import com.bousaid.os.data.db.AzkarProgressEntity
import com.bousaid.os.data.db.BousaidDatabase
import com.bousaid.os.design.components.BousaidCard
import com.bousaid.os.design.components.BousaidTopBar
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DhikrItem(val id: String, val arabic: String, val translation: String, val target: Int)

private val dailyAzkar = listOf(
    DhikrItem("subhanallah", "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", "Glory and praise be to Allah", 33),
    DhikrItem("astaghfirullah", "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ", "I seek Allah's forgiveness and repent to Him", 33),
    DhikrItem("salawat", "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ", "O Allah, send blessings upon Muhammad", 10)
)

@Composable
fun IslamicHubScreen(
    settings: BousaidSettings,
    database: BousaidDatabase,
    onBack: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenPrayer: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val todayIso = remember { LocalDate.now().toString() }
    val hijri = remember { HijriCalendar.today() }
    val progressList by database.azkarDao().observeProgressForDate(todayIso).collectAsState(initial = emptyList())

    Scaffold(
        topBar = { BousaidTopBar(title = "Islamic Hub · ${hijri.day} ${hijri.monthNameEn}", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(onClick = onOpenPrayer, modifier = Modifier.weight(1f)) { Text("Prayers") }
                    OutlinedButton(onClick = onOpenQuran, modifier = Modifier.weight(1f)) { Text("Quran") }
                    OutlinedButton(onClick = onOpenQibla, modifier = Modifier.weight(1f)) { Text("Qibla") }
                }
            }

            items(dailyAzkar) { item ->
                val count = progressList.firstOrNull { it.dhikrId == item.id }?.currentCount ?: 0
                BousaidCard {
                    Text(item.arabic, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        item.translation,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("$count / ${item.target}", style = MaterialTheme.typography.titleMedium)
                        Button(onClick = {
                            scope.launch {
                                val next = if (count >= item.target) 0 else count + 1
                                database.azkarDao().upsertProgress(
                                    AzkarProgressEntity(item.id, next, item.target, todayIso)
                                )
                            }
                        }) {
                            Text(if (count >= item.target) "Reset" else "Count +1")
                        }
                    }
                }
            }
        }
    }
}
