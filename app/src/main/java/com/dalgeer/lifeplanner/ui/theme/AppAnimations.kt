package com.dalgeer.lifeplanner.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Smooth GPU-accelerated staggered entrance animation (fade + gentle upward slide).
 * Keeps total entrance snappy (~450ms) so screens feel fluid and responsive.
 */
@Composable
fun StaggeredFadeSlideIn(
    index: Int,
    modifier: Modifier = Modifier,
    stepDelayMs: Int = 45,
    durationMs: Int = 340,
    slideOffset: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val initialOffsetPx = remember(slideOffset, density) { with(density) { slideOffset.toPx() } }
    val alpha = remember { Animatable(0f) }
    val translationY = remember { Animatable(initialOffsetPx) }

    LaunchedEffect(Unit) {
        val delayMs = (index.coerceAtMost(8) * stepDelayMs).toLong()
        if (delayMs > 0L) delay(delayMs)
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
            )
        }
        launch {
            translationY.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = durationMs, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.translationY = translationY.value
        }
    ) {
        content()
    }
}

/**
 * Tactile spring press-scale modifier for interactive cards, pills, and action buttons.
 */
fun Modifier.pressScaleClickable(
    pressedScale: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pressScaleAnim"
    )

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
}
