package com.example.bugsgame.dialogs

import android.app.Dialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import com.example.bugsgame.data.entity.PlayerEntity

class TournamentSetupDialog(
    private val availablePlayers: List<PlayerEntity>,
    private val onPlayersSelected: (List<PlayerEntity>) -> Unit,
    private val onNavigateToRegistration: () -> Unit
) : DialogFragment() {

    private val selectedIndices = mutableSetOf<Int>()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        if (availablePlayers.size < 3) {
            return AlertDialog.Builder(requireContext())
                .setTitle("Недостаточно игроков")
                .setMessage(
                    "Для локального турнира нужно минимум 3 зарегистрированных игрока " +
                            "(сейчас в базе: ${availablePlayers.size}). Перейти на вкладку регистрации?"
                )
                .setPositiveButton("Зарегистрировать") { _, _ ->
                    onNavigateToRegistration()
                }
                .setNegativeButton("Отмена", null)
                .create()
        }

        val playerNames = availablePlayers.map { it.fullName }.toTypedArray()
        val checkedItems = BooleanArray(availablePlayers.size) { false }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Участники турнира (минимум 3)")
            .setMultiChoiceItems(playerNames, checkedItems) { dialogInterface, which, isChecked ->
                if (isChecked) {
                    selectedIndices.add(which)
                } else {
                    selectedIndices.remove(which)
                }
                val positiveButton = (dialogInterface as AlertDialog).getButton(AlertDialog.BUTTON_POSITIVE)
                positiveButton.isEnabled = selectedIndices.size >= 3
            }
            .setPositiveButton("Начать турнир") { _, _ ->
                if (selectedIndices.size >= 3) {
                    val participants = selectedIndices.sorted().map { availablePlayers[it] }
                    onPlayersSelected(participants)
                } else {
                    Toast.makeText(requireContext(), "Выберите минимум 3 игроков", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).isEnabled = false
        }

        return dialog
    }
}