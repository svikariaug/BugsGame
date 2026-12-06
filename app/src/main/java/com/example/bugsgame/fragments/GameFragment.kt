package com.example.bugsgame.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.widget.ViewPager2
import com.example.bugsgame.GameViewModel
import com.example.bugsgame.MainActivity
import com.example.bugsgame.R
import com.example.bugsgame.data.GoldRepository
import com.example.bugsgame.data.entity.PlayerEntity
import com.example.bugsgame.data.entity.ScoreEntity
import com.example.bugsgame.data.ScoreRepository
import com.example.bugsgame.dialogs.PlayerSelectionDialog
import com.example.bugsgame.dialogs.TournamentSetupDialog
import com.example.bugsgame.dialogs.TournamentStandingsDialog
import com.example.bugsgame.model.TournamentPhase
import com.example.bugsgame.view.GameView
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.activityViewModel
import java.util.Locale

class GameFragment : Fragment() {

    private lateinit var gameView: GameView
    private lateinit var tvScore: TextView
    private lateinit var tvAccuracy: TextView
    private lateinit var tvCurrentPlayer: TextView
    private lateinit var tvTimer: TextView
    private lateinit var tvGoldRate: TextView
    private lateinit var btnSelectPlayer: Button
    private lateinit var btnTournament: Button
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var tournamentTurnOverlay: LinearLayout
    private lateinit var tvTournamentProgress: TextView
    private lateinit var tvNextPlayerName: TextView
    private lateinit var btnStartTournamentRound: Button
    private lateinit var btnCancelTournament: Button
    private val gameViewModel: GameViewModel by activityViewModel()
    private val repository: ScoreRepository by inject()
    private val goldRepository: GoldRepository by inject()

    private var currentGameDifficulty = 5

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_game, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        gameView = view.findViewById(R.id.gameView)
        tvScore = view.findViewById(R.id.tvScore)
        tvAccuracy = view.findViewById(R.id.tvAccuracy)
        tvCurrentPlayer = view.findViewById(R.id.tvCurrentPlayer)
        tvTimer = view.findViewById(R.id.tvTimer)
        tvGoldRate = view.findViewById(R.id.tvGoldRate)
        btnSelectPlayer = view.findViewById(R.id.btnSelectPlayer)
        btnTournament = view.findViewById(R.id.btnTournament)
        btnStart = view.findViewById(R.id.btnStart)
        btnStop = view.findViewById(R.id.btnStop)

        tournamentTurnOverlay = view.findViewById(R.id.tournamentTurnOverlay)
        tvTournamentProgress = view.findViewById(R.id.tvTournamentProgress)
        tvNextPlayerName = view.findViewById(R.id.tvNextPlayerName)
        btnStartTournamentRound = view.findViewById(R.id.btnStartTournamentRound)
        btnCancelTournament = view.findViewById(R.id.btnCancelTournament)

        gameView.viewModel = gameViewModel

        observeViewModel()
        updateCurrentPlayerName()

        if (gameViewModel.goldRate.value == 0.0) {
            loadGoldRate()
        }

        if (gameViewModel.isGameRunning) {
            gameView.resumeGame()
            setControlsEnabled(false)
        }

        btnSelectPlayer.setOnClickListener {
            PlayerSelectionDialog().show(parentFragmentManager, "player_select")
        }

        btnTournament.setOnClickListener {
            openTournamentSetupDialog()
        }

        btnStartTournamentRound.setOnClickListener {
            gameViewModel.beginCurrentPlayerRound()
        }

        btnCancelTournament.setOnClickListener {
            gameView.pauseGame()
            gameViewModel.exitTournament()
        }

        gameView.onTimeChanged = { seconds ->
            val minutes = seconds / 60
            val secs = seconds % 60
            tvTimer.text = String.format(Locale.getDefault(), "%02d:%02d", minutes, secs)
        }

        gameView.onGameFinished = { score, hits, misses, accuracy ->
            val tournamentState = gameViewModel.tournamentState.value

            if (tournamentState.isActive) {
                val activeParticipant = tournamentState.currentParticipant
                if (activeParticipant != null) {
                    saveTournamentScoreToDb(
                        playerId = activeParticipant.player.id,
                        score = score,
                        hits = hits,
                        misses = misses,
                        accuracy = accuracy,
                        difficulty = currentGameDifficulty
                    )
                }
                gameViewModel.finishTournamentRound()
            } else {
                setControlsEnabled(true)

                val prefs = requireContext().getSharedPreferences(
                    SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE
                )
                val currentPlayerId = prefs.getLong("current_player_id", -1L)

                parentFragmentManager.beginTransaction()
                    .replace(
                        android.R.id.content,
                        GameResultFragment.newInstance(
                            playerId = currentPlayerId, score = score, hits = hits,
                            misses = misses, accuracy = accuracy, difficulty = currentGameDifficulty
                        )
                    )
                    .addToBackStack(null)
                    .commit()
            }
        }

        btnStart.setOnClickListener {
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

                if (gameViewModel.goldRate.value == 0.0) {
                    loadGoldRate()
                }

                setControlsEnabled(false)
                gameView.startGame(maxBugs, speed, roundDuration, bonusInterval)
            }
        }

        btnStop.setOnClickListener {
            setControlsEnabled(true)
            gameView.pauseGame()
            gameViewModel.isGameRunning = false
            gameViewModel.resetGame()
            if (gameViewModel.tournamentState.value.isActive) {
                gameViewModel.exitTournament()
            }
        }
    }

    private fun openTournamentSetupDialog() {
        viewLifecycleOwner.lifecycleScope.launch {
            val players: List<PlayerEntity> = repository.getAllPlayers().first()

            TournamentSetupDialog(
                availablePlayers = players,
                onPlayersSelected = { selectedPlayers ->
                    gameViewModel.startTournament(selectedPlayers)
                },
                onNavigateToRegistration = {
                    requireActivity().findViewById<ViewPager2>(R.id.viewPager)?.currentItem = 0
                }
            ).show(parentFragmentManager, "TournamentSetup")
        }
    }

    private fun startTournamentParticipantRound(player: PlayerEntity) {
        val prefs = requireContext().getSharedPreferences(
            SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE
        )
        val maxBugs = prefs.getInt(SettingsFragment.KEY_MAX_BUGS, SettingsFragment.DEFAULT_MAX_BUGS)
        val roundDuration = prefs.getInt(SettingsFragment.KEY_ROUND_DURATION, SettingsFragment.DEFAULT_ROUND_DURATION)
        val bonusInterval = prefs.getInt(SettingsFragment.KEY_BONUS_INTERVAL, SettingsFragment.DEFAULT_BONUS_INTERVAL)

        val speed = player.difficulty.takeIf { it > 0 } ?: SettingsFragment.DEFAULT_SPEED
        currentGameDifficulty = speed

        if (gameViewModel.goldRate.value == 0.0) {
            loadGoldRate()
        }

        tvCurrentPlayer.text = "Турнир: ${player.fullName}"
        setControlsEnabled(false)
        gameView.startGame(maxBugs, speed, roundDuration, bonusInterval)
    }

    private fun saveTournamentScoreToDb(
        playerId: Long,
        score: Int,
        hits: Int,
        misses: Int,
        accuracy: Float,
        difficulty: Int
    ) {
        viewLifecycleOwner.lifecycleScope.launch {
            runCatching {
                repository.saveScore(
                    ScoreEntity(
                        playerId = playerId,
                        score = score,
                        hits = hits,
                        misses = misses,
                        accuracy = accuracy,
                        difficulty = difficulty
                    )
                )
            }
        }
    }

    private fun loadGoldRate() {
        viewLifecycleOwner.lifecycleScope.launch {
            val goldRate = goldRepository.getCurrentGoldRate()
            gameViewModel.setGoldRate(goldRate)
        }
    }

    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    gameViewModel.score.collect { score ->
                        tvScore.text = "Очки: $score"
                    }
                }
                launch {
                    gameViewModel.accuracy.collect { accuracy ->
                        tvAccuracy.text = String.format(Locale.getDefault(), "Точность: %.1f%%", accuracy)
                    }
                }
                launch {
                    gameViewModel.goldRate.collect { rate ->
                        tvGoldRate.text = String.format(Locale.getDefault(), "Золото: %.2f ₽", rate)
                    }
                }
                launch {
                    gameViewModel.tournamentState.collect { state ->
                        when (state.phase) {
                            TournamentPhase.IDLE -> {
                                tournamentTurnOverlay.visibility = View.GONE
                                if (!gameViewModel.isGameRunning) {
                                    setControlsEnabled(true)
                                    updateCurrentPlayerName()
                                }
                            }

                            TournamentPhase.READY_TO_START -> {
                                gameView.pauseGame()
                                setControlsEnabled(false)
                                tournamentTurnOverlay.visibility = View.VISIBLE

                                val currentNumber = state.currentPlayerIndex + 1
                                val playerName = state.currentParticipant?.player?.fullName.orEmpty()
                                tvTournamentProgress.text = "Ход $currentNumber из ${state.totalPlayers}"
                                tvNextPlayerName.text = "Очередь игрока:\n$playerName"
                                tvCurrentPlayer.text = "Турнир: $playerName"
                            }

                            TournamentPhase.PLAYING -> {
                                tournamentTurnOverlay.visibility = View.GONE
                                val activePlayer = state.currentParticipant?.player
                                if (activePlayer != null && !gameViewModel.isGameRunning) {
                                    startTournamentParticipantRound(activePlayer)
                                }
                            }

                            TournamentPhase.STANDINGS -> {
                                tournamentTurnOverlay.visibility = View.GONE
                                setControlsEnabled(true)

                                if (parentFragmentManager.findFragmentByTag("TournamentStandings") == null) {
                                    TournamentStandingsDialog().show(
                                        parentFragmentManager,
                                        "TournamentStandings"
                                    )
                                }
                            }
                        }
                    }
                }
            }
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
        gameView.pauseGame()
        setControlsEnabled(true)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        gameView.destroy()
    }

    private fun setControlsEnabled(enabled: Boolean) {
        setSwipeEnabled(enabled)
        btnSelectPlayer.isEnabled = enabled
        btnTournament.isEnabled = enabled
        btnStart.isEnabled = enabled
    }

    private fun setSwipeEnabled(enabled: Boolean) {
        (activity as? MainActivity)?.setSwipeEnabled(enabled)
    }
}