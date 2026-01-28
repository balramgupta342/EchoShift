package com.example.echoshift.game

import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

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
        val current = _state.value
        val newPos = current.playerPosition + IntOffset(dx, dy)

        _state.value = current.copy(
            playerPosition = newPos
        )
    }

    private fun tick() {
        _state.value = _state.value.copy(
            currentTime = _state.value.currentTime + 16
        )
    }
}
