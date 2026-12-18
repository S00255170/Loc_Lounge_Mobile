package com.example.locloungemobile.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BookingDao {
    @Insert
    suspend fun insert(booking: Booking): Long

    @Update
    suspend fun update(booking: Booking)

    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM bookings WHERE id = :id")
    suspend fun getById(id: Long): Booking?

    @Query(
        """SELECT b.id, b.serviceId, b.startTime, b.endTime, b.notes, b.photoPath, b.status, b.style, b.stylePhotoPath,
           s.name AS serviceName, s.priceEuro
           FROM bookings b JOIN services s ON b.serviceId = s.id
           ORDER BY b.startTime"""
    )
    fun getAllWithService(): Flow<List<BookingWithService>>

    @Query(
        """SELECT b.id, b.serviceId, b.startTime, b.endTime, b.notes, b.photoPath, b.status, b.style, b.stylePhotoPath,
           s.name AS serviceName, s.priceEuro
           FROM bookings b JOIN services s ON b.serviceId = s.id
           WHERE b.id = :id"""
    )
    fun getWithService(id: Long): Flow<BookingWithService?>

    // Bookings that touch the given day, used to grey out clashing slots
    @Query("SELECT * FROM bookings WHERE startTime < :dayEnd AND endTime > :dayStart")
    fun getForDay(dayStart: Long, dayEnd: Long): Flow<List<Booking>>

    // Used by the daily tidy-up job
    @Query("UPDATE bookings SET status = 'COMPLETED' WHERE endTime < :now AND status = 'UPCOMING'")
    suspend fun markCompleted(now: Long): Int

    @Query("DELETE FROM bookings WHERE status = 'COMPLETED' AND endTime < :before")
    suspend fun deleteCompletedBefore(before: Long): Int
}
