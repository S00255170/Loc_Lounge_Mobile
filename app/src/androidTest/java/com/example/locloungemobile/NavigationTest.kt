package com.example.locloungemobile

import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.locloungemobile.navigation.LocLoungeApp
import com.example.locloungemobile.navigation.Routes
import com.example.locloungemobile.ui.theme.LocLoungeMobileTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

// Compose UI test for the forward, back and cancel paths
@RunWith(AndroidJUnit4::class)
class NavigationTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Before
    fun setUp() {
        composeRule.setContent {
            LocLoungeMobileTheme { LocLoungeApp(startDestination = Routes.SERVICES) }
        }
        // Services are seeded when the app starts
        composeRule.waitUntil(10_000) {
            composeRule.onAllNodes(hasText("Loc Retwist")).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun serviceToBookingAndCancelBack() {
        composeRule.onNodeWithText("Loc Retwist").performClick()
        composeRule.onNodeWithText("Book this").performClick()
        // Plain retwist has no styles, so the style page is skipped
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodes(hasText("Book appointment")).fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNodeWithText("Book this").assertExists()

        composeRule.onNodeWithContentDescription("Back").performClick()
        composeRule.onNodeWithText("Loc Retwist").assertExists()
    }

    @Test
    fun retwistAndStyle_needsAStyleBeforeBooking() {
        composeRule.onNodeWithText("Loc Retwist + Style").performClick()
        composeRule.onNodeWithText("Book this").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodes(hasText("Choose a style")).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Continue").assertIsNotEnabled()
        composeRule.onNodeWithText("Crown barrels").performClick()
        composeRule.onNodeWithText("Continue").assertIsEnabled().performClick()
        composeRule.onNodeWithText("Style: Crown barrels").assertExists()
    }

    @Test
    fun bottomBarOpensMyBookingsAndSettings() {
        composeRule.onNodeWithText("My Bookings").performClick()
        composeRule.onNodeWithText("My bookings").assertExists()
        composeRule.onNodeWithText("Settings").performClick()
        composeRule.onNodeWithText("Profile and settings").assertExists()
    }
}
