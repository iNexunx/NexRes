package nx.scale.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import nx.scale.data.PrivilegeStatus
import nx.scale.ui.theme.LocalNexScaleExtra
import nx.scale.util.LocalAppStrings

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    corner: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    val extra = LocalNexScaleExtra.current
    val shape = RoundedCornerShape(corner)
    val borderBrush = if (extra.isLiquidGlass) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (extra.isDark) 0.32f else 0.90f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        Brush.linearGradient(listOf(extra.cardBorder, extra.cardBorder))
    }
    val borderWidth = if (extra.isLiquidGlass) 1.dp else 1.dp
    Card(
        modifier = modifier
            .border(BorderStroke(borderWidth, borderBrush), shape)
            .then(
                if (extra.isLiquidGlass) Modifier.drawWithCache {
                    val grad = Brush.verticalGradient(
                        colors = listOf(extra.glassTop, extra.glassBottom)
                    )
                    onDrawWithContent {
                        drawContent()
                        drawRect(brush = grad)
                    }
                } else Modifier
            ),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = extra.cardContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) { content() }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(if (compact) 34.dp else 44.dp),
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = containerColor, contentColor = contentColor),
        contentPadding = PaddingValues(horizontal = if (compact) 12.dp else 18.dp, vertical = if (compact) 4.dp else 8.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, style = if (compact) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun PillOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(if (compact) 30.dp else 44.dp),
        enabled = enabled,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        contentPadding = PaddingValues(horizontal = if (compact) 10.dp else 18.dp, vertical = if (compact) 2.dp else 8.dp)
    ) {
        Text(text, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun StatusChip(status: PrivilegeStatus, onClick: () -> Unit, modifier: Modifier = Modifier, compact: Boolean = false) {
    val s = LocalAppStrings.current
    val (label, bg, fg) = when (status) {
        PrivilegeStatus.ROOT -> Triple(s.statusRoot, Color(0xFF1F8F5F).copy(alpha = 0.18f), Color(0xFF2EBD85))
        PrivilegeStatus.SHIZUKU -> Triple(s.statusShizuku, MaterialTheme.colorScheme.primary.copy(alpha = 0.16f), MaterialTheme.colorScheme.primary)
        PrivilegeStatus.NONE -> Triple(s.statusNone, Color(0xFFE04A5A).copy(alpha = 0.16f), Color(0xFFE05A68))
        PrivilegeStatus.CHECKING -> Triple(s.statusChecking, MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f), MaterialTheme.colorScheme.onSurfaceVariant)
    }
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.35f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 5.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(if (compact) 6.dp else 8.dp).clip(CircleShape).background(fg))
        Spacer(Modifier.width(if (compact) 6.dp else 8.dp))
        Text(label, color = fg, style = if (compact) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
    }
}

@Composable
fun SectionTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

@Composable
fun InfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, softWrap = false)
    }
}

@Composable
fun glassDialogModifier(shape: RoundedCornerShape = RoundedCornerShape(24.dp)): Modifier {
    val extra = LocalNexScaleExtra.current
    val borderBrush = if (extra.isLiquidGlass) {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = if (extra.isDark) 0.32f else 0.90f),
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
            ),
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        Brush.linearGradient(listOf(MaterialTheme.colorScheme.outlineVariant, MaterialTheme.colorScheme.outlineVariant))
    }
    val borderWidth = if (extra.isLiquidGlass) 1.dp else 1.dp
    return Modifier.border(BorderStroke(borderWidth, borderBrush), shape).then(
        if (extra.isLiquidGlass) Modifier.drawWithCache {
            val grad = Brush.verticalGradient(listOf(extra.glassTop, extra.glassBottom))
            onDrawWithContent { drawContent(); drawRect(brush = grad) }
        } else Modifier
    )
}

@Composable
fun glassDialogContainerColor(): Color {
    val extra = LocalNexScaleExtra.current
    return when {
        extra.isLiquidGlass && !extra.isDark -> Color.White.copy(alpha = 0.72f)
        extra.isLiquidGlass -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.42f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
}

@Composable
fun SegmentedPillOption(selected: Boolean, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(50)
    val bg = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val fg = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
    val border = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
    Box(
        modifier = modifier
            .clip(shape)
            .background(bg)
            .border(1.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = fg, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, maxLines = 1, softWrap = false)
    }
}
