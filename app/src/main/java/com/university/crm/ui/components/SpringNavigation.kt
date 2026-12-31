package com.university.crm.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmElevation
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmSpacing

/**
 * Item model for [SpringBottomNavBar].
 */
data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector = icon,
    val badgeCount: Int = 0,
)

/**
 * Modern curved-arch floating bottom navigation bar inspired by sleek mobile UI:
 * - Pure white rounded bar with a smooth cubic-Bezier center upward bump/arch
 * - Elevated circular center spring action button (index 2 = Calls)
 * - 4 flanking tabs with playful pastel active blob, bouncy spring icon scale,
 *   crisp bundled Inter labels, and unread badges.
 */
@Composable
fun SpringBottomNavBar(
    items: List<BottomNavItem>,
    selectedRoute: String,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    val centerIndex = if (items.size == 5) 2 else -1
    val selectedIndex = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)

    val barShapeHeight = 64.dp
    val archHeight = 20.dp
    val totalHeight = barShapeHeight + archHeight

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .height(totalHeight),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // Curved white bar with smooth upward center arch
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(totalHeight)
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(26.dp),
                    ambientColor = CrmColors.ShadowAmbient,
                    spotColor = CrmColors.ShadowSpot,
                    clip = false,
                ),
        ) {
            val w = size.width
            val h = size.height
            val topY = archHeight.toPx()
            val corner = 26.dp.toPx()
            val cx = w / 2f
            val bumpHalfW = if (centerIndex >= 0) 56.dp.toPx() else 0f
            val bumpTopY = if (centerIndex >= 0) 2.dp.toPx() else topY

            val path = Path().apply {
                // Start after top-left corner
                moveTo(corner, topY)
                if (centerIndex >= 0) {
                    lineTo(cx - bumpHalfW, topY)
                    // Smooth cubic curve up to center crest
                    cubicTo(
                        cx - bumpHalfW * 0.55f, topY,
                        cx - bumpHalfW * 0.48f, bumpTopY,
                        cx, bumpTopY,
                    )
                    // Smooth cubic curve back down
                    cubicTo(
                        cx + bumpHalfW * 0.48f, bumpTopY,
                        cx + bumpHalfW * 0.55f, topY,
                        cx + bumpHalfW, topY,
                    )
                }
                lineTo(w - corner, topY)
                // Top-right corner
                quadraticTo(w, topY, w, topY + corner)
                lineTo(w, h - corner)
                // Bottom-right corner
                quadraticTo(w, h, w - corner, h)
                lineTo(corner, h)
                // Bottom-left corner
                quadraticTo(0f, h, 0f, h - corner)
                lineTo(0f, topY + corner)
                // Top-left corner
                quadraticTo(0f, topY, corner, topY)
                close()
            }

            drawPath(path = path, color = Color.White)
            drawPath(
                path = path,
                color = CrmColors.Border.copy(alpha = 0.7f),
                style = Stroke(width = 1.dp.toPx()),
            )
        }

        // Flanking tabs row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(barShapeHeight)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                if (index == centerIndex) {
                    // Reserve space under elevated center button
                    Spacer(modifier = Modifier.weight(1.15f))
                } else {
                    val isSelected = index == selectedIndex
                    val scale by animateFloatAsState(
                        targetValue = if (isSelected) 1.12f else 0.96f,
                        animationSpec = CrmMotion.BouncySpring,
                        label = "navIconScale_$index",
                    )
                    val blobScale by animateFloatAsState(
                        targetValue = if (isSelected) 1f else 0f,
                        animationSpec = CrmMotion.BouncySpring,
                        label = "navBlobScale_$index",
                    )
                    val iconTint by animateColorAsState(
                        targetValue = if (isSelected) CrmColors.Primary else CrmColors.TextSecondary,
                        animationSpec = CrmMotion.snappySpec(),
                        label = "navIconTint_$index",
                    )
                    val labelColor by animateColorAsState(
                        targetValue = if (isSelected) CrmColors.Primary else CrmColors.TextTertiary,
                        animationSpec = CrmMotion.snappySpec(),
                        label = "navLabelColor_$index",
                    )
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onSelectRoute(item.route) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                // Playful offset pastel blob behind active icon (Reference Image 3 style)
                                Box(
                                    modifier = Modifier
                                        .offset(x = 5.dp, y = (-3).dp)
                                        .size(16.dp)
                                        .graphicsLayer {
                                            scaleX = blobScale
                                            scaleY = blobScale
                                        }
                                        .clip(CircleShape)
                                        .background(CrmColors.Primary.copy(alpha = 0.22f)),
                                )
                                Box(contentAlignment = Alignment.TopEnd) {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.icon,
                                        contentDescription = item.label,
                                        tint = iconTint,
                                        modifier = Modifier
                                            .size(22.dp)
                                            .graphicsLayer {
                                                scaleX = scale
                                                scaleY = scale
                                            },
                                    )
                                    if (item.badgeCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .offset(x = 8.dp, y = (-4).dp)
                                                .size(if (item.badgeCount > 9) 18.dp else 16.dp)
                                                .clip(CircleShape)
                                                .background(CrmColors.Danger),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = labelColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Elevated Center Circular Spring Action Button (index 2 = Calls)
        if (centerIndex >= 0) {
            val centerItem = items[centerIndex]
            val isCenterSelected = selectedIndex == centerIndex
            val centerScale by animateFloatAsState(
                targetValue = if (isCenterSelected) 1.09f else 1f,
                animationSpec = CrmMotion.BouncySpring,
                label = "centerFabScale",
            )
            val centerYOffset by animateDpAsState(
                targetValue = if (isCenterSelected) (-18).dp else (-14).dp,
                animationSpec = CrmMotion.bouncySpec(),
                label = "centerFabOffset",
            )
            val interactionSource = remember { MutableInteractionSource() }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = centerYOffset)
                    .size(58.dp)
                    .graphicsLayer {
                        scaleX = centerScale
                        scaleY = centerScale
                    }
                    .shadow(
                        elevation = if (isCenterSelected) 14.dp else 9.dp,
                        shape = CircleShape,
                        ambientColor = CrmColors.Primary.copy(alpha = 0.4f),
                        spotColor = CrmColors.Accent.copy(alpha = 0.45f),
                    )
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CrmColors.Primary, CrmColors.Accent),
                        ),
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onSelectRoute(centerItem.route) },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                // Crisp inner white ring echoing the reference eye/ring motif
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (isCenterSelected) Color.White.copy(alpha = 0.2f) else Color.Transparent,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isCenterSelected) centerItem.selectedIcon else centerItem.icon,
                        contentDescription = centerItem.label,
                        tint = Color.White,
                        modifier = Modifier.size(25.dp),
                    )
                }
            }
        }
    }
}

/**
 * Clean light top app bar with optional back arrow, subtitle, and action slot.
 */
@Composable
fun SpringTopBar(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    showDivider: Boolean = true,
    containerColor: Color = CrmColors.Surface,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.statusBars)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onBackClick != null) {
                    SpringIconButton(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBackClick,
                        containerColor = Color.Transparent,
                        borderColor = null,
                        size = 40.dp,
                    )
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = CrmColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.TextTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    content = actions,
                )
            }
            if (showDivider) {
                HorizontalDivider(thickness = 1.dp, color = CrmColors.BorderSubtle)
            }
        }
    }
}

/**
 * Light-mode rounded modal bottom sheet with crisp handle and optional title header.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpringSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = CrmColors.Surface,
        contentColor = CrmColors.TextPrimary,
        scrimColor = CrmColors.Scrim,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(CrmColors.BorderStrong),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
        ) {
            if (title != null) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = CrmColors.TextPrimary,
                )
                if (subtitle != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrmColors.TextTertiary,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            content()
        }
    }
}
