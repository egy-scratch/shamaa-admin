package com.egywarsha.shamaa.admin.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.egywarsha.shamaa.admin.ui.theme.LocalShamaaColors

@Composable
fun AppBackground(content: @Composable () -> Unit) {
    val c = LocalShamaaColors.current
    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(c.base, if (c.night) Color(0xFF0C0906) else c.base, c.base),
                ),
            ),
    ) { content() }
}

@Composable
fun SectionTitle(text: String, trailing: (@Composable () -> Unit)? = null) {
    val c = LocalShamaaColors.current
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
        trailing?.invoke()
        Spacer(Modifier.width(4.dp))
        Box(Modifier.size(6.dp).clip(CircleShape).background(c.gold))
    }
}

@Composable
fun Panel(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit,
) {
    val c = LocalShamaaColors.current
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(c.card)
            .border(1.dp, c.line, shape)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(16.dp),
        content = content,
    )
}

@Composable
fun LoadingBox(text: String = "بنجهّز البيانات…") {
    val c = LocalShamaaColors.current
    Column(
        Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        CircularProgressIndicator(color = c.gold, strokeWidth = 2.dp, modifier = Modifier.size(34.dp))
        Spacer(Modifier.height(14.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
fun EmptyBox(
    title: String,
    body: String? = null,
    icon: ImageVector = Icons.Outlined.Inbox,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = LocalShamaaColors.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(c.wash),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = c.gold, modifier = Modifier.size(28.dp)) }
        Spacer(Modifier.height(14.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        if (body != null) {
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = c.text3)
        }
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(14.dp))
            PrimaryButton(actionLabel, onAction)
        }
    }
}

@Composable
fun ErrorBox(message: String, onRetry: (() -> Unit)? = null) {
    val c = LocalShamaaColors.current
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(64.dp).clip(CircleShape).background(c.dangerWash),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Outlined.CloudOff, null, tint = c.danger, modifier = Modifier.size(28.dp)) }
        Spacer(Modifier.height(14.dp))
        Text("مش قادرين نكمّل", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = c.text3)
        if (onRetry != null) {
            Spacer(Modifier.height(16.dp))
            PrimaryButton("جرّب تاني", onRetry)
        }
    }
}

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = false,
) {
    val c = LocalShamaaColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (enabled) c.gold else c.gold.copy(alpha = 0.32f),
        modifier = modifier.height(46.dp),
    ) {
        Box(
            Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) c.onGold else c.onGold.copy(alpha = 0.75f),
            )
        }
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    fillWidth: Boolean = false,
) {
    val c = LocalShamaaColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (enabled) c.gold.copy(alpha = 0.5f) else c.line),
        modifier = modifier.height(46.dp),
    ) {
        Box(
            Modifier
                .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
                .clickable(enabled = enabled) { onClick() }
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text,
                style = MaterialTheme.typography.labelLarge,
                color = if (enabled) c.text else c.text3,
            )
        }
    }
}

@Composable
fun Pill(text: String, tone: Tone = Tone.Neutral) {
    val c = LocalShamaaColors.current
    val (fg, bg) = when (tone) {
        Tone.Gold -> c.gold to c.wash
        Tone.Success -> c.success to c.successWash
        Tone.Danger -> c.danger to c.dangerWash
        Tone.Warn -> c.warn to c.warnWash
        Tone.Neutral -> c.text2 to c.raised
    }
    Box(
        Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
    }
}

enum class Tone { Gold, Success, Danger, Warn, Neutral }

@Composable
fun StatTile(
    label: String,
    value: String,
    sub: String? = null,
    tone: Tone = Tone.Gold,
    modifier: Modifier = Modifier,
) {
    val c = LocalShamaaColors.current
    val accent = when (tone) {
        Tone.Gold -> c.gold
        Tone.Success -> c.success
        Tone.Danger -> c.danger
        Tone.Warn -> c.warn
        Tone.Neutral -> c.text2
    }
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(c.card)
            .border(1.dp, c.line, RoundedCornerShape(18.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = c.text3, maxLines = 1)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            value,
            style = MaterialTheme.typography.headlineSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (sub != null) {
            Spacer(Modifier.height(2.dp))
            Text(sub, style = MaterialTheme.typography.bodySmall, color = c.text3, maxLines = 2)
        }
    }
}

@Composable
fun KeyValue(label: String, value: String, mono: Boolean = false) {
    val c = LocalShamaaColors.current
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = c.text3, modifier = Modifier.width(110.dp))
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = c.text,
            fontWeight = if (mono) FontWeight.Medium else FontWeight.Normal,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun InitialsAvatar(name: String?, size: Int = 44) {
    val c = LocalShamaaColors.current
    val initials = (name ?: "؟").trim().split(" ").filter { it.isNotBlank() }.take(2)
        .joinToString("") { it.first().toString() }
    Box(
        Modifier.size(size.dp).clip(CircleShape).background(c.wash),
        contentAlignment = Alignment.Center,
    ) {
        Text(initials.ifBlank { "؟" }, style = MaterialTheme.typography.titleMedium, color = c.gold)
    }
}

@Composable
fun MiniBars(points: List<Pair<String, Double>>, modifier: Modifier = Modifier) {
    val c = LocalShamaaColors.current
    val max = (points.maxOfOrNull { it.second } ?: 0.0).coerceAtLeast(1.0)
    Row(
        modifier.fillMaxWidth().height(130.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        points.forEach { (label, value) ->
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                val h = (value / max * 84.0).coerceAtLeast(if (value > 0) 6.0 else 2.0)
                Box(
                    Modifier
                        .fillMaxWidth(0.62f)
                        .height(h.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(c.goldHi, if (value > 0) c.gold else c.line),
                            ),
                        ),
                )
                Spacer(Modifier.height(6.dp))
                Text(label, style = MaterialTheme.typography.labelSmall, color = c.text3, maxLines = 1)
            }
        }
    }
}

@Composable
fun ProgressRow(label: String, value: Double, total: Double) {
    val c = LocalShamaaColors.current
    val frac = if (total <= 0) 0f else (value / total).toFloat().coerceIn(0f, 1f)
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Row {
            Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(com.egywarsha.shamaa.admin.core.Fmt.egp(value), style = MaterialTheme.typography.labelMedium, color = c.gold)
        }
        Spacer(Modifier.height(6.dp))
        Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)).background(c.raised)) {
            Box(Modifier.fillMaxWidth(frac).height(6.dp).clip(RoundedCornerShape(999.dp)).background(c.gold))
        }
    }
}

@Composable
fun Hairline() {
    val c = LocalShamaaColors.current
    Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
}
