package com.example.bugsgame.data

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

            val response = RetrofitClient.api.getGoldRate(dateFrom, dateTo)
            val lastRecord = response.records.lastOrNull()

            lastRecord?.value?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
        } catch (e: Exception) {
            e.printStackTrace()
            0.0
        }
    }
}