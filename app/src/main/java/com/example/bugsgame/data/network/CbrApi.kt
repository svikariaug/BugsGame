package com.example.bugsgame.data.network

import retrofit2.http.GET
import retrofit2.http.Query

interface CbrApi {
    @GET("scripts/XML_dynamic.asp")
    suspend fun getGoldRate(
        @Query("date_req1") dateFrom: String,
        @Query("date_req2") dateTo: String,
        @Query("VAL_NM_RQ") valNmRq: String = "R01235"
    ): CbrResponse
}