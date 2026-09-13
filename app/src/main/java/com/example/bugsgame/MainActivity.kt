package com.example.bugsgame

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etFullName = findViewById(R.id.etFullName)
        rgGender = findViewById(R.id.rgGender)
        spinnerCourse = findViewById(R.id.spinnerCourse)
        seekBarDifficulty = findViewById(R.id.seekBarDifficulty)
        tvDifficultyLabel = findViewById(R.id.tvDifficultyLabel)
        calendarView = findViewById(R.id.calendarView)
        ivZodiac = findViewById(R.id.ivZodiac)
        tvZodiacName = findViewById(R.id.tvZodiacName)
        btnSubmit = findViewById(R.id.btnSubmit)
        tvResult = findViewById(R.id.tvResult)

        val courses = resources.getStringArray(R.array.courses)
        val adapter = ArrayAdapter(
            this,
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
            }
        }
    }

    private fun collectPlayerData(): Player? {
        val fullName = etFullName.text.toString().trim()
        if (fullName.isEmpty()) {
            Toast.makeText(this, "Введите ФИО", Toast.LENGTH_SHORT).show()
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
        val month = cal.get(Calendar.MONTH) + 1 // 1-12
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