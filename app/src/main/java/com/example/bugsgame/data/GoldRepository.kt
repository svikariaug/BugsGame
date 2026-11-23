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
            now.add(Calendar.DAY_OF_MONTH, -60)
            val dateFrom = dateFormat.format(now.time)

            Log.d("GOLD_DEBUG", "Запрос металлов с $dateFrom по $dateTo")

            val xmlString = RetrofitClient.api.getMetalsRateRaw(dateFrom, dateTo)
            val recordRegex = Regex("<Record[^>]*Code=\"1\"[^>]*>(.*?)</Record>", RegexOption.DOT_MATCHES_ALL)
            val records = recordRegex.findAll(xmlString).toList()

            if (records.isNotEmpty()) {
                val lastRecord = records.last().groupValues[1]
                val buyRegex = Regex("<Buy>(.*?)</Buy>")
                val buyMatch = buyRegex.find(lastRecord)

                if (buyMatch != null) {
                    val rate = buyMatch.groupValues[1].replace(",", ".").toDoubleOrNull() ?: 0.0
                    Log.d("GOLD_DEBUG", "Курс золота: $rate")
                    return@withContext rate
                }
            }
            Log.e("GOLD_DEBUG", "Не удалось найти курс золота в ответе")
            0.0
        } catch (e: Exception) {
            Log.e("GOLD_DEBUG", "ОШИБКА: ${e.message}", e)
            0.0
        }
    }
}