package com.example.bugsgame.dialogs

import android.app.Dialog
import android.os.Bundle
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.bugsgame.GameViewModel
import com.example.bugsgame.adapters.TournamentStandingsAdapter
import org.koin.androidx.viewmodel.ext.android.sharedViewModel

class TournamentStandingsDialog : DialogFragment() {

    private val gameViewModel: GameViewModel by sharedViewModel()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        isCancelable = false

        val standings = gameViewModel.getSortedStandings()
        val recyclerView = RecyclerView(requireContext()).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            layoutManager = LinearLayoutManager(requireContext())
            addItemDecoration(DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL))
            adapter = TournamentStandingsAdapter(standings)
            setPadding(16, 16, 16, 16)
        }

        return AlertDialog.Builder(requireContext())
            .setTitle("Итоги турнира")
            .setView(recyclerView)
            .setPositiveButton("Реванш") { _, _ ->
                gameViewModel.restartTournamentWithSamePlayers()
            }
            .setNegativeButton("Завершить") { _, _ ->
                gameViewModel.exitTournament()
            }
            .create()
    }
}