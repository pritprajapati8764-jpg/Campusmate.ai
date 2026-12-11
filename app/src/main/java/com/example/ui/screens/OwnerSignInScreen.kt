package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.CampusMateUiState
import com.example.ui.theme.LocalCampusMateColors

@Composable
fun OwnerSignInScreen(
    uiState: CampusMateUiState,
    onSignInOwner: (String) -> Unit,
    onSignOutOwner: () -> Unit,
    onOpenOwnerConsole: () -> Unit,
    onNavigateStudentSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val ownerSession = uiState.ownerSession

    var emailInput by rememberSaveable { mutableStateOf(ownerSession.email) }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var keepSignedIn by rememberSaveable { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface)
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Owner Brand Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.secondary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = "Owner admin icon",
                        tint = colors.onSecondary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ext.secondary95
                ) {
                    Text(
                        text = "OWNER ACCESS ONLY",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.secondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "CampusMate Owner",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Sign in to manage plans, Pro codes, and students",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            if (ownerSession.signedIn) {
                // Persistent Owner Session Card
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerLowest,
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
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ext.secondary95),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.VerifiedUser,
                                    contentDescription = "Verified owner",
                                    tint = colors.secondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "VERIFIED OWNER SESSION",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.success
                                )
                                Text(
                                    text = ownerSession.email,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Admin access active on this device",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Your owner session is saved—you won't need to re-enter your PIN when opening the Owner Console.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onOpenOwnerConsole,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.secondary,
                                    contentColor = colors.onSecondary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_owner_console_button")
                            ) {
                                Text("Open Owner Console", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.size(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            OutlinedButton(
                                onClick = onSignOutOwner,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = colors.surfaceContainerLow,
                                    contentColor = colors.onSurfaceVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("owner_sign_out_button")
                            ) {
                                Text("Lock & sign out", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            } else {
                // Owner Sign In Form Card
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
                        LabeledField(
                            label = "Owner Email",
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            placeholder = "owner@campusmate.ai",
                            focusAccent = colors.secondary,
                            keyboardType = KeyboardType.Email,
                            tag = "owner_email_input"
                        )

                        LabeledPasswordField(
                            label = "Owner Password or Master PIN",
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            placeholder = "Enter owner password",
                            visible = showPassword,
                            onToggleVisibility = { showPassword = !showPassword },
                            focusAccent = colors.secondary,
                            tag = "owner_pin_input"
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.clickable { keepSignedIn = !keepSignedIn }
                        ) {
                            Checkbox(
                                checked = keepSignedIn,
                                onCheckedChange = { keepSignedIn = it },
                                colors = CheckboxDefaults.colors(checkedColor = colors.secondary)
                            )
                            Text(
                                text = "Keep me signed in on this device",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = {
                                onSignInOwner(emailInput.ifBlank { "owner@campusmate.ai" })
                                onOpenOwnerConsole()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.secondary,
                                contentColor = colors.onSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("owner_signin_submit")
                        ) {
                            Text("Sign In to Owner Console", style = MaterialTheme.typography.labelLarge)
                        }

                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Not the app owner?",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                            Text(
                                text = "Student Sign In",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(onClick = onNavigateStudentSignIn)
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                                    .testTag("goto_student_signin")
                            )
                        }
                    }
                }
            }
        }
    }
}
