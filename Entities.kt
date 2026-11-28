package com.bousaid.os.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "blocked_domains")
data class BlockedDomainEntity(
    @PrimaryKey val domain: String,
    val category: String,
    val enabled: Boolean = true,
    val addedAtEpochMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "blocked_apps")
data class BlockedAppEntity(
    @PrimaryKey val packageName: String,
    val appLabel: String,
    val isBlockedCompletely: Boolean = false,
    val dailyLimitMinutes: Int = 0
)

@Entity(tableName = "protection_schedules")
data class ProtectionScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int,
    val endMinute: Int,
    val enabled: Boolean = true
)

@Entity(tableName = "azkar_progress")
data class AzkarProgressEntity(
    @PrimaryKey val dhikrId: String,
    val currentCount: Int,
    val targetCount: Int,
    val dateIso: String
)
