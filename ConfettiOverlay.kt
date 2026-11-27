package com.example.itnote

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    val xFraction: Float,      // Начальная позиция по ширине (0f..1f)
    val startYOffset: Float,   // Начальное смещение выше экрана
    val speedMultiplier: Float,// Индивидуальная скорость падения
    val wobblePhase: Float,    // Фаза покачивания из стороны в сторону
    val rotationSpeed: Float,  // Скорость вращения
    val width: Float,
    val height: Float,
    val color: Color
)

@Composable
fun ConfettiOverlay(
    triggerKey: Any?,
    modifier: Modifier = Modifier
) {
    if (triggerKey == null) return

    val colors = remember {
        listOf(
            Color(0xFF5682FB), // Фирменный голубой
            Color(0xFFFF6B6B), // Коралловый
            Color(0xFFFFD93D), // Желтый
            Color(0xFF6BCB77), // Зеленый
            Color(0xFFA66CFF), // Фиолетовый
            Color(0xFF4D96FF)  // Небесно-синий
        )
    }

    // Генерируем 80 частиц конфетти при каждом новом срабатывании
    val pieces = remember(triggerKey) {
        List(80) {
            ConfettiPiece(
                xFraction = Random.nextFloat(),
                startYOffset = -Random.nextFloat() * 450f - 20f,
                speedMultiplier = 0.75f + Random.nextFloat() * 0.7f,
                wobblePhase = Random.nextFloat() * 6.28f,
                rotationSpeed = (Random.nextFloat() - 0.5f) * 720f,
                width = 12f + Random.nextFloat() * 12f,
                height = 7f + Random.nextFloat() * 8f,
                color = colors.random()
            )
        }
    }

    var startAnimation by remember(triggerKey) { mutableStateOf(false) }

    LaunchedEffect(triggerKey) {
        startAnimation = true
    }

    val progress by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(durationMillis = 3200, easing = LinearEasing),
        label = "confetti_fall"
    )

    if (progress < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            pieces.forEach { piece ->
                // Вычисляем текущую координату Y (падение сверху вниз)
                val currentY = piece.startYOffset + progress * (canvasHeight + 550f) * piece.speedMultiplier
                // Плавное покачивание по горизонтали
                val sway = sin(progress * 10f + piece.wobblePhase) * 35f
                val currentX = piece.xFraction * canvasWidth + sway
                val rotation = progress * piece.rotationSpeed

                if (currentY in -50f..(canvasHeight + 50f)) {
                    withTransform({
                        translate(left = currentX, top = currentY)
                        rotate(degrees = rotation, pivot = Offset(piece.width / 2f, piece.height / 2f))
                    }) {
                        drawRect(
                            color = piece.color,
                            size = Size(piece.width, piece.height)
                        )
                    }
                }
            }
        }
    }
}
