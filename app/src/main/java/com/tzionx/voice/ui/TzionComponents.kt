package com.tzionx.voice.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jemcik.jemrec.ui.tap
import com.tzionx.voice.ui.theme.TzionColors

@Composable
fun TzionLogoEmblem(
    size: Dp = 64.dp,
    modifier: Modifier = Modifier,
) {
    val p = TzionColors.palette
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = p.charcoalCard,
        border = BorderStroke(1.5.dp, Brush.linearGradient(listOf(p.accentCyan, p.accentIndigo))),
        tonalElevation = 4.dp,
    ) {
        Canvas(modifier = Modifier.padding(size * 0.22f)) {
            val w = this.size.width
            val h = this.size.height
            val barWidth = w / 7f
            val heights = listOf(0.36f, 0.68f, 1.0f, 0.68f, 0.36f)
            val colors = listOf(p.accentCyan, p.accentIndigo, p.emerald, p.accentIndigo, p.accentCyan)
            val spacing = (w - barWidth * heights.size) / (heights.size - 1)
            heights.forEachIndexed { i, ratio ->
                val bh = h * ratio
                val x = i * (barWidth + spacing)
                val y = (h - bh) / 2f
                drawRoundRect(
                    color = colors[i],
                    topLeft = Offset(x, y),
                    size = Size(barWidth, bh),
                    cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            }
        }
    }
}

@Composable
fun TzionTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    busy: Boolean = false,
    actions: @Composable () -> Unit = {},
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(p.navySurface)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBack != null) {
                IconButton(onClick = { haptics.tap(); onBack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = p.textPrimary,
                    )
                }
            } else {
                Spacer(Modifier.width(4.dp))
                TzionLogoEmblem(size = 36.dp)
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = p.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = p.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            actions()
        }
        if (busy) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth().height(2.dp),
                color = p.accentCyan,
                trackColor = p.borderSubtle,
            )
        } else {
            HorizontalDivider(color = p.borderSubtle)
        }
    }
}

@Composable
fun TzionCard(
    modifier: Modifier = Modifier,
    containerColor: Color = TzionColors.palette.charcoalCard,
    borderColor: Color = TzionColors.palette.borderSubtle,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content,
        )
    }
}

@Composable
fun TzionSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = TzionColors.palette.accentCyan,
        modifier = modifier.padding(top = 6.dp, bottom = 2.dp),
    )
}

@Composable
fun TzionStatusPill(
    label: String,
    color: Color,
    container: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = container,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun TzionSettingSwitchRow(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    summaryColor: Color = TzionColors.palette.textSecondary,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { haptics.tap(); onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = p.accentCyan, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = p.textPrimary)
            Text(summary, style = MaterialTheme.typography.bodySmall, color = summaryColor)
        }
        Switch(
            checked = checked,
            onCheckedChange = { haptics.tap(); onCheckedChange(it) },
            enabled = enabled,
        )
    }
}

@Composable
fun TzionSettingActionRow(
    title: String,
    summary: String,
    icon: ImageVector? = null,
    titleColor: Color = TzionColors.palette.textPrimary,
    summaryColor: Color = TzionColors.palette.textSecondary,
    iconTint: Color = TzionColors.palette.accentCyan,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val p = TzionColors.palette
    val haptics = LocalHapticFeedback.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable { haptics.tap(); onClick() }
                } else {
                    Modifier
                },
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = titleColor)
            Text(summary, style = MaterialTheme.typography.bodySmall, color = summaryColor)
        }
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = p.textSecondary,
            )
        }
    }
}

@Composable
fun <T> TzionChoiceDialog(
    title: String,
    intro: String? = null,
    choices: List<T>,
    selected: T,
    label: (T) -> String,
    detail: ((T) -> String)? = null,
    onChoose: (T) -> Unit,
    onDismiss: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                if (!intro.isNullOrBlank()) {
                    Text(
                        intro,
                        style = MaterialTheme.typography.bodySmall,
                        color = TzionColors.palette.textSecondary,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                choices.forEach { choice ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .selectable(
                                selected = choice == selected,
                                role = Role.RadioButton,
                                onClick = {
                                    haptics.tap()
                                    onChoose(choice)
                                    onDismiss()
                                },
                            )
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RadioButton(selected = choice == selected, onClick = null)
                        Column(Modifier.weight(1f)) {
                            Text(label(choice), style = MaterialTheme.typography.bodyLarge)
                            detail?.invoke(choice)?.let { desc ->
                                Text(
                                    desc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TzionColors.palette.textSecondary,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}
