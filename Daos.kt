package com.bousaid.os.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProtectionDao {
    @Query("SELECT * FROM blocked_domains ORDER BY addedAtEpochMs DESC")
    fun observeBlockedDomains(): Flow<List<BlockedDomainEntity>>

    @Query("SELECT domain FROM blocked_domains WHERE enabled = 1")
    suspend fun getActiveBlockedDomains(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDomain(entity: BlockedDomainEntity)

    @Query("DELETE FROM blocked_domains WHERE domain = :domain")
    suspend fun removeDomain(domain: String)

    @Query("SELECT * FROM blocked_apps ORDER BY appLabel ASC")
    fun observeBlockedApps(): Flow<List<BlockedAppEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBlockedApp(entity: BlockedAppEntity)

    @Query("DELETE FROM blocked_apps WHERE packageName = :packageName")
    suspend fun removeBlockedApp(packageName: String)

    @Query("SELECT * FROM protection_schedules ORDER BY startHour ASC")
    fun observeSchedules(): Flow<List<ProtectionScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(entity: ProtectionScheduleEntity)
}

@Dao
interface AzkarDao {
    @Query("SELECT * FROM azkar_progress WHERE dateIso = :dateIso")
    fun observeProgressForDate(dateIso: String): Flow<List<AzkarProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entity: AzkarProgressEntity)
}
