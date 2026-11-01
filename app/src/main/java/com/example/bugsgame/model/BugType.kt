package com.example.bugsgame.model

import com.example.bugsgame.R

enum class BugType(
    val displayName: String,
    val drawableResId: Int,
    val size: Float,
    val baseSpeed: Float,
    val score: Int,
    val spawnWeight: Int
) {
    NORMAL(
        displayName = "Обычный",
        drawableResId = R.drawable.ic_bug_normal,
        size = 120f,
        baseSpeed = 5f,
        score = 1,
        spawnWeight = 70
    ),
    FAST(
        displayName = "Быстрый",
        drawableResId = R.drawable.ic_bug_fast,
        size = 90f,
        baseSpeed = 10f,
        score = 2,
        spawnWeight = 25
    ),
    RARE(
        displayName = "Редкий",
        drawableResId = R.drawable.ic_bug_rare,
        size = 150f,
        baseSpeed = 3f,
        score = 5,
        spawnWeight = 5
    ),
    GOLD(
        displayName = "Золотой",
        drawableResId = R.drawable.ic_bug_gold,
        size = 130f,
        baseSpeed = 3f,
        score = 0,
        spawnWeight = 0
    );
}