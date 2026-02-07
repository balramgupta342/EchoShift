package com.example.echoshift.game

import androidx.compose.ui.unit.IntOffset

data class Echo(
    val frames: List<RecordedFrame>,
    val startTime: Long
)

