package com.example.githubwidget.ui.onboarding

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.githubwidget.data.Lookup
import com.example.githubwidget.data.Repository
import com.example.githubwidget.ui.components.AddWidgetHelpSheet
import com.example.githubwidget.ui.components.Avatar
import com.example.githubwidget.ui.components.Hairline
import com.example.githubwidget.ui.components.StatusLed
import com.example.githubwidget.ui.components.WidgetPinning
import com.example.githubwidget.ui.components.WidgetPreview
import com.example.githubwidget.ui.components.cornerTicks
import com.example.githubwidget.ui.theme.GhTheme
import com.example.githubwidget.widget.WidgetUpdater
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

private enum class Step { CONNECT, CONFIRM }

// V2 Machined Hardware tokens
private object Machined {
    val Canvas = Color(0xFF0A0A0C)
    val FrameTop = Color(0xFF141418)
    val FrameBottom = Color(0xFF0E0E11)
    val InputFill = Color(0xFF111114)
    val Border = Color(0xFF242429)
    val Tick = Color(0xFF52525B)
    val Foreground = Color(0xFFFAFAFA)
    val Muted = Color(0xFF71717A)
    val Subtle = Color(0xFF52525B)
    val Signal = Color(0xFF39D353)
    val SignalBorder = Color(0xFF4AE164)
    val OnSignal = Color(0xFF051208)
    val Danger = Color(0xFFF85149)
    val FrameShape = RoundedCornerShape(4.dp)
    val ControlShape = RoundedCornerShape(3.dp)
    val EaseOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
    val MatrixColors = listOf(
        Color(0xFF161B22),
        Color(0xFF0E4429),
        Color(0xFF006D32),
        Color(0xFF26A641),
        Color(0xFF39D353),
    )
}

/**
 * First-run flow (V2 Machined Hardware):
 *   connect (instant username entry with live widget hero) → confirm profile & pin widget.
 */
@Composable
fun OnboardingScreen(changingAccount: Boolean, onDone: () -> Unit, onCancel: () -> Unit) {
    var step by rememberSaveable { mutableStateOf(Step.CONNECT) }
    var name by rememberSaveable { mutableStateOf("") }
    var lookup by remember { mutableStateOf<Lookup?>(null) }

    LaunchedEffect(step, lookup) {
        if (step == Step.CONFIRM && lookup == null) step = Step.CONNECT
    }

    val canGoBack = step == Step.CONFIRM || changingAccount
    val goBack: () -> Unit = {
        if (step == Step.CONFIRM) step = Step.CONNECT else onCancel()
    }
    BackHandler(enabled = canGoBack, onBack = goBack)

    GhTheme(dark = true) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xFF101114),
                        0.45f to Machined.Canvas,
                        1f to Machined.Canvas,
                    ),
                ),
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                AnimatedVisibility(
                    visible = canGoBack,
                    enter = fadeIn(tween(180)) + expandVertically(tween(220, easing = Machined.EaseOutExpo)),
                    exit = fadeOut(tween(140)) + shrinkVertically(tween(160)),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = goBack, modifier = Modifier.size(44.dp)) {
                            Icon(
                                if (step == Step.CONNECT) Icons.Rounded.Close else Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = if (step == Step.CONNECT) "Cancel" else "Back",
                                tint = Machined.Foreground,
                            )
                        }
                    }
                }

                AnimatedContent(
                    targetState = step,
                    modifier = Modifier.weight(1f),
                    transitionSpec = {
                        val forward = targetState.ordinal > initialState.ordinal
                        val dir = if (forward) 1 else -1
                        (
                            slideInHorizontally(tween(340, easing = Machined.EaseOutExpo)) { dir * it / 4 } +
                                fadeIn(tween(260, 40)) +
                                scaleIn(tween(340, easing = Machined.EaseOutExpo), initialScale = 0.97f)
                            ).togetherWith(
                            slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { -dir * it / 5 } +
                                fadeOut(tween(180)),
                        )
                    },
                    label = "onboardingStep",
                ) { current ->
                    when (current) {
                        Step.CONNECT -> ConnectStep(
                            name = name,
                            changingAccount = changingAccount,
                            onNameChange = { name = it },
                            onFound = {
                                lookup = it
                                step = Step.CONFIRM
                            },
                        )
                        Step.CONFIRM -> lookup?.let {
                            ConfirmStep(
                                lookup = it,
                                changingAccount = changingAccount,
                                onNotMe = { step = Step.CONNECT },
                                onDone = onDone,
                            )
                        } ?: Box(Modifier.fillMaxSize())
                    }
                }
            }
        }
    }
}

// ------------------------------------------------------------------ layout & motion helpers

@Composable
private fun MachinedPage(
    content: @Composable ColumnScope.() -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = maxHeight)
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) {
            content()
            Spacer(Modifier.weight(1f).heightIn(min = 24.dp))
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = actions,
            )
        }
    }
}

@Composable
private fun StaggeredItem(
    delayMs: Int,
    modifier: Modifier = Modifier,
    initialScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        if (delayMs > 0) delay(delayMs.toLong())
        progress.animateTo(1f, tween(460, easing = Machined.EaseOutExpo))
    }
    val offsetPx = with(LocalDensity.current) { 14.dp.toPx() }
    val p = progress.value
    val scale = initialScale + (1f - initialScale) * p
    Box(
        modifier.graphicsLayer {
            alpha = p
            translationY = (1f - p) * offsetPx
            scaleX = scale
            scaleY = scale
        },
    ) {
        content()
    }
}

// ------------------------------------------------------------------ step 1: connect

@Composable
private fun ConnectStep(
    name: String,
    changingAccount: Boolean,
    onNameChange: (String) -> Unit,
    onFound: (Lookup) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var focused by remember { mutableStateOf(false) }

    val submit: () -> Unit = submit@{
        if (loading) return@submit
        if (name.isBlank()) {
            error = "Enter a GitHub username or profile link."
            return@submit
        }
        error = null
        loading = true
        scope.launch {
            val result = Repository.lookup(name)
            loading = false
            result
                .onSuccess {
                    keyboard?.hide()
                    focusManager.clearFocus()
                    onFound(it)
                }
                .onFailure { error = it.message ?: "Couldn't find that profile. Try again." }
        }
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            error != null -> Machined.Danger
            focused -> Machined.Signal
            else -> Machined.Border
        },
        animationSpec = tween(180),
        label = "inputBorder",
    )

    val liveHandle = remember(name) {
        val cleaned = name.trim().removePrefix("@").substringAfterLast("/").trim()
        if (cleaned.isEmpty()) "username" else cleaned
    }

    MachinedPage(
        content = {
            // Top machined header bar
            StaggeredItem(delayMs = 0) {
                Column {
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (changingAccount) "GH // SWITCH" else "GH // 01",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.4.sp,
                                color = Machined.Foreground,
                            ),
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            StatusLed(color = if (loading) Color(0xFF7EE787) else Machined.Signal)
                            Text(
                                text = if (loading) "SCANNING" else "READY",
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 1.1.sp,
                                    color = Machined.Signal,
                                ),
                            )
                        }
                    }
                    Hairline()
                }
            }

            Spacer(Modifier.height(18.dp))

            // Machined live widget preview module with corner ticks & 3-column telemetry
            StaggeredItem(delayMs = 70, initialScale = 0.98f) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(Machined.FrameShape)
                        .background(Brush.verticalGradient(listOf(Machined.FrameTop, Machined.FrameBottom)))
                        .border(1.dp, Machined.Border, Machined.FrameShape)
                        .cornerTicks(Machined.Tick)
                        .padding(14.dp),
                ) {
                    Column {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "WIDGET PREVIEW",
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.0.sp,
                                    color = Machined.Muted,
                                ),
                            )
                            Text(
                                text = "@$liveHandle",
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Machined.Foreground,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        MachinedMatrixCanvas(
                            scanning = loading,
                            activeBoost = if (focused || name.isNotBlank()) 1f else 0f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(102.dp),
                        )
                        Spacer(Modifier.height(10.dp))
                        Hairline()
                        Spacer(Modifier.height(10.dp))
                        Row(Modifier.fillMaxWidth()) {
                            TelemetryReadout("YEAR", "1,182", Machined.Foreground, Modifier.weight(1f))
                            TelemetryReadout("STREAK", "14D", Machined.Signal, Modifier.weight(1f))
                            TelemetryReadout("SYNC", "LOCAL", Machined.Muted, Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(Modifier.height(26.dp))

            StaggeredItem(delayMs = 150) {
                Text(
                    text = if (changingAccount) "Switch your\nGitHub profile." else "Commit graph,\nalways on glass.",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 30.sp,
                        lineHeight = 33.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-0.9).sp,
                        color = Machined.Foreground,
                    ),
                    modifier = Modifier.semantics { heading() },
                )
            }
            Spacer(Modifier.height(8.dp))
            StaggeredItem(delayMs = 210) {
                Text(
                    text = "Public GitHub profile only. No OAuth, no cloud servers.",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = Machined.Muted,
                    ),
                )
            }
        },
        actions = {
            StaggeredItem(delayMs = 260) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(Machined.ControlShape)
                            .background(Machined.InputFill)
                            .border(1.dp, borderColor, Machined.ControlShape)
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "USER:",
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    letterSpacing = 0.8.sp,
                                    color = if (focused) Machined.Signal else Machined.Subtle,
                                ),
                            )
                            Spacer(Modifier.width(8.dp))
                            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                if (name.isEmpty()) {
                                    Text(
                                        text = "username",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 14.sp,
                                            color = Machined.Subtle,
                                        ),
                                    )
                                }
                                BasicTextField(
                                    value = name,
                                    onValueChange = {
                                        onNameChange(it.replace("\n", ""))
                                        error = null
                                    },
                                    enabled = !loading,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 14.sp,
                                        color = Machined.Foreground,
                                    ),
                                    cursorBrush = SolidColor(Machined.Signal),
                                    keyboardOptions = KeyboardOptions(
                                        capitalization = KeyboardCapitalization.None,
                                        autoCorrectEnabled = false,
                                        keyboardType = KeyboardType.Uri,
                                        imeAction = ImeAction.Go,
                                    ),
                                    keyboardActions = KeyboardActions(onGo = { submit() }),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .focusRequester(focus)
                                        .onFocusChanged { focused = it.isFocused },
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = error != null,
                        enter = fadeIn(tween(180)) + expandVertically(tween(200)),
                        exit = fadeOut(tween(140)) + shrinkVertically(tween(160)),
                    ) {
                        Text(
                            text = error.orEmpty(),
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                                color = Machined.Danger,
                            ),
                            modifier = Modifier
                                .padding(horizontal = 2.dp)
                                .semantics { liveRegion = LiveRegionMode.Polite },
                        )
                    }

                    MachinedSignalButton(
                        text = if (loading) "SCANNING PROFILE…" else "INITIALIZE WIDGET →",
                        onClick = submit,
                        enabled = name.isNotBlank(),
                        loading = loading,
                        modifier = Modifier.semantics {
                            contentDescription = if (loading) "Scanning GitHub profile" else "Initialize widget"
                        },
                    )
                }
            }
        },
    )
}

@Composable
private fun TelemetryReadout(label: String, value: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 9.sp,
                letterSpacing = 0.8.sp,
                color = Machined.Subtle,
            ),
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = valueColor,
            ),
        )
    }
}

/**
 * Living contribution matrix inside the machined preview card:
 *  - Sweeps in column-by-column on mount
 *  - Calm 4.4s diagonal luminance wave while idle
 *  - Crisp green radar scan sweep while [scanning] is true
 */
@Composable
private fun MachinedMatrixCanvas(
    scanning: Boolean,
    activeBoost: Float,
    modifier: Modifier = Modifier,
) {
    val cols = 16
    val rows = 7
    val levels = remember {
        IntArray(cols * rows) { i ->
            val idx = i + 11
            val wave = sin(idx * 0.27) + cos(idx * 0.13)
            val hash = (idx * 37 + 19) % 11
            if (hash > 2) ((wave + 2.2) * 0.95 + (hash % 3) * 0.5).toInt().coerceIn(0, 4) else 0
        }
    }
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        reveal.animateTo(1f, tween(650, easing = Machined.EaseOutExpo))
    }

    val infinite = rememberInfiniteTransition(label = "machinedMatrix")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4400, easing = LinearEasing), RepeatMode.Restart),
        label = "wavePhase",
    )
    val scanPos by infinite.animateFloat(
        initialValue = -0.25f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(tween(1050, easing = FastOutSlowInEasing), RepeatMode.Restart),
        label = "scanPos",
    )
    val boost by animateFloatAsState(targetValue = activeBoost, animationSpec = tween(250), label = "boost")

    Canvas(modifier) {
        val gap = 3.5.dp.toPx()
        val cellW = (size.width - gap * (cols - 1)) / cols
        val cellH = (size.height - gap * (rows - 1)) / rows
        val cell = minOf(cellW, cellH).coerceAtLeast(1f)
        val totalW = cell * cols + gap * (cols - 1)
        val totalH = cell * rows + gap * (rows - 1)
        val offsetX = (size.width - totalW) / 2f
        val offsetY = (size.height - totalH) / 2f
        val radius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
        val rev = reveal.value

        for (c in 0 until cols) {
            val colNorm = c.toFloat() / (cols - 1).coerceAtLeast(1)
            val colReveal = ((rev * 1.45f) - colNorm * 0.45f).coerceIn(0f, 1f)
            if (colReveal <= 0.01f) continue

            for (r in 0 until rows) {
                val lvl = levels[c * rows + r]
                val diagWave = 0.5f + 0.5f * sin(phase - c * 0.36f - r * 0.24f)
                val baseAlpha = when (lvl) {
                    0 -> 0.55f
                    1, 2 -> 0.62f + 0.24f * diagWave
                    else -> 0.68f + 0.32f * diagWave
                } + boost * 0.08f

                val scanGlow = if (scanning) {
                    val dist = abs(colNorm - scanPos)
                    (1f - dist / 0.18f).coerceIn(0f, 1f) * 0.55f
                } else {
                    0f
                }

                val alpha = ((baseAlpha + scanGlow) * colReveal).coerceIn(0f, 1f)
                val color = if (scanning && scanGlow > 0.28f && lvl > 0) Color(0xFFA7F3D0) else Machined.MatrixColors[lvl]
                val s = cell * (0.74f + 0.26f * colReveal)
                val inset = (cell - s) / 2f

                drawRoundRect(
                    color = color.copy(alpha = alpha),
                    topLeft = Offset(offsetX + c * (cell + gap) + inset, offsetY + r * (cell + gap) + inset),
                    size = Size(s, s),
                    cornerRadius = radius,
                )
            }
        }
    }
}

// ------------------------------------------------------------------ step 2: confirm

@Composable
private fun ConfirmStep(
    lookup: Lookup,
    changingAccount: Boolean,
    onNotMe: () -> Unit,
    onDone: () -> Unit,
) {
    val context = LocalContext.current
    val design by Repository.design.collectAsState()
    val hasWidget = remember { WidgetUpdater.hasWidgets(context) }
    var showHelp by remember { mutableStateOf(false) }

    val login = lookup.data.contributions.username
    val displayName = lookup.data.profile?.displayName ?: login
    val total = lookup.data.contributions.totalLastYear
    val totalText = NumberFormat.getIntegerInstance().format(total)

    fun finish() {
        Repository.signIn(lookup)
        onDone()
    }

    MachinedPage(
        content = {
            StaggeredItem(delayMs = 0) {
                Column {
                    Row(
                        Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "GH // 02 · VERIFY",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                letterSpacing = 1.4.sp,
                                color = Machined.Foreground,
                            ),
                        )
                        Text(
                            text = "PROFILE LOCKED",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                letterSpacing = 1.0.sp,
                                color = Machined.Signal,
                            ),
                        )
                    }
                    Hairline()
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = if (changingAccount || hasWidget) "Confirm your profile." else "Ready to pin\nto home screen.",
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontSize = 26.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.7).sp,
                            color = Machined.Foreground,
                        ),
                        modifier = Modifier.semantics { heading() },
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Machined profile readout card
            StaggeredItem(delayMs = 80, initialScale = 0.98f) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(Machined.FrameShape)
                        .background(Brush.verticalGradient(listOf(Machined.FrameTop, Machined.FrameBottom)))
                        .border(1.dp, Machined.Border, Machined.FrameShape)
                        .padding(14.dp),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Avatar(lookup.avatar, displayName, 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Machined.Foreground,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = "@$login",
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = Machined.Muted,
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "$totalText / YR",
                            style = TextStyle(
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Machined.Signal,
                            ),
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Machined live widget preview frame with corner ticks
            StaggeredItem(delayMs = 150, initialScale = 0.97f) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(Machined.FrameShape)
                        .background(Brush.verticalGradient(listOf(Machined.FrameTop, Machined.FrameBottom)))
                        .border(1.dp, Machined.Border, Machined.FrameShape)
                        .cornerTicks(Machined.Tick)
                        .padding(horizontal = 12.dp, vertical = 18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    WidgetPreview(
                        design = design,
                        data = lookup.data,
                        avatar = lookup.avatar,
                        widthDp = 340f,
                        heightDp = 170f,
                        dark = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            StaggeredItem(delayMs = 200) {
                Text(
                    text = when {
                        changingAccount -> "Your widget will switch to this account."
                        hasWidget -> "Your widget will update with this graph right away."
                        else -> "Customize signal colors, opacity, and modules anytime."
                    },
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        color = Machined.Muted,
                    ),
                )
            }
        },
        actions = {
            StaggeredItem(delayMs = 240) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when {
                        changingAccount -> {
                            MachinedSignalButton("USE THIS ACCOUNT →", ::finish)
                            MachinedSecondaryButton("CHOOSE ANOTHER PROFILE", onNotMe)
                        }
                        hasWidget -> {
                            MachinedSignalButton("LAUNCH DASHBOARD →", ::finish)
                            MachinedSecondaryButton("CHOOSE ANOTHER PROFILE", onNotMe)
                        }
                        else -> {
                            MachinedSignalButton("ADD TO HOME SCREEN →", onClick = {
                                if (WidgetPinning.isSupported(context)) {
                                    Repository.signIn(lookup)
                                    WidgetPinning.request(context)
                                    onDone()
                                } else {
                                    showHelp = true
                                }
                            })
                            MachinedSecondaryButton("I'LL ADD IT LATER", ::finish)
                            TextButton(
                                onClick = onNotMe,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 42.dp),
                            ) {
                                Text(
                                    text = "CHOOSE ANOTHER PROFILE",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 11.sp,
                                        letterSpacing = 0.8.sp,
                                        color = Machined.Muted,
                                    ),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }
        },
    )

    if (showHelp) {
        AddWidgetHelpSheet(onDismiss = {
            showHelp = false
            finish()
        })
    }
}

// ------------------------------------------------------------------ V2 Machined buttons

@Composable
private fun MachinedSignalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "signalPress",
    )
    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = Machined.ControlShape,
        border = BorderStroke(1.dp, if (enabled && !loading) Machined.SignalBorder else Machined.Border),
        colors = ButtonDefaults.buttonColors(
            containerColor = Machined.Signal,
            contentColor = Machined.OnSignal,
            disabledContainerColor = Machined.Signal.copy(alpha = 0.22f),
            disabledContentColor = Machined.OnSignal.copy(alpha = 0.65f),
        ),
    ) {
        AnimatedContent(
            targetState = loading,
            transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
            label = "signalBtnContent",
        ) { isLoading ->
            if (isLoading) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Machined.OnSignal,
                        strokeWidth = 2.dp,
                    )
                    Text(
                        text = text,
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp,
                        ),
                    )
                }
            } else {
                Text(
                    text = text,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.9.sp,
                    ),
                )
            }
        }
    }
}

@Composable
private fun MachinedSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "secondaryPress",
    )
    OutlinedButton(
        onClick = onClick,
        interactionSource = interactionSource,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 46.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = Machined.ControlShape,
        border = BorderStroke(1.dp, Machined.Border),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Machined.InputFill,
            contentColor = Machined.Foreground,
        ),
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.8.sp,
            ),
        )
    }
}
