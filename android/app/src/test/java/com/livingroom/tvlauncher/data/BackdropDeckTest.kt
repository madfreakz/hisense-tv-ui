package com.livingroom.tvlauncher.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class BackdropDeckTest {

    private val sfPool = (1..10).map { i ->
        val id = "sf-%02d".format(i)
        BackdropAsset(id = id, pool = BackdropPool.SF, assetPath = "backdrops/sf/$id.webp")
    }

    private val skiPool = (1..10).map { i ->
        val id = "ski-%02d".format(i)
        BackdropAsset(id = id, pool = BackdropPool.SKI, assetPath = "backdrops/ski/$id.webp")
    }

    @Test
    fun winterMonthsMatchNovThroughApril() {
        listOf(11, 12, 1, 2, 3, 4).forEach { m ->
            assertTrue("Month $m should be winter", SeasonalBackdropDeck.isWinterMonth(m))
        }
        listOf(5, 6, 7, 8, 9, 10).forEach { m ->
            assertFalse("Month $m should not be winter", SeasonalBackdropDeck.isWinterMonth(m))
        }
    }

    @Test
    fun winterShufflesAll20WithoutBackToBackRepeats() {
        val deck = SeasonalBackdropDeck(sfPool, skiPool, Random(42))
        val firstCycle = (1..20).map { deck.next(SeasonMode.WINTER)!!.id }
        assertEquals(20, firstCycle.toSet().size)

        val nextAfterBoundary = deck.next(SeasonMode.WINTER)!!.id
        assertNotEquals(firstCycle.last(), nextAfterBoundary)
    }

    @Test
    fun nonWinterRestrictsTo10SfScenesOnly() {
        val deck = SeasonalBackdropDeck(sfPool, skiPool, Random(7))
        val drawn = (1..10).map { deck.next(SeasonMode.NON_WINTER)!! }
        assertEquals(10, drawn.map { it.id }.toSet().size)
        assertTrue(drawn.all { it.pool == BackdropPool.SF })
    }
}
