package com.example.locloungemobile.data

// The services from the LocLounge price list. Prices are "from" prices.
// Ids are fixed so a fresh install matches an upgraded one.
object SeedData {
    const val LOC_MAINTENANCE = "Loc Maintenance"
    const val LOC_CARE = "Loc Care"
    const val HAIRCUTS = "Haircuts"
    const val COMBOS = "Combos"

    val categories = listOf(LOC_MAINTENANCE, LOC_CARE, HAIRCUTS, COMBOS)

    val services = listOf(
        Service(id = 1, sortOrder = 10, name = "Loc Retwist", category = LOC_MAINTENANCE, priceEuro = 45, durationMinutes = 150,
            description = "Retwist of your new growth, no style."),
        Service(id = 12, sortOrder = 15, name = "Loc Retwist + Style", category = LOC_MAINTENANCE, priceEuro = 50, durationMinutes = 180,
            description = "Retwist of your new growth, finished with the style you pick next."),
        Service(id = 2, sortOrder = 20, name = "Interlocking", category = LOC_MAINTENANCE, priceEuro = 55, durationMinutes = 240,
            description = "New growth is interlocked for a neat, longer-lasting hold."),
        Service(id = 3, sortOrder = 30, name = "Starter Locs", category = LOC_MAINTENANCE, priceEuro = 60, durationMinutes = 300,
            description = "Start your loc journey with a full head of starter locs."),
        Service(id = 4, sortOrder = 40, name = "Loc Wash & Condition", category = LOC_CARE, priceEuro = 15, durationMinutes = 60,
            description = "A deep wash and condition to keep your locs clean and healthy."),
        Service(id = 5, sortOrder = 50, name = "Loc Detox", category = LOC_CARE, priceEuro = 20, durationMinutes = 90,
            description = "A detox soak that lifts build-up from inside your locs."),
        Service(id = 6, sortOrder = 60, name = "Haircut", category = HAIRCUTS, priceEuro = 15, durationMinutes = 45,
            description = "A cut of your choice, picked on the next page."),
        Service(id = 7, sortOrder = 70, name = "Beard Trim", category = HAIRCUTS, priceEuro = 10, durationMinutes = 30,
            description = "Beard shaped and lined up."),
        Service(id = 8, sortOrder = 80, name = "Haircut + Beard Trim", category = HAIRCUTS, priceEuro = 20, durationMinutes = 60,
            description = "A haircut and beard trim together."),
        Service(id = 9, sortOrder = 90, name = "Wash + Retwist", category = COMBOS, priceEuro = 60, durationMinutes = 240,
            description = "A loc wash followed by a full retwist."),
        Service(id = 10, sortOrder = 100, name = "Retwist + Haircut", category = COMBOS, priceEuro = 60, durationMinutes = 225,
            description = "A retwist and a haircut in one visit."),
        Service(id = 11, sortOrder = 110, name = "Wash + Retwist + Haircut", category = COMBOS, priceEuro = 70, durationMinutes = 270,
            description = "The full package: wash, retwist and a haircut.")
    )
}
