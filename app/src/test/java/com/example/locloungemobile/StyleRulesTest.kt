package com.example.locloungemobile

import com.example.locloungemobile.data.SeedData
import com.example.locloungemobile.util.StyleRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StyleRulesTest {
    private fun options(name: String) = StyleRules.optionsFor(SeedData.services.first { it.name == name })

    @Test
    fun plainRetwist_hasNoStylePage() {
        assertFalse(options("Loc Retwist").needsStylePage)
        assertFalse(options("Beard Trim").needsStylePage)
    }

    @Test
    fun retwistAndStyle_mustPickALocStyle() {
        val o = options("Loc Retwist + Style")
        assertTrue(o.locStyle)
        assertFalse(o.cutStyle)
        assertFalse(StyleRules.NO_STYLE in StyleRules.locChoices(o))
        assertFalse(StyleRules.isComplete(o, null, null, null))
        assertTrue(StyleRules.isComplete(o, "Crown barrels", null, null))
    }

    @Test
    fun combos_offerNoStyle() {
        val o = options("Wash + Retwist")
        assertEquals(StyleRules.NO_STYLE, StyleRules.locChoices(o).first())
    }

    @Test
    fun retwistAndHaircut_needsBoth() {
        val o = options("Retwist + Haircut")
        assertTrue(o.locStyle && o.cutStyle)
        assertFalse(StyleRules.isComplete(o, "Petals", null, null))
        assertTrue(StyleRules.isComplete(o, "Petals", "Taper", null))
        assertEquals("Petals + Taper", StyleRules.describe("Petals", "Taper"))
    }

    @Test
    fun custom_needsAPicture() {
        val o = options("Loc Retwist + Style")
        assertFalse(StyleRules.isComplete(o, StyleRules.CUSTOM, null, null))
        assertTrue(StyleRules.isComplete(o, StyleRules.CUSTOM, null, "/photo.jpg"))
        assertFalse(StyleRules.CUSTOM in StyleRules.cutStyles)
        assertNull(StyleRules.describe(null, null))
    }
}
