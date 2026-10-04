package com.example.bugsgame.model

import com.example.bugsgame.R

enum class BugType(
    val displayName: String,
    val drawableResId: Int,
    val size: Float,
    val speedMultiplier: Float,
    val score: Int,
    val spawnWeight: Int
) {
    NORMAL(
        displayName = "Обычный",
        drawableResId = R.drawable.ic_bug_normal,
        size = 120f,
        speedMultiplier = 1.0f,
        score = 1,
        spawnWeight = 70
    ),
    FAST(
        displayName = "Быстрый",
        drawableResId = R.drawable.ic_bug_fast,
        size = 90f,
        speedMultiplier = 2.0f,
        score = 2,
        spawnWeight = 25
    ),
    RARE(
        displayName = "Редкий",
        drawableResId = R.drawable.ic_bug_rare,
        size = 150f,
        speedMultiplier = 0.7f,
        score = 5,
        spawnWeight = 5
    );
}