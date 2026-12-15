package com.example.zahar

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val db = EcoDatabaseHelper(application)
    private val api = EcoApiService.create()

    // Состояния игры
    var playerName by mutableStateOf(db.getPlayerName())
    var leaves by mutableLongStateOf(db.getLeaves())
    var totalTapped by mutableLongStateOf(db.getTotalTapped())
    var dailyClaimed by mutableStateOf(db.isDailyClaimed())
    var ecoWeatherInfo by mutableStateOf("Загрузка эко-данных...")

    // Поиск и фильтрация (требование на "4")
    var searchQuery by mutableStateOf("")
    var onlyAffordable by mutableStateOf(false)

    // Список бустов (как на вашем скетче + дополнительные)
    var boosts by mutableStateOf(
        listOf(
            Boost(1, "Солнечная панель", 10, 500, db.getBoostCount(1)),
            Boost(2, "Эко-дрон", 50, 2500, db.getBoostCount(2)),
            Boost(3, "Ветряная мельница", 150, 10000, db.getBoostCount(3)),
            Boost(4, "Очистной завод", 500, 35000, db.getBoostCount(4))
        )
    )

    // Список заданий (точно по вашему рисунку)
    var quests by mutableStateOf(
        listOf(
            Quest(1, "Подписаться на ТГ", "Вступи в наше эко-сообщество", 1000, db.isQuestCompleted(1)),
            Quest(2, "Привести друга", "Поделись игрой с товарищем", 2500, db.isQuestCompleted(2)),
            Quest(3, "Добрать 3 планеты", "Собери 5000 листьев всего", 5000, db.isQuestCompleted(3))
        )
    )

    // Расчёт пассивного дохода в секунду
    val incomePerSec: Int
        get() = boosts.sumOf { it.incomePerSec * it.count }

    // Уровень и процент восстановления планеты
    val ecoLevel: Int
        get() = (totalTapped / 1000).toInt() + 1

    val restorationPercent: Int
        get() = ((totalTapped % 1000) / 10).toInt().coerceIn(0, 100)

    // Отфильтрованный список бустов для экрана Магазина
    val filteredBoosts: List<Boost>
        get() = boosts.filter { boost ->
            val matchesText = boost.name.contains(searchQuery, ignoreCase = true)
            val matchesCost = if (onlyAffordable) leaves >= boost.currentCost else true
            matchesText && matchesCost
        }

    init {
        // Пассивный доход каждую секунду
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                if (incomePerSec > 0) {
                    leaves += incomePerSec
                    totalTapped += incomePerSec
                    saveToDb()
                }
            }
        }
        // Загрузка данных из внешнего API
        loadWeather()
    }

    private fun loadWeather() {
        viewModelScope.launch {
            try {
                val res = api.getEcoWeather()
                ecoWeatherInfo = "Эко-мониторинг: ${res.current_weather.temperature}°C, ветер ${res.current_weather.windspeed} км/ч"
            } catch (e: Exception) {
                ecoWeatherInfo = "Эко-мониторинг: воздух чистый (офлайн)"
            }
        }
    }

    fun registerPlayer(name: String) {
        val cleanName = name.trim()
        if (cleanName.isNotEmpty()) {
            playerName = cleanName
            db.savePlayerName(cleanName)
        }
    }

    fun onPlanetTap() {
        leaves += 1
        totalTapped += 1
        saveToDb()
    }

    fun buyBoost(boost: Boost): Boolean {
        if (leaves >= boost.currentCost) {
            leaves -= boost.currentCost
            boosts = boosts.map {
                if (it.id == boost.id) {
                    val updated = it.copy(count = it.count + 1)
                    db.saveBoostCount(updated.id, updated.count)
                    updated
                } else it
            }
            saveToDb()
            return true
        }
        return false
    }

    fun completeQuest(quest: Quest) {
        if (!quest.isCompleted) {
            leaves += quest.reward
            totalTapped += quest.reward
            quests = quests.map {
                if (it.id == quest.id) {
                    db.saveQuestCompleted(it.id)
                    it.copy(isCompleted = true)
                } else it
            }
            saveToDb()
        }
    }

    fun claimDailyReward(): Boolean {
        if (!dailyClaimed) {
            dailyClaimed = true
            leaves += 1500
            totalTapped += 1500
            saveToDb()
            return true
        }
        return false
    }

    fun getLeaderboard(): List<PlayerRank> {
        val basePlayers = mutableListOf(
            PlayerRank(1, "Грета_Эко", 250000),
            PlayerRank(2, "Зелёный_Лист", 120000),
            PlayerRank(3, "Спасатель_Леса", 50000),
            PlayerRank(4, playerName.ifEmpty { "Эко-активист" }, totalTapped, isCurrentUser = true),
            PlayerRank(5, "Новичок_2026", 500)
        )
        return basePlayers.sortedByDescending { it.totalLeaves }
            .mapIndexed { index, player -> player.copy(rank = index + 1) }
    }

    private fun saveToDb() {
        db.saveProgress(leaves, totalTapped, dailyClaimed)
    }
}

