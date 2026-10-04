package com.example.bugsgame.model

import android.graphics.RectF

data class Bug(
    val id: Long,
    var x: Float,
    var y: Float,
    var speedX: Float,
    var speedY: Float,
    val type: BugType,
    var isAlive: Boolean = true
) {
    val size: Float get() = type.size
    val score: Int get() = type.score

    val rect: RectF
        get() = RectF(x, y, x + size, y + size)

    companion object {
        private var nextId = 0L
        fun generateId(): Long = nextId++
    }
}