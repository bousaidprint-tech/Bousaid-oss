package com.bousaid.os.protection

import android.app.usage.UsageStatsManager
import android.content.Context
import com.bousaid.os.core.permissions.PermissionManager
import java.util.Calendar

data class AppScreenTime(
    val packageName: String,
    val totalMinutesToday: Int
)

object AppUsageMonitor {

    fun getTodayUsage(context: Context): List<AppScreenTime> {
        if (!PermissionManager.hasUsageStatsPermission(context)) return emptyList()

        val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return emptyList()

        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        val end = System.currentTimeMillis()

        val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
            .orEmpty()

        return stats
            .filter { it.totalTimeInForeground > 60_000L }
            .groupBy { it.packageName }
            .map { (pkg, entries) ->
                val ms = entries.sumOf { it.totalTimeInForeground }
                AppScreenTime(pkg, (ms / 60_000L).toInt())
            }
            .sortedByDescending { it.totalMinutesToday }
    }
}
