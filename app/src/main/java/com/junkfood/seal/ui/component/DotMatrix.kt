package com.junkfood.seal.ui.component

import kotlin.math.abs
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.LinearEasing
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Dot grid; dots near a touch shift away and turn signal red. Redraws only on touch. */
fun Modifier.dotMatrix(spacing: Dp = 18.dp, radius: Dp = 1.05.dp, reach: Dp = 90.dp, active: Boolean = false): Modifier =
    composed {
        var touch by remember { mutableStateOf(Offset.Unspecified) }
        val base = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.09f)
        val signal = MaterialTheme.colorScheme.tertiary
        // Animation exists only while active, so an idle screen draws nothing new
        val pulse =
            if (active)
                rememberInfiniteTransition(label = "dots")
                    .animateFloat(0f, 1f, infiniteRepeatable(tween(1800, easing = LinearEasing)), "pulse")
            else null
        pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        // Initial pass, never consumed: scrolling and clicks still work
                        val change = awaitPointerEvent(PointerEventPass.Initial).changes.first()
                        touch = if (change.pressed) change.position else Offset.Unspecified
                    }
                }
            }
            .drawBehind {
                val step = spacing.toPx()
                val range = reach.toPx()
                var x = step / 2
                while (x < size.width) {
                    var y = step / 2
                    while (y < size.height) {
                        var p = Offset(x, y)
                        var color = base
                        if (touch != Offset.Unspecified) {
                            val d = p - touch
                            val dist = d.getDistance()
                            if (dist > 0f && dist < range) {
                                val force = 1f - dist / range
                                p += d / dist * (force * step / 3)
                                color = signal.copy(alpha = 0.15f + 0.6f * force)
                            }
                        }
                        pulse?.value?.let { t ->
                            val ring = abs((Offset(x, y) - center).getDistance() - t * size.maxDimension)
                            if (ring < step) color = signal.copy(alpha = 0.6f * (1f - t))
                        }
                        drawCircle(color, radius.toPx(), p)
                        y += step
                    }
                    x += step
                }
            }
    }
