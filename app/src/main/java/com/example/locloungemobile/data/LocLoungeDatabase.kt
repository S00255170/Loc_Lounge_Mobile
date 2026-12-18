package com.example.locloungemobile.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Service::class, Booking::class, ClientProfile::class],
    version = 1,
    exportSchema = false
)
abstract class LocLoungeDatabase : RoomDatabase() {
    abstract fun serviceDao(): ServiceDao
    abstract fun bookingDao(): BookingDao
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var instance: LocLoungeDatabase? = null

        fun getDatabase(context: Context): LocLoungeDatabase =
            instance ?: synchronized(this) {
                Room.databaseBuilder(context, LocLoungeDatabase::class.java, "loclounge.db")
                    .build()
                    .also { instance = it }
            }
    }
}
