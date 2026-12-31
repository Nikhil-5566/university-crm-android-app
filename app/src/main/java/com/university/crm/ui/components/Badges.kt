package com.university.crm.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.SemanticTone

/**
 * Alias for [SemanticTone] used on badges.
 */
typealias BadgeTone = SemanticTone

/**
 * Compact, high-contrast status pill following the light SaaS badge rule:
 * soft tinted background + matching subtle border + dark accessible text.
 */
@Composable
fun StatusBadge(
    label: String,
    modifier: Modifier = Modifier,
    tone: SemanticTone = SemanticTone.NEUTRAL,
    showDot: Boolean = false,
    icon: ImageVector? = null,
) {
    val target = tone.colors
    val containerColor by animateColorAsState(target.container, CrmMotion.snappySpec(), label = "badgeBg")
    val borderColor by animateColorAsState(target.border, CrmMotion.snappySpec(), label = "badgeBorder")
    val contentColor by animateColorAsState(target.content, CrmMotion.snappySpec(), label = "badgeFg")

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(12.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
            } else if (showDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(target.solid),
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Role badge with consistent semantic color mapping for
 * `SUPER_ADMIN`, `MANAGER` (TL / Manager), and `COUNSELLOR`.
 */
@Composable
fun RoleBadge(
    roleLabel: String,
    modifier: Modifier = Modifier,
    roleKey: String = roleLabel,
) {
    val normalized = roleKey.uppercase()
    val tone = when {
        normalized.contains("ADMIN") -> SemanticTone.ACCENT
        normalized.contains("MANAGER") || normalized.contains("TL") -> SemanticTone.INFO
        else -> SemanticTone.SUCCESS
    }
    StatusBadge(
        label = roleLabel,
        tone = tone,
        showDot = true,
        modifier = modifier,
    )
}

/**
 * Circular monogram avatar badge with soft semantic background.
 */
@Composable
fun AvatarBadge(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    tone: SemanticTone = SemanticTone.PRIMARY,
) {
    val initials = name
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "U" }

    val colors = tone.colors
    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = colors.container,
        border = BorderStroke(1.dp, colors.border),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = initials,
                color = colors.content,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.36f).sp,
                maxLines = 1,
            )
        }
    }
}
