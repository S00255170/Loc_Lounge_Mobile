package com.example.locloungemobile.util

import com.example.locloungemobile.data.Booking
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

// Pure helpers for prices, durations, opening hours and slot clashes.
// Kept free of Android code so they can be unit tested.
object BookingUtils {
    val OPENING: LocalTime = LocalTime.of(9, 0)
    val CLOSING: LocalTime = LocalTime.of(19, 0)
    const val SLOT_STEP_MINUTES = 30L

    fun formatPrice(euro: Int): String = "€$euro"

    fun formatDuration(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return when {
            h == 0 -> "${m}m"
            m == 0 -> "${h}h"
            else -> "${h}h ${m}m"
        }
    }

    // The next open days, skipping Sundays when the shop is closed
    fun openDays(from: LocalDate, count: Int = 12): List<LocalDate> =
        generateSequence(from) { it.plusDays(1) }
            .filter { it.dayOfWeek != DayOfWeek.SUNDAY }
            .take(count)
            .toList()

    // Every start time where the service still finishes by closing time
    fun slotTimes(durationMinutes: Int): List<LocalTime> {
        val lastStart = CLOSING.minusMinutes(durationMinutes.toLong())
        return generateSequence(OPENING) { it.plusMinutes(SLOT_STEP_MINUTES) }
            .takeWhile { !it.isAfter(lastStart) }
            .toList()
    }

    fun overlaps(aStart: Long, aEnd: Long, bStart: Long, bEnd: Long): Boolean =
        aStart < bEnd && bStart < aEnd

    fun toMillis(date: LocalDate, time: LocalTime, zone: ZoneId = ZoneId.systemDefault()): Long =
        LocalDateTime.of(date, time).atZone(zone).toInstant().toEpochMilli()

    fun toDateTime(millis: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDateTime =
        LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), zone)

    /**
     * A slot is free when it is not in the past and does not overlap another booking.
     * [ignoreBookingId] lets a booking being rescheduled keep its own slot.
     */
    fun isSlotFree(
        date: LocalDate,
        time: LocalTime,
        durationMinutes: Int,
        bookings: List<Booking>,
        nowMillis: Long,
        ignoreBookingId: Long = -1L,
        zone: ZoneId = ZoneId.systemDefault()
    ): Boolean {
        val start = toMillis(date, time, zone)
        val end = start + durationMinutes * 60_000L
        if (start <= nowMillis) return false
        return bookings.none { it.id != ignoreBookingId && overlaps(start, end, it.startTime, it.endTime) }
    }

    fun isValidName(name: String): Boolean = name.trim().length >= 2

    // Accepts Irish style numbers like 087 123 4567 or +353 87 123 4567
    fun isValidPhone(phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }
        return phone.all { it.isDigit() || it == ' ' || it == '+' } && digits.length in 7..15
    }

    private val dayFormat = DateTimeFormatter.ofPattern("EEE d MMM")
    private val longDayFormat = DateTimeFormatter.ofPattern("EEEE d MMMM")
    private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

    fun formatDay(date: LocalDate): String = date.format(dayFormat)
    fun formatLongDay(date: LocalDate): String = date.format(longDayFormat)
    fun formatTime(time: LocalTime): String = time.format(timeFormat)
}
