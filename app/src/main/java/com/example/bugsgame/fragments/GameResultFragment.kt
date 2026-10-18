package com.example.bugsgame.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bugsgame.R
import com.example.bugsgame.data.ScoreRepository
import com.example.bugsgame.data.entity.ScoreEntity
import kotlinx.coroutines.launch

class GameResultFragment : Fragment() {

    private var playerId = -1L
    private var score = 0
    private var hits = 0
    private var misses = 0
    private var accuracy = 0f
    private var difficulty = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            playerId = it.getLong(ARG_PLAYER_ID)
            score = it.getInt(ARG_SCORE)
            hits = it.getInt(ARG_HITS)
            misses = it.getInt(ARG_MISSES)
            accuracy = it.getFloat(ARG_ACCURACY)
            difficulty = it.getInt(ARG_DIFFICULTY)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_game_result, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvFinalScore).text = "Очки: $score"
        view.findViewById<TextView>(R.id.tvFinalHits).text = "Попадания: $hits"
        view.findViewById<TextView>(R.id.tvFinalMisses).text = "Промахи: $misses"
        view.findViewById<TextView>(R.id.tvFinalAccuracy).text = "Точность: ${"%.1f".format(accuracy)}%"

        view.findViewById<Button>(R.id.btnPlayAgain).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        if (playerId != -1L) {
            val repository = ScoreRepository(requireContext())
            viewLifecycleOwner.lifecycleScope.launch {
                val scoreEntity = ScoreEntity(
                    playerId = playerId,
                    score = score,
                    hits = hits,
                    misses = misses,
                    accuracy = accuracy,
                    difficulty = difficulty
                )
                repository.saveScore(scoreEntity)
                Toast.makeText(requireContext(), "Результат сохранён!", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(requireContext(), "Ошибка: Игрок не выбран!", Toast.LENGTH_SHORT).show()
        }
    }

    companion object {
        private const val ARG_PLAYER_ID = "playerId"
        private const val ARG_SCORE = "score"
        private const val ARG_HITS = "hits"
        private const val ARG_MISSES = "misses"
        private const val ARG_ACCURACY = "accuracy"
        private const val ARG_DIFFICULTY = "difficulty"

        fun newInstance(playerId: Long, score: Int, hits: Int, misses: Int, accuracy: Float, difficulty: Int) =
            GameResultFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_PLAYER_ID, playerId)
                    putInt(ARG_SCORE, score)
                    putInt(ARG_HITS, hits)
                    putInt(ARG_MISSES, misses)
                    putFloat(ARG_ACCURACY, accuracy)
                    putInt(ARG_DIFFICULTY, difficulty)
                }
            }
    }
}