package com.example.bugsgame.data.model

data class LeaderboardItem(
    val fullName: String,
    val score: Int,
    val difficulty: Int,
    val date: Long
)