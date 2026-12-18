package com.example.locloungemobile

import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.locloungemobile.data.LocLoungeDatabase
import com.example.locloungemobile.data.LocLoungeRepository
import com.example.locloungemobile.ui.booking.BookAppointmentScreen
import com.example.locloungemobile.ui.booking.BookingViewModel
import com.example.locloungemobile.ui.theme.LocLoungeMobileTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Compose UI test for the Book Appointment form
@RunWith(AndroidJUnit4::class)
class BookingFormTest {
    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var db: LocLoungeDatabase
    private lateinit var repository: LocLoungeRepository
    private lateinit var viewModel: BookingViewModel
    private var saved = false

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), LocLoungeDatabase::class.java).build()
        repository = LocLoungeRepository(db)
        runBlocking { repository.seedServicesIfEmpty() }
        // Service 7 is Beard Trim
        viewModel = BookingViewModel(SavedStateHandle(mapOf("serviceId" to 7L)), repository)
        composeRule.setContent {
            LocLoungeMobileTheme {
                BookAppointmentScreen(viewModel, onCancel = {}, onAddPhoto = {}, onSaved = { saved = true })
            }
        }
    }

    @After
    fun tearDown() = db.close()

    @Test
    fun confirmIsDisabledUntilATimeIsPicked() {
        composeRule.onNodeWithTag("confirm_button").assertIsNotEnabled()
    }

    @Test
    fun pickingADayAndTime_savesTheBooking() {
        composeRule.waitUntil(5_000) { viewModel.uiState.value.service != null }
        // Use the second open day so no slots are in the past
        val day = viewModel.uiState.value.days[1]
        composeRule.runOnIdle { viewModel.selectDate(day) }

        composeRule.onNodeWithText("10:00").performClick()
        composeRule.onNodeWithTag("confirm_button").assertIsEnabled().performClick()

        composeRule.waitUntil(5_000) { saved }
        val bookings = runBlocking { repository.getBookings().first() }
        assertEquals(1, bookings.size)
        assertEquals("Beard Trim", bookings.first().serviceName)
        assertTrue(saved)
    }
}
