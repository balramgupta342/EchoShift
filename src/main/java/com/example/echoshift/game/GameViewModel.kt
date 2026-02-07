package com.example.echoshift.game

import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private const val MAX_RECORD_TIME = 3000L // 3 seconds
private const val ECHO_DELAY = 3000L // 3 seconds

class GameViewModel : ViewModel() {

    private val _state = MutableStateFlow(GameState.initial())
    val state = _state.asStateFlow()

    fun onEvent(event: GameEvent) {
        when (event) {
            GameEvent.MoveUp -> move(0, -1)
            GameEvent.MoveDown -> move(0, 1)
            GameEvent.MoveLeft -> move(-1, 0)
            GameEvent.MoveRight -> move(1, 0)
            GameEvent.Tick -> tick()
        }
    }

    private fun move(dx: Int, dy: Int) {
        _state.update { current ->
            val gridSize = current.gridSize

            val newX = (current.playerPosition.x + dx)
                .coerceIn(0, gridSize - 1)

            val newY = (current.playerPosition.y + dy)
                .coerceIn(0, gridSize - 1)

            current.copy(
                playerPosition = IntOffset(newX, newY)
            )
        }
    }



    private fun tick() {
        _state.update { current ->
            val newTime = current.currentTime + 16L

            val newFrame = RecordedFrame(
                time = newTime,
                position = current.playerPosition // NOW always latest
            )

            val updatedRecording = (current.recording + newFrame)
                .filter { newTime - it.time <= MAX_RECORD_TIME }

            val updatedState = current.copy(
                currentTime = newTime,
                recording = updatedRecording
            )

            val spawnedEchoes = spawnEchoIfReady(updatedState)

            updatedState.copy(
                echoes = spawnedEchoes
            )
        }
    }




    private fun spawnEchoIfReady(current: GameState): List<Echo> {
        if (current.currentTime < ECHO_DELAY) return current.echoes
        if (current.recording.isEmpty()) return current.echoes

        // Only spawn ONE echo for now
        if (current.echoes.isNotEmpty()) return current.echoes

        println("Spawning echo with ${current.recording.size} frames")
        println("First frame pos: ${current.recording.first().position}")
        println("Last frame pos: ${current.recording.last().position}")

        val echo = Echo(
            frames = current.recording,
            startTime = current.currentTime
        )

        return current.echoes + echo
    }


}
