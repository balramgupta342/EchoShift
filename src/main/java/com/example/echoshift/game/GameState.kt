package com.example.echoshift.game

import androidx.compose.ui.unit.IntOffset

data class GameState(
    val gridSize: Int,
    val playerPosition: IntOffset,
    val echoes: List<Echo>,
    val isLevelCompleted: Boolean,
    val currentTime: Long,
    val recording: List<RecordedFrame>
) {
    companion object {
        fun initial(): GameState {
            return GameState(
                gridSize = 6,
                playerPosition = IntOffset(0, 0),
                echoes = emptyList(),
                isLevelCompleted = false,
                currentTime = 0L,
                recording = emptyList()
            )
        }
    }
}
