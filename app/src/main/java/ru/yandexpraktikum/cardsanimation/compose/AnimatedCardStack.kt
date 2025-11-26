package ru.yandexpraktikum.cardsanimation.compose

import android.util.Log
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

data class CardSwapAnimationState(
    val isAnimating: Boolean = false,
    val animationStep: Int = 0,
    val animatedCardData: CardData = CardData(0)
)

@Composable
fun AnimatedCardStack(cards: List<CardData>) {
    val cardCount = cards.size
    var isRotated by remember { mutableStateOf(false) }

    var cardsList by remember { mutableStateOf(cards) }

    var animationState by remember { mutableStateOf(CardSwapAnimationState()) }

    var movementDirection = MovementDirection.UP

    Box(
        modifier = Modifier
            .pointerInput(isRotated) {
                detectDragGestures(
                    onDragEnd = {
                        Log.d(
                            "mlvc",
                            animationState.isAnimating.not()
                                .toString() + animationState.animationStep
                        )
                        Log.d("mlvc", movementDirection.name)

                        if (animationState.isAnimating.not())
                            when (movementDirection) {
                                MovementDirection.UP -> {
                                    isRotated = true
                                }

                                MovementDirection.DOWN -> {
                                    isRotated = false
                                }

                                else -> {
                                    if (isRotated.not()) {
                                        animationState =
                                            CardSwapAnimationState(
                                                true,
                                                1,
                                                cardsList[0]
                                            )
                                    }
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
                val shouldAnimate = cardData == animationState.animatedCardData
                AnimatedCard(
                    cardIndex = i,
                    targetRotation = targetRotation,
                    cardData = cardData,
                    isAnimating = shouldAnimate,
                    animationStep = animationState.animationStep,
                    onAnimationStepComplete = { step ->
                        if (
                            shouldAnimate
                        ) {
                            when (step) {
                                1 -> animationState = CardSwapAnimationState(
                                    true, 2,
                                    animationState.animatedCardData
                                )

                                2 -> {
                                    cardsList = reorderCards(cardsList)
                                    animationState = CardSwapAnimationState(
                                        true, 3,
                                        animationState.animatedCardData
                                    )
                                }

                                3 -> animationState = CardSwapAnimationState()
                            }
                        }
                    },
                    finalRotation = calculateCardRotation(i, cardCount, false)
                )
            }
        }

    }
}

// Простая функция перестановки карт
fun reorderCards(cards: List<CardData>): List<CardData> {
    return cards.drop(1) + cards.first()
}