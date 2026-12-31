package com.atlify.eink.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.atlify.core.AtlifyAppearance
import com.atlify.core.AtlifyColors
import com.mudita.mmd.ThemeMMD
import com.mudita.mmd.components.divider.HorizontalDividerMMD
import com.mudita.mmd.components.switcher.SwitchMMD
import com.mudita.mmd.components.text.TextMMD

/** Pure high-contrast monochrome palette for Atlify E-Ink Light and Dark modes. */
@Immutable
data class AtlifyEinkPalette(
    val canvas: Color,
    val surface: Color,
    val ink: Color,
    val muted: Color,
    val isDark: Boolean,
)

val LightEinkPalette = AtlifyEinkPalette(
    canvas = AtlifyColors.PaperWhite,
    surface = AtlifyColors.PaperWhite,
    ink = AtlifyColors.InkBlack,
    muted = AtlifyColors.InkBlack,
    isDark = false,
)

val DarkEinkPalette = AtlifyEinkPalette(
    canvas = AtlifyColors.EinkDarkCanvas,
    surface = AtlifyColors.EinkDarkSurface,
    ink = AtlifyColors.EinkDarkInk,
    muted = AtlifyColors.EinkDarkMuted,
    isDark = true,
)

val LocalEinkPalette = staticCompositionLocalOf { LightEinkPalette }

private val EinkLightScheme = lightColorScheme(
    primary = AtlifyColors.InkBlack,
    onPrimary = AtlifyColors.PaperWhite,
    primaryContainer = AtlifyColors.InkBlack,
    onPrimaryContainer = AtlifyColors.PaperWhite,
    secondary = AtlifyColors.InkBlack,
    onSecondary = AtlifyColors.PaperWhite,
    secondaryContainer = AtlifyColors.InkBlack,
    onSecondaryContainer = AtlifyColors.PaperWhite,
    background = AtlifyColors.PaperWhite,
    onBackground = AtlifyColors.InkBlack,
    surface = AtlifyColors.PaperWhite,
    onSurface = AtlifyColors.InkBlack,
    surfaceVariant = AtlifyColors.PaperWhite,
    onSurfaceVariant = AtlifyColors.InkBlack,
    outline = AtlifyColors.InkBlack,
    outlineVariant = AtlifyColors.InkBlack,
)

private val EinkDarkScheme = darkColorScheme(
    primary = AtlifyColors.EinkDarkInk,
    onPrimary = AtlifyColors.EinkDarkCanvas,
    primaryContainer = AtlifyColors.EinkDarkInk,
    onPrimaryContainer = AtlifyColors.EinkDarkCanvas,
    secondary = AtlifyColors.EinkDarkInk,
    onSecondary = AtlifyColors.EinkDarkCanvas,
    secondaryContainer = AtlifyColors.EinkDarkInk,
    onSecondaryContainer = AtlifyColors.EinkDarkCanvas,
    background = AtlifyColors.EinkDarkCanvas,
    onBackground = AtlifyColors.EinkDarkInk,
    surface = AtlifyColors.EinkDarkCanvas,
    onSurface = AtlifyColors.EinkDarkInk,
    surfaceVariant = AtlifyColors.EinkDarkSurface,
    onSurfaceVariant = AtlifyColors.EinkDarkMuted,
    outline = AtlifyColors.EinkDarkInk,
    outlineVariant = AtlifyColors.EinkDarkMuted,
)

/**
 * Canonical Atlify E-Ink theme wrapping Mudita Mindful Design with first-class Light and Dark modes.
 * Disables Material ripple globally so E-Ink taps snap cleanly in a single frame.
 */
@Composable
fun AtlifyEinkTheme(
    appearance: AtlifyAppearance = AtlifyAppearance.SYSTEM,
    darkOverride: Boolean? = null,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val dark = darkOverride ?: appearance.resolveDark(systemDark)
    val palette = if (dark) DarkEinkPalette else LightEinkPalette

    ThemeMMD(colorScheme = if (dark) EinkDarkScheme else EinkLightScheme) {
        CompositionLocalProvider(
            LocalEinkPalette provides palette,
            LocalContentColor provides palette.ink,
            LocalIndication provides NoIndication,
        ) {
            content()
        }
    }
}

/** Disables Material ripple globally so E-Ink taps snap cleanly in a single frame. */
object NoIndication : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = object : Modifier.Node() {}
    override fun hashCode(): Int = -1
    override fun equals(other: Any?): Boolean = other === this
}

/** Builder for Atlify's canonical 1.8dp open monochrome line icons on a 24x24 viewport. */
fun atlifyLineIcon(name: String, draw: PathBuilder.() -> Unit): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .path(
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = draw,
        )
        .build()

private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcToRelative(r, r, 0f, true, true, 2 * r, 0f)
    arcToRelative(r, r, 0f, true, true, -2 * r, 0f)
    close()
}

/** Shared Atlify E-Ink open line icon set. */
object AtlifyIcons {
    val Back = atlifyLineIcon("Back") {
        moveTo(20f, 12f); lineTo(4f, 12f)
        moveTo(11f, 5f); lineTo(4f, 12f); lineTo(11f, 19f)
    }
    val Close = atlifyLineIcon("Close") {
        moveTo(6f, 6f); lineTo(18f, 18f)
        moveTo(18f, 6f); lineTo(6f, 18f)
    }
    val Plus = atlifyLineIcon("Add") {
        moveTo(12f, 5f); lineTo(12f, 19f)
        moveTo(5f, 12f); lineTo(19f, 12f)
    }
    val More = atlifyLineIcon("More") {
        listOf(5f, 12f, 19f).forEach { circle(it, 12f, 1.5f) }
    }
    val ChevronRight = atlifyLineIcon("Next") {
        moveTo(9f, 6f); lineTo(15f, 12f); lineTo(9f, 18f)
    }
    val Check = atlifyLineIcon("Selected") {
        moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 6.5f)
    }
    val Search = atlifyLineIcon("Search") {
        circle(11f, 11f, 6.5f)
        moveTo(16f, 16f); lineTo(20.5f, 20.5f)
    }
    val Settings = atlifyLineIcon("Settings") {
        moveTo(12.22f, 2f)
        horizontalLineToRelative(-0.44f)
        arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
        verticalLineToRelative(0.18f)
        arcToRelative(2f, 2f, 0f, false, true, -1f, 1.73f)
        lineToRelative(-0.43f, 0.25f)
        arcToRelative(2f, 2f, 0f, false, true, -2f, 0f)
        lineToRelative(-0.15f, -0.08f)
        arcToRelative(2f, 2f, 0f, false, false, -2.73f, 0.73f)
        lineToRelative(-0.22f, 0.38f)
        arcToRelative(2f, 2f, 0f, false, false, 0.73f, 2.73f)
        lineToRelative(0.15f, 0.1f)
        arcToRelative(2f, 2f, 0f, false, true, 1f, 1.72f)
        verticalLineToRelative(0.51f)
        arcToRelative(2f, 2f, 0f, false, true, -1f, 1.74f)
        lineToRelative(-0.15f, 0.09f)
        arcToRelative(2f, 2f, 0f, false, false, -0.73f, 2.73f)
        lineToRelative(0.22f, 0.38f)
        arcToRelative(2f, 2f, 0f, false, false, 2.73f, 0.73f)
        lineToRelative(0.15f, -0.08f)
        arcToRelative(2f, 2f, 0f, false, true, 2f, 0f)
        lineToRelative(0.43f, 0.25f)
        arcToRelative(2f, 2f, 0f, false, true, 1f, 1.73f)
        verticalLineTo(20f)
        arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
        horizontalLineToRelative(0.44f)
        arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
        verticalLineToRelative(-0.18f)
        arcToRelative(2f, 2f, 0f, false, true, 1f, -1.73f)
        lineToRelative(0.43f, -0.25f)
        arcToRelative(2f, 2f, 0f, false, true, 2f, 0f)
        lineToRelative(0.15f, 0.08f)
        arcToRelative(2f, 2f, 0f, false, false, 2.73f, -0.73f)
        lineToRelative(0.22f, -0.39f)
        arcToRelative(2f, 2f, 0f, false, false, -0.73f, -2.73f)
        lineToRelative(-0.15f, -0.08f)
        arcToRelative(2f, 2f, 0f, false, true, -1f, -1.74f)
        verticalLineToRelative(-0.5f)
        arcToRelative(2f, 2f, 0f, false, true, 1f, -1.74f)
        lineToRelative(0.15f, -0.09f)
        arcToRelative(2f, 2f, 0f, false, false, 0.73f, -2.73f)
        lineToRelative(-0.22f, -0.38f)
        arcToRelative(2f, 2f, 0f, false, false, -2.73f, -0.73f)
        lineToRelative(-0.15f, 0.08f)
        arcToRelative(2f, 2f, 0f, false, true, -2f, 0f)
        lineToRelative(-0.43f, -0.25f)
        arcToRelative(2f, 2f, 0f, false, true, -1f, -1.73f)
        verticalLineTo(4f)
        arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
        close()
        circle(12f, 12f, 3f)
    }
    val Refresh = atlifyLineIcon("Refresh") {
        moveTo(20f, 12f)
        arcToRelative(8f, 8f, 0f, true, true, -2.3f, -5.6f)
        moveTo(20f, 4f); lineTo(20f, 9f); lineTo(15f, 9f)
    }
}

/** Pure monochrome dotted divider adapting automatically to Light and Dark E-Ink palettes. */
@Composable
fun DottedDivider(modifier: Modifier = Modifier, horizontalPadding: Dp = 16.dp) {
    val ink = LocalEinkPalette.current.ink
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .height(2.dp),
    ) {
        drawLine(
            color = ink,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 2f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 6f), 0f),
        )
    }
}

/** Tactile 48dp square monochrome icon button for top bars and toolbars. */
@Composable
fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    outlined: Boolean = false,
) {
    val ink = LocalEinkPalette.current.ink
    val boxMod = modifier
        .size(48.dp)
        .then(
            if (outlined) {
                Modifier.border(2.dp, ink, RoundedCornerShape(8.dp))
            } else {
                Modifier
            },
        )
        .clickable(interactionSource = null, indication = NoIndication, onClick = onClick)
    Box(modifier = boxMod, contentAlignment = Alignment.Center) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = ink,
            modifier = Modifier.size(24.dp),
        )
    }
}

/** Standard E-Ink screen scaffold: Light or Dark monochrome canvas, 64dp header + 3dp solid divider. */
@Composable
fun EinkScreen(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalEinkPalette.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                SquareIconButton(icon = AtlifyIcons.Back, contentDescription = "Back", onClick = onBack)
            } else {
                Spacer(Modifier.width(8.dp))
            }
            TextMMD(
                text = title,
                color = palette.ink,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
            )
            actions()
        }
        HorizontalDividerMMD(thickness = 3.dp, color = palette.ink)
        content()
    }
}

/** Equal-height (72dp) navigation row following Mudita's "follow the lines" rule. */
@Composable
fun NavRow(
    label: String,
    value: String? = null,
    onClick: () -> Unit,
    showDivider: Boolean = true,
) {
    val palette = LocalEinkPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clickable(interactionSource = null, indication = NoIndication, onClick = onClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                TextMMD(
                    text = label,
                    color = palette.ink,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!value.isNullOrBlank()) {
                    TextMMD(
                        text = value,
                        color = palette.muted,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Icon(
                imageVector = AtlifyIcons.ChevronRight,
                contentDescription = null,
                tint = palette.ink,
                modifier = Modifier.size(22.dp),
            )
        }
        if (showDivider) DottedDivider()
    }
}

/** Equal-height (72dp) binary setting row with SwitchMMD. */
@Composable
fun SwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    showDivider: Boolean = true,
) {
    val palette = LocalEinkPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clickable(interactionSource = null, indication = NoIndication) { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextMMD(
                text = label,
                color = palette.ink,
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            SwitchMMD(checked = checked, onCheckedChange = onCheckedChange)
        }
        if (showDivider) DottedDivider()
    }
}

/** Equal-height (72dp) single-select choice row with crisp monochrome checkmark indicator. */
@Composable
fun ChoiceRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    showDivider: Boolean = true,
) {
    val palette = LocalEinkPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .clickable(interactionSource = null, indication = NoIndication, onClick = onClick)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            TextMMD(
                text = label,
                color = palette.ink,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (selected) {
                Icon(
                    imageVector = AtlifyIcons.Check,
                    contentDescription = "Selected",
                    tint = palette.ink,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        if (showDivider) DottedDivider()
    }
}

/** Quiet bottom status line shown only when an error or sync notice needs attention. */
@Composable
fun StatusFooter(message: String, modifier: Modifier = Modifier) {
    val palette = LocalEinkPalette.current
    Column(modifier = modifier.fillMaxWidth().background(palette.canvas)) {
        HorizontalDividerMMD(thickness = 2.dp, color = palette.ink)
        TextMMD(
            text = message,
            color = palette.muted,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}
