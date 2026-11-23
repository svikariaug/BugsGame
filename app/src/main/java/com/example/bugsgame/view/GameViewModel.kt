package com.example.bugsgame

import androidx.lifecycle.ViewModel
import com.example.bugsgame.model.Bug
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel : ViewModel() {
    private val _score = MutableStateFlow(0)
    val score: StateFlow<Int> = _score.asStateFlow()

    private val _hits = MutableStateFlow(0)
    val hits: StateFlow<Int> = _hits.asStateFlow()

    private val _misses = MutableStateFlow(0)
    val misses: StateFlow<Int> = _misses.asStateFlow()

    private val _accuracy = MutableStateFlow(0f)
    val accuracy: StateFlow<Float> = _accuracy.asStateFlow()

    private val _goldRate = MutableStateFlow(0.0)
    val goldRate: StateFlow<Double> = _goldRate.asStateFlow()

    var isGameRunning = false
    var startTime = 0L
    var roundDuration = 60000L
    val bugs = mutableListOf<Bug>()

    var bonusX = 0f
    var bonusY = 0f
    var bonusActive = false
    var lastBonusTime = 0L
    var bonusIntervalMs = 15_000L

    var lastGoldSpawnTime = 0L
    val goldSpawnIntervalMs = 20_000L

    var isTiltModeActive = false
    var tiltModeEndTime = 0L
    var lastSpawnTime = 0L

    fun setGoldRate(rate: Double) {
        _goldRate.value = rate
    }

    fun addScore(points: Int) {
        _score.value += points
    }

    fun deductScore(points: Int) {
        _score.value = (_score.value - points).coerceAtLeast(0)
    }

    fun addHit() {
        _hits.value += 1
        updateAccuracy()
    }

    fun addMiss() {
        _misses.value += 1
        updateAccuracy()
    }

    fun resetGame() {
        _score.value = 0
        _hits.value = 0
        _misses.value = 0
        _accuracy.value = 0f
        bugs.clear()
        isGameRunning = false
        bonusActive = false
        isTiltModeActive = false
        tiltModeEndTime = 0L
    }

    private fun updateAccuracy() {
        val total = _hits.value + _misses.value
        _accuracy.value = if (total == 0) 0f else _hits.value.toFloat() / total * 100f
    }
}