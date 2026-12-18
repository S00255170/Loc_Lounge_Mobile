package com.example.locloungemobile.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [Service::class, Booking::class, ClientProfile::class],
    version = 2,
    exportSchema = false
)
abstract class LocLoungeDatabase : RoomDatabase() {
    abstract fun serviceDao(): ServiceDao
    abstract fun bookingDao(): BookingDao
    abstract fun profileDao(): ProfileDao

    companion object {
        @Volatile
        private var instance: LocLoungeDatabase? = null

        // Version 2 adds styles: bookings keep the chosen style, and the
        // retwist is split into Loc Retwist and Loc Retwist + Style
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE bookings ADD COLUMN style TEXT")
                db.execSQL("ALTER TABLE bookings ADD COLUMN stylePhotoPath TEXT")
                db.execSQL("ALTER TABLE services ADD COLUMN sortOrder INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE services SET sortOrder = id * 10")
                db.execSQL(
                    "UPDATE services SET priceEuro = 45, durationMinutes = 150, " +
                        "description = 'Retwist of your new growth, no style.' WHERE id = 1"
                )
                // Only add the new service if the table was already seeded
                db.execSQL(
                    "INSERT INTO services (id, name, category, priceEuro, durationMinutes, description, sortOrder) " +
                        "SELECT 12, 'Loc Retwist + Style', 'Loc Maintenance', 50, 180, " +
                        "'Retwist of your new growth, finished with the style you pick next.', 15 " +
                        "WHERE EXISTS (SELECT 1 FROM services)"
                )
            }
        }

        fun getDatabase(context: Context): LocLoungeDatabase =
            instance ?: synchronized(this) {
                Room.databaseBuilder(context, LocLoungeDatabase::class.java, "loclounge.db")
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
