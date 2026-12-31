package com.university.crm.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DevicesOther
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.university.crm.ui.components.OtpInputField
import com.university.crm.ui.components.RoleBadge
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone

/**
 * Triggered automatically whenever the user signs in from a first-time or unrecognized device.
 * Matches backend `/api/v1/auth/mfa/verify` flow with optional device trust persistence.
 */
@Composable
fun DeviceOtpScreen(
    viewModel: AuthViewModel,
    onAuthenticated: () -> Unit,
    onPasswordChangeRequired: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val challenge = state.pendingOtp

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CrmColors.Canvas),
    ) {
        SpringTopBar(
            title = "Verify This Device",
            subtitle = "Two-step security check",
            onBackClick = {
                viewModel.clearPendingOtp()
                onBack()
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = CrmSpacing.xl, vertical = CrmSpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StaggeredSpringItem(index = 0) {
                AnimatedContent(
                    targetState = state.otpSuccess,
                    transitionSpec = {
                        (scaleIn(CrmMotion.bouncySpec()) + fadeIn(CrmMotion.snappySpec())) togetherWith
                            fadeOut(CrmMotion.snappySpec())
                    },
                    label = "otp_header_icon",
                ) { verified ->
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(if (verified) CrmColors.SuccessSurface else CrmColors.WarningSurface)
                            .border(
                                width = 2.dp,
                                color = if (verified) CrmColors.SuccessBorder else CrmColors.WarningBorder,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (verified) Icons.Rounded.CheckCircle else Icons.Outlined.DevicesOther,
                            contentDescription = null,
                            tint = if (verified) CrmColors.Success else CrmColors.Warning,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(CrmSpacing.lg))

            StaggeredSpringItem(index = 1) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (state.otpSuccess) "Device Verified!" else "New device detected",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.xs))

                    Text(
                        text = if (challenge != null) {
                            "Welcome, ${challenge.userDisplayName}. Enter the 6-digit code sent to"
                        } else {
                            "Enter the 6-digit verification code sent to your registered contact."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrmColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )

                    if (challenge != null) {
                        Spacer(modifier = Modifier.height(CrmSpacing.sm))
                        Text(
                            text = challenge.maskedDestination,
                            style = MaterialTheme.typography.titleMedium,
                            color = CrmColors.Primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(modifier = Modifier.height(CrmSpacing.sm))
                        RoleBadge(
                            roleLabel = "Detected: ${challenge.detectedRole.displayName}",
                            roleKey = challenge.detectedRole.wireName,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(CrmSpacing.xl))

            StaggeredSpringItem(index = 2) {
                SpringCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CrmShapes.extraLarge,
                    contentPadding = CrmSpacing.xl,
                ) {
                    Text(
                        text = "Enter 6-digit OTP / TOTP",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrmColors.TextSecondary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.lg))

                    OtpInputField(
                        otpValue = state.otpCode,
                        onOtpChange = viewModel::onOtpChange,
                        isError = state.otpError != null,
                        isSuccess = state.otpSuccess,
                        enabled = !state.isLoading && !state.otpSuccess,
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.md))

                    // Demo hint with quick fill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadge(
                            label = "Demo OTP: 123456",
                            tone = SemanticTone.INFO,
                            icon = Icons.Outlined.Key,
                            showDot = false,
                        )
                        Spacer(modifier = Modifier.width(CrmSpacing.sm))
                        SpringChip(
                            label = "Auto-fill",
                            selected = state.otpCode == "123456",
                            onClick = viewModel::fillDemoOtp,
                            tone = SemanticTone.PRIMARY,
                        )
                    }

                    AnimatedVisibility(visible = state.otpError != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = CrmSpacing.md)
                                .clip(CrmShapes.medium)
                                .background(CrmColors.DangerSurface)
                                .border(1.dp, CrmColors.DangerBorder, CrmShapes.medium)
                                .padding(CrmSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = CrmColors.Danger,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(CrmSpacing.sm))
                            Text(
                                text = state.otpError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.DangerText,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(CrmSpacing.lg))

                    // Trust this device toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CrmShapes.medium)
                            .background(CrmColors.SurfaceSubtle)
                            .border(1.dp, CrmColors.Border, CrmShapes.medium)
                            .padding(horizontal = CrmSpacing.md, vertical = CrmSpacing.sm),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Trust this device",
                                style = MaterialTheme.typography.labelLarge,
                                color = CrmColors.TextPrimary,
                            )
                            Text(
                                text = "Skip OTP on future logins from this phone",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextMuted,
                            )
                        }
                        Switch(
                            checked = state.trustDevice,
                            onCheckedChange = viewModel::onTrustDeviceChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = CrmColors.Primary,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = CrmColors.BorderStrong,
                            ),
                        )
                    }

                    Spacer(modifier = Modifier.height(CrmSpacing.xl))

                    SpringButton(
                        text = when {
                            state.otpSuccess -> "Verified!"
                            state.isLoading -> "Verifying..."
                            else -> "Verify & Sign In"
                        },
                        onClick = {
                            viewModel.verifyOtp(
                                onAuthenticated = onAuthenticated,
                                onPasswordChangeRequired = onPasswordChangeRequired,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        loading = state.isLoading,
                        enabled = !state.otpSuccess,
                        containerColor = if (state.otpSuccess) CrmColors.Success else CrmColors.Primary,
                        leadingIcon = if (state.otpSuccess) Icons.Rounded.VerifiedUser else null,
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.sm))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(
                            onClick = viewModel::resendOtp,
                            enabled = state.resendSecondsRemaining == 0,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (state.resendSecondsRemaining == 0) CrmColors.Primary else CrmColors.TextMuted,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.resendSecondsRemaining > 0) {
                                    "Resend code in ${state.resendSecondsRemaining}s"
                                } else {
                                    "Resend verification code"
                                },
                                color = if (state.resendSecondsRemaining == 0) CrmColors.Primary else CrmColors.TextMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}
