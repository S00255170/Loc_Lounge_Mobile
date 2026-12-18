package com.example.locloungemobile.util

import com.example.locloungemobile.data.SeedData
import com.example.locloungemobile.data.Service

/** Which style choices a service needs on the style page. */
data class StyleOptions(
    val locStyle: Boolean,
    val locNoStyleAllowed: Boolean,
    val cutStyle: Boolean
) {
    val needsStylePage: Boolean get() = locStyle || cutStyle
}

object StyleRules {
    const val NO_STYLE = "No style"
    const val CUSTOM = "Custom"

    val locStyles = listOf(
        "Two-strand twists", "Off-White twists", "Flat twists", "Crown barrels",
        "Straight back barrels", "Petals", "Loc bun", CUSTOM
    )

    val cutStyles = listOf(
        "Skin fade", "Low fade", "Mid fade", "High fade", "Taper", "Buzz cut", "Scissor cut"
    )

    // Plain Loc Retwist has no style; Retwist + Style must pick one;
    // combos with a retwist may pick one or go with no style
    fun optionsFor(service: Service): StyleOptions {
        val name = service.name
        val isCombo = service.category == SeedData.COMBOS
        val locStyle = name == "Loc Retwist + Style" || (isCombo && name.contains("Retwist"))
        val cutStyle = name.contains("Haircut")
        return StyleOptions(locStyle = locStyle, locNoStyleAllowed = isCombo, cutStyle = cutStyle)
    }

    fun locChoices(options: StyleOptions): List<String> =
        if (options.locNoStyleAllowed) listOf(NO_STYLE) + locStyles else locStyles

    /** Text saved on the booking, e.g. "Crown barrels + Skin fade". */
    fun describe(locStyle: String?, cutStyle: String?): String? =
        listOfNotNull(locStyle, cutStyle).joinToString(" + ").ifEmpty { null }

    fun isComplete(options: StyleOptions, locStyle: String?, cutStyle: String?, photoPath: String?): Boolean {
        if (options.locStyle && locStyle == null) return false
        if (options.cutStyle && cutStyle == null) return false
        val custom = locStyle == CUSTOM || cutStyle == CUSTOM
        return !custom || photoPath != null
    }
}
