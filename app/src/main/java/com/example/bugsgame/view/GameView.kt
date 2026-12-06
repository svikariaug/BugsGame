package com.example.bugsgame.view

import android.content.Context
import android.graphics.Canvas
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.Surface
import android.view.View
import android.view.WindowManager
import androidx.core.content.ContextCompat
import com.example.bugsgame.GameViewModel
import com.example.bugsgame.R
import com.example.bugsgame.model.Bug
import com.example.bugsgame.model.BugType
import com.example.bugsgame.utils.HapticManager
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs), SensorEventListener, KoinComponent {

    var viewModel: GameViewModel? = null

    private val hapticManager: HapticManager by inject()

    private val bugs: MutableList<Bug>
        get() = viewModel?.bugs ?: mutableListOf()

    private val handler = Handler(Looper.getMainLooper())

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private var tiltX = 0f
    private var tiltY = 0f

    private lateinit var soundPool: SoundPool
    private var soundId = 0

    var onGameFinished: ((Int, Int, Int, Float) -> Unit)? = null
    var onTimeChanged: ((Int) -> Unit)? = null

    private var maxBugs = 10
    private var speedMultiplier = 1.0f
    private var spawnIntervalMs = 1000L
    private var lastTimerUpdateSecond = -1L

    init {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(1)
            .setAudioAttributes(audioAttributes)
            .build()

        soundId = soundPool.load(context, R.raw.bug_scream, 1)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val rotation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.display?.rotation ?: Surface.ROTATION_0
            } else {
                @Suppress("DEPRECATION")
                (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay.rotation
            }

            val x = event.values[0]
            val y = event.values[1]

            when (rotation) {
                Surface.ROTATION_0 -> {
                    tiltX = -x
                    tiltY = y
                }
                Surface.ROTATION_90 -> {
                    tiltX = y
                    tiltY = x
                }
                Surface.ROTATION_180 -> {
                    tiltX = x
                    tiltY = -y
                }
                Surface.ROTATION_270 -> {
                    tiltX = -y
                    tiltY = -x
                }
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun startGame(maxBugs: Int, speed: Int, roundDurationSec: Int, bonusIntervalSec: Int) {
        this.maxBugs = maxBugs
        this.speedMultiplier = speed / 5f
        this.spawnIntervalMs = (700f / speedMultiplier).coerceAtLeast(200f).toLong()

        viewModel?.resetGame()

        viewModel?.apply {
            isGameRunning = true
            startTime = System.currentTimeMillis()
            roundDuration = roundDurationSec * 1000L
            bonusIntervalMs = bonusIntervalSec * 1000L
            lastSpawnTime = startTime
            lastBonusTime = startTime
            lastGoldSpawnTime = startTime
            bonusActive = false
            isTiltModeActive = false
            tiltModeEndTime = 0L
        }

        onTimeChanged?.invoke(roundDurationSec)
        lastTimerUpdateSecond = roundDurationSec.toLong()

        spawnBug()
        handler.post(gameLoop)
    }

    fun resumeGame() {
        if (viewModel?.isGameRunning == true) {
            handler.post(gameLoop)
        }
    }

    fun pauseGame() {
        handler.removeCallbacks(gameLoop)
    }

    private val gameLoop = object : Runnable {
        override fun run() {
            val vm = viewModel ?: return
            if (!vm.isGameRunning) return

            val now = System.currentTimeMillis()
            val elapsed = now - vm.startTime
            val remainingMs = vm.roundDuration - elapsed

            if (remainingMs <= 0) {
                onTimeChanged?.invoke(0)
                finishGame()
                return
            }

            if (vm.isTiltModeActive && now >= vm.tiltModeEndTime) {
                vm.isTiltModeActive = false
            }

            val remainingSec = (remainingMs / 1000).toInt()
            if (remainingSec.toLong() != lastTimerUpdateSecond) {
                lastTimerUpdateSecond = remainingSec.toLong()
                onTimeChanged?.invoke(remainingSec)
            }

            if (!vm.bonusActive && now - vm.lastBonusTime >= vm.bonusIntervalMs) {
                spawnBonus()
                vm.lastBonusTime = now
            }

            if (now - vm.lastGoldSpawnTime >= vm.goldSpawnIntervalMs) {
                spawnGoldBug()
                vm.lastGoldSpawnTime = now
            }

            if (bugs.size < maxBugs && now - vm.lastSpawnTime >= spawnIntervalMs) {
                spawnBug()
                vm.lastSpawnTime = now
            }

            updateBugs()
            invalidate()
            handler.postDelayed(this, 16)
        }
    }

    private fun finishGame() {
        viewModel?.isGameRunning = false
        handler.removeCallbacks(gameLoop)

        val finalScore = viewModel?.score?.value ?: 0
        val finalHits = viewModel?.hits?.value ?: 0
        val finalMisses = viewModel?.misses?.value ?: 0
        val finalAccuracy = viewModel?.accuracy?.value ?: 0f

        onGameFinished?.invoke(finalScore, finalHits, finalMisses, finalAccuracy)
    }

    private fun spawnBonus() {
        viewModel?.apply {
            bonusX = Random.nextFloat() * (width - 100f)
            bonusY = Random.nextFloat() * (height - 100f)
            bonusActive = true
        }
    }

    private fun spawnBug() {
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        val type = pickRandomType()

        val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
        val speed = type.baseSpeed * speedMultiplier

        bugs.add(
            Bug(
                id = Bug.generateId(),
                x = Random.nextFloat() * (w - type.size),
                y = Random.nextFloat() * (h - type.size),
                speedX = Math.cos(angle.toDouble()).toFloat() * speed,
                speedY = Math.sin(angle.toDouble()).toFloat() * speed,
                type = type
            )
        )
    }

    private fun spawnGoldBug() {
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        val angle = Random.nextFloat() * 2f * Math.PI.toFloat()
        val speed = BugType.GOLD.baseSpeed * speedMultiplier

        bugs.add(
            Bug(
                id = Bug.generateId(),
                x = Random.nextFloat() * (w - BugType.GOLD.size),
                y = Random.nextFloat() * (h - BugType.GOLD.size),
                speedX = Math.cos(angle.toDouble()).toFloat() * speed,
                speedY = Math.sin(angle.toDouble()).toFloat() * speed,
                type = BugType.GOLD
            )
        )
    }

    private fun pickRandomType(): BugType {
        val totalWeight = BugType.entries.sumOf { it.spawnWeight }
        var r = Random.nextInt(totalWeight)
        for (type in BugType.entries) {
            r -= type.spawnWeight
            if (r < 0) return type
        }
        return BugType.NORMAL
    }

    private fun updateBugs() {
        val vm = viewModel ?: return
        val w = width.toFloat()
        val h = height.toFloat()

        bugs.forEach { bug ->
            if (vm.isTiltModeActive) {
                bug.x += tiltX * 1.5f
                bug.y += tiltY * 0.8f
            } else {
                bug.x += bug.speedX
                bug.y += bug.speedY
                if (bug.x <= 0 || bug.x + bug.size >= w) bug.speedX *= -1
                if (bug.y <= 0 || bug.y + bug.size >= h) bug.speedY *= -1
            }
            bug.x = bug.x.coerceIn(0f, w - bug.size)
            bug.y = bug.y.coerceIn(0f, h - bug.size)
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val vm = viewModel ?: return

        bugs.forEach { bug ->
            val drawable = ContextCompat.getDrawable(context, bug.type.drawableResId) ?: return@forEach
            drawable.setBounds(
                bug.x.toInt(), bug.y.toInt(),
                (bug.x + bug.size).toInt(), (bug.y + bug.size).toInt()
            )
            drawable.draw(canvas)
        }

        if (vm.bonusActive) {
            val bonusDrawable = ContextCompat.getDrawable(context, R.drawable.ic_bonus)
            bonusDrawable?.setBounds(
                vm.bonusX.toInt(), vm.bonusY.toInt(),
                (vm.bonusX + 100).toInt(), (vm.bonusY + 100).toInt()
            )
            bonusDrawable?.draw(canvas)
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        val vm = viewModel ?: return false
        if (!vm.isGameRunning) return false

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN,
            MotionEvent.ACTION_POINTER_DOWN -> {
                val pointerIndex = event.actionIndex
                val touchX = event.getX(pointerIndex)
                val touchY = event.getY(pointerIndex)

                handlePointerTouch(vm, touchX, touchY)
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun handlePointerTouch(vm: GameViewModel, touchX: Float, touchY: Float) {
        if (vm.bonusActive &&
            touchX >= vm.bonusX && touchX <= vm.bonusX + 100 &&
            touchY >= vm.bonusY && touchY <= vm.bonusY + 100
        ) {
            vm.bonusActive = false
            vm.isTiltModeActive = true
            vm.tiltModeEndTime = System.currentTimeMillis() + 7000L
            soundPool.play(soundId, 1f, 1f, 1, 0, 1f)
            hapticManager.vibrateBonus()
            return
        }

        val hit = bugs.lastOrNull { bug ->
            touchX >= bug.x && touchX <= bug.x + bug.size &&
                    touchY >= bug.y && touchY <= bug.y + bug.size
        }

        if (hit != null) {
            bugs.remove(hit)
            vm.addHit()
            hapticManager.vibrateHit()

            if (hit.type == BugType.GOLD) {
                val currentGoldRate = vm.goldRate.value
                val bonusScore = (currentGoldRate * 0.001).toInt().coerceAtLeast(1)
                vm.addScore(bonusScore)
            } else {
                vm.addScore(hit.score)
            }
        } else {
            vm.addMiss()
            vm.deductScore(1)
            hapticManager.vibrateMiss()
        }
    }

    fun destroy() {
        soundPool.release()
        handler.removeCallbacks(gameLoop)
    }
}