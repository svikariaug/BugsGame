package com.example.bugsgame.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bugsgame.MainActivity
import com.example.bugsgame.R
import com.example.bugsgame.data.GoldRepository
import com.example.bugsgame.data.ScoreRepository
import com.example.bugsgame.dialogs.PlayerSelectionDialog
import com.example.bugsgame.view.GameView
import kotlinx.coroutines.launch

class GameFragment : Fragment() {

    private lateinit var gameView: GameView
    private lateinit var tvScore: TextView
    private lateinit var tvAccuracy: TextView
    private lateinit var tvCurrentPlayer: TextView
    private lateinit var tvTimer: TextView
    private lateinit var tvGoldRate: TextView
    private lateinit var btnSelectPlayer: Button

    private lateinit var repository: ScoreRepository
    private lateinit var goldRepository: GoldRepository

    private var currentGameDifficulty = 5

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_game, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        repository = ScoreRepository(requireContext())
        goldRepository = GoldRepository()

        gameView = view.findViewById(R.id.gameView)
        tvScore = view.findViewById(R.id.tvScore)
        tvAccuracy = view.findViewById(R.id.tvAccuracy)
        tvCurrentPlayer = view.findViewById(R.id.tvCurrentPlayer)
        tvTimer = view.findViewById(R.id.tvTimer)
        tvGoldRate = view.findViewById(R.id.tvGoldRate)
        btnSelectPlayer = view.findViewById(R.id.btnSelectPlayer)

        updateCurrentPlayerName()

        btnSelectPlayer.setOnClickListener {
            PlayerSelectionDialog().show(parentFragmentManager, "player_select")
        }

        gameView.onScoreChanged = { score ->
            tvScore.text = "Очки: $score"
        }

        gameView.onStatsChanged = { _, _, accuracy ->
            tvAccuracy.text = "Точность: ${"%.1f".format(accuracy)}%"
        }

        gameView.onTimeChanged = { seconds ->
            val minutes = seconds / 60
            val secs = seconds % 60
            tvTimer.text = String.format("%02d:%02d", minutes, secs)
        }

        gameView.onGameFinished = { score, hits, misses, accuracy ->
            setSwipeEnabled(true)
            btnSelectPlayer.isEnabled = true

            val prefs = requireContext().getSharedPreferences(
                SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE
            )
            val currentPlayerId = prefs.getLong("current_player_id", -1L)

            parentFragmentManager.beginTransaction()
                .replace(
                    android.R.id.content,
                    GameResultFragment.newInstance(
                        playerId = currentPlayerId,
                        score = score,
                        hits = hits,
                        misses = misses,
                        accuracy = accuracy,
                        difficulty = currentGameDifficulty
                    )
                )
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<Button>(R.id.btnStart).setOnClickListener {
            val prefs = requireContext().getSharedPreferences(
                SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE
            )

            val maxBugs = prefs.getInt(SettingsFragment.KEY_MAX_BUGS, SettingsFragment.DEFAULT_MAX_BUGS)
            val roundDuration = prefs.getInt(SettingsFragment.KEY_ROUND_DURATION, SettingsFragment.DEFAULT_ROUND_DURATION)
            val bonusInterval = prefs.getInt(SettingsFragment.KEY_BONUS_INTERVAL, SettingsFragment.DEFAULT_BONUS_INTERVAL)
            val currentPlayerId = prefs.getLong("current_player_id", -1L)

            if (currentPlayerId == -1L) {
                Toast.makeText(requireContext(), "Сначала выберите игрока!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                val player = repository.getPlayerById(currentPlayerId)
                val speed = player?.difficulty ?: SettingsFragment.DEFAULT_SPEED
                currentGameDifficulty = speed

                // Загрузка курса золота
                val goldRate = goldRepository.getCurrentGoldRate()
                gameView.setGoldRate(goldRate)
                tvGoldRate.text = "Золото: %.2f ₽".format(goldRate)

                setSwipeEnabled(false)
                btnSelectPlayer.isEnabled = false
                gameView.startGame(maxBugs, speed, roundDuration, bonusInterval)
            }
        }

        view.findViewById<Button>(R.id.btnStop).setOnClickListener {
            setSwipeEnabled(true)
            btnSelectPlayer.isEnabled = true
            gameView.stopGame()
        }
    }

    fun refreshPlayerName(name: String) {
        if (isAdded) {
            tvCurrentPlayer.text = name
            Toast.makeText(requireContext(), "Выбран: $name", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateCurrentPlayerName() {
        val prefs = requireContext().getSharedPreferences(
            SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE
        )
        val savedName = prefs.getString("current_player_name", null)
        val playerId = prefs.getLong("current_player_id", -1L)

        if (savedName != null && playerId != -1L) {
            tvCurrentPlayer.text = savedName
        } else if (playerId != -1L) {
            viewLifecycleOwner.lifecycleScope.launch {
                val player = repository.getPlayerById(playerId)
                if (player != null) {
                    tvCurrentPlayer.text = player.fullName
                    prefs.edit().putString("current_player_name", player.fullName).apply()
                } else {
                    tvCurrentPlayer.text = "Не найден"
                }
            }
        } else {
            tvCurrentPlayer.text = "Не выбран"
        }
    }

    override fun onPause() {
        super.onPause()
        gameView.stopGame()
        setSwipeEnabled(true)
        btnSelectPlayer.isEnabled = true
    }

    override fun onDestroyView() {
        super.onDestroyView()
        gameView.destroy()
    }

    private fun setSwipeEnabled(enabled: Boolean) {
        (activity as? MainActivity)?.setSwipeEnabled(enabled)
    }
}