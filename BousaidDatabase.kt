package com.bousaid.os.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        BlockedDomainEntity::class,
        BlockedAppEntity::class,
        ProtectionScheduleEntity::class,
        AzkarProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class BousaidDatabase : RoomDatabase() {
    abstract fun protectionDao(): ProtectionDao
    abstract fun azkarDao(): AzkarDao

    companion object {
        @Volatile
        private var instance: BousaidDatabase? = null

        fun getInstance(context: Context): BousaidDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    BousaidDatabase::class.java,
                    "bousaid_os.db"
                ).build().also { instance = it }
            }
        }
    }
}
