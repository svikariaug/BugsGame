package com.example.bugsgame.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.bugsgame.data.entity.ScoreEntity
import com.example.bugsgame.data.model.LeaderboardItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ScoreDao {
    @Insert
    suspend fun insertScore(score: ScoreEntity)

    @Query("""
        SELECT players.fullName, s.score, s.difficulty, s.date 
        FROM scores s
        INNER JOIN players ON s.playerId = players.id 
        WHERE s.score = (
            SELECT MAX(score) FROM scores s2 
            WHERE s2.playerId = s.playerId AND s2.difficulty = s.difficulty
        )
        GROUP BY s.playerId, s.difficulty
        ORDER BY s.score DESC
    """)
    fun getLeaderboard(): Flow<List<LeaderboardItem>>
}