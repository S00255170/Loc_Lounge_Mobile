package com.example.locloungemobile.data

// The services from the LocLounge price list. Prices are "from" prices.
object SeedData {
    const val LOC_MAINTENANCE = "Loc Maintenance"
    const val LOC_CARE = "Loc Care"
    const val HAIRCUTS = "Haircuts"
    const val COMBOS = "Combos"

    val categories = listOf(LOC_MAINTENANCE, LOC_CARE, HAIRCUTS, COMBOS)

    val services = listOf(
        Service(name = "Loc Retwist", category = LOC_MAINTENANCE, priceEuro = 50, durationMinutes = 180,
            description = "Retwist of your new growth, finished with a simple style."),
        Service(name = "Interlocking", category = LOC_MAINTENANCE, priceEuro = 55, durationMinutes = 240,
            description = "New growth is interlocked for a neat, longer-lasting hold."),
        Service(name = "Starter Locs", category = LOC_MAINTENANCE, priceEuro = 60, durationMinutes = 300,
            description = "Start your loc journey with a full head of starter locs."),
        Service(name = "Loc Wash & Condition", category = LOC_CARE, priceEuro = 15, durationMinutes = 60,
            description = "A deep wash and condition to keep your locs clean and healthy."),
        Service(name = "Loc Detox", category = LOC_CARE, priceEuro = 20, durationMinutes = 90,
            description = "A detox soak that lifts build-up from inside your locs."),
        Service(name = "Haircut", category = HAIRCUTS, priceEuro = 15, durationMinutes = 45,
            description = "A cut of your choice, including fades."),
        Service(name = "Beard Trim", category = HAIRCUTS, priceEuro = 10, durationMinutes = 30,
            description = "Beard shaped and lined up."),
        Service(name = "Haircut + Beard Trim", category = HAIRCUTS, priceEuro = 20, durationMinutes = 60,
            description = "A haircut and beard trim together."),
        Service(name = "Wash + Retwist", category = COMBOS, priceEuro = 60, durationMinutes = 240,
            description = "A loc wash followed by a full retwist."),
        Service(name = "Retwist + Haircut", category = COMBOS, priceEuro = 60, durationMinutes = 225,
            description = "A retwist and a haircut in one visit."),
        Service(name = "Wash + Retwist + Haircut", category = COMBOS, priceEuro = 70, durationMinutes = 270,
            description = "The full package: wash, retwist and a haircut.")
    )
}
