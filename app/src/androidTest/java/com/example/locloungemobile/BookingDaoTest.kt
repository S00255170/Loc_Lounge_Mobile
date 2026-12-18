package com.example.locloungemobile

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.locloungemobile.data.Booking
import com.example.locloungemobile.data.LocLoungeDatabase
import com.example.locloungemobile.data.LocLoungeRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Room CRUD tests on an in-memory database
@RunWith(AndroidJUnit4::class)
class BookingDaoTest {
    private lateinit var db: LocLoungeDatabase
    private lateinit var repository: LocLoungeRepository

    @Before
    fun setUp() = runTest {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LocLoungeDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LocLoungeRepository(db)
        repository.seedServicesIfEmpty()
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun seed_insertsAllElevenServicesOnce() = runTest {
        repository.seedServicesIfEmpty()
        assertEquals(12, repository.getServices().first().size)
    }

    @Test
    fun createReadUpdateDelete() = runTest {
        val id = repository.addBooking(Booking(serviceId = 1, startTime = 1_000, endTime = 2_000, notes = "first"))

        val saved = repository.getBooking(id).first()!!
        assertEquals("Loc Retwist", saved.serviceName)
        assertEquals("first", saved.notes)

        repository.updateBooking(repository.getBookingOnce(id)!!.copy(notes = "changed", startTime = 3_000, endTime = 4_000))
        assertEquals("changed", repository.getBooking(id).first()!!.notes)
        assertEquals(3_000, repository.getBooking(id).first()!!.startTime)

        repository.deleteBooking(id)
        assertNull(repository.getBooking(id).first())
    }

    @Test
    fun getForDay_onlyReturnsBookingsTouchingThatDay() = runTest {
        repository.addBooking(Booking(serviceId = 1, startTime = 100, endTime = 200))
        repository.addBooking(Booking(serviceId = 1, startTime = 500, endTime = 600))
        assertEquals(1, repository.getBookingsForDay(0, 300).first().size)
    }

    @Test
    fun tidyUp_marksFinishedAndDeletesOld() = runTest {
        val dao = db.bookingDao()
        dao.insert(Booking(serviceId = 1, startTime = 100, endTime = 200))
        dao.insert(Booking(serviceId = 1, startTime = 5_000, endTime = 6_000))

        assertEquals(1, dao.markCompleted(now = 1_000))
        assertEquals(1, dao.deleteCompletedBefore(before = 1_000))
        val left = repository.getBookings().first()
        assertEquals(1, left.size)
        assertEquals(Booking.STATUS_UPCOMING, left.first().status)
    }
}
