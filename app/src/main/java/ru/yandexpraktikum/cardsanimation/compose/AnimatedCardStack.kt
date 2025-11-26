package ru.yandexpraktikum.cardsanimation.compose

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import ru.yandexpraktikum.cardsanimation.model.CardData
import kotlin.math.abs

/**
 * Метод для вычисления поворота карты в конкретной позиции
 */
fun calculateCardRotation(
    cardIndex: Int,
    cardCount: Int,
    isRotated: Boolean
): Float {
    if (cardCount <= 1) return 0f

    return if (isRotated) {
        val angleStep = 180f / (cardCount - 1)
        90f - (cardIndex * angleStep)
    } else {
        val angleStep = 45f / (cardCount - 1)
        22.5f - (cardIndex * angleStep)
    }
}

enum class MovementDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT
}

@Composable
fun AnimatedCardStack(cards: List<CardData>) {
    val cardCount = cards.size
    var isRotated by remember { mutableStateOf(false) }

    var cardsList by remember { mutableStateOf(cards) }

    var movementDirection = MovementDirection.UP

    Box(
        modifier = Modifier
            .pointerInput(isRotated) {
                detectDragGestures(
                    onDragEnd = {
                        when (movementDirection) {
                            MovementDirection.UP -> {
                                isRotated = true
                            }

                            MovementDirection.DOWN -> {
                                isRotated = false
                            }

                            else -> {
                                if (isRotated.not())
                                    cardsList = reorderCards(cardsList)
                            }
                        }
                    },
                    onDrag = { change, dragAmount ->
                        movementDirection = if (abs(dragAmount.x) < abs(dragAmount.y)) {
                            if (dragAmount.y > 0)
                                MovementDirection.DOWN
                            else
                                MovementDirection.UP
                        } else
                            if (dragAmount.x > 0)
                                MovementDirection.RIGHT
                            else
                                MovementDirection.LEFT
                        change.consume()
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        cardsList.forEachIndexed { i, cardData ->
            key(cardData.imageResId) {
                val targetRotation = calculateCardRotation(i, cardCount, isRotated)

                AnimatedCard(
                    cardIndex = i,
                    targetRotation = targetRotation,
                    cardData = cardData
                    // TODO: [Задание 5] Здесь добавьте параметры анимации карты
                )
            }
        }

    }
}

// Простая функция перестановки карт
fun reorderCards(cards: List<CardData>): List<CardData> {
    return cards.drop(1) + cards.first()
}