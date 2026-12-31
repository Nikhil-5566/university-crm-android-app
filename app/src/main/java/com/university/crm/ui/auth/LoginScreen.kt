package com.university.crm.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.university.crm.core.model.UserRole
import com.university.crm.ui.components.RoleBadge
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringChip
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onAuthenticated: () -> Unit,
    onOtpRequired: () -> Unit,
    onPasswordChangeRequired: () -> Unit,
    onNavigateToReferralJoin: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        CrmColors.PrimarySurface,
                        CrmColors.Canvas,
                        CrmColors.Canvas,
                    ),
                ),
            ),
    ) {
        // Soft decorative daylight accents
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopEnd)
                .padding(top = 8.dp)
                .clip(CircleShape)
                .background(CrmColors.AccentSurface.copy(alpha = 0.55f)),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(scrollState)
                .imePadding()
                .padding(horizontal = CrmSpacing.xl, vertical = CrmSpacing.xxl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Brand Header
            StaggeredSpringItem(index = 0) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(CrmColors.Primary, CrmColors.Accent),
                                ),
                            )
                            .border(2.dp, Color.White, RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.School,
                            contentDescription = "University CRM",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp),
                        )
                    }

                    Spacer(modifier = Modifier.height(CrmSpacing.lg))

                    Text(
                        text = "University CRM",
                        style = MaterialTheme.typography.headlineLarge,
                        color = CrmColors.TextPrimary,
                        fontWeight = FontWeight.Bold,
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.xs))

                    Text(
                        text = "Lead Management & Admissions Counselling",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CrmColors.TextSecondary,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.sm))

                    StatusBadge(
                        label = "Device-Verified Access",
                        tone = SemanticTone.INFO,
                        icon = Icons.Outlined.Shield,
                        showDot = false,
                    )
                }
            }

            Spacer(modifier = Modifier.height(CrmSpacing.xxl))

            // Sign-In Form Card
            StaggeredSpringItem(index = 1) {
                SpringCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CrmShapes.extraLarge,
                    contentPadding = CrmSpacing.xl,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "Sign in to workspace",
                                style = MaterialTheme.typography.titleLarge,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Your role is detected automatically",
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.TextMuted,
                            )
                        }

                        AnimatedContent(
                            targetState = state.detectedRoleHint,
                            transitionSpec = {
                                (scaleIn(CrmMotion.bouncySpec()) + fadeIn(CrmMotion.snappySpec())) togetherWith
                                    (scaleOut(CrmMotion.snappySpec()) + fadeOut(CrmMotion.snappySpec()))
                            },
                            label = "role_hint_badge",
                        ) { hint ->
                            if (hint != null) {
                                RoleBadge(
                                    roleLabel = hint.displayName,
                                    roleKey = hint.wireName,
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(CrmSpacing.xl))

                    // Email Field
                    Text(
                        text = "Work Email",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrmColors.TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(CrmSpacing.xs))
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = viewModel::onEmailChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("counsellor@university.edu", color = CrmColors.TextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.MailOutline,
                                contentDescription = null,
                                tint = CrmColors.TextSecondary,
                            )
                        },
                        singleLine = true,
                        shape = CrmShapes.medium,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                        ),
                        colors = authFieldColors(),
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.lg))

                    // Password Field
                    Text(
                        text = "Password",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrmColors.TextPrimary,
                    )
                    Spacer(modifier = Modifier.height(CrmSpacing.xs))
                    OutlinedTextField(
                        value = state.password,
                        onValueChange = viewModel::onPasswordChange,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Enter your password", color = CrmColors.TextMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = CrmColors.TextSecondary,
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = viewModel::togglePasswordVisibility) {
                                Icon(
                                    imageVector = if (state.passwordVisible) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                    contentDescription = if (state.passwordVisible) "Hide password" else "Show password",
                                    tint = CrmColors.TextSecondary,
                                )
                            }
                        },
                        visualTransformation = if (state.passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        singleLine = true,
                        shape = CrmShapes.medium,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                focusManager.clearFocus()
                                viewModel.submitLogin(
                                    onAuthenticated = onAuthenticated,
                                    onOtpRequired = onOtpRequired,
                                    onPasswordChangeRequired = onPasswordChangeRequired,
                                )
                            },
                        ),
                        colors = authFieldColors(),
                    )

                    // Error banner
                    AnimatedVisibility(
                        visible = state.errorMessage != null,
                        enter = fadeIn(CrmMotion.snappySpec()) + slideInVertically(CrmMotion.IntOffsetSnappy) { -it / 2 },
                        exit = fadeOut(CrmMotion.snappySpec()),
                    ) {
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
                                text = state.errorMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = CrmColors.DangerText,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(CrmSpacing.xl))

                    SpringButton(
                        text = if (state.isLoading) "Signing in..." else "Continue",
                        onClick = {
                            focusManager.clearFocus()
                            viewModel.submitLogin(
                                onAuthenticated = onAuthenticated,
                                onOtpRequired = onOtpRequired,
                                onPasswordChangeRequired = onPasswordChangeRequired,
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        loading = state.isLoading,
                        trailingIcon = Icons.Rounded.ArrowForward,
                    )

                    Spacer(modifier = Modifier.height(CrmSpacing.md))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = CrmColors.Success,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "New devices trigger a 6-digit OTP verification",
                            style = MaterialTheme.typography.bodySmall,
                            color = CrmColors.TextMuted,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(CrmSpacing.xl))

            // Demo Quick-Fill Accounts Card
            StaggeredSpringItem(index = 2) {
                SpringCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = CrmColors.SurfaceSubtle,
                    borderColor = CrmColors.Border,
                    elevation = 0.dp,
                    contentPadding = CrmSpacing.lg,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Demo Accounts (Quick Fill)",
                            style = MaterialTheme.typography.labelLarge,
                            color = CrmColors.TextSecondary,
                        )
                        StatusBadge(
                            label = "OTP: 123456",
                            tone = SemanticTone.ACCENT,
                            showDot = false,
                        )
                    }

                    Spacer(modifier = Modifier.height(CrmSpacing.md))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(CrmSpacing.sm),
                    ) {
                        SpringChip(
                            label = "Counsellor",
                            selected = state.detectedRoleHint == UserRole.COUNSELLOR,
                            onClick = { viewModel.fillDemoAccount(UserRole.COUNSELLOR) },
                            tone = SemanticTone.SUCCESS,
                            modifier = Modifier.weight(1f),
                        )
                        SpringChip(
                            label = "Manager",
                            selected = state.detectedRoleHint == UserRole.MANAGER,
                            onClick = { viewModel.fillDemoAccount(UserRole.MANAGER) },
                            tone = SemanticTone.INFO,
                            modifier = Modifier.weight(1f),
                        )
                        SpringChip(
                            label = "Admin",
                            selected = state.detectedRoleHint == UserRole.SUPER_ADMIN,
                            onClick = { viewModel.fillDemoAccount(UserRole.SUPER_ADMIN) },
                            tone = SemanticTone.ACCENT,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(CrmSpacing.lg))

            // Referral Join Link
            StaggeredSpringItem(index = 3) {
                TextButton(
                    onClick = onNavigateToReferralJoin,
                    modifier = Modifier.height(CrmSpacing.MinTouchTarget),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GroupAdd,
                        contentDescription = null,
                        tint = CrmColors.Primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(CrmSpacing.sm))
                    Text(
                        text = "Have an organization referral code? Join here",
                        style = MaterialTheme.typography.labelLarge,
                        color = CrmColors.Primary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(CrmSpacing.lg))
        }
    }
}

@Composable
internal fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = CrmColors.TextPrimary,
    unfocusedTextColor = CrmColors.TextPrimary,
    focusedContainerColor = CrmColors.Surface,
    unfocusedContainerColor = CrmColors.SurfaceSubtle,
    focusedBorderColor = CrmColors.Primary,
    unfocusedBorderColor = CrmColors.Border,
    cursorColor = CrmColors.Primary,
    focusedPlaceholderColor = CrmColors.TextMuted,
    unfocusedPlaceholderColor = CrmColors.TextMuted,
)
