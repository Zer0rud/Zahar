package com.example.zahar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun boostCostIncreasesCorrectly() {
        val boost = Boost(id = 1, name = "Солнечная панель", incomePerSec = 10, baseCost = 500, count = 0)
        assertEquals(500, boost.currentCost)

        val upgradedBoost = boost.copy(count = 1)
        assertEquals(625, upgradedBoost.currentCost)
    }

    @Test
    fun leaderboardSortingWorks() {
        val list = listOf(
            PlayerRank(1, "Игрок 1", 100),
            PlayerRank(2, "Игрок 2", 5000)
        ).sortedByDescending { it.totalLeaves }

        assertTrue(list.first().name == "Игрок 2")
    }
}
