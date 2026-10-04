package com.example.bugsgame.view

import android.content.Context
import android.graphics.Canvas
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import androidx.core.content.ContextCompat
import com.example.bugsgame.model.Bug
import com.example.bugsgame.model.BugType
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val bugs = mutableListOf<Bug>()
    private val handler = Handler(Looper.getMainLooper())

    var score: Int = 0; private set
    var hits: Int = 0; private set
    var misses: Int = 0; private set
    val accuracy: Float
        get() = if (hits + misses == 0) 0f else hits.toFloat() / (hits + misses) * 100f

    var onScoreChanged: ((Int) -> Unit)? = null
    var onStatsChanged: ((Int, Int, Float) -> Unit)? = null
    var onGameFinished: ((Int, Int, Int, Float) -> Unit)? = null

    private var maxBugs = 10
    private var speedMultiplier = 1.0f
    private var roundDuration = 60_000L
    private var startTime = 0L
    private var isRunning = false

    fun startGame(maxBugs: Int, speed: Int, roundDurationSec: Int) {
        this.maxBugs = maxBugs
        this.speedMultiplier = speed / 5f
        this.roundDuration = roundDurationSec * 1000L

        bugs.clear()
        score = 0
        hits = 0
        misses = 0
        isRunning = true
        startTime = System.currentTimeMillis()

        onScoreChanged?.invoke(score)
        onStatsChanged?.invoke(hits, misses, accuracy)

        repeat(maxBugs) { spawnBug() }
        handler.post(gameLoop)
    }

    fun stopGame() {
        isRunning = false
        handler.removeCallbacks(gameLoop)
    }

    private val gameLoop = object : Runnable {
        override fun run() {
            if (!isRunning) return

            val elapsed = System.currentTimeMillis() - startTime
            if (elapsed >= roundDuration) {
                finishGame()
                return
            }

            updateBugs()
            invalidate()
            handler.postDelayed(this, 16)
        }
    }

    private fun finishGame() {
        isRunning = false
        handler.removeCallbacks(gameLoop)
        onGameFinished?.invoke(score, hits, misses, accuracy)
    }

    private fun spawnBug() {
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        val type = pickRandomType()

        bugs.add(
            Bug(
                id = Bug.generateId(),
                x = Random.nextFloat() * (w - type.size),
                y = Random.nextFloat() * (h - type.size),
                speedX = (Random.nextFloat() - 0.5f) * 10f * speedMultiplier * type.speedMultiplier,
                speedY = (Random.nextFloat() - 0.5f) * 10f * speedMultiplier * type.speedMultiplier,
                type = type
            )
        )
    }

    private fun pickRandomType(): BugType {
        val totalWeight = BugType.values().sumOf { it.spawnWeight }
        var r = Random.nextInt(totalWeight)
        for (type in BugType.values()) {
            r -= type.spawnWeight
            if (r < 0) return type
        }
        return BugType.NORMAL
    }

    private fun updateBugs() {
        val w = width.toFloat()
        val h = height.toFloat()
        bugs.forEach { bug ->
            bug.x += bug.speedX
            bug.y += bug.speedY
            if (bug.x <= 0 || bug.x + bug.size >= w) bug.speedX *= -1
            if (bug.y <= 0 || bug.y + bug.size >= h) bug.speedY *= -1
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        bugs.forEach { bug ->
            val drawable = ContextCompat.getDrawable(context, bug.type.drawableResId) ?: return@forEach
            drawable.setBounds(
                bug.x.toInt(),
                bug.y.toInt(),
                (bug.x + bug.size).toInt(),
                (bug.y + bug.size).toInt()
            )
            drawable.draw(canvas)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isRunning) return false
        if (event.action != MotionEvent.ACTION_DOWN) return false

        val hit = bugs.firstOrNull { bug ->
            event.x >= bug.x && event.x <= bug.x + bug.size &&
                    event.y >= bug.y && event.y <= bug.y + bug.size
        }

        if (hit != null) {
            bugs.remove(hit)
            score += hit.score
            hits++
            spawnBug()
        } else {
            score = (score - 1).coerceAtLeast(0)
            misses++
        }

        onScoreChanged?.invoke(score)
        onStatsChanged?.invoke(hits, misses, accuracy)

        invalidate()
        return true
    }
}