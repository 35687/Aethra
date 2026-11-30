package com.aethra.design

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.composed
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.app.nosatmosphereeffect.R

@Composable
fun AethraText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = Aethra.type.body,
    color: Color = Aethra.colors.textPrimary,
    maxLines: Int = Int.MAX_VALUE,
) = BasicText(text, modifier, style.copy(color = color), maxLines = maxLines, overflow = TextOverflow.Ellipsis)

@Composable
fun AethraIcon(icon: ImageVector, tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, description: String? = null) {
    Image(
        painter = rememberVectorPainter(icon),
        contentDescription = description,
        colorFilter = ColorFilter.tint(tint),
        modifier = modifier.size(size),
    )
}

/** The Aethra mark. Uses the same vector as the launcher icon. */
@Composable
fun AethraMark(modifier: Modifier = Modifier, size: Dp = 32.dp) {
    Image(painterResource(R.drawable.ic_aethra_mark), contentDescription = "Aethra", modifier = modifier.size(size))
}

private fun Modifier.press(onClick: () -> Unit, role: Role = Role.Button): Modifier = composed {
    clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = role, onClick = onClick)
}

/** Translucent panel with a hairline border and a faint top light. */
@Composable
fun AethraSurface(
    modifier: Modifier = Modifier,
    shape: Shape = AethraShapes.card,
    color: Color = Aethra.colors.surface,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val c = Aethra.colors
    val light = if (c.isLight) Color(0x00FFFFFF) else Color(0x14FFFFFF)
    val border = Brush.verticalGradient(listOf(c.outline.copy(alpha = (c.outline.alpha * 1.8f).coerceAtMost(0.4f)), c.outline))
    Box(
        modifier
            .clip(shape)
            .background(color.copy(alpha = 0.94f))
            .background(Brush.verticalGradient(listOf(light, Color.Transparent), endY = 160f))
            .border(BorderStroke(1.dp, border), shape)
            .let { if (onClick != null) it.press(onClick) else it }
    ) { content() }
}

enum class AethraButtonKind { Primary, Secondary, Ghost }

@Composable
fun AethraButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, kind: AethraButtonKind = AethraButtonKind.Primary, icon: ImageVector? = null) {
    val c = Aethra.colors
    val bg = when (kind) { AethraButtonKind.Primary -> c.accent; AethraButtonKind.Secondary -> c.surfaceRaised; AethraButtonKind.Ghost -> Color.Transparent }
    val fg = when (kind) { AethraButtonKind.Primary -> c.onAccent; AethraButtonKind.Secondary -> c.textPrimary; AethraButtonKind.Ghost -> c.accent }
    Row(
        modifier
            .height(44.dp)
            .clip(AethraShapes.control)
            .background(bg)
            .let { if (kind == AethraButtonKind.Secondary) it.border(1.dp, c.outline, AethraShapes.control) else it }
            .press(onClick)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) { AethraIcon(icon, fg, size = 18.dp); Spacer(Modifier.width(8.dp)) }
        AethraText(text, style = Aethra.type.bodyStrong, color = fg, maxLines = 1)
    }
}

/** Small status marker: a point of light plus a label. */
@Composable
fun AethraStatus(text: String, ok: Boolean, modifier: Modifier = Modifier) {
    val c = Aethra.colors
    val tone = if (ok) c.success else c.warning
    Row(
        modifier.clip(AethraShapes.pill).background(tone.copy(alpha = 0.12f)).padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(6.dp).clip(AethraShapes.pill).background(tone))
        Spacer(Modifier.width(7.dp))
        AethraText(text, style = Aethra.type.caption, color = tone, maxLines = 1)
    }
}

@Composable
fun AethraSectionLabel(text: String, modifier: Modifier = Modifier) =
    AethraText(text.uppercase(), modifier.padding(horizontal = 4.dp), Aethra.type.label, Aethra.colors.textTertiary)

/** Row used in lists inside a surface. Disabled rows are not clickable and say why. */
@Composable
fun AethraRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    trailing: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val c = Aethra.colors
    Row(
        modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.press(onClick) else it }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Box(Modifier.size(36.dp).clip(AethraShapes.chip).background(c.accentWash), contentAlignment = Alignment.Center) {
                AethraIcon(icon, c.accent, size = 20.dp)
            }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            AethraText(title, style = Aethra.type.bodyStrong)
            if (subtitle != null) AethraText(subtitle, style = Aethra.type.caption, color = c.textSecondary)
        }
        if (trailing != null) { Spacer(Modifier.width(12.dp)); trailing() }
        else if (onClick != null) { Spacer(Modifier.width(8.dp)); AethraIcon(AethraIcons.Chevron, c.textTertiary, size = 18.dp) }
    }
}

@Composable
fun AethraDivider() = Box(Modifier.fillMaxWidth().padding(start = 66.dp).height(1.dp).background(Aethra.colors.outline))

/** Single-choice pills, used for theme mode. */
@Composable
fun <T> AethraSegmented(options: List<Pair<T, String>>, selected: T, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    val c = Aethra.colors
    Row(modifier.fillMaxWidth().clip(AethraShapes.control).background(c.surfaceRaised).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { (value, label) ->
            val on = value == selected
            val bg by animateColorAsState(if (on) c.accent else Color.Transparent, tween(AethraMotion.FAST), label = "seg")
            val fg by animateColorAsState(if (on) c.onAccent else c.textSecondary, tween(AethraMotion.FAST), label = "segfg")
            Box(
                Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(12.dp)).background(bg).press({ onSelect(value) }, Role.RadioButton),
                contentAlignment = Alignment.Center,
            ) { AethraText(label, style = Aethra.type.bodyStrong, color = fg, maxLines = 1) }
        }
    }
}

@Composable
fun AethraSwitch(checked: Boolean, onChange: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val c = Aethra.colors
    val track by animateColorAsState(if (checked) c.accent else c.surfaceRaised, tween(AethraMotion.FAST), label = "track")
    val offset by animateDpAsState(if (checked) 20.dp else 2.dp, tween(AethraMotion.MEDIUM, easing = AethraMotion.settle), label = "knob")
    Box(
        modifier.size(width = 46.dp, height = 28.dp).clip(AethraShapes.pill).background(track).border(1.dp, c.outline, AethraShapes.pill)
            .press({ onChange(!checked) }, Role.Switch),
    ) {
        Box(Modifier.padding(start = offset, top = 3.dp).size(22.dp).clip(AethraShapes.pill).background(if (checked) c.onAccent else c.textSecondary))
    }
}

data class AethraNavItem(val label: String, val icon: ImageVector, val badge: String? = null)

/**
 * Bottom navigation. A thin line of light sits above the selected item; unselected items are quiet.
 * Extensible: any number of items, the shell passes five.
 */
@Composable
fun AethraNavBar(items: List<AethraNavItem>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    val c = Aethra.colors
    Column(
        modifier.fillMaxWidth().background(c.background.copy(alpha = 0.96f)).windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.outline))
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp).height(64.dp)) {
            items.forEachIndexed { i, item ->
                val on = i == selected
                val tint by animateColorAsState(if (on) c.accent else c.textSecondary, tween(AethraMotion.FAST), label = "navtint")
                val line by animateDpAsState(if (on) 22.dp else 0.dp, tween(AethraMotion.MEDIUM, easing = AethraMotion.settle), label = "navline")
                Column(
                    Modifier.weight(1f).height(64.dp).semantics { contentDescription = item.label }.press({ onSelect(i) }, Role.Tab),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.padding(top = 0.dp).width(line).height(2.dp).clip(AethraShapes.pill).background(Brush.horizontalGradient(listOf(c.accent, c.accentSecondary))))
                    Spacer(Modifier.height(9.dp))
                    Box {
                        AethraIcon(item.icon, tint, size = 24.dp)
                        if (item.badge != null) {
                            Box(
                                Modifier.align(Alignment.TopEnd).padding(start = 14.dp).offset(x = 8.dp, y = (-4).dp)
                                    .clip(AethraShapes.pill).background(c.warning).padding(horizontal = 5.dp),
                                contentAlignment = Alignment.Center,
                            ) { AethraText(item.badge, style = Aethra.type.caption.copy(fontSize = 10.sp, lineHeight = 13.sp), color = c.background, maxLines = 1) }
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                    AethraText(item.label, style = Aethra.type.caption, color = tint, maxLines = 1)
                }
            }
        }
    }
}
