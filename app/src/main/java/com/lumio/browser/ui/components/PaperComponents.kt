package com.lumio.browser.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumio.browser.data.MascotMood
import com.lumio.browser.ui.theme.LocalPaperPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates a subtle deterministic hand-drawn wobbly rounded-rectangle path so
 * outlines feel cut with scissors and inked by hand without jittering per frame.
 */
fun buildWobblyRectPath(
    left: Float,
    top: Float,
    right: Float,
    bottom: Float,
    radius: Float,
    wobbleAmp: Float,
    seed: Int
): Path {
    val path = Path()
    val w = (right - left).coerceAtLeast(1f)
    val h = (bottom - top).coerceAtLeast(1f)
    val r = radius.coerceAtMost(minOf(w, h) * 0.45f)

    fun j(i: Int, scale: Float = 1f): Float {
        val raw = sin((seed * 19.37 + i * 7.13).toDouble()) * cos((seed * 5.91 + i * 3.17).toDouble())
        return raw.toFloat() * wobbleAmp * scale
    }

    path.moveTo(left + r, top + j(1))
    // Top edge
    val topMidX = (left + right) * 0.5f
    path.quadraticTo(topMidX, top + j(2, 1.3f), right - r, top + j(3))
    // Top-right corner
    path.quadraticTo(right + j(4, 0.7f), top + j(5, 0.7f), right + j(6), top + r)
    // Right edge
    val rightMidY = (top + bottom) * 0.5f
    path.quadraticTo(right + j(7, 1.3f), rightMidY, right + j(8), bottom - r)
    // Bottom-right corner
    path.quadraticTo(right + j(9, 0.7f), bottom + j(10, 0.7f), right - r, bottom + j(11))
    // Bottom edge
    path.quadraticTo(topMidX, bottom + j(12, 1.3f), left + r, bottom + j(13))
    // Bottom-left corner
    path.quadraticTo(left + j(14, 0.7f), bottom + j(15, 0.7f), left + j(16), bottom - r)
    // Left edge
    path.quadraticTo(left + j(17, 1.3f), rightMidY, left + j(18), top + r)
    // Top-left corner
    path.quadraticTo(left + j(19, 0.7f), top + j(20, 0.7f), left + r, top + j(1))
    path.close()
    return path
}

/**
 * Draws a cream or black paper surface with subtle procedural grain fibers & dots.
 */
@Composable
fun PaperGrainBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalPaperPalette.current
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = palette.background)
            val grainColor = palette.grain.copy(alpha = if (palette.isDark) 0.055f else 0.075f)
            val fiberColor = palette.grain.copy(alpha = if (palette.isDark) 0.04f else 0.06f)
            val stepX = 56f
            val stepY = 56f
            var row = 0
            var y = 18f
            while (y < size.height) {
                var col = 0
                var x = (if (row % 2 == 0) 14f else 38f)
                while (x < size.width) {
                    val hash = ((row * 73856093) xor (col * 19349663))
                    val dx = ((hash and 31) - 15).toFloat()
                    val dy = (((hash shr 5) and 31) - 15).toFloat()
                    val px = x + dx
                    val py = y + dy
                    if ((hash and 3) == 0) {
                        val len = 6f + (hash and 7).toFloat()
                        val angle = ((hash shr 10) and 63) / 63f * PI.toFloat()
                        drawLine(
                            color = fiberColor,
                            start = Offset(px, py),
                            end = Offset(px + cos(angle) * len, py + sin(angle) * len),
                            strokeWidth = 1.2f,
                            cap = StrokeCap.Round
                        )
                    } else {
                        val r = 0.9f + ((hash shr 12) and 3) * 0.35f
                        drawCircle(
                            color = grainColor,
                            radius = r,
                            center = Offset(px, py)
                        )
                    }
                    col++
                    x += stepX
                }
                row++
                y += stepY
            }
        }
        content()
    }
}

/**
 * Hand-drawn cut-paper box modifier with flat offset shadow, solid fill, and wobbly ink outline.
 */
fun Modifier.paperCutout(
    fillColor: Color,
    outlineColor: Color,
    shadowColor: Color,
    cornerRadius: Dp = 14.dp,
    borderWidth: Dp = 2.dp,
    shadowOffsetX: Dp = 4.dp,
    shadowOffsetY: Dp = 4.dp,
    wobble: Dp = 1.2.dp,
    seed: Int = 1
): Modifier = this.drawBehind {
    val ox = shadowOffsetX.toPx()
    val oy = shadowOffsetY.toPx()
    val bw = borderWidth.toPx()
    val cr = cornerRadius.toPx()
    val wb = wobble.toPx()
    val right = (size.width - ox).coerceAtLeast(bw * 2f)
    val bottom = (size.height - oy).coerceAtLeast(bw * 2f)

    if (ox > 0f || oy > 0f) {
        val shadowPath = buildWobblyRectPath(ox, oy, right + ox, bottom + oy, cr, wb * 0.8f, seed + 3)
        drawPath(path = shadowPath, color = shadowColor.copy(alpha = 0.92f))
    }
    val cardPath = buildWobblyRectPath(0f, 0f, right, bottom, cr, wb, seed)
    drawPath(path = cardPath, color = fillColor)
    drawPath(
        path = cardPath,
        color = outlineColor,
        style = Stroke(width = bw, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * Flat offset-shadow cutout modifier that occupies the full bounds (padding handled cleanly outside).
 */
fun Modifier.paperCardSurface(
    fillColor: Color,
    outlineColor: Color,
    shadowColor: Color,
    cornerRadius: Dp = 16.dp,
    borderWidth: Dp = 2.dp,
    shadowOffsetX: Dp = 3.5.dp,
    shadowOffsetY: Dp = 3.5.dp,
    wobble: Dp = 1.2.dp,
    seed: Int = 1
): Modifier = this.drawBehind {
    val ox = shadowOffsetX.toPx()
    val oy = shadowOffsetY.toPx()
    val bw = borderWidth.toPx()
    val cr = cornerRadius.toPx()
    val wb = wobble.toPx()

    if (ox != 0f || oy != 0f) {
        val shadowPath = buildWobblyRectPath(ox, oy, size.width + ox, size.height + oy, cr, wb * 0.7f, seed + 5)
        drawPath(path = shadowPath, color = shadowColor)
    }
    val bodyPath = buildWobblyRectPath(0f, 0f, size.width, size.height, cr, wb, seed)
    drawPath(path = bodyPath, color = fillColor)
    drawPath(
        path = bodyPath,
        color = outlineColor,
        style = Stroke(width = bw, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

/**
 * Squashes slightly when tapped and springs back playfully.
 */
@Composable
fun Modifier.squashClickable(
    enabled: Boolean = true,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleX by animateFloatAsState(
        targetValue = if (pressed && enabled) 1.045f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "squashX"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "squashY"
    )
    return this
        .graphicsLayer {
            this.scaleX = scaleX
            this.scaleY = scaleY
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            role = Role.Button,
            onClick = onClick
        )
}

/**
 * Decorative pastel washi tape strip with torn zig-zag edges and subtle diagonal stripes.
 */
@Composable
fun WashiTape(
    color: Color,
    modifier: Modifier = Modifier,
    width: Dp = 56.dp,
    height: Dp = 16.dp,
    rotation: Float = -6f
) {
    val palette = LocalPaperPalette.current
    Canvas(
        modifier = modifier
            .width(width)
            .height(height)
            .rotate(rotation)
    ) {
        val w = size.width
        val h = size.height
        val teeth = 3
        val step = h / teeth
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(w, 0f)
            var i = 0
            while (i < teeth) {
                lineTo(w - 3.5f, i * step + step * 0.5f)
                lineTo(w, (i + 1) * step)
                i++
            }
            lineTo(0f, h)
            i = teeth
            while (i > 0) {
                lineTo(3.5f, i * step - step * 0.5f)
                lineTo(0f, (i - 1) * step)
                i--
            }
            close()
        }
        drawPath(path = path, color = color.copy(alpha = palette.tapeAlpha))
        // Subtle diagonal paper-tape stripes
        val stripeColor = Color.White.copy(alpha = if (palette.isDark) 0.16f else 0.30f)
        var sx = -h
        while (sx < w + h) {
            drawLine(
                color = stripeColor,
                start = Offset(sx, h),
                end = Offset(sx + h * 0.65f, 0f),
                strokeWidth = 3f
            )
            sx += 11f
        }
        drawPath(
            path = path,
            color = palette.ink.copy(alpha = 0.25f),
            style = Stroke(width = 1.2f, join = StrokeJoin.Round)
        )
    }
}

@Composable
fun PaperButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalPaperPalette.current.yellow,
    contentColor: Color = LocalPaperPalette.current.onPastel,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    seed: Int = 2,
    height: Dp = 48.dp
) {
    val palette = LocalPaperPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleX by animateFloatAsState(
        targetValue = if (pressed && enabled) 1.045f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessHigh),
        label = "btnSquashX"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessHigh),
        label = "btnSquashY"
    )
    val shadowShift = if (pressed && enabled) 1.dp else 3.5.dp

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(height)
            .graphicsLayer {
                this.scaleX = scaleX
                this.scaleY = scaleY
                alpha = if (enabled) 1f else 0.55f
            }
            .paperCardSurface(
                fillColor = containerColor,
                outlineColor = palette.ink,
                shadowColor = palette.shadow,
                cornerRadius = 14.dp,
                borderWidth = 2.dp,
                shadowOffsetX = shadowShift,
                shadowOffsetY = shadowShift,
                wobble = 1.1.dp,
                seed = seed
            )
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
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
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PaperIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = LocalPaperPalette.current.surface,
    contentColor: Color = LocalPaperPalette.current.ink,
    enabled: Boolean = true,
    visualSize: Dp = 38.dp,
    seed: Int = 7
) {
    val palette = LocalPaperPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scaleX by animateFloatAsState(
        targetValue = if (pressed && enabled) 1.07f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessHigh),
        label = "iconSquashX"
    )
    val scaleY by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessHigh),
        label = "iconSquashY"
    )

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(visualSize)
                .graphicsLayer {
                    this.scaleX = scaleX
                    this.scaleY = scaleY
                    alpha = if (enabled) 1f else 0.40f
                }
                .paperCardSurface(
                    fillColor = containerColor,
                    outlineColor = palette.ink,
                    shadowColor = palette.shadow,
                    cornerRadius = 11.dp,
                    borderWidth = 1.8.dp,
                    shadowOffsetX = if (pressed && enabled) 0.5.dp else 2.2.dp,
                    shadowOffsetY = if (pressed && enabled) 0.5.dp else 2.2.dp,
                    wobble = 0.8.dp,
                    seed = seed
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * Original Paper Browser mascot: a cute sheet of paper with a folded dog-ear corner,
 * two blinking eyes, rosy cheeks, and a small smile.
 * When [isFoldingPlane] is true, smoothly morphs/folds into a gliding paper plane!
 */
@Composable
fun PaperMascot(
    modifier: Modifier = Modifier,
    mood: MascotMood = MascotMood.HAPPY,
    isFoldingPlane: Boolean = false
) {
    val palette = LocalPaperPalette.current
    val foldProgress by animateFloatAsState(
        targetValue = if (isFoldingPlane) 1f else 0f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "mascotFold"
    )

    val infinite = rememberInfiniteTransition(label = "mascotIdle")
    val bob by infinite.animateFloat(
        initialValue = -3f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "mascotBob"
    )
    val tilt by infinite.animateFloat(
        initialValue = -3.2f,
        targetValue = 3.2f,
        animationSpec = infiniteRepeatable(tween(2900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "mascotTilt"
    )
    val glide by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "planeGlide"
    )
    val blinkPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3800), RepeatMode.Restart),
        label = "mascotBlink"
    )
    val isBlinking = blinkPhase > 0.94f && mood == MascotMood.HAPPY

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeW = (minOf(w, h) * 0.042f).coerceIn(2.2f, 8f)

        // Draw sheet character fading/morphing out while folding into paper plane
        if (foldProgress < 0.98f) {
            val sheetAlpha = (1f - foldProgress * 1.15f).coerceIn(0f, 1f)
            val sheetScaleX = 1f - foldProgress * 0.35f
            val sheetScaleY = 1f - foldProgress * 0.2f
            withTransform({
                translate(top = bob * (1f - foldProgress))
                rotate(degrees = tilt * (1f - foldProgress) - foldProgress * 18f)
                scale(scaleX = sheetScaleX, scaleY = sheetScaleY)
            }) {
                drawPaperSheetCharacter(
                    w = w,
                    h = h,
                    strokeW = strokeW,
                    paperColor = palette.mascotPaper.copy(alpha = sheetAlpha),
                    foldColor = palette.mascotFold.copy(alpha = sheetAlpha),
                    inkColor = palette.ink.copy(alpha = sheetAlpha),
                    shadowColor = palette.shadow.copy(alpha = sheetAlpha),
                    cheekColor = palette.mascotCheek.copy(alpha = sheetAlpha),
                    tapeColor = palette.sky.copy(alpha = palette.tapeAlpha * sheetAlpha),
                    mood = mood,
                    isBlinking = isBlinking,
                    foldExtra = foldProgress
                )
            }
        }

        // Draw paper plane gliding in as sheet folds
        if (foldProgress > 0.05f) {
            val planeAlpha = ((foldProgress - 0.1f) * 1.2f).coerceIn(0f, 1f)
            val planeScale = 0.55f + foldProgress * 0.45f
            withTransform({
                translate(left = glide * foldProgress, top = -bob * foldProgress * 1.4f)
                rotate(degrees = -10f + bob * 1.5f)
                scale(scaleX = planeScale, scaleY = planeScale)
            }) {
                drawPaperPlane(
                    w = w,
                    h = h,
                    strokeW = strokeW,
                    paperColor = palette.mascotPaper.copy(alpha = planeAlpha),
                    foldColor = palette.mascotFold.copy(alpha = planeAlpha),
                    accentColor = palette.sky.copy(alpha = planeAlpha),
                    inkColor = palette.ink.copy(alpha = planeAlpha),
                    shadowColor = palette.shadow.copy(alpha = planeAlpha * 0.85f)
                )
            }
        }
    }
}

private fun DrawScope.drawPaperSheetCharacter(
    w: Float,
    h: Float,
    strokeW: Float,
    paperColor: Color,
    foldColor: Color,
    inkColor: Color,
    shadowColor: Color,
    cheekColor: Color,
    tapeColor: Color,
    mood: MascotMood,
    isBlinking: Boolean,
    foldExtra: Float
) {
    val left = w * 0.16f
    val right = w * 0.84f
    val top = h * 0.12f
    val bottom = h * 0.88f
    val foldSize = (w * 0.21f) * (1f + foldExtra * 0.55f)
    val ox = w * 0.055f
    val oy = h * 0.055f

    fun sheetPath(dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
        moveTo(left + dx + w * 0.03f, top + dy)
        quadraticTo((left + right) * 0.46f + dx, top + dy - h * 0.01f, right - foldSize + dx, top + dy)
        lineTo(right + dx, top + foldSize + dy)
        quadraticTo(right + dx + w * 0.012f, (top + bottom) * 0.5f + dy, right + dx, bottom - h * 0.03f + dy)
        quadraticTo(right + dx, bottom + dy, right - w * 0.03f + dx, bottom + dy)
        quadraticTo((left + right) * 0.5f + dx, bottom + dy + h * 0.012f, left + w * 0.03f + dx, bottom + dy)
        quadraticTo(left + dx, bottom + dy, left + dx, bottom - h * 0.03f + dy)
        quadraticTo(left + dx - w * 0.012f, (top + bottom) * 0.5f + dy, left + dx, top + h * 0.03f + dy)
        quadraticTo(left + dx, top + dy, left + dx + w * 0.03f, top + dy)
        close()
    }

    // Offset shadow
    drawPath(path = sheetPath(ox, oy), color = shadowColor)

    // Main paper body
    val body = sheetPath()
    drawPath(path = body, color = paperColor)
    drawPath(
        path = body,
        color = inkColor,
        style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Subtle folded corner underside shadow
    val foldShadow = Path().apply {
        moveTo(right - foldSize, top)
        lineTo(right - foldSize - w * 0.025f, top + foldSize + h * 0.025f)
        lineTo(right, top + foldSize)
        close()
    }
    drawPath(path = foldShadow, color = foldColor.copy(alpha = foldColor.alpha * 0.65f))

    // Dog-ear folded corner flap
    val ear = Path().apply {
        moveTo(right - foldSize, top)
        quadraticTo(right - foldSize, top + foldSize * 0.92f, right - foldSize + w * 0.02f, top + foldSize)
        lineTo(right, top + foldSize)
        close()
    }
    drawPath(path = ear, color = foldColor)
    drawPath(
        path = ear,
        color = inkColor,
        style = Stroke(width = strokeW * 0.92f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    // Tiny washi tape at top-left
    rotate(degrees = -32f, pivot = Offset(left + w * 0.08f, top + h * 0.08f)) {
        drawRoundRect(
            color = tapeColor,
            topLeft = Offset(left - w * 0.05f, top + h * 0.01f),
            size = Size(w * 0.25f, h * 0.09f),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }

    // Rosy cheeks
    val eyeY = h * 0.50f
    val leftEyeX = w * 0.36f
    val rightEyeX = w * 0.64f
    val eyeR = w * 0.042f

    if (mood == MascotMood.HAPPY || mood == MascotMood.CURIOUS) {
        drawOval(
            color = cheekColor.copy(alpha = cheekColor.alpha * 0.85f),
            topLeft = Offset(leftEyeX - w * 0.09f, eyeY + h * 0.045f),
            size = Size(w * 0.11f, h * 0.06f)
        )
        drawOval(
            color = cheekColor.copy(alpha = cheekColor.alpha * 0.85f),
            topLeft = Offset(rightEyeX - w * 0.02f, eyeY + h * 0.045f),
            size = Size(w * 0.11f, h * 0.06f)
        )
    }

    // Eyes
    when (mood) {
        MascotMood.HAPPY -> {
            if (isBlinking) {
                drawLine(inkColor, Offset(leftEyeX - eyeR, eyeY), Offset(leftEyeX + eyeR, eyeY), strokeW * 0.85f, StrokeCap.Round)
                drawLine(inkColor, Offset(rightEyeX - eyeR, eyeY), Offset(rightEyeX + eyeR, eyeY), strokeW * 0.85f, StrokeCap.Round)
            } else {
                drawCircle(inkColor, eyeR, Offset(leftEyeX, eyeY))
                drawCircle(inkColor, eyeR, Offset(rightEyeX, eyeY))
                // Eye sparkle
                drawCircle(paperColor, eyeR * 0.30f, Offset(leftEyeX - eyeR * 0.28f, eyeY - eyeR * 0.28f))
                drawCircle(paperColor, eyeR * 0.30f, Offset(rightEyeX - eyeR * 0.28f, eyeY - eyeR * 0.28f))
            }
        }
        MascotMood.CURIOUS -> {
            drawCircle(inkColor, eyeR * 1.08f, Offset(leftEyeX, eyeY))
            drawCircle(inkColor, eyeR * 0.82f, Offset(rightEyeX, eyeY + h * 0.01f))
            drawCircle(paperColor, eyeR * 0.30f, Offset(leftEyeX - eyeR * 0.25f, eyeY - eyeR * 0.25f))
        }
        MascotMood.SAD -> {
            drawCircle(inkColor, eyeR * 0.92f, Offset(leftEyeX, eyeY))
            drawCircle(inkColor, eyeR * 0.92f, Offset(rightEyeX, eyeY))
            // Droopy eyebrows
            drawLine(inkColor, Offset(leftEyeX - eyeR * 1.4f, eyeY - eyeR * 1.7f), Offset(leftEyeX + eyeR, eyeY - eyeR * 2.1f), strokeW * 0.7f, StrokeCap.Round)
            drawLine(inkColor, Offset(rightEyeX - eyeR, eyeY - eyeR * 2.1f), Offset(rightEyeX + eyeR * 1.4f, eyeY - eyeR * 1.7f), strokeW * 0.7f, StrokeCap.Round)
        }
        MascotMood.OFFLINE -> {
            val d = eyeR * 1.05f
            drawLine(inkColor, Offset(leftEyeX - d, eyeY - d), Offset(leftEyeX + d, eyeY + d), strokeW * 0.8f, StrokeCap.Round)
            drawLine(inkColor, Offset(leftEyeX + d, eyeY - d), Offset(leftEyeX - d, eyeY + d), strokeW * 0.8f, StrokeCap.Round)
            drawLine(inkColor, Offset(rightEyeX - d, eyeY - d), Offset(rightEyeX + d, eyeY + d), strokeW * 0.8f, StrokeCap.Round)
            drawLine(inkColor, Offset(rightEyeX + d, eyeY - d), Offset(rightEyeX - d, eyeY + d), strokeW * 0.8f, StrokeCap.Round)
        }
    }

    // Mouth
    val mouthY = eyeY + h * 0.085f
    val mouthPath = Path()
    when (mood) {
        MascotMood.HAPPY -> {
            mouthPath.moveTo(w * 0.44f, mouthY)
            mouthPath.quadraticTo(w * 0.50f, mouthY + h * 0.055f, w * 0.56f, mouthY)
            drawPath(mouthPath, inkColor, style = Stroke(strokeW * 0.85f, cap = StrokeCap.Round))
        }
        MascotMood.CURIOUS -> {
            drawCircle(inkColor, w * 0.028f, Offset(w * 0.50f, mouthY + h * 0.015f), style = Stroke(strokeW * 0.78f))
        }
        MascotMood.SAD, MascotMood.OFFLINE -> {
            mouthPath.moveTo(w * 0.43f, mouthY + h * 0.045f)
            mouthPath.quadraticTo(w * 0.50f, mouthY - h * 0.015f, w * 0.57f, mouthY + h * 0.045f)
            drawPath(mouthPath, inkColor, style = Stroke(strokeW * 0.82f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawPaperPlane(
    w: Float,
    h: Float,
    strokeW: Float,
    paperColor: Color,
    foldColor: Color,
    accentColor: Color,
    inkColor: Color,
    shadowColor: Color
) {
    val tip = Offset(w * 0.90f, h * 0.24f)
    val leftWing = Offset(w * 0.10f, h * 0.50f)
    val midFold = Offset(w * 0.44f, h * 0.62f)
    val bottomKeel = Offset(w * 0.49f, h * 0.83f)
    val rightWing = Offset(w * 0.72f, h * 0.80f)
    val ox = w * 0.03f
    val oy = h * 0.05f

    // Speed dashes
    drawLine(accentColor, Offset(w * 0.05f, h * 0.72f), Offset(w * 0.24f, h * 0.65f), strokeW * 0.7f, StrokeCap.Round)
    drawLine(accentColor, Offset(w * 0.14f, h * 0.84f), Offset(w * 0.30f, h * 0.77f), strokeW * 0.65f, StrokeCap.Round)

    val shadow = Path().apply {
        moveTo(tip.x + ox, tip.y + oy)
        lineTo(leftWing.x + ox, leftWing.y + oy)
        lineTo(midFold.x + ox, midFold.y + oy)
        lineTo(bottomKeel.x + ox, bottomKeel.y + oy)
        lineTo(rightWing.x + ox, rightWing.y + oy)
        close()
    }
    drawPath(shadow, shadowColor)

    val topWing = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(leftWing.x, leftWing.y)
        lineTo(midFold.x, midFold.y)
        close()
    }
    drawPath(topWing, paperColor)
    drawPath(topWing, inkColor, style = Stroke(strokeW * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    val innerFold = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(midFold.x, midFold.y)
        lineTo(bottomKeel.x, bottomKeel.y)
        close()
    }
    drawPath(innerFold, foldColor)
    drawPath(innerFold, inkColor, style = Stroke(strokeW * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    val lowerWing = Path().apply {
        moveTo(tip.x, tip.y)
        lineTo(bottomKeel.x, bottomKeel.y)
        lineTo(rightWing.x, rightWing.y)
        close()
    }
    drawPath(lowerWing, paperColor)
    drawPath(lowerWing, inkColor, style = Stroke(strokeW * 0.9f, cap = StrokeCap.Round, join = StrokeJoin.Round))

    // Cute tiny eye on the plane side
    drawCircle(inkColor, w * 0.022f, Offset(w * 0.59f, h * 0.45f))
}
