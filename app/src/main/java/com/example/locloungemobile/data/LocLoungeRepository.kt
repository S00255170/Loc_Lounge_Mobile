package com.example.locloungemobile.data

import kotlinx.coroutines.flow.Flow

// Single place the ViewModels go through to reach Room
class LocLoungeRepository(private val db: LocLoungeDatabase) {
    private val serviceDao = db.serviceDao()
    private val bookingDao = db.bookingDao()
    private val profileDao = db.profileDao()

    // Services
    fun getServices(): Flow<List<Service>> = serviceDao.getAll()
    fun getService(id: Long): Flow<Service?> = serviceDao.getById(id)

    suspend fun seedServicesIfEmpty() {
        if (serviceDao.count() == 0) serviceDao.insertAll(SeedData.services)
    }

    // Bookings
    fun getBookings(): Flow<List<BookingWithService>> = bookingDao.getAllWithService()
    fun getBooking(id: Long): Flow<BookingWithService?> = bookingDao.getWithService(id)
    fun getBookingsForDay(dayStart: Long, dayEnd: Long): Flow<List<Booking>> =
        bookingDao.getForDay(dayStart, dayEnd)

    suspend fun getBookingOnce(id: Long): Booking? = bookingDao.getById(id)
    suspend fun addBooking(booking: Booking): Long = bookingDao.insert(booking)
    suspend fun updateBooking(booking: Booking) = bookingDao.update(booking)
    suspend fun deleteBooking(id: Long) = bookingDao.deleteById(id)

    // Profile and settings
    fun getProfile(): Flow<ClientProfile?> = profileDao.get()
    suspend fun getProfileOnce(): ClientProfile? = profileDao.getOnce()
    suspend fun saveProfile(profile: ClientProfile) = profileDao.save(profile)
}
