package com.example.githubwidget.ui.components

import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.githubwidget.data.Repository
import com.example.githubwidget.data.ReviewInboxState
import com.example.githubwidget.data.UserData
import com.example.githubwidget.design.WidgetDesign
import com.example.githubwidget.ui.theme.AppTheme
import com.example.githubwidget.ui.theme.GhTheme
import com.example.githubwidget.widget.WidgetRenderer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ------------------------------------------------------------------ machined accents

/** Draws precision corner registration ticks (6dp) onto any sharp machined container. */
fun Modifier.cornerTicks(color: Color, tickLength: Dp = 6.dp, strokeWidth: Dp = 1.dp): Modifier =
    drawWithContent {
        drawContent()
        val len = tickLength.toPx()
        val sw = strokeWidth.toPx()
        val w = size.width
        val h = size.height
        // Top-left
        drawLine(color, Offset(0f, 0f), Offset(len, 0f), sw)
        drawLine(color, Offset(0f, 0f), Offset(0f, len), sw)
        // Top-right
        drawLine(color, Offset(w - len, 0f), Offset(w, 0f), sw)
        drawLine(color, Offset(w, 0f), Offset(w, len), sw)
        // Bottom-left
        drawLine(color, Offset(0f, h), Offset(len, h), sw)
        drawLine(color, Offset(0f, h - len), Offset(0f, h), sw)
        // Bottom-right
        drawLine(color, Offset(w - len, h), Offset(w, h), sw)
        drawLine(color, Offset(w, h - len), Offset(w, h), sw)
    }

/** Subtle pulsing emerald square LED for live / ready hardware indicators. */
@Composable
fun StatusLed(
    modifier: Modifier = Modifier,
    color: Color = AppTheme.colors.success,
) {
    val inf = rememberInfiniteTransition(label = "statusLed")
    val alpha by inf.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(tween(1200), RepeatMode.Reverse),
        label = "ledAlpha",
    )
    Box(
        modifier
            .size(6.dp)
            .clip(RoundedCornerShape(1.dp))
            .background(color.copy(alpha = alpha)),
    )
}

// ------------------------------------------------------------------ layout

/** Sharp machined page header with monospace subtitle and bottom rule. */
@Composable
fun ScreenHeader(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth().padding(top = 6.dp, bottom = 12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    title.uppercase(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 14.sp,
                        letterSpacing = 1.4.sp,
                    ),
                    color = AppTheme.colors.textPrimary,
                )
                if (subtitle != null) {
                    Spacer(Modifier.height(3.dp))
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = AppTheme.colors.textSecondary,
                    )
                }
            }
            action?.invoke()
        }
        Spacer(Modifier.height(12.dp))
        Hairline()
    }
}

/** A crisp 4dp machined hardware surface with specular top highlight and optional corner ticks. */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    contentPadding: Dp = 14.dp,
    ticks: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val isDark = AppTheme.colors.isDark
    val fillBrush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF141418), Color(0xFF0E0E11)))
    } else {
        Brush.verticalGradient(listOf(AppTheme.colors.card, AppTheme.colors.card))
    }
    val shape = RoundedCornerShape(4.dp)
    val tickColor = if (isDark) Color(0xFF52525B) else Color(0xFF77756D)

    Column(modifier.fillMaxWidth()) {
        if (title != null) {
            SectionLabel(title, Modifier.padding(bottom = 8.dp))
        }
        Box(
            Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(fillBrush)
                .border(1.dp, AppTheme.colors.hairline, shape)
                .then(if (ticks) Modifier.cornerTicks(tickColor) else Modifier),
        ) {
            Column(Modifier.fillMaxWidth().padding(contentPadding)) {
                if (subtitle != null) {
                    Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
                    Spacer(Modifier.height(10.dp))
                }
                content()
            }
        }
    }
}

/** Small uppercase monospace label above a group. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = AppTheme.colors.textTertiary,
    )
}

/** A labelled control inside a card: title on top, control below. */
@Composable
fun Field(label: String, modifier: Modifier = Modifier, hint: String? = null, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth()) {
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = AppTheme.colors.textSecondary)
        if (hint != null) {
            Spacer(Modifier.height(2.dp))
            Text(hint, style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textTertiary)
        }
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
fun Hairline(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(AppTheme.colors.hairline))
}

// ------------------------------------------------------------------ buttons

/** Sharp anodized emerald primary button (3dp corners, spring press). */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled && !loading) 0.98f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "primaryScale",
    )
    val shape = RoundedCornerShape(3.dp)
    val isDark = AppTheme.colors.isDark
    val borderColor = if (enabled && !loading) {
        if (isDark) Color(0xFF4AE164) else Color(0xFF1A7F37)
    } else {
        AppTheme.colors.hairline
    }

    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        interactionSource = interaction,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = shape,
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
            disabledContentColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f),
        ),
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(18.dp), color = MaterialTheme.colorScheme.onPrimary, strokeWidth = 2.dp)
        } else {
            if (icon != null) {
                Icon(icon, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.9.sp),
            )
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && enabled) 0.985f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "secondaryScale",
    )
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        modifier = modifier
            .heightIn(min = 46.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, AppTheme.colors.hairline),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AppTheme.colors.card,
            contentColor = AppTheme.colors.textPrimary,
        ),
    ) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text.uppercase(), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
    }
}

// ------------------------------------------------------------------ choices

/** Sharp machined segmented strip for 2–4 short options. */
@Composable
fun <T> SegmentedChoice(
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    val fontScale = LocalDensity.current.fontScale
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val maxColumns = ((maxWidth.value - 4f) / (80f * fontScale + 4f)).toInt().coerceAtLeast(1)
        val rowCount = ((options.size + maxColumns - 1) / maxColumns).coerceAtLeast(1)
        val columns = ((options.size + rowCount - 1) / rowCount).coerceAtLeast(1)
        val trackShape = RoundedCornerShape(3.dp)
        val thumbShape = RoundedCornerShape(2.dp)
        Column(
            Modifier.fillMaxWidth()
                .clip(trackShape)
                .background(AppTheme.colors.canvas)
                .border(1.dp, AppTheme.colors.hairline, trackShape)
                .padding(3.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            options.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    row.forEach { option ->
                        val isSelected = option == selected
                        val background by animateColorAsState(
                            if (isSelected) AppTheme.colors.raised else Color.Transparent, label = "segmentBackground",
                        )
                        val foreground by animateColorAsState(
                            if (isSelected) AppTheme.colors.textPrimary else AppTheme.colors.textSecondary, label = "segmentText",
                        )
                        Box(
                            Modifier.weight(1f).heightIn(min = 40.dp)
                                .clip(thumbShape)
                                .background(background)
                                .then(
                                    if (isSelected) Modifier.border(1.dp, AppTheme.colors.hairline, thumbShape) else Modifier,
                                )
                                .selectable(isSelected, role = Role.RadioButton) { onSelect(option) }
                                .padding(horizontal = 6.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label(option).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.6.sp),
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                color = foreground,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** A row with a title, optional description and a switch. The whole row is tappable. */
@Composable
fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    enabled: Boolean = true,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .heightIn(min = 48.dp)
            .toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = if (enabled) AppTheme.colors.textPrimary else AppTheme.colors.textTertiary,
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
            }
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = null,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                uncheckedTrackColor = AppTheme.colors.raised,
                uncheckedBorderColor = AppTheme.colors.hairline,
            ),
        )
    }
}

/** A tappable settings-style row with leading icon and trailing chevron (or [trailing]). */
@Composable
fun NavRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    iconTint: Color = AppTheme.colors.textSecondary,
    titleColor: Color = AppTheme.colors.textPrimary,
    trailing: (@Composable RowScope.() -> Unit)? = null,
    flatIcon: Boolean = false,
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(3.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            if (flatIcon) {
                Icon(icon, null, Modifier.size(20.dp), tint = iconTint)
            } else {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(3.dp)).background(AppTheme.colors.raised),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, null, Modifier.size(18.dp), tint = iconTint)
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = titleColor)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppTheme.colors.textSecondary)
            }
        }
        if (trailing != null) {
            trailing()
        } else {
            Icon(
                Icons.AutoMirrored.Rounded.KeyboardArrowRight, null,
                tint = AppTheme.colors.textTertiary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

// ------------------------------------------------------------------ identity

/** Crisp 4dp square machined avatar; falls back to the first letter of [name]. */
@Composable
fun Avatar(bitmap: Bitmap?, name: String, size: Dp, modifier: Modifier = Modifier) {
    val image: ImageBitmap? = remember(bitmap) { bitmap?.asImageBitmap() }
    val shape = RoundedCornerShape(4.dp)
    Box(
        modifier
            .size(size)
            .clip(shape)
            .background(AppTheme.colors.raised)
            .border(1.dp, AppTheme.colors.hairline, shape),
        contentAlignment = Alignment.Center,
    ) {
        if (image != null) {
            Image(image, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.size(size))
        } else {
            Text(
                name.take(1).uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

// ------------------------------------------------------------------ widget preview

/** Typical home-screen sizes, in dp, for previews. */
enum class PreviewSize(val label: String, val widthDp: Float, val heightDp: Float) {
    SMALL("Small", 170f, 170f),
    WIDE("Wide", 340f, 170f),
    LARGE("Large", 340f, 260f),
    PORTRAIT("Portrait", 170f, 340f),
}

/**
 * Renders the real widget bitmap (same code as the home screen) at
 * [widthDp]×[heightDp], scaled to fit the available width.
 */
@Composable
fun WidgetPreview(
    design: WidgetDesign,
    data: UserData?,
    avatar: Bitmap?,
    widthDp: Float,
    heightDp: Float,
    modifier: Modifier = Modifier,
    dark: Boolean = AppTheme.colors.isDark,
    inbox: ReviewInboxState? = null,
    contentDescription: String? = "Widget preview",
    weeklyGoalPreviewDate: java.time.LocalDate? = null,
    maxScale: Float = 1f,
) {
    val context = LocalContext.current
    val font by Repository.numberFont.collectAsState()
    val bitmap by produceState<ImageBitmap?>(null, design, data, avatar, widthDp, heightDp, dark, font, inbox, weeklyGoalPreviewDate) {
        value = withContext(Dispatchers.Default) {
            WidgetRenderer.render(
                context, design, data, avatar, widthDp, heightDp, dark, font = font, inbox = inbox,
                weeklyGoalPreviewDate = weeklyGoalPreviewDate,
            ).asImageBitmap()
        }
    }
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        var scale = minOf(maxScale, maxWidth.value / widthDp)
        if (constraints.hasBoundedHeight) scale = minOf(scale, maxHeight.value / heightDp)
        val w = (widthDp * scale).dp
        val h = (heightDp * scale).dp
        val shown = bitmap
        if (shown != null) {
            Image(shown, contentDescription = contentDescription, modifier = Modifier.size(w, h))
        } else {
            Spacer(Modifier.size(w, h))
        }
    }
}

/**
 * Sharp machined preview stage with corner registration ticks behind widget previews.
 */
@Composable
fun WallpaperBackdrop(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 18.dp),
    content: @Composable () -> Unit,
) {
    val isDark = AppTheme.colors.isDark
    val shape = RoundedCornerShape(4.dp)
    val brush = if (isDark) {
        Brush.verticalGradient(listOf(Color(0xFF141418), Color(0xFF0C0C0F)))
    } else {
        Brush.verticalGradient(listOf(AppTheme.colors.card, AppTheme.colors.raised))
    }
    val tickColor = if (isDark) Color(0xFF52525B) else Color(0xFF77756D)
    Box(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(brush)
            .border(1.dp, AppTheme.colors.hairline, shape)
            .cornerTicks(tickColor)
            .padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

/** Animated border width for selectable cards. */
@Composable
fun selectionBorder(selected: Boolean): Dp {
    val w by animateDpAsState(if (selected) 2.dp else 1.dp, label = "border")
    return w
}

// ------------------------------------------------------------------ previews

@Preview(name = "Components · Light", showBackground = true)
@Preview(name = "Components · Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ComponentsPreview() {
    GhTheme {
        Column(
            Modifier.background(AppTheme.colors.canvas).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScreenHeader("Modules", subtitle = "Subtitle explains this screen")
            SectionCard(title = "Group", ticks = true) {
                NavRow(title = "Row", subtitle = "Description", icon = AppIcons.Graph, onClick = {})
            }
            PrimaryButton("Initialize widget", onClick = {})
            SecondaryButton("Secondary", onClick = {})
            SegmentedChoice(listOf("One", "Two", "Three"), "Two", { it }, {})
            ToggleRow("Toggle", checked = true, onCheckedChange = {})
            Avatar(null, "mrduhlol", 44.dp)
        }
    }
}
