package com.example.bugsgame

import com.example.bugsgame.data.entity.PlayerEntity
import com.example.bugsgame.model.TournamentParticipant
import com.example.bugsgame.model.TournamentPhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TournamentLogicTest {

    private lateinit var viewModel: GameViewModel

    private val player1 = PlayerEntity(1, "Анна", "Ж", "1 курс", "01.01.2005", "Козерог", 3)
    private val player2 = PlayerEntity(2, "Борис", "М", "2 курс", "02.02.2004", "Водолей", 5)
    private val player3 = PlayerEntity(3, "Виктор", "М", "3 курс", "03.03.2003", "Рыбы", 8)
    private val player4 = PlayerEntity(4, "Дарья", "Ж", "4 курс", "04.04.2002", "Овен", 6)

    @Before
    fun setUp() {
        viewModel = GameViewModel()
    }

    /**
     * Тест 1: Проверка валидации минимального количества участников (< 3 игроков).
     */
    @Test(expected = IllegalArgumentException::class)
    fun `startTournament rejects fewer than 3 players`() {
        viewModel.startTournament(listOf(player1, player2))
    }

    /**
     * Тест 2: Полный цикл турнира на 4 игроков — проверка переключения ходов,
     * сброса промежуточных счётчиков между раундами и перехода в фазу итогов.
     */
    @Test
    fun `tournament cycles through all participants and resets round counters`() {
        viewModel.startTournament(listOf(player1, player2, player3, player4))

        assertTrue(viewModel.tournamentState.value.isActive)
        assertEquals(TournamentPhase.READY_TO_START, viewModel.tournamentState.value.phase)
        assertEquals(4, viewModel.tournamentState.value.totalPlayers)

        val scoresPerPlayer = listOf(10, 20, 15, 30)
        scoresPerPlayer.forEachIndexed { index, expectedScore ->
            assertEquals(index, viewModel.tournamentState.value.currentPlayerIndex)
            viewModel.beginCurrentPlayerRound()
            assertEquals(TournamentPhase.PLAYING, viewModel.tournamentState.value.phase)
            // При старте хода очки предыдущего игрока должны быть обнулены
            assertEquals(0, viewModel.score.value)

            viewModel.addScore(expectedScore)
            viewModel.addHit()
            viewModel.finishTournamentRound()
        }

        // После 4-го игрока турнир должен перейти в таблицу итогов
        assertEquals(TournamentPhase.STANDINGS, viewModel.tournamentState.value.phase)
        assertTrue(viewModel.tournamentState.value.participants.all { it.hasPlayed })
    }

    /**
     * Тест 3: Многоуровневая сортировка итоговой таблицы мест и разрешение ничьих
     * (очки -> точность попаданий -> количество попаданий).
     */
    @Test
    fun `standings resolve ties by accuracy and then by total hits`() {
        viewModel.startTournament(listOf(player1, player2, player3))

        // Анна: 20 очков, 2 попадания, 2 промаха -> точность 50.0%
        viewModel.beginCurrentPlayerRound()
        viewModel.addScore(20)
        repeat(2) { viewModel.addHit() }
        repeat(2) { viewModel.addMiss() }
        viewModel.finishTournamentRound()

        // Борис: 20 очков, 4 попадания, 1 промах -> точность 80.0% (должен обойти Анну)
        viewModel.beginCurrentPlayerRound()
        viewModel.addScore(20)
        repeat(4) { viewModel.addHit() }
        viewModel.addMiss()
        viewModel.finishTournamentRound()

        // Виктор: 35 очков, 3 попадания, 5 промахов -> точность 37.5% (1 место по очкам)
        viewModel.beginCurrentPlayerRound()
        viewModel.addScore(35)
        repeat(3) { viewModel.addHit() }
        repeat(5) { viewModel.addMiss() }
        viewModel.finishTournamentRound()

        val standings = viewModel.getSortedStandings()
        assertEquals("Виктор", standings[0].player.fullName)
        assertEquals("Борис", standings[1].player.fullName)
        assertEquals("Анна", standings[2].player.fullName)
    }

    /**
     * Тест 4: Расчёт точности участника в граничных случаях (0 касаний, 100% попаданий).
     */
    @Test
    fun `participant accuracy handles zero taps without division by zero`() {
        val idleParticipant = TournamentParticipant(player = player1, hits = 0, misses = 0)
        val sniperParticipant = TournamentParticipant(player = player2, hits = 7, misses = 0)

        assertEquals(0f, idleParticipant.accuracyPercent, 0.001f)
        assertEquals(100f, sniperParticipant.accuracyPercent, 0.001f)
    }

    /**
     * Тест 5: Реванш тем же составом и досрочное прерывание турнира.
     */
    @Test
    fun `restartTournament resets scores and exitTournament returns to IDLE`() {
        viewModel.startTournament(listOf(player1, player2, player3))
        viewModel.beginCurrentPlayerRound()
        viewModel.addScore(50)
        viewModel.finishTournamentRound()

        // Реванш сбрасывает статистику и возвращает к первому игроку
        viewModel.restartTournamentWithSamePlayers()
        assertEquals(TournamentPhase.READY_TO_START, viewModel.tournamentState.value.phase)
        assertEquals(0, viewModel.tournamentState.value.currentPlayerIndex)
        assertTrue(viewModel.tournamentState.value.participants.all { it.score == 0 && !it.hasPlayed })

        // Досрочный выход возвращает игру в одиночный режим
        viewModel.exitTournament()
        assertFalse(viewModel.tournamentState.value.isActive)
        assertEquals(TournamentPhase.IDLE, viewModel.tournamentState.value.phase)
        assertNull(viewModel.tournamentState.value.currentParticipant)
    }
}
