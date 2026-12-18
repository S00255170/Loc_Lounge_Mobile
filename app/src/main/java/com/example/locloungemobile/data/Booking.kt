package com.example.locloungemobile.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookings",
    foreignKeys = [ForeignKey(
        entity = Service::class,
        parentColumns = ["id"],
        childColumns = ["serviceId"]
    )],
    indices = [Index("serviceId")]
)
data class Booking(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val serviceId: Long,
    // Start and end as epoch millis
    val startTime: Long,
    val endTime: Long,
    val notes: String = "",
    val photoPath: String? = null,
    val status: String = STATUS_UPCOMING
) {
    companion object {
        const val STATUS_UPCOMING = "UPCOMING"
        const val STATUS_COMPLETED = "COMPLETED"
    }
}

// A booking joined with its service, for the lists and detail screen
data class BookingWithService(
    val id: Long,
    val serviceId: Long,
    val startTime: Long,
    val endTime: Long,
    val notes: String,
    val photoPath: String?,
    val status: String,
    val serviceName: String,
    val priceEuro: Int
)
