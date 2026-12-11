package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.CampusMateUiState
import com.example.ui.components.logoIconVector
import com.example.ui.theme.LocalCampusMateColors

@Composable
fun StudentAuthScreen(
    uiState: CampusMateUiState,
    onContinueToDashboard: () -> Unit,
    onSignIn: (String) -> Unit,
    onSignUp: (name: String, branch: String, email: String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val session = uiState.studentSession

    var isSignUpMode by rememberSaveable { mutableStateOf(false) }
    var signInEmail by rememberSaveable { mutableStateOf(session.email) }
    var signInPassword by rememberSaveable { mutableStateOf("") }
    var signInShowPassword by rememberSaveable { mutableStateOf(false) }
    var keepSignedIn by rememberSaveable { mutableStateOf(true) }

    var signUpName by rememberSaveable { mutableStateOf("") }
    var signUpBranch by rememberSaveable { mutableStateOf("") }
    var signUpEmail by rememberSaveable { mutableStateOf("") }
    var signUpPassword by rememberSaveable { mutableStateOf("") }
    var signUpShowPassword by rememberSaveable { mutableStateOf(false) }

    var feedbackMessage by remember { mutableStateOf<String?>(null) }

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
            // Brand Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ext.brandLogoBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = logoIconVector(uiState.themeSettings.logoIcon),
                        contentDescription = "CampusMate AI logo",
                        tint = ext.onBrandLogoBg,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "CampusMate AI",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onSurface
                    )
                    Text(
                        text = "Your personal AI study companion",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            if (session.signedIn) {
                // Persistent Session Card
                val initial = session.name.trim().firstOrNull()?.uppercaseChar()?.toString()
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(2.dp, colors.primary),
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
                                    .background(ext.primary95)
                                    .border(1.dp, colors.outlineVariant, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (initial != null) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Person,
                                        contentDescription = session.name.ifBlank { "Student profile" },
                                        tint = colors.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SIGNED IN ON THIS DEVICE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ext.success
                                )
                                Text(
                                    text = session.name.ifBlank { "Student" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = session.branch,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = "Your session is saved—you won't need to sign in again when opening CampusMate AI.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onContinueToDashboard,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("continue_dashboard_button")
                            ) {
                                Text("Continue to Dashboard", style = MaterialTheme.typography.labelLarge)
                                Spacer(modifier = Modifier.size(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    feedbackMessage = null
                                    onSignOut()
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = colors.surfaceContainerLow,
                                    contentColor = colors.onSurfaceVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("student_sign_out_button")
                            ) {
                                Text("Sign out & switch account", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            } else {
                // Auth Card (Sign In / Sign Up)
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
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Mode Switcher Tabs
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceContainerLow,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                AuthModeTab(
                                    label = "Sign In",
                                    selected = !isSignUpMode,
                                    activeBg = colors.primary,
                                    activeFg = colors.onPrimary,
                                    tag = "auth_tab_signin",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        isSignUpMode = false
                                        feedbackMessage = null
                                    }
                                )
                                AuthModeTab(
                                    label = "Sign Up",
                                    selected = isSignUpMode,
                                    activeBg = colors.secondary,
                                    activeFg = colors.onSecondary,
                                    tag = "auth_tab_signup",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        isSignUpMode = true
                                        feedbackMessage = null
                                    }
                                )
                            }
                        }

                        if (!isSignUpMode) {
                            // Sign In Form
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                LabeledField(
                                    label = "Email or Phone",
                                    value = signInEmail,
                                    onValueChange = { signInEmail = it },
                                    placeholder = "you@college.edu.in",
                                    tag = "signin_email_input"
                                )

                                LabeledPasswordField(
                                    label = "Password",
                                    value = signInPassword,
                                    onValueChange = { signInPassword = it },
                                    placeholder = "Enter your password",
                                    visible = signInShowPassword,
                                    onToggleVisibility = { signInShowPassword = !signInShowPassword },
                                    tag = "signin_password_input"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.clickable { keepSignedIn = !keepSignedIn }
                                    ) {
                                        Checkbox(
                                            checked = keepSignedIn,
                                            onCheckedChange = { keepSignedIn = it },
                                            colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                                        )
                                        Text(
                                            text = "Keep me signed in",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "Forgot?",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable {
                                                feedbackMessage = "Enter your college email above and we will send a quick one-tap login link."
                                            }
                                            .padding(horizontal = 6.dp, vertical = 4.dp)
                                            .testTag("forgot_password_button")
                                    )
                                }

                                Button(
                                    onClick = {
                                        if (signInEmail.isBlank()) {
                                            feedbackMessage = "Please enter your college email or phone."
                                        } else {
                                            feedbackMessage = null
                                            onSignIn(signInEmail)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.primary,
                                        contentColor = colors.onPrimary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("student_signin_submit")
                                ) {
                                    Text("Sign In", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        } else {
                            // Sign Up Form
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                LabeledField(
                                    label = "Full Name",
                                    value = signUpName,
                                    onValueChange = { signUpName = it },
                                    placeholder = "Your full name",
                                    tag = "signup_name_input"
                                )
                                LabeledField(
                                    label = "Branch & Semester",
                                    value = signUpBranch,
                                    onValueChange = { signUpBranch = it },
                                    placeholder = "e.g. B.Tech CSE · Sem 1",
                                    tag = "signup_branch_input"
                                )
                                LabeledField(
                                    label = "College Email or Phone",
                                    value = signUpEmail,
                                    onValueChange = { signUpEmail = it },
                                    placeholder = "you@college.edu.in",
                                    tag = "signup_email_input"
                                )
                                LabeledPasswordField(
                                    label = "Create Password",
                                    value = signUpPassword,
                                    onValueChange = { signUpPassword = it },
                                    placeholder = "At least 6 characters",
                                    visible = signUpShowPassword,
                                    onToggleVisibility = { signUpShowPassword = !signUpShowPassword },
                                    tag = "signup_password_input"
                                )

                                Button(
                                    onClick = {
                                        if (signUpName.isBlank() || signUpEmail.isBlank()) {
                                            feedbackMessage = "Please fill in your name and college email."
                                        } else {
                                            feedbackMessage = null
                                            onSignUp(signUpName, signUpBranch, signUpEmail)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = colors.secondary,
                                        contentColor = colors.onSecondary
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("student_signup_submit")
                                ) {
                                    Text("Create Free Account", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }

                        feedbackMessage?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.primary95,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.primary,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Stay signed in automatically once verified on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AuthModeTab(
    label: String,
    selected: Boolean,
    activeBg: Color,
    activeFg: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) activeBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) activeFg else colors.onSurfaceVariant
        )
    }
}

@Composable
internal fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    tag: String,
    focusAccent: Color = MaterialTheme.colorScheme.primary,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurface
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerLow,
                unfocusedContainerColor = colors.surfaceContainerLow,
                focusedBorderColor = focusAccent,
                unfocusedBorderColor = colors.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        )
    }
}

@Composable
internal fun LabeledPasswordField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    tag: String,
    focusAccent: Color = MaterialTheme.colorScheme.primary
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurface
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            },
            singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = onToggleVisibility) {
                    Icon(
                        imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = "Toggle password visibility",
                        tint = colors.onSurfaceVariant
                    )
                }
            },
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = colors.surfaceContainerLow,
                unfocusedContainerColor = colors.surfaceContainerLow,
                focusedBorderColor = focusAccent,
                unfocusedBorderColor = colors.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(tag)
        )
    }
}
