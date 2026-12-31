package com.lumio.browser.ui.components

import android.view.SoundEffectConstants
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.lumio.browser.ui.theme.LocalVortexEffects
import com.lumio.browser.ui.theme.LocalVortexPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Observes Lifecycle so background animations pause cleanly whenever the app is not visible.
 */
@Composable
fun rememberIsAppResumed(): Boolean {
    val lifecycleOwner = LocalLifecycleOwner.current
    var resumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            resumed = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP, Lifecycle.Event.ON_DESTROY -> false
                else -> resumed
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return resumed
}

fun buildChamferedPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    cut: Float
): Path {
    val c = cut.coerceAtMost(minOf(right - left, bottom - top) * 0.45f)
    return Path().apply {
        moveTo(left + c, top)
        lineTo(right, top)
        lineTo(right, bottom - c)
        lineTo(right - c, bottom)
        lineTo(left, bottom)
        lineTo(left, top + c)
        close()
    }
}

/**
 * Angled cut-corner panel modifier with subtle neon outer glow and crisp border stroke.
 */
fun Modifier.vortexPanel(
    fillColor: Color,
    borderColor: Color,
    glowColor: Color = borderColor.copy(alpha = 0.28f),
    cutSize: Dp = 10.dp,
    borderWidth: Dp = 1.4.dp,
    glowEnabled: Boolean = true
): Modifier = this.drawBehind {
    val c = cutSize.toPx()
    val bw = borderWidth.toPx()
    val path = buildChamferedPath(0f, 0f, size.width, size.height, c)

    if (glowEnabled && glowColor.alpha > 0.01f) {
        drawPath(
            path = path,
            color = glowColor.copy(alpha = glowColor.alpha * 0.42f),
            style = Stroke(width = bw + 6.dp.toPx(), join = StrokeJoin.Miter)
        )
        drawPath(
            path = path,
            color = glowColor.copy(alpha = glowColor.alpha * 0.65f),
            style = Stroke(width = bw + 2.5.dp.toPx(), join = StrokeJoin.Miter)
        )
    }

    drawPath(path = path, color = fillColor)
    drawPath(path = path, color = borderColor, style = Stroke(width = bw, join = StrokeJoin.Miter))
}

/**
 * Deep obsidian black background with a faint animated neon grid and radial accent vignette.
 * Pauses automatically when effects are disabled or app is not visible.
 */
@Composable
fun VortexGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalVortexPalette.current
    val effects = LocalVortexEffects.current
    val isResumed = rememberIsAppResumed()
    val animate = effects.effectsEnabled && isResumed

    val drift = if (animate) {
        val infinite = rememberInfiniteTransition(label = "vortexGrid")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(7000, easing = LinearEasing), RepeatMode.Restart),
            label = "gridShift"
        ).value
    } else {
        0f
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = palette.background)

            // Subtle ambient neon glow wash from top center
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accent.copy(alpha = if (effects.effectsEnabled) 0.14f else 0.06f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.16f),
                    radius = maxOf(size.width, size.height) * 0.72f
                )
            )

            // Faint animated tactical grid
            val cell = 44.dp.toPx()
            val offsetY = drift * cell
            var y = -cell + offsetY
            while (y < size.height + cell) {
                drawLine(
                    color = palette.gridLine,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += cell
            }
            var x = 0f
            while (x < size.width + cell) {
                drawLine(
                    color = palette.gridLine,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += cell
            }
        }
        content()
    }
}

/**
 * Drifting ambient neon particles for the Home screen.
 * Pauses completely when effects are turned off or app is backgrounded.
 */
@Composable
fun VortexParticleDrift(
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    val effects = LocalVortexEffects.current
    val isResumed = rememberIsAppResumed()
    if (!effects.effectsEnabled) return

    val phase = if (isResumed) {
        val infinite = rememberInfiniteTransition(label = "vortexParticles")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(11000, easing = LinearEasing), RepeatMode.Restart),
            label = "particlePhase"
        ).value
    } else {
        0.25f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val count = 18
        for (i in 0 until count) {
            val seed = (i * 1.6180339).toFloat()
            val baseX = ((seed * 197f) % 100f) / 100f
            val baseY = ((seed * 313f) % 100f) / 100f
            val speed = 0.6f + (i % 4) * 0.25f
            val yFrac = (baseY - phase * speed + 10f) % 1f
            val xWobble = sin((phase * 2f * PI + i).toDouble()).toFloat() * 0.025f
            val px = ((baseX + xWobble).coerceIn(0.02f, 0.98f)) * size.width
            val py = yFrac * size.height
            val alpha = (0.18f + 0.35f * sin(yFrac * PI.toFloat()).coerceAtLeast(0f))
            val radius = (1.6f + (i % 3) * 1.1f).dp.toPx()

            drawCircle(
                color = palette.accent.copy(alpha = alpha * 0.35f),
                radius = radius * 2.4f,
                center = Offset(px, py)
            )
            drawCircle(
                color = palette.accent.copy(alpha = alpha),
                radius = radius,
                center = Offset(px, py)
            )
        }
    }
}

/**
 * Original geometric "V" Vortex emblem drawn on Canvas.
 */
@Composable
fun VortexLogoMark(
    modifier: Modifier = Modifier,
    spinning: Boolean = false
) {
    val palette = LocalVortexPalette.current
    val effects = LocalVortexEffects.current
    val isResumed = rememberIsAppResumed()
    val shouldSpin = spinning && effects.effectsEnabled && isResumed

    val angle = if (shouldSpin) {
        val infinite = rememberInfiniteTransition(label = "vortexSpin")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Restart),
            label = "spinAngle"
        ).value
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val outerR = minOf(w, h) * 0.44f

        // Swirling outer energy arcs
        rotate(degrees = angle, pivot = Offset(cx, cy)) {
            drawArc(
                color = palette.accent.copy(alpha = 0.25f),
                startAngle = 0f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(cx - outerR, cy - outerR),
                size = androidx.compose.ui.geometry.Size(outerR * 2f, outerR * 2f),
                style = Stroke(width = outerR * 0.14f, cap = StrokeCap.Butt)
            )
            drawArc(
                color = palette.accent.copy(alpha = 0.85f),
                startAngle = 20f,
                sweepAngle = 72f,
                useCenter = false,
                topLeft = Offset(cx - outerR, cy - outerR),
                size = androidx.compose.ui.geometry.Size(outerR * 2f, outerR * 2f),
                style = Stroke(width = outerR * 0.06f, cap = StrokeCap.Square)
            )
            drawArc(
                color = palette.accent.copy(alpha = 0.70f),
                startAngle = 200f,
                sweepAngle = 82f,
                useCenter = false,
                topLeft = Offset(cx - outerR * 0.88f, cy - outerR * 0.88f),
                size = androidx.compose.ui.geometry.Size(outerR * 1.76f, outerR * 1.76f),
                style = Stroke(width = outerR * 0.045f, cap = StrokeCap.Square)
            )
        }

        rotate(degrees = -angle * 1.4f, pivot = Offset(cx, cy)) {
            drawArc(
                color = palette.textPrimary.copy(alpha = 0.28f),
                startAngle = 120f,
                sweepAngle = 60f,
                useCenter = false,
                topLeft = Offset(cx - outerR * 0.72f, cy - outerR * 0.72f),
                size = androidx.compose.ui.geometry.Size(outerR * 1.44f, outerR * 1.44f),
                style = Stroke(width = outerR * 0.03f, cap = StrokeCap.Square)
            )
        }

        // Sharp faceted original "V" vortex center mark
        val vPath = Path().apply {
            moveTo(cx - outerR * 0.50f, cy - outerR * 0.36f)
            lineTo(cx - outerR * 0.24f, cy - outerR * 0.36f)
            lineTo(cx, cy + outerR * 0.16f)
            lineTo(cx + outerR * 0.24f, cy - outerR * 0.36f)
            lineTo(cx + outerR * 0.50f, cy - outerR * 0.36f)
            lineTo(cx + outerR * 0.08f, cy + outerR * 0.50f)
            lineTo(cx - outerR * 0.08f, cy + outerR * 0.50f)
            close()
        }
        drawPath(
            path = vPath,
            color = palette.accent.copy(alpha = 0.35f),
            style = Stroke(width = outerR * 0.14f, join = StrokeJoin.Miter)
        )
        drawPath(
            path = vPath,
            brush = Brush.linearGradient(
                colors = listOf(palette.textPrimary, palette.accent),
                start = Offset(cx, cy - outerR * 0.36f),
                end = Offset(cx, cy + outerR * 0.50f)
            )
        )
        drawPath(
            path = vPath,
            color = palette.accent,
            style = Stroke(width = outerR * 0.035f, join = StrokeJoin.Miter)
        )
    }
}

/**
 * Glowing neon page-load bar placed directly under the address bar when pages load.
 */
@Composable
fun VortexLoadBar(
    progress: Int,
    modifier: Modifier = Modifier
) {
    val palette = LocalVortexPalette.current
    val effects = LocalVortexEffects.current
    val fraction = (progress / 100f).coerceIn(0.06f, 1f)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(3.dp)
    ) {
        drawRect(color = palette.surfaceStroke.copy(alpha = 0.45f))
        val fillW = size.width * fraction
        if (effects.effectsEnabled) {
            drawRect(
                color = palette.accent.copy(alpha = 0.35f),
                topLeft = Offset(0f, -2.dp.toPx()),
                size = androidx.compose.ui.geometry.Size(fillW, size.height + 4.dp.toPx())
            )
        }
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(palette.accent.copy(alpha = 0.65f), palette.accent, palette.textPrimary),
                endX = fillW.coerceAtLeast(1f)
            ),
            size = androidx.compose.ui.geometry.Size(fillW, size.height)
        )
        if (effects.effectsEnabled) {
            drawCircle(
                color = palette.textPrimary,
                radius = 3.5.dp.toPx(),
                center = Offset(fillW, size.height * 0.5f)
            )
        }
    }
}

@Composable
fun VortexButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 48.dp,
    pulse: Boolean = false
) {
    val palette = LocalVortexPalette.current
    val effects = LocalVortexEffects.current
    val isResumed = rememberIsAppResumed()
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "vortexBtnScale"
    )
    val pulseGlow = if (pulse && effects.effectsEnabled && isResumed && enabled) {
        val inf = rememberInfiniteTransition(label = "btnPulse")
        inf.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.72f,
            animationSpec = infiniteRepeatable(tween(1300), RepeatMode.Reverse),
            label = "pulseVal"
        ).value
    } else {
        if (pressed) 0.68f else 0.30f
    }

    val fill = containerColor ?: if (accent) palette.accent else palette.surfaceElevated
    val fg = contentColor ?: if (accent) palette.onAccent else palette.textPrimary
    val border = if (accent) palette.accent else palette.surfaceStroke

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(height)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .vortexPanel(
                fillColor = fill,
                borderColor = border,
                glowColor = palette.accent.copy(alpha = pulseGlow),
                cutSize = 10.dp,
                borderWidth = 1.4.dp,
                glowEnabled = effects.effectsEnabled && (accent || pressed)
            )
            .clip(CutCornerShape(topStart = 10.dp, bottomEnd = 10.dp))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    if (effects.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (effects.soundsEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                    onClick()
                }
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun VortexIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    enabled: Boolean = true,
    visualSize: Dp = 40.dp
) {
    val palette = LocalVortexPalette.current
    val effects = LocalVortexEffects.current
    val haptics = LocalHapticFeedback.current
    val view = LocalView.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessHigh),
        label = "vortexIconScale"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = {
                    if (effects.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (effects.soundsEnabled) view.playSoundEffect(SoundEffectConstants.CLICK)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                    alpha = if (enabled) 1f else 0.35f
                }
                .vortexPanel(
                    fillColor = if (highlighted) palette.accentSoft else palette.surfaceElevated,
                    borderColor = if (highlighted || pressed) palette.accent else palette.surfaceStroke,
                    glowColor = palette.accent.copy(alpha = if (pressed) 0.70f else 0.35f),
                    cutSize = 8.dp,
                    borderWidth = 1.2.dp,
                    glowEnabled = effects.effectsEnabled && (highlighted || pressed)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (highlighted) palette.accent else palette.textPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
