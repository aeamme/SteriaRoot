package org.witaqua.pwn.device.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import org.witaqua.pwn.device.ui.theme.LocalGlassPalette

/**
 * The colourful, slowly drifting light behind every glass surface. Blurring
 * these orbs rather than the panels themselves is what gives the translucent
 * cards something soft to refract, and it keeps the effect cheap: no backdrop
 * capture, just a few blurred gradients.
 */
@Composable
fun LiquidBackdrop(modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    val transition = rememberInfiniteTransition(label = "liquid-backdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift",
    )
    val driftSlow by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 31_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "drift-slow",
    )
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(palette.backgroundBase, palette.backgroundBaseAlt, palette.backgroundBase),
                ),
            ),
    ) {
        GlowOrb(
            color = palette.orbA,
            size = 420.dp,
            x = (-140 + 70 * drift).dp,
            y = (-120 + 40 * driftSlow).dp,
        )
        GlowOrb(
            color = palette.orbB,
            size = 380.dp,
            x = (180 + 60 * driftSlow).dp,
            y = (120 + 90 * drift).dp,
        )
        GlowOrb(
            color = palette.orbC,
            size = 360.dp,
            x = (-60 + 50 * driftSlow).dp,
            y = (520 + 50 * drift).dp,
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, palette.backgroundBase.copy(alpha = 0.35f)),
                    ),
                ),
        )
    }
}

@Composable
private fun GlowOrb(color: Color, size: Dp, x: Dp, y: Dp) {
    Box(
        Modifier
            .offset(x = x, y = y)
            .size(size)
            .blur(radius = 110.dp, edgeTreatment = BlurredEdgeTreatment.Unbounded)
            .background(
                Brush.radialGradient(
                    colors = listOf(color, color.copy(alpha = 0f)),
                ),
            ),
    )
}

/**
 * A frosted panel: a soft shadow, a translucent white fill, a bright top edge
 * that fades to nothing, and a thin highlight along the top of the glass.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(26.dp),
    tint: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val palette = LocalGlassPalette.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && onClick != null) 0.985f else 1f,
        animationSpec = spring(stiffness = 700f),
        label = "glass-press",
    )
    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 14.dp,
                shape = shape,
                clip = false,
                ambientColor = palette.shadow.copy(alpha = 0.30f),
                spotColor = palette.shadow.copy(alpha = 0.34f),
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(palette.glassFillStrong, palette.glassFill)),
            )
            .then(
                if (tint != null) {
                    Modifier.background(
                        Brush.verticalGradient(
                            listOf(
                                tint.copy(alpha = if (palette.isDark) 0.30f else 0.20f),
                                tint.copy(alpha = if (palette.isDark) 0.08f else 0.04f),
                            ),
                        ),
                    )
                } else {
                    Modifier
                },
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(palette.glassEdgeTop, palette.glassEdgeBottom),
                ),
                shape = shape,
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick,
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = if (palette.isDark) 0.05f else 0.20f),
                            Color.Transparent,
                        ),
                        endY = 160f,
                    ),
                ),
        )
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun GlassDivider(startIndent: Dp = 0.dp) {
    val palette = LocalGlassPalette.current
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = startIndent)
            .height(0.7.dp)
            .background(palette.hairline),
    )
}

@Composable
fun SectionHeader(text: String) {
    val palette = LocalGlassPalette.current
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.9.sp,
        color = palette.textSecondary,
        modifier = Modifier.padding(start = 14.dp, top = 12.dp, bottom = 2.dp),
    )
}

@Composable
fun GlassRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    value: String? = null,
    iconTint: Color = LocalGlassPalette.current.tint,
    showChevron: Boolean = false,
    switchRole: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .then(
                            if (switchRole) {
                                Modifier.semantics { role = Role.Switch }
                            } else {
                                Modifier
                            },
                        )
                        .clickable(onClick = onClick)
                } else {
                    Modifier
                },
            )
            .defaultMinSize(minHeight = 56.dp)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(iconTint.copy(alpha = if (palette.isDark) 0.20f else 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (value != null) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        trailing?.invoke()
        if (showChevron) {
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = palette.textSecondary.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
fun GlassToggle(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    val offset by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 700f),
        label = "toggle-thumb",
    )
    val trackColor by androidx.compose.animation.animateColorAsState(
        targetValue = if (checked) palette.tint else palette.toggleOff,
        animationSpec = tween(durationMillis = 180),
        label = "toggle-track",
    )
    val toggleModifier = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            role = Role.Switch,
            onValueChange = onCheckedChange,
        )
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .then(toggleModifier)
            .size(width = 52.dp, height = 32.dp)
            .clip(CircleShape)
            .background(trackColor)
            .padding(2.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .offset(x = offset)
                .size(28.dp)
                .shadow(4.dp, CircleShape, clip = false)
                .background(Color.White, CircleShape),
        )
    }
}

@Composable
fun GlassSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(15.dp))
            .background(palette.trackFill)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (selected) {
                            Modifier.shadow(3.dp, RoundedCornerShape(12.dp), clip = false)
                        } else {
                            Modifier
                        },
                    )
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) palette.selectedSegment else Color.Transparent)
                    .clickable { onSelected(index) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) palette.textPrimary else palette.textSecondary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    prominent: Boolean = true,
    fillWidth: Boolean = true,
) {
    val palette = LocalGlassPalette.current
    val shape = CircleShape
    val widthModifier = if (fillWidth) Modifier.fillMaxWidth() else Modifier
    if (prominent) {
        Box(
            modifier = modifier
                .then(widthModifier)
                .height(52.dp)
                .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
                .shadow(16.dp, shape, clip = false, spotColor = palette.tint.copy(alpha = 0.55f))
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        listOf(lerp(palette.tint, Color.White, 0.14f), palette.tintDeep),
                    ),
                )
                .border(1.dp, Color.White.copy(alpha = 0.28f), shape)
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
        }
    } else {
        GlassCard(
            modifier = modifier
                .then(widthModifier)
                .height(52.dp)
                .graphicsLayer { alpha = if (enabled) 1f else 0.45f },
            shape = shape,
            contentPadding = PaddingValues(0.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = enabled, onClick = onClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                )
            }
        }
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = LocalGlassPalette.current.textPrimary,
) {
    val palette = LocalGlassPalette.current
    Box(
        modifier = modifier
            .size(38.dp)
            .shadow(6.dp, CircleShape, clip = false, ambientColor = palette.shadow.copy(alpha = 0.2f))
            .clip(CircleShape)
            .background(palette.glassFillStrong)
            .border(1.dp, palette.glassEdgeTop.copy(alpha = 0.6f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(19.dp))
    }
}

data class GlassTab(val icon: ImageVector, val label: String)

@Composable
fun GlassTabBar(
    tabs: List<GlassTab>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalGlassPalette.current
    GlassCard(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        contentPadding = PaddingValues(6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            tabs.forEachIndexed { index, tab ->
                val selected = index == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            if (selected) {
                                palette.tint.copy(alpha = if (palette.isDark) 0.26f else 0.18f)
                            } else {
                                Color.Transparent
                            },
                        )
                        .clickable { onSelected(index) }
                        .padding(vertical = 9.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = if (selected) palette.tint else palette.textSecondary,
                        modifier = Modifier.size(23.dp),
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (selected) palette.tint else palette.textSecondary,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * An iOS-shaped alert: a compact frosted card, centred, with its buttons split
 * by hairlines instead of trailing Material buttons.
 */
@Composable
fun GlassAlert(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String? = null,
    destructive: Boolean = false,
) {
    val palette = LocalGlassPalette.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 40.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 340.dp)
                    .fillMaxWidth()
                    .shadow(28.dp, RoundedCornerShape(30.dp), clip = false, spotColor = palette.shadow)
                    .clip(RoundedCornerShape(30.dp))
                    .background(palette.dialogFill)
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(palette.glassEdgeTop, palette.glassEdgeBottom),
                        ),
                        RoundedCornerShape(30.dp),
                    ),
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                    )
                }
                GlassDivider()
                Row(modifier = Modifier.height(50.dp)) {
                    if (dismissLabel != null) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clickable(onClick = onDismiss),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = dismissLabel,
                                style = MaterialTheme.typography.bodyLarge,
                                color = palette.tint,
                            )
                        }
                        Box(
                            Modifier
                                .width(0.7.dp)
                                .fillMaxSize()
                                .background(palette.hairline),
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable(onClick = onConfirm),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = confirmLabel,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (destructive) palette.danger else palette.tint,
                        )
                    }
                }
            }
        }
    }
}

/** A soft, blurred halo used behind icons and status glyphs. */
@Composable
fun IconHalo(
    color: Color,
    size: Dp = 48.dp,
    content: @Composable () -> Unit,
) {
    val palette = LocalGlassPalette.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        color.copy(alpha = if (palette.isDark) 0.34f else 0.24f),
                        color.copy(alpha = 0.06f),
                    ),
                ),
            )
            .border(1.dp, color.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
