package com.example.echoshift.ui.theme.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.echoshift.game.GameEvent
import com.example.echoshift.game.GameViewModel

@Composable
fun GameScreen(
    viewModel: GameViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(16L)
            viewModel.onEvent(GameEvent.Tick)
        }
    }

    // store measured width in pixels so pointer handling can compute cell size safely
    val canvasWidthPx = remember { mutableStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E0E11))
    ) {
        // only attach canvas and pointer handling; pointer uses stored width
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { canvasWidthPx.value = it.width } // capture measured width
                .pointerInput(state.gridSize, canvasWidthPx.value) {
                    detectTapGestures { tap ->
                        val gridSize = state.gridSize
                        val width = canvasWidthPx.value
                        if (gridSize <= 0 || width <= 0) return@detectTapGestures

                        val cellSize = width.toFloat() / gridSize
                        handleTap(
                            tap = tap,
                            cellSize = cellSize,
                            playerPos = state.playerPosition,
                            gridSize = gridSize,
                            onMove = viewModel::onEvent
                        )
                    }
                }
        ) {
            val gridSize = state.gridSize
            if (gridSize <= 0) return@Canvas // guard to avoid division by zero

            val cellSize = size.width / gridSize
            if (!cellSize.isFinite() || cellSize <= 0f) return@Canvas

            drawGrid(gridSize, cellSize)

            state.echoes.forEach { echo ->
                val elapsed = state.currentTime - echo.startTime
                val frameIndex = (elapsed / 16L).toInt()

                if (frameIndex in echo.frames.indices) {
                    drawEcho(
                        position = echo.frames[frameIndex].position,
                        cellSize = cellSize
                    )
                }
            }

            drawPlayer(state.playerPosition, cellSize)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawGrid(
    gridSize: Int,
    cellSize: Float
) {
    for (i in 0..gridSize) {
        // Vertical lines
        drawLine(
            color = Color.DarkGray,
            start = Offset(i * cellSize, 0f),
            end = Offset(i * cellSize, size.height)
        )

        // Horizontal lines
        drawLine(
            color = Color.DarkGray,
            start = Offset(0f, i * cellSize),
            end = Offset(size.width, i * cellSize)
        )
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawEcho(
    position: IntOffset,
    cellSize: Float
) {
    drawRect(
        color = Color(0xFF00FFD5).copy(alpha = 0.5f),
        topLeft = Offset(
            x = position.x * cellSize,
            y = position.y * cellSize
        ),
        size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
    )
}


private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPlayer(
    position: IntOffset,
    cellSize: Float
) {
    drawRect(
        color = Color.Cyan,
        topLeft = Offset(
            x = position.x * cellSize,
            y = position.y * cellSize
        ),
        size = androidx.compose.ui.geometry.Size(cellSize, cellSize)
    )
}

private fun handleTap(
    tap: Offset,
    cellSize: Float,
    playerPos: IntOffset,
    gridSize: Int,
    onMove: (GameEvent) -> Unit
) {
    if (cellSize <= 0f || gridSize <= 0) return

    val tappedX = (tap.x / cellSize).toInt()
    val tappedY = (tap.y / cellSize).toInt()

    if (tappedX !in 0 until gridSize || tappedY !in 0 until gridSize) return

    val dx = tappedX - playerPos.x
    val dy = tappedY - playerPos.y

    if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
        if (dx > 0) onMove(GameEvent.MoveRight)
        else if (dx < 0) onMove(GameEvent.MoveLeft)
    } else {
        if (dy > 0) onMove(GameEvent.MoveDown)
        else if (dy < 0) onMove(GameEvent.MoveUp)
    }
}
