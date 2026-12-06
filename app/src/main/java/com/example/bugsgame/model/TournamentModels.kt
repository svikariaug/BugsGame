package com.example.bugsgame.model

import com.example.bugsgame.data.entity.PlayerEntity

enum class TournamentPhase {
    IDLE,
    READY_TO_START,
    PLAYING,
    STANDINGS
}

data class TournamentParticipant(
    val player: PlayerEntity,
    val score: Int = 0,
    val hits: Int = 0,
    val misses: Int = 0,
    val hasPlayed: Boolean = false
) {
    val accuracyPercent: Float
        get() {
            val totalTaps = hits + misses
            return if (totalTaps > 0) (hits.toFloat() / totalTaps) * 100f else 0f
        }
}

data class TournamentState(
    val phase: TournamentPhase = TournamentPhase.IDLE,
    val participants: List<TournamentParticipant> = emptyList(),
    val currentPlayerIndex: Int = 0
) {
    val isActive: Boolean
        get() = phase != TournamentPhase.IDLE

    val currentParticipant: TournamentParticipant?
        get() = participants.getOrNull(currentPlayerIndex)

    val totalPlayers: Int
        get() = participants.size
}