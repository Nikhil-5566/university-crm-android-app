package com.university.crm.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.university.crm.ui.components.RoleBadge
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.CrmSpacing

/**
 * Forced permanent password setup screen for accounts flagged with `is_temporary_password = true`.
 * Matches backend `/api/v1/auth/set-permanent-password`.
 */
@Composable
fun ForcePasswordChangeScreen(
    viewModel: AuthViewModel,
    onAuthenticated: () -> Unit,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pending = state.pendingPasswordChange

    val hasLength = state.newPassword.length >= 8
    val hasUpper = state.newPassword.any { it.isUpperCase() }
    val hasDigit = state.newPassword.any { it.isDigit() }
    val matches = state.newPassword.isNotEmpty() && state.newPassword == state.confirmPassword

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CrmColors.Canvas),
    ) {
        SpringTopBar(
            title = "Set Permanent Password",
            subtitle = "First-login security step",
            onBackClick = onBack,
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
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(CrmColors.AccentSurface)
                        .border(2.dp, CrmColors.AccentBorder, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LockReset,
                        contentDescription = null,
                        tint = CrmColors.Accent,
                        modifier = Modifier.size(34.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(CrmSpacing.md))

            StaggeredSpringItem(index = 1) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Replace temporary password",
                        style = MaterialTheme.typography.headlineMedium,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(CrmSpacing.xs))
                    Text(
                        text = "Create a strong permanent password to activate your account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrmColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )
                    if (pending != null) {
                        Spacer(modifier = Modifier.height(CrmSpacing.sm))
                        RoleBadge(
                            roleLabel = pending.detectedRole.displayName,
                            roleKey = pending.detectedRole.wireName,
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
                        text = "New Password",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrmColors.TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(CrmSpacing.xs))
                    OutlinedTextField(
                        value = state.newPassword,
                        onValueChange = viewModel::onNewPasswordChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Minimum 8 characters", color = CrmColors.TextMuted) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = CrmShapes.medium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = authFieldColors(),
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.lg))

                    Text(
                        text = "Confirm New Password",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrmColors.TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(CrmSpacing.xs))
                    OutlinedTextField(
                        value = state.confirmPassword,
                        onValueChange = viewModel::onConfirmPasswordChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Re-enter new password", color = CrmColors.TextMuted) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = CrmShapes.medium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = authFieldColors(),
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.lg))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(CrmShapes.medium)
                            .background(CrmColors.SurfaceSubtle)
                            .border(1.dp, CrmColors.Border, CrmShapes.medium)
                            .padding(CrmSpacing.md),
                    ) {
                        PasswordRuleRow("At least 8 characters", hasLength)
                        Spacer(modifier = Modifier.height(6.dp))
                        PasswordRuleRow("One uppercase letter (A–Z)", hasUpper)
                        Spacer(modifier = Modifier.height(6.dp))
                        PasswordRuleRow("One number (0–9)", hasDigit)
                        Spacer(modifier = Modifier.height(6.dp))
                        PasswordRuleRow("Passwords match", matches)
                    }

                    AnimatedVisibility(visible = state.passwordChangeError != null) {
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
                                text = state.passwordChangeError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.DangerText,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(CrmSpacing.xl))

                    SpringButton(
                        text = if (state.passwordChangeSuccess) "Password Updated!" else "Save & Enter CRM",
                        onClick = { viewModel.submitPermanentPassword(onAuthenticated) },
                        modifier = Modifier.fillMaxWidth(),
                        loading = state.isLoading,
                        containerColor = if (state.passwordChangeSuccess) CrmColors.Success else CrmColors.Primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun PasswordRuleRow(label: String, met: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = if (met) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (met) CrmColors.Success else CrmColors.TextMuted,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(CrmSpacing.sm))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (met) CrmColors.SuccessText else CrmColors.TextSecondary,
        )
    }
}
