package com.example.echoshift.game

sealed class GameEvent {
    object MoveUp : GameEvent()
    object MoveDown : GameEvent()
    object MoveLeft : GameEvent()
    object MoveRight : GameEvent()
    object Tick : GameEvent()
}