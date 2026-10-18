package com.example.bugsgame.dialogs

import android.app.AlertDialog
import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.example.bugsgame.data.ScoreRepository
import com.example.bugsgame.fragments.SettingsFragment
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PlayerSelectionDialog : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Загрузка...")
        val dialog = builder.create()

        val activity = activity

        lifecycleScope.launch {
            try {
                val repository = ScoreRepository(requireContext())
                val players = repository.getAllPlayers().first()

                if (players.isEmpty()) {
                    Toast.makeText(activity, "Сначала зарегистрируйте игрока!", Toast.LENGTH_LONG).show()
                    dismiss()
                } else {
                    val playerNames = players.map { it.fullName }.toTypedArray()

                    if (isAdded && activity != null) {
                        val newBuilder = AlertDialog.Builder(activity)
                        newBuilder.setTitle("Выберите игрока")

                        newBuilder.setItems(playerNames) { _, which ->
                            val selectedPlayer = players[which]

                            val prefs = activity.getSharedPreferences(
                                SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE
                            )
                            prefs.edit()
                                .putLong("current_player_id", selectedPlayer.id)
                                .putString("current_player_name", selectedPlayer.fullName)
                                .putInt(SettingsFragment.KEY_SPEED, selectedPlayer.difficulty)
                                .apply()

                            dismiss()

                            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                val gameFragment = activity.supportFragmentManager
                                    .fragments.firstOrNull { it is com.example.bugsgame.fragments.GameFragment } as? com.example.bugsgame.fragments.GameFragment
                                gameFragment?.refreshPlayerName(selectedPlayer.fullName)
                            }, 100)
                        }
                        newBuilder.setNegativeButton("Отмена", null)
                        newBuilder.show()
                        dismiss()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(activity, "Ошибка: ${e.message}", Toast.LENGTH_LONG).show()
                dismiss()
            }
        }

        return dialog
    }
}