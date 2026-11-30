package com.app.nosatmosphereeffect.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aethra.design.Aethra
import com.aethra.design.AethraButton
import com.aethra.design.AethraIcon
import com.aethra.design.AethraIcons
import com.aethra.design.AethraMotion
import com.aethra.design.AethraSegmented
import com.aethra.design.AethraShapes
import com.aethra.design.AethraText
import com.app.nosatmosphereeffect.R
import com.app.nosatmosphereeffect.ui.components.WallpaperTransitionPreview
import com.app.nosatmosphereeffect.ui.components.effectFamilyIcon
import com.app.nosatmosphereeffect.ui.model.EffectCatalog
import com.app.nosatmosphereeffect.ui.model.EffectFamily
import com.app.nosatmosphereeffect.ui.model.EffectItem
import com.app.nosatmosphereeffect.ui.preview.EffectPreviewSettingsMode

/**
 * Effect selector. A large live preview on top, a strip of effects to switch between right under it, then the
 * selected effect's description and direction, with the continue button pinned to the bottom. The state is the same
 * as before: the chosen effect id is the only thing kept, family and direction are read back from it.
 */
@Composable
fun EffectSelectionScreen(
    title: String,
    effects: List<EffectItem>,
    previewBitmap: ImageBitmap?,
    onEffectClick: (EffectItem) -> Unit,
    onBack: () -> Unit
) {
    val c = Aethra.colors
    val families = remember(effects) { EffectCatalog.families(effects) }
    var selectedId by rememberSaveable(effects) { mutableStateOf(effects.firstOrNull()?.id.orEmpty()) }
    var autoPlay by rememberSaveable { mutableStateOf(true) }
    var manualProgress by rememberSaveable { mutableFloatStateOf(0f) }
    val selected = effects.firstOrNull { it.id == selectedId } ?: effects.first()
    val selectedFamily = families.first { it.forward == selected || it.reverse == selected }
    val reversed = selected == selectedFamily.reverse
    val previewScale = remember { Animatable(1f) }
    val haptics = LocalHapticFeedback.current
    val previewHeight = (LocalConfiguration.current.screenHeightDp * 0.40f).coerceIn(240f, 460f).dp

    LaunchedEffect(selectedId) {
        autoPlay = true
        previewScale.snapTo(0.97f)
        previewScale.animateTo(1f, spring(stiffness = 420f, dampingRatio = 0.7f))
    }

    Column(Modifier.fillMaxSize().background(c.background)) {
        Column(
            Modifier.weight(1f).fillMaxWidth().statusBarsPadding().verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(AethraShapes.pill).clickable(role = Role.Button, onClick = onBack),
                    contentAlignment = Alignment.Center,
                ) { AethraIcon(AethraIcons.Chevron, c.textPrimary, Modifier.rotate(180f), 24.dp, stringResource(R.string.common_back)) }
                AethraText(title, Modifier.semantics { heading() }, Aethra.type.title, maxLines = 1)
            }

            // ---- preview
            Box(
                Modifier.padding(top = 12.dp).height(previewHeight).aspectRatio(0.62f)
                    .graphicsLayer { scaleX = previewScale.value; scaleY = previewScale.value }
                    .clip(AethraShapes.hero).border(1.dp, c.outline, AethraShapes.hero),
            ) {
                WallpaperTransitionPreview(
                    effectId = selected.id,
                    wallpaper = previewBitmap,
                    progress = if (autoPlay) null else manualProgress,
                    settingsMode = EffectPreviewSettingsMode.EFFECT_DEFAULTS,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            PositionPill(
                autoPlay, manualProgress, { autoPlay = true }, { autoPlay = false; manualProgress = it },
                Modifier.padding(top = 14.dp),
            )

            // ---- effect strip
            AethraText(
                stringResource(R.string.effects_title).uppercase(), Modifier.fillMaxWidth().padding(start = 24.dp, top = 22.dp, bottom = 8.dp).semantics { heading() },
                Aethra.type.label, c.textTertiary,
            )
            LazyRow(contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(families, key = { it.forward.id }) { family ->
                    FamilyChip(family, family == selectedFamily) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        selectedId = family.pick(reversed).id
                    }
                }
            }

            // ---- details
            Column(Modifier.fillMaxWidth().widthIn(max = 720.dp).padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AnimatedContent(selectedFamily.forward, transitionSpec = { fadeIn(tween(AethraMotion.FAST)) togetherWith fadeOut(tween(AethraMotion.FAST)) }, label = "effectTitle") { forward ->
                    AethraText(stringResource(forward.title), style = Aethra.type.display, maxLines = 2)
                }
                AnimatedContent(selected.description, transitionSpec = { fadeIn(tween(AethraMotion.FAST)) togetherWith fadeOut(tween(AethraMotion.FAST)) }, label = "effectDescription") { d ->
                    AethraText(stringResource(d), style = Aethra.type.body, color = c.textSecondary)
                }
                if (selectedFamily.reverse != null) {
                    AethraText(stringResource(R.string.effects_direction).uppercase(), Modifier.padding(top = 6.dp), Aethra.type.label, c.textTertiary)
                    AethraSegmented(
                        listOfNotNull(selectedFamily.forward, selectedFamily.reverse).mapIndexed { i, item ->
                            (i == 1) to stringResource(item.transition, stringResource(item.name))
                        },
                        reversed,
                        { selectedId = selectedFamily.pick(it).id },
                    )
                }
            }
        }

        Box(Modifier.fillMaxWidth().background(c.surface).navigationBarsPadding().padding(horizontal = 20.dp, vertical = 12.dp), contentAlignment = Alignment.Center) {
            AnimatedContent(selected, transitionSpec = { fadeIn(tween(AethraMotion.FAST)) togetherWith fadeOut(tween(AethraMotion.FAST)) }, label = "continue") { effect ->
                AethraButton(
                    stringResource(R.string.effects_continue_with, stringResource(effect.title)),
                    { onEffectClick(effect) },
                    Modifier.fillMaxWidth().widthIn(max = 720.dp),
                )
            }
        }
    }
}

@Composable
private fun FamilyChip(family: EffectFamily, selected: Boolean, onClick: () -> Unit) {
    val c = Aethra.colors
    val border by animateColorAsState(if (selected) c.accent else c.outline, tween(AethraMotion.FAST), label = "chipBorder")
    val bg by animateColorAsState(if (selected) c.accentWash else c.surface, tween(AethraMotion.FAST), label = "chipBg")
    val tint = if (selected) c.accent else c.textSecondary
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier.width(112.dp).clip(shape).background(bg).border(if (selected) 1.5.dp else 1.dp, border, shape)
            .clickable(role = Role.RadioButton, onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(effectFamilyIcon(family.forward.id), null, tint = tint, modifier = Modifier.size(26.dp))
            Spacer(Modifier.weight(1f))
            if (family.reverse != null) AethraText("⇄", style = Aethra.type.caption, color = c.textTertiary)
        }
        AethraText(stringResource(family.forward.title), style = Aethra.type.bodyStrong, color = if (selected) c.textPrimary else c.textSecondary, maxLines = 2)
    }
}

/** Lock screen, play, home screen: which part of the transition the preview shows. */
@Composable
private fun PositionPill(autoPlay: Boolean, progress: Float, onAutoPlay: () -> Unit, onPosition: (Float) -> Unit, modifier: Modifier = Modifier) {
    val c = Aethra.colors
    Row(modifier.clip(AethraShapes.pill).background(c.surfaceRaised).border(1.dp, c.outline, AethraShapes.pill).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        PositionButton(!autoPlay && progress == 0f, Icons.Rounded.Lock, stringResource(R.string.effects_show_lock_screen)) { onPosition(0f) }
        PositionButton(autoPlay, Icons.Rounded.PlayArrow, stringResource(R.string.effects_play_transition), onAutoPlay)
        PositionButton(!autoPlay && progress == 1f, Icons.Rounded.Home, stringResource(R.string.effects_show_home_screen)) { onPosition(1f) }
    }
}

@Composable
private fun PositionButton(selected: Boolean, icon: ImageVector, description: String, onClick: () -> Unit) {
    val c = Aethra.colors
    val bg by animateColorAsState(if (selected) c.accent else androidx.compose.ui.graphics.Color.Transparent, tween(AethraMotion.FAST), label = "posBg")
    Box(
        Modifier.size(width = 52.dp, height = 40.dp).clip(AethraShapes.pill).background(bg).clickable(role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, description, tint = if (selected) c.onAccent else c.textSecondary, modifier = Modifier.size(20.dp)) }
}
