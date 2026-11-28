package com.bousaid.os.islamic.quran

import android.media.AudioAttributes
import android.media.MediaPlayer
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bousaid.os.core.locale.AppLanguage
import com.bousaid.os.design.components.BousaidCard
import com.bousaid.os.design.components.BousaidTopBar

data class SurahEntry(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val versesCount: Int,
    val audioUrl: String,
    val openingArabic: String
)

private val coreSurahs = listOf(
    SurahEntry(1, "الفاتحة", "Al-Fatihah", 7, "https://download.quranicaudio.com/quran/mishaari_raashid_al_afaasee/001.mp3", "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"),
    SurahEntry(67, "الملك", "Al-Mulk", 30, "https://download.quranicaudio.com/quran/mishaari_raashid_al_afaasee/067.mp3", "تَبَارَكَ الَّذِي بِيَدِهِ الْمُلْكُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ"),
    SurahEntry(18, "الكهف", "Al-Kahf", 110, "https://download.quranicaudio.com/quran/mishaari_raashid_al_afaasee/018.mp3", "الْحَمْدُ لِلَّهِ الَّذِي أَنزَلَ عَلَىٰ عَبْدِهِ الْكِتَابَ وَلَمْ يَجْعَل لَّهُ عِوَجَا"),
    SurahEntry(112, "الإخلاص", "Al-Ikhlas", 4, "https://download.quranicaudio.com/quran/mishaari_raashid_al_afaasee/112.mp3", "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ")
)

@Composable
fun QuranScreen(
    language: AppLanguage,
    onBack: () -> Unit
) {
    var playingSurahNumber by remember { mutableStateOf<Int?>(null) }
    val mediaPlayer = remember { MediaPlayer() }

    DisposableEffect(Unit) {
        onDispose { runCatching { mediaPlayer.release() } }
    }

    Scaffold(
        topBar = { BousaidTopBar(title = "Al-Quran Al-Karim", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(coreSurahs) { surah ->
                val isPlaying = playingSurahNumber == surah.number
                BousaidCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${surah.number}. ${surah.nameEn} (${surah.nameAr})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${surah.versesCount} Ayahs",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = {
                            if (isPlaying) {
                                runCatching { mediaPlayer.stop() }
                                playingSurahNumber = null
                            } else {
                                runCatching {
                                    mediaPlayer.reset()
                                    mediaPlayer.setAudioAttributes(
                                        AudioAttributes.Builder()
                                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                            .setUsage(AudioAttributes.USAGE_MEDIA)
                                            .build()
                                    )
                                    mediaPlayer.setDataSource(surah.audioUrl)
                                    mediaPlayer.prepareAsync()
                                    mediaPlayer.setOnPreparedListener { it.start() }
                                    playingSurahNumber = surah.number
                                }
                            }
                        }) {
                            Text(if (isPlaying) "Stop" else "Listen")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = surah.openingArabic,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            }
        }
    }
}
