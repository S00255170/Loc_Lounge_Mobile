package com.example.locloungemobile

import com.example.locloungemobile.data.Booking
import com.example.locloungemobile.util.BookingUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

class BookingUtilsTest {
    private val zone = ZoneId.of("Europe/Dublin")
    private val day = LocalDate.of(2027, 1, 12) // a Tuesday
    private val longAgo = 0L

    private fun booking(id: Long, start: LocalTime, minutes: Int): Booking {
        val s = BookingUtils.toMillis(day, start, zone)
        return Booking(id = id, serviceId = 1, startTime = s, endTime = s + minutes * 60_000L)
    }

    @Test
    fun formatPrice_addsEuroSign() {
        assertEquals("€50", BookingUtils.formatPrice(50))
    }

    @Test
    fun formatDuration_handlesHoursAndMinutes() {
        assertEquals("45m", BookingUtils.formatDuration(45))
        assertEquals("3h", BookingUtils.formatDuration(180))
        assertEquals("3h 45m", BookingUtils.formatDuration(225))
    }

    @Test
    fun openDays_skipsSundays() {
        val days = BookingUtils.openDays(day, 12)
        assertEquals(12, days.size)
        assertTrue(days.none { it.dayOfWeek == DayOfWeek.SUNDAY })
    }

    @Test
    fun slotTimes_lastSlotFinishesByClosing() {
        val slots = BookingUtils.slotTimes(300) // Starter Locs, 5h
        assertEquals(LocalTime.of(9, 0), slots.first())
        assertEquals(LocalTime.of(14, 0), slots.last())
    }

    @Test
    fun overlaps_touchingBookingsDoNotClash() {
        assertTrue(BookingUtils.overlaps(0, 10, 5, 15))
        assertFalse(BookingUtils.overlaps(0, 10, 10, 20))
    }

    @Test
    fun isSlotFree_falseWhenItClashes() {
        val existing = listOf(booking(1, LocalTime.of(10, 0), 180)) // 10:00 to 13:00
        assertFalse(BookingUtils.isSlotFree(day, LocalTime.of(12, 0), 60, existing, longAgo, zone = zone))
        assertTrue(BookingUtils.isSlotFree(day, LocalTime.of(13, 0), 60, existing, longAgo, zone = zone))
    }

    @Test
    fun isSlotFree_rescheduledBookingIgnoresItself() {
        val existing = listOf(booking(1, LocalTime.of(10, 0), 180))
        assertTrue(BookingUtils.isSlotFree(day, LocalTime.of(10, 30), 180, existing, longAgo, ignoreBookingId = 1, zone = zone))
    }

    @Test
    fun isSlotFree_falseInThePast() {
        val now = BookingUtils.toMillis(day, LocalTime.of(12, 0), zone)
        assertFalse(BookingUtils.isSlotFree(day, LocalTime.of(11, 0), 30, emptyList(), now, zone = zone))
    }

    @Test
    fun validation_checksNameAndPhone() {
        assertTrue(BookingUtils.isValidName("Jordan"))
        assertFalse(BookingUtils.isValidName(" J "))
        assertTrue(BookingUtils.isValidPhone("087 123 4567"))
        assertTrue(BookingUtils.isValidPhone("+353 87 123 4567"))
        assertFalse(BookingUtils.isValidPhone("call me"))
        assertFalse(BookingUtils.isValidPhone("123"))
    }
}
