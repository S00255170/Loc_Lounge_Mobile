package com.example.locloungemobile.navigation

// Route names for the NavHost. Only ids are passed between screens.
object Routes {
    const val WELCOME = "welcome"
    const val SERVICES = "services"
    const val SERVICE_DETAIL = "service/{serviceId}"
    const val STYLE = "style/{serviceId}"
    const val BOOK = "book/{serviceId}?bookingId={bookingId}"
    const val CAMERA = "camera"
    const val MY_BOOKINGS = "bookings"
    const val BOOKING_DETAIL = "booking/{bookingId}"
    const val SETTINGS = "settings"

    fun serviceDetail(serviceId: Long) = "service/$serviceId"
    fun style(serviceId: Long) = "style/$serviceId"
    fun book(serviceId: Long, bookingId: Long = -1L) = "book/$serviceId?bookingId=$bookingId"
    fun bookingDetail(bookingId: Long) = "booking/$bookingId"
}
