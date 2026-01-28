package com.example.echoshift.game

import androidx.compose.ui.unit.IntOffset

data class Echo(
    val startTime: Long,
    val positions: List<IntOffset>,
    val currentIndex: Int = 0
)
