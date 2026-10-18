package com.example.bugsgame.fragments

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CalendarView
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.bugsgame.Player
import com.example.bugsgame.R
import com.example.bugsgame.data.ScoreRepository
import com.example.bugsgame.data.entity.PlayerEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegistrationFragment : Fragment() {

    private lateinit var etFullName: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var spinnerCourse: Spinner
    private lateinit var seekBarDifficulty: SeekBar
    private lateinit var tvDifficultyLabel: TextView
    private lateinit var calendarView: CalendarView
    private lateinit var ivZodiac: ImageView
    private lateinit var tvZodiacName: TextView
    private lateinit var btnSubmit: Button
    private lateinit var tvResult: TextView

    private var selectedDate: Calendar = Calendar.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_registration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etFullName = view.findViewById(R.id.etFullName)
        rgGender = view.findViewById(R.id.rgGender)
        spinnerCourse = view.findViewById(R.id.spinnerCourse)
        seekBarDifficulty = view.findViewById(R.id.seekBarDifficulty)
        tvDifficultyLabel = view.findViewById(R.id.tvDifficultyLabel)
        calendarView = view.findViewById(R.id.calendarView)
        ivZodiac = view.findViewById(R.id.ivZodiac)
        tvZodiacName = view.findViewById(R.id.tvZodiacName)
        btnSubmit = view.findViewById(R.id.btnSubmit)
        tvResult = view.findViewById(R.id.tvResult)

        val courses = resources.getStringArray(R.array.courses)
        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            courses
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCourse.adapter = adapter

        seekBarDifficulty.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvDifficultyLabel.text = "Уровень сложности: $progress"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedDate.set(year, month, dayOfMonth)
            updateZodiac()
        }

        updateZodiac()

        btnSubmit.setOnClickListener {
            val player = collectPlayerData()
            if (player != null) {
                displayPlayer(player)

                val repository = ScoreRepository(requireContext())
                viewLifecycleOwner.lifecycleScope.launch {
                    val playerEntity = PlayerEntity(
                        fullName = player.fullName,
                        gender = player.gender,
                        course = player.course,
                        birthDate = player.birthDate,
                        zodiac = player.zodiac,
                        difficulty = player.difficulty
                    )

                    val newPlayerId = repository.savePlayer(playerEntity)

                    val prefs = requireContext().getSharedPreferences(
                        SettingsFragment.PREFS_NAME, Context.MODE_PRIVATE
                    )

                    prefs.edit()
                        .putLong("current_player_id", newPlayerId)
                        .putString("current_player_name", player.fullName)
                        .putInt(SettingsFragment.KEY_SPEED, player.difficulty)
                        .putInt(SettingsFragment.KEY_MAX_BUGS, SettingsFragment.DEFAULT_MAX_BUGS)
                        .putInt(SettingsFragment.KEY_BONUS_INTERVAL, SettingsFragment.DEFAULT_BONUS_INTERVAL)
                        .putInt(SettingsFragment.KEY_ROUND_DURATION, SettingsFragment.DEFAULT_ROUND_DURATION)
                        .apply()

                    Toast.makeText(requireContext(), "Игрок сохранен! Настройки применены.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun collectPlayerData(): Player? {
        val fullName = etFullName.text.toString().trim()
        if (fullName.isEmpty()) {
            Toast.makeText(requireContext(), "Введите ФИО", Toast.LENGTH_SHORT).show()
            return null
        }

        val gender = when (rgGender.checkedRadioButtonId) {
            R.id.rbMale -> "Мужской"
            R.id.rbFemale -> "Женский"
            else -> "Не указан"
        }

        val course = spinnerCourse.selectedItem.toString()
        val difficulty = seekBarDifficulty.progress

        val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
        val birthDate = dateFormat.format(selectedDate.time)

        val zodiac = getZodiacSign(selectedDate)

        return Player(fullName, gender, course, difficulty, birthDate, zodiac)
    }

    private fun displayPlayer(player: Player) {
        val text = """
            ФИО: ${player.fullName}
            Пол: ${player.gender}
            Курс: ${player.course}
            Уровень сложности: ${player.difficulty}
            Дата рождения: ${player.birthDate}
            Знак зодиака: ${player.zodiac}
        """.trimIndent()

        tvResult.text = text
    }

    private fun updateZodiac() {
        val zodiac = getZodiacSign(selectedDate)
        tvZodiacName.text = zodiac
        ivZodiac.setImageResource(getZodiacDrawable(zodiac))
    }

    private fun getZodiacSign(cal: Calendar): String {
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)

        return when {
            (month == 3 && day >= 21) || (month == 4 && day <= 19) -> "Овен"
            (month == 4 && day >= 20) || (month == 5 && day <= 20) -> "Телец"
            (month == 5 && day >= 21) || (month == 6 && day <= 20) -> "Близнецы"
            (month == 6 && day >= 21) || (month == 7 && day <= 22) -> "Рак"
            (month == 7 && day >= 23) || (month == 8 && day <= 22) -> "Лев"
            (month == 8 && day >= 23) || (month == 9 && day <= 22) -> "Дева"
            (month == 9 && day >= 23) || (month == 10 && day <= 22) -> "Весы"
            (month == 10 && day >= 23) || (month == 11 && day <= 21) -> "Скорпион"
            (month == 11 && day >= 22) || (month == 12 && day <= 21) -> "Стрелец"
            (month == 12 && day >= 22) || (month == 1 && day <= 19) -> "Козерог"
            (month == 1 && day >= 20) || (month == 2 && day <= 18) -> "Водолей"
            else -> "Рыбы"
        }
    }

    private fun getZodiacDrawable(zodiac: String): Int {
        return when (zodiac) {
            "Овен" -> R.drawable.ic_aries
            "Телец" -> R.drawable.ic_taurus
            "Близнецы" -> R.drawable.ic_gemini
            "Рак" -> R.drawable.ic_cancer
            "Лев" -> R.drawable.ic_leo
            "Дева" -> R.drawable.ic_virgo
            "Весы" -> R.drawable.ic_libra
            "Скорпион" -> R.drawable.ic_scorpio
            "Стрелец" -> R.drawable.ic_sagittarius
            "Козерог" -> R.drawable.ic_capricorn
            "Водолей" -> R.drawable.ic_aquarius
            "Рыбы" -> R.drawable.ic_pisces
            else -> R.drawable.ic_aries
        }
    }
}