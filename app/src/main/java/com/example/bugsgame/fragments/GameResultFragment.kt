package com.example.bugsgame.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.bugsgame.R

class GameResultFragment : Fragment() {

    private var score = 0
    private var hits = 0
    private var misses = 0
    private var accuracy = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            score = it.getInt(ARG_SCORE)
            hits = it.getInt(ARG_HITS)
            misses = it.getInt(ARG_MISSES)
            accuracy = it.getFloat(ARG_ACCURACY)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_game_result, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvFinalScore).text = "Очки: $score"
        view.findViewById<TextView>(R.id.tvFinalHits).text = "Попадания: $hits"
        view.findViewById<TextView>(R.id.tvFinalMisses).text = "Промахи: $misses"
        view.findViewById<TextView>(R.id.tvFinalAccuracy).text =
            "Точность: ${"%.1f".format(accuracy)}%"

        view.findViewById<Button>(R.id.btnPlayAgain).setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    companion object {
        private const val ARG_SCORE = "score"
        private const val ARG_HITS = "hits"
        private const val ARG_MISSES = "misses"
        private const val ARG_ACCURACY = "accuracy"

        fun newInstance(score: Int, hits: Int, misses: Int, accuracy: Float) =
            GameResultFragment().apply {
                arguments = Bundle().apply {
                    putInt(ARG_SCORE, score)
                    putInt(ARG_HITS, hits)
                    putInt(ARG_MISSES, misses)
                    putFloat(ARG_ACCURACY, accuracy)
                }
            }
    }
}