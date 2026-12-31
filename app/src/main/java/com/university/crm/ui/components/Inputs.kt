package com.university.crm.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion

/**
 * Spring-animated 6-digit OTP verification input with bouncing active box scale
 * and clear error / success states.
 */
@Composable
fun OtpInputField(
    otpValue: String,
    onOtpChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    digitCount: Int = 6,
    isError: Boolean = false,
    isSuccess: Boolean = false,
    enabled: Boolean = true,
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        BasicTextField(
            value = otpValue,
            onValueChange = { raw ->
                val filtered = raw.filter { it.isDigit() }.take(digitCount)
                onOtpChange(filtered)
            },
            enabled = enabled,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done,
            ),
            cursorBrush = SolidColor(CrmColors.Primary),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused },
            decorationBox = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                ) {
                    repeat(digitCount) { index ->
                        val char = otpValue.getOrNull(index)?.toString() ?: ""
                        val isCurrentSlot = isFocused && index == otpValue.length.coerceAtMost(digitCount - 1)
                        val isFilled = char.isNotEmpty()

                        val scale by animateFloatAsState(
                            targetValue = when {
                                isCurrentSlot -> 1.07f
                                isFilled -> 1.02f
                                else -> 1f
                            },
                            animationSpec = CrmMotion.BouncySpring,
                            label = "otpBoxScale",
                        )
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                isError -> CrmColors.Danger
                                isSuccess -> CrmColors.Success
                                isCurrentSlot -> CrmColors.Primary
                                isFilled -> CrmColors.PrimaryBorder
                                else -> CrmColors.Border
                            },
                            animationSpec = CrmMotion.snappySpec(),
                            label = "otpBoxBorder",
                        )
                        val borderWidth by animateDpAsState(
                            targetValue = if (isCurrentSlot || isError || isSuccess) 2.dp else 1.dp,
                            animationSpec = CrmMotion.snappySpec(),
                            label = "otpBoxWidth",
                        )
                        val bgColor by animateColorAsState(
                            targetValue = when {
                                isError -> CrmColors.DangerContainer
                                isSuccess -> CrmColors.SuccessContainer
                                isFilled -> CrmColors.PrimaryContainer
                                else -> CrmColors.Surface
                            },
                            animationSpec = CrmMotion.snappySpec(),
                            label = "otpBoxBg",
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .background(bgColor, RoundedCornerShape(14.dp))
                                .border(borderWidth, borderColor, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = char,
                                style = MaterialTheme.typography.headlineMedium,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isError -> CrmColors.DangerText
                                    isSuccess -> CrmColors.SuccessText
                                    else -> CrmColors.TextPrimary
                                },
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            },
        )
    }
}

/**
 * Clean light search bar with focus spring border highlight and clear button.
 */
@Composable
fun CrmSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search leads, courses, calls...",
    onSearch: (() -> Unit)? = null,
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor by animateColorAsState(
        targetValue = if (isFocused) CrmColors.Primary else CrmColors.Border,
        animationSpec = CrmMotion.snappySpec(),
        label = "searchBorder",
    )
    val bgColor by animateColorAsState(
        targetValue = if (isFocused) CrmColors.Surface else CrmColors.CanvasAlt,
        animationSpec = CrmMotion.snappySpec(),
        label = "searchBg",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "Search",
                tint = if (isFocused) CrmColors.Primary else CrmColors.TextTertiary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrmColors.TextDisabled,
                        maxLines = 1,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = CrmColors.TextPrimary,
                    ),
                    cursorBrush = SolidColor(CrmColors.Primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch?.invoke() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused },
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = CrmColors.TextTertiary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
