package com.example.bugsgame.data

import android.content.Context
import com.example.bugsgame.data.dao.PlayerDao
import com.example.bugsgame.data.dao.ScoreDao
import com.example.bugsgame.data.entity.PlayerEntity
import com.example.bugsgame.data.entity.ScoreEntity
import com.example.bugsgame.data.model.LeaderboardItem
import kotlinx.coroutines.flow.Flow

class ScoreRepository(context: Context) {
    private val db = AppDatabase.getDatabase(context)
    private val playerDao: PlayerDao = db.playerDao()
    private val scoreDao: ScoreDao = db.scoreDao()

    suspend fun savePlayer(player: PlayerEntity): Long = playerDao.insertPlayer(player)
    fun getAllPlayers(): Flow<List<PlayerEntity>> = playerDao.getAllPlayers()
    suspend fun getPlayerById(id: Long): PlayerEntity? = playerDao.getPlayerById(id)

    suspend fun updatePlayerDifficulty(playerId: Long, newDifficulty: Int) {
        playerDao.updatePlayerDifficulty(playerId, newDifficulty)
    }

    suspend fun saveScore(score: ScoreEntity) = scoreDao.insertScore(score)
    fun getLeaderboard(): Flow<List<LeaderboardItem>> = scoreDao.getLeaderboard()
}