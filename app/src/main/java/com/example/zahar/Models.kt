package com.example.zahar

data class Boost(
    val id: Int,
    val name: String,
    val incomePerSec: Int,
    val baseCost: Int,
    val count: Int = 0
) {
    // Цена растёт на 25% с каждой покупкой
    val currentCost: Int
        get() = (baseCost * Math.pow(1.25, count.toDouble())).toInt()
}

data class Quest(
    val id: Int,
    val title: String,
    val description: String,
    val reward: Int,
    val isCompleted: Boolean = false
)

data class PlayerRank(
    val rank: Int,
    val name: String,
    val totalLeaves: Long,
    val isCurrentUser: Boolean = false
)
