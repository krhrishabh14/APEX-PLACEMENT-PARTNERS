package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.local.dao.*
import com.example.data.local.entity.*

@Database(
    entities = [
        UserProfileEntity::class,
        PostEntity::class,
        JobListingEntity::class,
        ConnectionEntity::class,
        MessageEntity::class,
        EnterpriseApiConfigEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ApexDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun postDao(): PostDao
    abstract fun jobListingDao(): JobListingDao
    abstract fun connectionDao(): ConnectionDao
    abstract fun messageDao(): MessageDao
    abstract fun enterpriseApiDao(): EnterpriseApiDao

    companion object {
        @Volatile
        private var INSTANCE: ApexDatabase? = null

        fun getDatabase(context: Context): ApexDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ApexDatabase::class.java,
                    "apex_placement_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
