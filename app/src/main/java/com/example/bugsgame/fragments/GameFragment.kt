package com.example.bugsgame.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.bugsgame.MainActivity
import com.example.bugsgame.R
import com.example.bugsgame.view.GameView

class GameFragment : Fragment() {

    private lateinit var gameView: GameView
    private lateinit var tvScore: TextView
    private lateinit var tvAccuracy: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_game, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        gameView = view.findViewById(R.id.gameView)
        tvScore = view.findViewById(R.id.tvScore)
        tvAccuracy = view.findViewById(R.id.tvAccuracy)

        gameView.onScoreChanged = { score ->
            tvScore.text = "Очки: $score"
        }

        gameView.onStatsChanged = { _, _, accuracy ->
            tvAccuracy.text = "Точность: ${"%.1f".format(accuracy)}%"
        }

        gameView.onGameFinished = { score, hits, misses, accuracy ->
            setSwipeEnabled(true)                                   // ← разрешить свайп

            parentFragmentManager.beginTransaction()
                .replace(android.R.id.content, GameResultFragment.newInstance(score, hits, misses, accuracy))
                .addToBackStack(null)
                .commit()
        }

        view.findViewById<Button>(R.id.btnStart).setOnClickListener {
            val prefs = requireContext().getSharedPreferences(
                SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE
            )
            val speed = prefs.getInt(SettingsFragment.KEY_SPEED, SettingsFragment.DEFAULT_SPEED)
            val maxBugs = prefs.getInt(SettingsFragment.KEY_MAX_BUGS, SettingsFragment.DEFAULT_MAX_BUGS)
            val roundDuration = prefs.getInt(
                SettingsFragment.KEY_ROUND_DURATION,
                SettingsFragment.DEFAULT_ROUND_DURATION
            )

            setSwipeEnabled(false)
            gameView.startGame(maxBugs, speed, roundDuration)
        }

        view.findViewById<Button>(R.id.btnStop).setOnClickListener {
            setSwipeEnabled(true)
            gameView.stopGame()
        }
    }

    override fun onPause() {
        super.onPause()
        gameView.stopGame()
        setSwipeEnabled(true)
    }

    private fun setSwipeEnabled(enabled: Boolean) {
        (activity as? MainActivity)?.setSwipeEnabled(enabled)
    }
}