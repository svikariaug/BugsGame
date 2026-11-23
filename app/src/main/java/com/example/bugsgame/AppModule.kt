package com.example.bugsgame

import com.example.bugsgame.data.GoldRepository
import com.example.bugsgame.data.ScoreRepository
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single { ScoreRepository(androidContext()) }
    single { GoldRepository() }
    viewModel { GameViewModel() }
}