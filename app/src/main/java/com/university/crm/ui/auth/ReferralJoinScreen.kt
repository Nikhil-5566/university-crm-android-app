package com.university.crm.ui.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.university.crm.ui.components.SpringButton
import com.university.crm.ui.components.SpringCard
import com.university.crm.ui.components.SpringOutlinedButton
import com.university.crm.ui.components.SpringTopBar
import com.university.crm.ui.components.StaggeredSpringItem
import com.university.crm.ui.components.StatusBadge
import com.university.crm.ui.theme.CrmColors
import com.university.crm.ui.theme.CrmMotion
import com.university.crm.ui.theme.CrmShapes
import com.university.crm.ui.theme.CrmSpacing
import com.university.crm.ui.theme.SemanticTone

/**
 * Organization referral join request flow matching `POST /api/v1/public/referrals/{code}/join`
 * documented in `docs/map/01-platform-auth-security.md` §4.
 */
@Composable
fun ReferralJoinScreen(
    viewModel: AuthViewModel,
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CrmColors.Canvas),
    ) {
        SpringTopBar(
            title = "Organization Referral Join",
            subtitle = "Partner onboarding request",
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
            AnimatedContent(
                targetState = state.referralSubmitted,
                transitionSpec = {
                    (scaleIn(CrmMotion.bouncySpec()) + fadeIn(CrmMotion.snappySpec())) togetherWith
                        fadeOut(CrmMotion.snappySpec())
                },
                label = "referral_submitted_state",
            ) { submitted ->
                if (submitted) {
                    SpringCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CrmShapes.extraLarge,
                        contentPadding = CrmSpacing.xxl,
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(CrmColors.SuccessSurface)
                                    .border(2.dp, CrmColors.SuccessBorder, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = CrmColors.Success,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(CrmSpacing.lg))
                            Text(
                                text = "Request Submitted",
                                style = MaterialTheme.typography.headlineMedium,
                                color = CrmColors.TextPrimary,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(modifier = Modifier.height(CrmSpacing.xs))
                            Text(
                                text = "Platform Super Admin will review ${state.referralOrgName} under code ${state.referralCode} and reach out to ${state.referralEmail}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = CrmColors.TextSecondary,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(CrmSpacing.xl))
                            SpringButton(
                                text = "Back to Sign In",
                                onClick = {
                                    viewModel.resetReferralForm()
                                    onBack()
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Spacer(modifier = Modifier.height(CrmSpacing.sm))
                            SpringOutlinedButton(
                                text = "Submit Another Request",
                                onClick = viewModel::resetReferralForm,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        StaggeredSpringItem(index = 0) {
                            SpringCard(
                                modifier = Modifier.fillMaxWidth(),
                                containerColor = CrmColors.PrimarySurface,
                                borderColor = CrmColors.PrimaryBorder,
                                elevation = 0.dp,
                                contentPadding = CrmSpacing.lg,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.GroupAdd,
                                        contentDescription = null,
                                        tint = CrmColors.Primary,
                                        modifier = Modifier.size(28.dp),
                                    )
                                    Spacer(modifier = Modifier.width(CrmSpacing.md))
                                    Column {
                                        Text(
                                            text = "Partner Onboarding",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = CrmColors.PrimaryDark,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                        Text(
                                            text = "Enter the immutable REF-XXXXXXXX code shared by a referring organization.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.TextSecondary,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(CrmSpacing.lg))

                        StaggeredSpringItem(index = 1) {
                            SpringCard(
                                modifier = Modifier.fillMaxWidth(),
                                shape = CrmShapes.extraLarge,
                                contentPadding = CrmSpacing.xl,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "Referral Code",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = CrmColors.TextPrimary,
                                        modifier = Modifier.weight(1f),
                                    )
                                    StatusBadge(
                                        label = "Rate-limited & Protected",
                                        tone = SemanticTone.INFO,
                                        showDot = false,
                                    )
                                }
                                Spacer(modifier = Modifier.height(CrmSpacing.xs))
                                OutlinedTextField(
                                    value = state.referralCode,
                                    onValueChange = viewModel::onReferralCodeChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("REF-UNIV0001") },
                                    singleLine = true,
                                    shape = CrmShapes.medium,
                                    colors = authFieldColors(),
                                )

                                Spacer(modifier = Modifier.height(CrmSpacing.md))
                                Text(
                                    text = "Organization / Institute Name",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrmColors.TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(CrmSpacing.xs))
                                OutlinedTextField(
                                    value = state.referralOrgName,
                                    onValueChange = viewModel::onReferralOrgNameChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Apex Admissions Consultants") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Outlined.Business,
                                            contentDescription = null,
                                            tint = CrmColors.TextSecondary,
                                        )
                                    },
                                    singleLine = true,
                                    shape = CrmShapes.medium,
                                    colors = authFieldColors(),
                                )

                                Spacer(modifier = Modifier.height(CrmSpacing.md))
                                Text(
                                    text = "Contact Person",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrmColors.TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(CrmSpacing.xs))
                                OutlinedTextField(
                                    value = state.referralContactName,
                                    onValueChange = viewModel::onReferralContactNameChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Full Name") },
                                    singleLine = true,
                                    shape = CrmShapes.medium,
                                    colors = authFieldColors(),
                                )

                                Spacer(modifier = Modifier.height(CrmSpacing.md))
                                Text(
                                    text = "Business Email",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrmColors.TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(CrmSpacing.xs))
                                OutlinedTextField(
                                    value = state.referralEmail,
                                    onValueChange = viewModel::onReferralEmailChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("contact@partner.edu") },
                                    singleLine = true,
                                    shape = CrmShapes.medium,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    colors = authFieldColors(),
                                )

                                Spacer(modifier = Modifier.height(CrmSpacing.md))
                                Text(
                                    text = "Phone (Optional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrmColors.TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(CrmSpacing.xs))
                                OutlinedTextField(
                                    value = state.referralPhone,
                                    onValueChange = viewModel::onReferralPhoneChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("+91 98765 43210") },
                                    singleLine = true,
                                    shape = CrmShapes.medium,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    colors = authFieldColors(),
                                )

                                Spacer(modifier = Modifier.height(CrmSpacing.md))
                                Text(
                                    text = "Notes (Optional)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = CrmColors.TextPrimary,
                                )
                                Spacer(modifier = Modifier.height(CrmSpacing.xs))
                                OutlinedTextField(
                                    value = state.referralNotes,
                                    onValueChange = viewModel::onReferralNotesChange,
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Expected team size, target programs...") },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = CrmShapes.medium,
                                    colors = authFieldColors(),
                                )

                                AnimatedVisibility(visible = state.referralError != null) {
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
                                            text = state.referralError.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrmColors.DangerText,
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(CrmSpacing.xl))

                                SpringButton(
                                    text = "Submit Join Request",
                                    onClick = viewModel::submitReferralJoin,
                                    modifier = Modifier.fillMaxWidth(),
                                    loading = state.referralSubmitting,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
