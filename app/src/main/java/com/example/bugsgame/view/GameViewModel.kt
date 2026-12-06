package com.example.bugsgame

import androidx.lifecycle.ViewModel
import com.example.bugsgame.data.entity.PlayerEntity
import com.example.bugsgame.model.Bug
import com.example.bugsgame.model.TournamentParticipant
import com.example.bugsgame.model.TournamentPhase
import com.example.bugsgame.model.TournamentState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

    private val _tournamentState = MutableStateFlow(TournamentState())
    val tournamentState: StateFlow<TournamentState> = _tournamentState.asStateFlow()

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

    fun startTournament(selectedPlayers: List<PlayerEntity>) {
        require(selectedPlayers.size >= 3) {
            "Для запуска локального турнира требуется минимум 3 игрока"
        }

        resetGame()

        val initialParticipants = selectedPlayers.map { player ->
            TournamentParticipant(player = player)
        }

        _tournamentState.value = TournamentState(
            phase = TournamentPhase.READY_TO_START,
            participants = initialParticipants,
            currentPlayerIndex = 0
        )
    }

    fun beginCurrentPlayerRound() {
        val current = _tournamentState.value
        if (current.phase != TournamentPhase.READY_TO_START) return

        resetGame()
        _tournamentState.update { it.copy(phase = TournamentPhase.PLAYING) }
    }

    fun finishTournamentRound() {
        val current = _tournamentState.value
        if (!current.isActive) return

        val index = current.currentPlayerIndex
        val activeParticipant = current.participants.getOrNull(index) ?: return

        val updatedParticipant = activeParticipant.copy(
            score = _score.value,
            hits = _hits.value,
            misses = _misses.value,
            hasPlayed = true
        )

        val updatedList = current.participants.toMutableList().apply {
            this[index] = updatedParticipant
        }

        val nextIndex = index + 1
        if (nextIndex < updatedList.size) {
            _tournamentState.value = current.copy(
                phase = TournamentPhase.READY_TO_START,
                participants = updatedList,
                currentPlayerIndex = nextIndex
            )
        } else {
            _tournamentState.value = current.copy(
                phase = TournamentPhase.STANDINGS,
                participants = updatedList
            )
        }
    }

    fun getSortedStandings(): List<TournamentParticipant> {
        return _tournamentState.value.participants.sortedWith(
            compareByDescending<TournamentParticipant> { it.score }
                .thenByDescending { it.accuracyPercent }
                .thenByDescending { it.hits }
        )
    }

    fun restartTournamentWithSamePlayers() {
        val currentPlayers = _tournamentState.value.participants.map { it.player }
        if (currentPlayers.size >= 3) {
            startTournament(currentPlayers)
        }
    }

    fun exitTournament() {
        resetGame()
        _tournamentState.value = TournamentState(phase = TournamentPhase.IDLE)
    }
}