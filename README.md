LocLounge

Emmanuel Nwapa (S00255170)
Mobile Applications assignment, ATU

Prototype: https://design.penpot.app/?screen=viewer&file-id=250bbed6-231d-8173-8009-1e2858d61296&page-id=250bbed6-231d-8173-8009-1e2858d61297&section=interactions&index=0&share-id=8ab3bc47-8ae5-4a53-ba7a-9f8abaa13361

This is a booking app for my own loc and barber business, Manny's Loc Lounge in Sligo. At the moment clients book with me over messages, so I wanted something where they can see my services and prices, pick a style, book a free time and send me a photo of their hair before they come in.

What it does

The first time you open it, it asks for your name and phone number. Then you get the services list. There are 12 services across Loc Maintenance, Loc Care, Haircuts and Combos, each with a price and how long it takes.

Some services open a style page before booking (Loc Retwist + Style, the retwist combos and anything with a haircut). For locs there's two-strand twists, Off-White twists, flat twists, crown barrels, straight back barrels, petals, a loc bun, or custom where you upload a picture. For haircuts there's a skin, low, mid or high fade, a taper, a buzz cut or a scissor cut. Combos have a no style option too.

After that you pick a day and time. I'm open 09:00 to 19:00, closed Sundays, and it only shows times that don't clash with other bookings. You can add notes and a photo of your hair with the camera. The camera won't take the photo unless the room is bright enough (light sensor, 50 lux or more) and the phone is held upright (accelerometer), because I kept getting dark or sideways photos.

My Bookings has your upcoming and past bookings, and you can open one to reschedule or cancel it. In Settings you can change your details, pick light, dark or system theme, turn the daily tidy-up on or off and choose how long past bookings are kept.

There are 9 screens: Welcome, Services, Service Detail, Choose a style, Book Appointment, Camera, My Bookings, Booking Detail and Settings. They all work in portrait and landscape, and in light and dark mode. Portrait has a bottom bar and landscape switches to a side rail.

How I built it

It's Kotlin and Jetpack Compose with Material 3, with a black and gold theme to match my brand.

I used Navigation Compose with one NavHost and only pass ids between screens. Each screen has its own ViewModel with StateFlow, and the booking form keeps its values in SavedStateHandle so nothing gets lost when you rotate the phone.

Data is stored in Room. There are three tables (services, bookings and client_profile) with DAOs and a repository. You can create, view, update and delete bookings from the app: book, view, reschedule and cancel.

TidyUpWorker is a WorkManager job that runs once a day when the battery isn't low. It moves finished bookings to Past and deletes old ones, and retries up to 3 times if it fails.

The camera uses CameraX and asks for permission the first time. The light sensor and accelerometer use the Android Sensor Framework.

The code is in app/src/main/java/com/example/locloungemobile:

- data - Room entities, DAOs, database, repository and seed data
- navigation - NavHost and routes
- ui - one folder per screen with its ViewModel
- util - booking and style rules
- worker - TidyUpWorker

Tests

Unit tests: ./gradlew testDebugUnitTest

Instrumented and UI tests (phone or emulator connected): ./gradlew connectedDebugAndroidTest

There are 17 unit tests. BookingUtilsTest covers prices, durations, Sundays being closed, the last slot finishing before closing, clashes, rescheduling, past times and name and phone validation. SensorRulesTest checks the upright and light rules for the camera, and StyleRulesTest checks which services need a style and that custom needs a picture.

There are 9 instrumented and UI tests. BookingDaoTest covers the seed data, create, read, update and delete, bookings for a day and the tidy-up queries. BookingFormTest checks Confirm stays off until you pick a time and that a booking gets saved. NavigationTest goes from a service to booking and back, checks Retwist + Style needs a style first, and checks the bottom bar.

All 26 pass on my Samsung Galaxy S9 (Android 9).
