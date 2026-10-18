package com.example.bugsgame.fragments

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bugsgame.R
import com.example.bugsgame.data.ScoreRepository
import kotlinx.coroutines.launch

class SettingsFragment : Fragment() {

    companion object {
        const val PREFS_NAME = "game_settings"
        const val KEY_SPEED = "speed"
        const val KEY_MAX_BUGS = "max_bugs"
        const val KEY_BONUS_INTERVAL = "bonus_interval"
        const val KEY_ROUND_DURATION = "round_duration"

        const val DEFAULT_SPEED = 5
        const val DEFAULT_MAX_BUGS = 10
        const val DEFAULT_BONUS_INTERVAL = 15
        const val DEFAULT_ROUND_DURATION = 60
    }

    private lateinit var sbSpeed: SeekBar
    private lateinit var tvSpeedValue: TextView
    private lateinit var sbMaxBugs: SeekBar
    private lateinit var tvMaxBugsValue: TextView
    private lateinit var sbBonusInterval: SeekBar
    private lateinit var tvBonusIntervalValue: TextView
    private lateinit var sbRoundDuration: SeekBar
    private lateinit var tvRoundDurationValue: TextView
    private lateinit var prefs: SharedPreferences

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        prefs = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        sbSpeed = view.findViewById(R.id.sbSpeed)
        tvSpeedValue = view.findViewById(R.id.tvSpeedValue)
        sbMaxBugs = view.findViewById(R.id.sbMaxBugs)
        tvMaxBugsValue = view.findViewById(R.id.tvMaxBugsValue)
        sbBonusInterval = view.findViewById(R.id.sbBonusInterval)
        tvBonusIntervalValue = view.findViewById(R.id.tvBonusIntervalValue)
        sbRoundDuration = view.findViewById(R.id.sbRoundDuration)
        tvRoundDurationValue = view.findViewById(R.id.tvRoundDurationValue)

        sbSpeed.max = 10
        sbMaxBugs.max = 50
        sbBonusInterval.max = 60
        sbRoundDuration.max = 180

        loadSettings()
        setupListeners()

        view.findViewById<Button>(R.id.btnSaveSettings).setOnClickListener {
            saveSettings()
        }

        view.findViewById<Button>(R.id.btnResetSettings).setOnClickListener {
            resetSettings()
        }
    }

    private fun setupListeners() {
        sbSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvSpeedValue.text = "Скорость игры: $progress"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbMaxBugs.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvMaxBugsValue.text = "Макс. тараканов: $progress"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbBonusInterval.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvBonusIntervalValue.text = "Интервал бонусов: $progress сек"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbRoundDuration.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvRoundDurationValue.text = "Длительность раунда: $progress сек"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }

    private fun saveSettings() {
        val currentPlayerId = prefs.getLong("current_player_id", -1L)

        prefs.edit()
            .putInt(KEY_MAX_BUGS, sbMaxBugs.progress)
            .putInt(KEY_BONUS_INTERVAL, sbBonusInterval.progress)
            .putInt(KEY_ROUND_DURATION, sbRoundDuration.progress)
            .apply()

        if (currentPlayerId != -1L) {
            val repository = ScoreRepository(requireContext())
            viewLifecycleOwner.lifecycleScope.launch {
                repository.updatePlayerDifficulty(currentPlayerId, sbSpeed.progress)
                prefs.edit().putInt(KEY_SPEED, sbSpeed.progress).apply()
                Toast.makeText(requireContext(), "Сложность игрока обновлена!", Toast.LENGTH_SHORT).show()
            }
        } else {
            prefs.edit().putInt(KEY_SPEED, sbSpeed.progress).apply()
            Toast.makeText(requireContext(), "Настройки сохранены (без игрока)", Toast.LENGTH_SHORT).show()
        }
    }

    private fun resetSettings() {
        prefs.edit()
            .putInt(KEY_SPEED, DEFAULT_SPEED)
            .putInt(KEY_MAX_BUGS, DEFAULT_MAX_BUGS)
            .putInt(KEY_BONUS_INTERVAL, DEFAULT_BONUS_INTERVAL)
            .putInt(KEY_ROUND_DURATION, DEFAULT_ROUND_DURATION)
            .apply()

        sbSpeed.progress = DEFAULT_SPEED
        sbMaxBugs.progress = DEFAULT_MAX_BUGS
        sbBonusInterval.progress = DEFAULT_BONUS_INTERVAL
        sbRoundDuration.progress = DEFAULT_ROUND_DURATION

        tvSpeedValue.text = "Скорость игры: $DEFAULT_SPEED"
        tvMaxBugsValue.text = "Макс. тараканов: $DEFAULT_MAX_BUGS"
        tvBonusIntervalValue.text = "Интервал бонусов: $DEFAULT_BONUS_INTERVAL сек"
        tvRoundDurationValue.text = "Длительность раунда: $DEFAULT_ROUND_DURATION сек"

        Toast.makeText(requireContext(), "Настройки сброшены!", Toast.LENGTH_SHORT).show()
    }

    private fun loadSettings() {
        val speed = prefs.getInt(KEY_SPEED, DEFAULT_SPEED)
        sbSpeed.progress = speed
        tvSpeedValue.text = "Скорость игры: $speed"

        val maxBugs = prefs.getInt(KEY_MAX_BUGS, DEFAULT_MAX_BUGS)
        sbMaxBugs.progress = maxBugs
        tvMaxBugsValue.text = "Макс. тараканов: $maxBugs"

        val bonusInterval = prefs.getInt(KEY_BONUS_INTERVAL, DEFAULT_BONUS_INTERVAL)
        sbBonusInterval.progress = bonusInterval
        tvBonusIntervalValue.text = "Интервал бонусов: $bonusInterval сек"

        val roundDuration = prefs.getInt(KEY_ROUND_DURATION, DEFAULT_ROUND_DURATION)
        sbRoundDuration.progress = roundDuration
        tvRoundDurationValue.text = "Длительность раунда: $roundDuration сек"
    }

    fun getSpeed(): Int = prefs.getInt(KEY_SPEED, DEFAULT_SPEED)
    fun getMaxBugs(): Int = prefs.getInt(KEY_MAX_BUGS, DEFAULT_MAX_BUGS)
    fun getBonusInterval(): Int = prefs.getInt(KEY_BONUS_INTERVAL, DEFAULT_BONUS_INTERVAL)
    fun getRoundDuration(): Int = prefs.getInt(KEY_ROUND_DURATION, DEFAULT_ROUND_DURATION)
}