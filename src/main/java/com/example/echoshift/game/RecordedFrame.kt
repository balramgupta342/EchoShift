package com.example.echoshift.game

import androidx.compose.ui.unit.IntOffset

data class RecordedFrame(
    val time: Long,
    val position: IntOffset
)