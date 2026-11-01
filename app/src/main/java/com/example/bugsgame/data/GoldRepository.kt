package com.example.bugsgame.data

import android.util.Log
import com.example.bugsgame.data.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class GoldRepository {
    suspend fun getCurrentGoldRate(): Double = withContext(Dispatchers.IO) {
        try {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val now = Calendar.getInstance()
            val dateTo = dateFormat.format(now.time)

            now.add(Calendar.DAY_OF_MONTH, -30)
            val dateFrom = dateFormat.format(now.time)

            Log.d("GOLD_DEBUG", "Запрос курса с $dateFrom по $dateTo")

            val xmlString = RetrofitClient.api.getGoldRateRaw(dateFrom, dateTo)

            Log.d("GOLD_DEBUG", "XML получен, размер: ${xmlString.length}")

            val regex = Regex("<Value>(.*?)</Value>")
            val matches = regex.findAll(xmlString).toList()

            if (matches.isNotEmpty()) {
                val lastValue = matches.last().groupValues[1]
                val rate = lastValue.replace(",", ".").toDoubleOrNull() ?: 0.0
                Log.d("GOLD_DEBUG", "Курс: $rate")
                rate
            } else {
                Log.e("GOLD_DEBUG", "Не найдено ни одного тега <Value>")
                0.0
            }
        } catch (e: Exception) {
            Log.e("GOLD_DEBUG", "ОШИБКА: ${e.message}", e)
            0.0
        }
    }
}