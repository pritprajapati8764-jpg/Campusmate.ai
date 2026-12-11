package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.CampusMateUiState
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoMediumStyle

@Composable
fun PlansProScreen(
    uiState: CampusMateUiState,
    onSelectFreePlan: () -> Unit,
    onRequestProFromOwner: (studentName: String, note: String) -> Pair<Boolean, String>,
    onRedeemOwnerCode: (String) -> Pair<Boolean, String>,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current

    var requesterName by rememberSaveable { mutableStateOf(uiState.studentSession.name) }
    var requestNote by rememberSaveable { mutableStateOf("") }
    var requestFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    var ownerCodeInput by rememberSaveable { mutableStateOf("") }
    var codeFeedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }

    val activePlanHeading = when {
        uiState.isPro && uiState.ownerPass -> "CampusMate Pro · Owner Approved"
        else -> uiState.plan
    }
    val activePlanUsage = when {
        uiState.isPro -> "Unlimited AI uploads & exam practice active"
        uiState.hasPendingProRequest -> "Pro request sent to owner · Pending approval"
        else -> "${uiState.uploadsUsedToday} of ${uiState.adminState.freeLimit} daily note uploads used"
    }

    fun submitOwnerCode() {
        val result = onRedeemOwnerCode(ownerCodeInput)
        codeFeedback = result
        if (result.first) {
            ownerCodeInput = ""
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Hero & Current Status
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "CampusMate Plans",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onSurface
                    )
                    Text(
                        text = "Start with the Free Plan, or ask the app owner to approve CampusMate Pro for your account—no payments required.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }

                // Current Plan Usage Banner
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ext.primary95),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "ACTIVE PLAN",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                                Text(
                                    text = activePlanHeading,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = activePlanUsage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = ext.successContainer
                        ) {
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.onSuccessContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }

            // Plan Cards & Ask Owner Section
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // CampusMate Pro Card (Ask Owner for Pro Plan)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.secondary95,
                    border = BorderStroke(2.dp, colors.secondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "CampusMate Pro",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.onSurface
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = colors.secondary
                                    ) {
                                        Text(
                                            text = "Owner Access",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSecondary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "Ask the owner to unlock all Pro features for you",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.secondary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Owner approval",
                                    tint = colors.onSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlanFeatureRow(
                                text = "Unlimited PDF notes, textbook & handwritten scans",
                                tint = colors.secondary,
                                textColor = colors.onSurface
                            )
                            PlanFeatureRow(
                                text = "Exam Booster practice quizzes & past-paper solver",
                                tint = colors.secondary,
                                textColor = colors.onSurface
                            )
                            PlanFeatureRow(
                                text = "Priority AI Tutor with step-by-step beginner mode",
                                tint = colors.secondary,
                                textColor = colors.onSurface
                            )
                            PlanFeatureRow(
                                text = "2-minute revision packs & AI flashcard generator",
                                tint = colors.secondary,
                                textColor = colors.onSurface
                            )
                        }

                        if (!uiState.isPro) {
                            OutlinedTextField(
                                value = requesterName,
                                onValueChange = { requesterName = it },
                                placeholder = {
                                    Text(
                                        text = "Your name (for owner approval)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = colors.surfaceContainerLowest,
                                    unfocusedContainerColor = colors.surfaceContainerLowest,
                                    focusedBorderColor = colors.secondary,
                                    unfocusedBorderColor = colors.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pro_request_name_input")
                            )

                            OutlinedTextField(
                                value = requestNote,
                                onValueChange = { requestNote = it },
                                placeholder = {
                                    Text(
                                        text = "Message to owner (optional, e.g. class or roll no.)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = colors.surfaceContainerLowest,
                                    unfocusedContainerColor = colors.surfaceContainerLowest,
                                    focusedBorderColor = colors.secondary,
                                    unfocusedBorderColor = colors.outlineVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pro_request_note_input")
                            )
                        }

                        Button(
                            onClick = {
                                if (!uiState.isPro) {
                                    requestFeedback = onRequestProFromOwner(requesterName, requestNote)
                                    requestNote = ""
                                }
                            },
                            enabled = !uiState.isPro,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.secondary,
                                contentColor = colors.onSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("ask_owner_pro_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Send,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = when {
                                    uiState.isPro -> "CampusMate Pro Active"
                                    uiState.hasPendingProRequest -> "Ask Owner Again (Request Sent)"
                                    else -> "Ask Owner for Pro Plan"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }

                        requestFeedback?.let { (success, message) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (success) ext.successContainer else colors.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (success) ext.onSuccessContainer else colors.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                // Free Plan Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Free Plan",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Included for all students by default",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ext.primary95
                            ) {
                                Text(
                                    text = "Free",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlanFeatureRow(
                                text = "${uiState.adminState.freeLimit} note or question image uploads per day",
                                tint = colors.primary,
                                textColor = colors.onSurfaceVariant
                            )
                            PlanFeatureRow(
                                text = "Step-by-step explanations & key formula sheets",
                                tint = colors.primary,
                                textColor = colors.onSurfaceVariant
                            )
                            PlanFeatureRow(
                                text = "Custom subjects, bookmarks & study planner",
                                tint = colors.primary,
                                textColor = colors.onSurfaceVariant
                            )
                        }

                        OutlinedButton(
                            onClick = onSelectFreePlan,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = colors.surfaceContainerLow,
                                contentColor = colors.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("select_free_plan_button")
                        ) {
                            Text(
                                text = if (uiState.isPro) "Switch to Free Plan" else "Current Active Plan",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                // Owner Access Code Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ext.secondary95),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VpnKey,
                                    contentDescription = null,
                                    tint = colors.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Have an Owner Access Code?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Enter a private code shared by the owner to unlock CampusMate Pro immediately.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = ownerCodeInput,
                                onValueChange = { ownerCodeInput = it },
                                placeholder = {
                                    Text(
                                        text = "Enter owner access code",
                                        style = MonoMediumStyle,
                                        color = colors.onSurfaceVariant
                                    )
                                },
                                textStyle = MonoMediumStyle.copy(color = colors.onSurface),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Characters,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submitOwnerCode() }),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = colors.surfaceContainerLow,
                                    unfocusedContainerColor = colors.surfaceContainerLow,
                                    focusedBorderColor = colors.secondary,
                                    unfocusedBorderColor = colors.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("owner_code_input")
                            )

                            Button(
                                onClick = { submitOwnerCode() },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("apply_owner_code_button")
                            ) {
                                Text("Apply", style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        codeFeedback?.let { (success, message) ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (success) ext.successContainer else colors.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (success) ext.onSuccessContainer else colors.onErrorContainer,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Pro access is managed directly by the app owner — no payment or billing required.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PlanFeatureRow(
    text: String,
    tint: Color,
    textColor: Color
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = tint,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor
        )
    }
}
