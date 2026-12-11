package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminStudent
import com.example.data.DefaultSeedData
import com.example.data.OwnerAccessCode
import com.example.data.ProAccessRequest
import com.example.ui.CampusMateUiState
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoHeadlineMediumStyle
import com.example.ui.theme.MonoLabelMediumStyle
import com.example.ui.theme.MonoLabelSmallStyle
import com.example.ui.theme.MonoMediumStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OwnerAdminConsoleScreen(
    uiState: CampusMateUiState,
    onReturnToStudentApp: () -> Unit,
    onApproveProRequest: (String) -> Unit,
    onDeclineProRequest: (String) -> Unit,
    onGenerateRandomCode: () -> Unit,
    onAddCustomCode: (String) -> Unit,
    onToggleCodeActive: (String) -> Unit,
    onToggleStudentPro: (String) -> Unit,
    onToggleStudentFeature: (String, String) -> Unit,
    onResetStudentPassword: (String) -> String,
    onAdjustFreeLimit: (Int) -> Unit,
    onSetOcrEnabled: (Boolean) -> Unit,
    onSetBeginnerMode: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val admin = uiState.adminState

    var customCodeInput by rememberSaveable { mutableStateOf("") }
    var studentSearch by rememberSaveable { mutableStateOf("") }
    val revealedPasswords = remember { mutableStateMapOf<String, Boolean>() }

    val activeOwnerPassesCount = remember(admin.codes) { admin.codes.count { it.active } }
    val activeProUsersCount = remember(admin.students) { admin.students.count { it.pro } }
    val pendingRequestsCount = remember(admin.proRequests) { admin.proRequests.count { it.status == "Pending" } }
    val filteredStudents = remember(admin.students, studentSearch) {
        val q = studentSearch.trim().lowercase()
        if (q.isBlank()) admin.students
        else admin.students.filter { st ->
            "${st.id} ${st.name} ${st.email} ${st.college}".lowercase().contains(q)
        }
    }

    fun submitCustomCode() {
        if (customCodeInput.isNotBlank()) {
            onAddCustomCode(customCodeInput)
            customCodeInput = ""
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.surface)
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        // Owner Contextual Header
        Surface(
            color = colors.surface,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.secondary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Owner console icon",
                                tint = colors.onSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Owner Console",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface
                            )
                            Text(
                                text = "CampusMate AI · Admin",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondary
                            )
                        }
                    }

                    Surface(
                        onClick = onReturnToStudentApp,
                        shape = RoundedCornerShape(999.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.testTag("owner_return_student_app")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = null,
                                tint = colors.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Student App",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurface
                            )
                        }
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            }
        }

        // Scrollable Body
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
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
                // 1. App Overview Metrics (Real Dynamic Counts)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "App Overview",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Live snapshot of students, Pro requests, and access codes",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OverviewMetricCard(
                            label = "STUDENTS",
                            value = admin.students.size.toString(),
                            valueColor = colors.onSurface,
                            subtext = "Registered accounts",
                            subtextColor = colors.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        OverviewMetricCard(
                            label = "ACTIVE PRO",
                            value = activeProUsersCount.toString(),
                            valueColor = colors.secondary,
                            subtext = "Owner approved",
                            subtextColor = colors.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OverviewMetricCard(
                            label = "PRO REQUESTS",
                            value = pendingRequestsCount.toString(),
                            valueColor = ext.warning,
                            subtext = "Pending review",
                            subtextColor = colors.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        OverviewMetricCard(
                            label = "OWNER CODES",
                            value = activeOwnerPassesCount.toString(),
                            valueColor = colors.primary,
                            subtext = "Active Pro invites",
                            subtextColor = colors.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Incoming Student Pro Requests
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Student Pro Requests",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Approve or decline student requests for CampusMate Pro",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }

                    if (admin.proRequests.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No Pro access requests yet. When a student asks for Pro from the Plans tab, their request will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            admin.proRequests.forEach { req ->
                                ProRequestAdminCard(
                                    request = req,
                                    onApprove = { onApproveProRequest(req.id) },
                                    onDecline = { onDeclineProRequest(req.id) }
                                )
                            }
                        }
                    }
                }

                // 3. Owner Pro Access Code Manager
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Owner Pro Access Codes",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface
                            )
                            Text(
                                text = "Create or revoke codes that grant free CampusMate Pro",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onGenerateRandomCode,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.secondary,
                                contentColor = colors.onSecondary
                            ),
                            modifier = Modifier.testTag("generate_owner_code_button")
                        ) {
                            Text("+ Generate", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customCodeInput,
                            onValueChange = { customCodeInput = it },
                            placeholder = {
                                Text(
                                    text = "Custom code (e.g. PRO-2026)",
                                    style = MonoLabelMediumStyle,
                                    color = colors.onSurfaceVariant
                                )
                            },
                            textStyle = MonoMediumStyle.copy(color = colors.onSurface),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Characters,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(onDone = { submitCustomCode() }),
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = colors.surfaceContainerLowest,
                                unfocusedContainerColor = colors.surfaceContainerLowest,
                                focusedBorderColor = colors.primary,
                                unfocusedBorderColor = colors.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("admin_new_code_input")
                        )

                        Button(
                            onClick = { submitCustomCode() },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("admin_create_code_button")
                        ) {
                            Text("Create", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    if (admin.codes.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No owner access codes yet. Tap '+ Generate' or enter a custom code above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            admin.codes.forEach { item ->
                                OwnerCodeRow(
                                    item = item,
                                    onToggleActive = { onToggleCodeActive(item.code) }
                                )
                            }
                        }
                    }
                }

                // 4. Student Accounts & Recovery
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Student Accounts & Recovery",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface
                        )
                        Text(
                            text = "View User IDs, reset forgotten passwords, or grant Pro",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }

                    OutlinedTextField(
                        value = studentSearch,
                        onValueChange = { studentSearch = it },
                        placeholder = {
                            Text(
                                text = "Search by User ID, name, or email...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant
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
                            .testTag("admin_student_search")
                    )

                    if (filteredStudents.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No student accounts yet. Accounts appear here when students sign up or request Pro access.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            filteredStudents.forEach { st ->
                                val isPasswordShown = revealedPasswords[st.id] == true
                                StudentAdminCard(
                                    student = st,
                                    isPasswordShown = isPasswordShown,
                                    onToggleAllPro = { onToggleStudentPro(st.id) },
                                    onToggleFeature = { featureKey -> onToggleStudentFeature(st.id, featureKey) },
                                    onTogglePasswordReveal = {
                                        revealedPasswords[st.id] = !isPasswordShown
                                    },
                                    onResetPassword = {
                                        onResetStudentPassword(st.id)
                                        revealedPasswords[st.id] = true
                                    }
                                )
                            }
                        }
                    }
                }

                // 5. App Controls
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "App Controls",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface
                    )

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
                            // Free Upload Limit Stepper
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Free Daily Upload Limit",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = "Max PDFs/photos per day on Free Plan",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        onClick = { onAdjustFreeLimit(-1) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.surfaceContainerLow,
                                        border = BorderStroke(1.dp, colors.outlineVariant),
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("admin_limit_minus")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("-", style = MonoMediumStyle, color = colors.onSurface)
                                        }
                                    }

                                    Text(
                                        text = admin.freeLimit.toString(),
                                        style = MonoMediumStyle,
                                        color = colors.primary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.width(28.dp)
                                    )

                                    Surface(
                                        onClick = { onAdjustFreeLimit(1) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = colors.surfaceContainerLow,
                                        border = BorderStroke(1.dp, colors.outlineVariant),
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("admin_limit_plus")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("+", style = MonoMediumStyle, color = colors.onSurface)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSetOcrEnabled(!admin.ocrEnabled) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Handwritten Note OCR",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = "Enable notebook photo scanning",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                Checkbox(
                                    checked = admin.ocrEnabled,
                                    onCheckedChange = onSetOcrEnabled,
                                    colors = CheckboxDefaults.colors(checkedColor = colors.primary),
                                    modifier = Modifier.testTag("admin_ocr_checkbox")
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSetBeginnerMode(!admin.beginnerMode) },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Beginner Analogy Mode",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = "Default to plain-English explanations",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                Checkbox(
                                    checked = admin.beginnerMode,
                                    onCheckedChange = onSetBeginnerMode,
                                    colors = CheckboxDefaults.colors(checkedColor = colors.primary),
                                    modifier = Modifier.testTag("admin_beginner_checkbox")
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProRequestAdminCard(
    request: ProAccessRequest,
    onApprove: () -> Unit,
    onDecline: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val badgeBg = when (request.status) {
        "Approved" -> ext.successContainer
        "Declined" -> colors.errorContainer
        else -> ext.warningContainer
    }
    val badgeFg = when (request.status) {
        "Approved" -> ext.onSuccessContainer
        "Declined" -> colors.onErrorContainer
        else -> ext.onWarningContainer
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(request.studentName, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    Text(request.studentEmail, style = MonoLabelSmallStyle, color = colors.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(999.dp), color = badgeBg) {
                    Text(
                        text = request.status,
                        style = MaterialTheme.typography.labelSmall,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (request.note.isNotBlank()) {
                Text(
                    text = request.note,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            if (request.status == "Pending") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onApprove,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.secondary,
                            contentColor = colors.onSecondary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("approve_req_${request.id}")
                    ) {
                        Text("Approve Pro", style = MaterialTheme.typography.labelMedium)
                    }
                    Surface(
                        onClick = onDecline,
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("decline_req_${request.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Decline", style = MaterialTheme.typography.labelMedium, color = colors.onSurface)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OverviewMetricCard(
    label: String,
    value: String,
    valueColor: Color,
    subtext: String,
    subtextColor: Color,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant
            )
            Text(
                text = value,
                style = MonoHeadlineMediumStyle,
                color = valueColor
            )
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodySmall,
                color = subtextColor
            )
        }
    }
}

@Composable
private fun OwnerCodeRow(
    item: OwnerAccessCode,
    onToggleActive: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current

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
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = item.code,
                        style = MonoMediumStyle,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (item.active) ext.successContainer else colors.errorContainer
                    ) {
                        Text(
                            text = if (item.active) "Active" else "Revoked",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (item.active) ext.onSuccessContainer else colors.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                Text(
                    text = "${item.uses} redemptions",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                onClick = onToggleActive,
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceContainerLow,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.testTag("toggle_code_${item.code}")
            ) {
                Text(
                    text = if (item.active) "Revoke" else "Restore",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurface,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentAdminCard(
    student: AdminStudent,
    isPasswordShown: Boolean,
    onToggleAllPro: () -> Unit,
    onToggleFeature: (String) -> Unit,
    onTogglePasswordReveal: () -> Unit,
    onResetPassword: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = student.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ext.primary95
                        ) {
                            Text(
                                text = student.id,
                                style = MonoLabelSmallStyle,
                                color = colors.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = student.college,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    onClick = onToggleAllPro,
                    shape = RoundedCornerShape(999.dp),
                    color = if (student.pro) colors.secondary else colors.surfaceContainerLow,
                    border = if (student.pro) null else BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.testTag("toggle_pro_${student.id}")
                ) {
                    Text(
                        text = if (student.pro) "All Pro" else "Grant All Pro",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (student.pro) colors.onSecondary else colors.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Credentials Box
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = colors.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "ID / Email:",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                        Text(
                            text = student.email,
                            style = MonoLabelMediumStyle,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Password:",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                        Text(
                            text = if (isPasswordShown) student.password else "••••••••",
                            style = MonoLabelMediumStyle,
                            color = colors.onSurface
                        )
                    }
                }
            }

            // Feature Permission Chips
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Allowed Features (${student.allowedFeatures.size}/${DefaultSeedData.proFeatures.size}):",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DefaultSeedData.proFeatures.forEach { (key, label) ->
                        val active = key in student.allowedFeatures
                        Surface(
                            onClick = { onToggleFeature(key) },
                            shape = RoundedCornerShape(999.dp),
                            color = if (active) ext.secondary95 else colors.surfaceContainerLowest,
                            border = BorderStroke(
                                1.dp,
                                if (active) colors.secondary else colors.outlineVariant
                            ),
                            modifier = Modifier.testTag("feat_${student.id}_$key")
                        ) {
                            Text(
                                text = (if (active) "✓ " else "+ ") + label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) colors.secondary else colors.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Password Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onTogglePasswordReveal,
                    shape = RoundedCornerShape(10.dp),
                    color = colors.surfaceContainerLowest,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("reveal_pass_${student.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (isPasswordShown) "Hide Password" else "View Password",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurface
                        )
                    }
                }

                Surface(
                    onClick = onResetPassword,
                    shape = RoundedCornerShape(10.dp),
                    color = ext.primary95,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("reset_pass_${student.id}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "Reset Password",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary
                        )
                    }
                }
            }
        }
    }
}
