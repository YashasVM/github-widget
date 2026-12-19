package com.example.githubwidget.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

private data class TsunamiDot(
    val col: Int,
    val row: Int,
    val nx: Float,
    val ny: Float,
    val enterDelay: Float,
    val exitDelay: Float,
    val spray: Float,
    val heat: Float,
    val phase: Float,
)

private fun clampf(v: Float, lo: Float, hi: Float) = v.coerceIn(lo, hi)

private fun smoothstep(e0: Float, e1: Float, x: Float): Float {
    val t = clampf((x - e0) / (e1 - e0), 0f, 1f)
    return t * t * (3f - 2f * t)
}

/** Deterministic PRNG matching the OBS tsunami stinger (mulberry32). */
private fun mulberry32(initialSeed: Int): () -> Float {
    var seed = initialSeed
    return {
        seed = seed + 0x6D2B79F5
        var t = (seed xor (seed ushr 15)) * (1 or seed)
        t = (t + ((t xor (t ushr 7)) * (61 or t))) xor t
        ((t xor (t ushr 14)).toUInt().toFloat()) / 4294967296f
    }
}

private fun buildTsunamiDots(cols: Int, rows: Int): List<TsunamiDot> {
    val rand = mulberry32(204)
    val list = ArrayList<TsunamiDot>(cols * rows)
    for (c in 0 until cols) {
        for (r in 0 until rows) {
            val nx = c.toFloat() / (cols - 1).coerceAtLeast(1)
            val ny = r.toFloat() / (rows - 1).coerceAtLeast(1)
            val waveCurve = (sin(ny * PI) * 0.08 + sin(ny * PI * 2.5) * 0.02).toFloat()
            val jitter = (rand() - 0.5f) * 0.045f
            val spray = if (rand() > 0.85f) 0.03f + rand() * 0.06f else 0f
            val heat = rand()
            list += TsunamiDot(
                col = c,
                row = r,
                nx = nx,
                ny = ny,
                enterDelay = clampf(nx * 0.35f - waveCurve + 0.06f + jitter, 0f, 0.38f),
                exitDelay = clampf(nx * 0.31f - waveCurve * 0.6f + 0.52f + (rand() - 0.5f) * 0.04f, 0.51f, 0.80f),
                spray = spray,
                heat = heat,
                phase = rand() * (2.0 * PI).toFloat(),
            )
        }
    }
    return list
}

/**
 * Full-screen GitHub Green Tsunami stinger transition ported from the OBS
 * dot-tsunami shader:
 *  - Left → right curved contribution-grid wave with caustic light band
 *  - 100% opaque at progress = 0.50, invoking [onMidpoint] to swap screens seamlessly
 *  - Displays crisp "gh-widgets" + glowing emerald block cursor at the crest
 */
@Composable
fun TsunamiTransitionOverlay(
    triggerKey: Int,
    durationMs: Int = 1550,
    startProgress: Float = 0f,
    onMidpoint: () -> Unit = {},
    onFinished: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (triggerKey <= 0) return

    val progress = remember { Animatable(startProgress) }
    val cols = 22
    val rows = 42
    val dots = remember { buildTsunamiDots(cols, rows) }

    val textPaint = remember {
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.parseColor("#F2F5F2")
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            letterSpacing = -0.03f
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(startProgress)
        var firedMid = startProgress >= 0.50f
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing),
        ) {
            if (!firedMid && value >= 0.50f) {
                firedMid = true
                onMidpoint()
            }
        }
        onFinished()
    }

    val p = progress.value
    if (p <= 0f || p >= 1f) return

    Canvas(modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val pitchX = w / cols
        val pitchY = h / rows
        val pitch = minOf(pitchX, pitchY)
        val cell = pitch * 0.77f
        val rad = pitch * 0.14f
        val offsetX = (w - cols * pitch) / 2f
        val offsetY = (h - rows * pitch) / 2f
        val lightBandX = (-0.35f + p * 1.9f) * w

        // 1. Swarming GitHub emerald dots with solid ink core inside dense wave body
        for (i in dots.indices) {
            val d = dots[i]
            val enterP = smoothstep(d.enterDelay - d.spray, d.enterDelay + 0.11f, p)
            val exitP = smoothstep(d.exitDelay, d.exitDelay + 0.12f, p)
            val alpha = enterP * (1f - exitP)
            if (alpha <= 0.01f) continue

            val baseX = offsetX + d.col * pitch + (pitch - cell) / 2f
            val baseY = offsetY + d.row * pitch + (pitch - cell) / 2f

            val dense = enterP > 0.72f && exitP < 0.28f
            if (dense) {
                drawRect(
                    color = Color(0xFF0A0A0C),
                    topLeft = Offset(offsetX + d.col * pitch - 1f, offsetY + d.row * pitch - 1f),
                    size = Size(pitch + 2f, pitch + 2f),
                )
            }

            val pushX = (1f - enterP) * (-w * 0.035f) + exitP * (w * 0.04f)
            val scale = 0.34f + 0.66f * minOf(1f, alpha * 1.35f)
            val sz = cell * scale
            val x = baseX + pushX + (cell - sz) / 2f
            val y = baseY + (cell - sz) / 2f

            val distBand = abs(x - lightBandX) / (w * 0.24f)
            val bandGlow = exp(-(distBand * distBand) * 1.4f)
            val topWarmth = maxOf(0f, 1f - d.ny * 1.25f)

            val isCrest = !dense
            var isHot = false
            val color = if (isCrest) {
                when {
                    d.heat > 0.76f -> { isHot = true; Color(0xFFE6FFED) }
                    d.heat > 0.38f -> { isHot = true; Color(0xFF7EE787) }
                    else -> Color(0xFF39D353)
                }
            } else {
                val shimmer = sin(p * 16f - d.nx * 10f + d.phase) * 0.5f + 0.5f
                val energy = d.heat * 0.62f + bandGlow * 0.45f + topWarmth * 0.22f + shimmer * 0.14f
                when {
                    energy > 1.06f -> { isHot = true; Color(0xFFA7F3D0) }
                    energy > 0.84f -> { isHot = true; Color(0xFF56D364) }
                    energy > 0.62f -> Color(0xFF39D353)
                    energy > 0.44f -> Color(0xFF196C2E)
                    energy > 0.28f -> Color(0xFF0E341D)
                    else -> Color(0xFF121514)
                }
            }

            val dotAlpha = clampf(alpha * 1.15f, 0f, 1f)
            drawRoundRect(
                color = color.copy(alpha = dotAlpha),
                topLeft = Offset(x, y),
                size = Size(sz, sz),
                cornerRadius = CornerRadius(rad * scale, rad * scale),
            )

            // Soft additive bloom halo on hot crest dots
            if (isHot && alpha > 0.45f && d.heat > 0.68f) {
                val haloPad = pitch * 0.14f
                drawRoundRect(
                    color = Color(0xFF39D353).copy(alpha = alpha * (if (isCrest) 0.28f else 0.16f)),
                    topLeft = Offset(x - haloPad, y - haloPad),
                    size = Size(sz + haloPad * 2f, sz + haloPad * 2f),
                    cornerRadius = CornerRadius(rad + haloPad, rad + haloPad),
                    blendMode = BlendMode.Plus,
                )
            }
        }

        // 2. Volumetric emerald wave lighting
        val env = sin(clampf(p, 0f, 1f) * PI).toFloat()
        if (env > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    0f to Color(0xFF7EE787).copy(alpha = 0.24f * env),
                    0.45f to Color(0xFF39D353).copy(alpha = 0.12f * env),
                    0.85f to Color(0xFF0E4429).copy(alpha = 0.06f * env),
                    1f to Color.Transparent,
                    center = Offset(w * 0.5f, h * 0.06f),
                    radius = w * 0.85f,
                ),
                blendMode = BlendMode.Plus,
            )

            val cx = clampf(lightBandX, -w * 0.2f, w * 1.2f)
            drawRect(
                brush = Brush.radialGradient(
                    0f to Color(0xFFD1FAE5).copy(alpha = 0.22f * env),
                    0.35f to Color(0xFF56D364).copy(alpha = 0.18f * env),
                    0.75f to Color(0xFF26A641).copy(alpha = 0.08f * env),
                    1f to Color.Transparent,
                    center = Offset(cx, h * 0.5f),
                    radius = w * 0.65f,
                ),
                blendMode = BlendMode.Plus,
            )
        }

        // 3. Soft edge vignette at peak coverage
        val vigA = smoothstep(0.32f, 0.48f, p) * (1f - smoothstep(0.56f, 0.74f, p))
        if (vigA > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    0f to Color.Transparent,
                    0.45f to Color.Transparent,
                    1f to Color.Black.copy(alpha = 0.58f * vigA),
                    center = Offset(w / 2f, h / 2f),
                    radius = maxOf(w, h) * 0.65f,
                ),
            )
        }

        // 4. Crisp "gh-widgets" brand mark + glowing green block cursor at crest
        val brandIn = smoothstep(0.36f, 0.46f, p) * (1f - smoothstep(0.58f, 0.69f, p))
        if (brandIn > 0.01f) {
            drawRect(
                brush = Brush.radialGradient(
                    0f to Color(0xFF0A0A0C).copy(alpha = 0.86f * brandIn),
                    0.55f to Color(0xFF0A0A0C).copy(alpha = 0.44f * brandIn),
                    1f to Color.Transparent,
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.65f,
                ),
            )
            drawRect(
                brush = Brush.radialGradient(
                    0f to Color(0xFF39D353).copy(alpha = 0.30f * brandIn),
                    1f to Color.Transparent,
                    center = Offset(w / 2f, h / 2f),
                    radius = w * 0.48f,
                ),
                blendMode = BlendMode.Plus,
            )

            val label = "gh-widgets"
            val textSizePx = (w * 0.095f).coerceIn(36f, 118f)
            textPaint.textSize = textSizePx
            textPaint.alpha = (brandIn * 255).toInt().coerceIn(0, 255)
            textPaint.setShadowLayer(textSizePx * 0.28f, 0f, 0f, android.graphics.Color.argb((brandIn * 210).toInt(), 57, 211, 83))

            val tw = textPaint.measureText(label)
            val cursorW = textSizePx * 0.34f
            val cursorH = textSizePx * 0.72f
            val cursorGap = textSizePx * 0.14f
            val centerX = w / 2f - (cursorW + cursorGap) / 2f
            val baselineY = h / 2f - (textPaint.descent() + textPaint.ascent()) / 2f

            drawIntoCanvas { canvas ->
                canvas.nativeCanvas.drawText(label, centerX, baselineY, textPaint)
            }

            // Glowing emerald block cursor
            val cursorLeft = centerX + tw / 2f + cursorGap
            val cursorTop = h / 2f - cursorH / 2f
            drawRoundRect(
                color = Color(0xFF39D353).copy(alpha = 0.32f * brandIn),
                topLeft = Offset(cursorLeft - 6f, cursorTop - 6f),
                size = Size(cursorW + 12f, cursorH + 12f),
                cornerRadius = CornerRadius(4f, 4f),
                blendMode = BlendMode.Plus,
            )
            drawRoundRect(
                color = Color(0xFF39D353).copy(alpha = brandIn),
                topLeft = Offset(cursorLeft, cursorTop),
                size = Size(cursorW, cursorH),
                cornerRadius = CornerRadius(2f, 2f),
            )
        }
    }
}
