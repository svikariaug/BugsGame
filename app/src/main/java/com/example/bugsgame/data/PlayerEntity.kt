package com.example.bugsgame.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val fullName: String,
    val gender: String,
    val course: String,
    val birthDate: String,
    val zodiac: String,

    val difficulty: Int
)