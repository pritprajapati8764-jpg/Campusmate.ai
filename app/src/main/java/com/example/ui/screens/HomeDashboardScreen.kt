package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AiTaskState
import com.example.data.AppRoute
import com.example.data.SubjectSummary
import com.example.ui.CampusMateUiState
import com.example.ui.CampusMateViewModel
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoHeadlineMediumStyle
import com.example.ui.theme.MonoLabelMediumStyle
import com.example.ui.theme.MonoLabelSmallStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeDashboardScreen(
    uiState: CampusMateUiState,
    viewModel: CampusMateViewModel,
    showPlanModal: Boolean,
    onDismissPlanModal: () -> Unit,
    onNavigate: (AppRoute) -> Unit,
    onOpenSubject: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    var showAskModal by remember { mutableStateOf(false) }
    var showAddSubjectDialog by remember { mutableStateOf(false) }
    var newGoalInput by remember { mutableStateOf("") }

    val firstName = uiState.studentSession.name.substringBefore(" ").trim()
    val greetingTitle = if (firstName.isNotBlank()) "Hey $firstName, let's prep" else "Ready to study?"
    val animatedProgress by animateFloatAsState(
        targetValue = (uiState.goalsPercent / 100f).coerceIn(0f, 1f),
        label = "goals_progress"
    )
    val pendingTasks = uiState.tasks.count { !it.done }
    val nextTask = uiState.tasks.firstOrNull { !it.done }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 1. Greeting & Quick Actions
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = greetingTitle,
                                style = MaterialTheme.typography.displaySmall,
                                color = colors.onSurface
                            )
                            Text(
                                text = "Beginner-friendly breakdowns for all your subjects.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ext.successContainer)
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Completed goals",
                                tint = ext.onSuccessContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${uiState.completedGoalsCount} done",
                                style = MonoLabelMediumStyle,
                                color = ext.onSuccessContainer
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            onClick = { onNavigate(AppRoute.Upload) },
                            shape = RoundedCornerShape(16.dp),
                            color = colors.primary,
                            contentColor = colors.onPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("home_upload_notes_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.UploadFile,
                                        contentDescription = null,
                                        tint = colors.onPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Column {
                                    Text(
                                        text = "Upload Notes",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onPrimary
                                    )
                                    Text(
                                        text = "PDF, page or photo",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onPrimary.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = { showAskModal = true },
                            shape = RoundedCornerShape(16.dp),
                            color = colors.secondary,
                            contentColor = colors.onSecondary,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("home_ask_ai_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.secondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = colors.onSecondaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Column {
                                    Text(
                                        text = "Ask AI",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSecondary
                                    )
                                    Text(
                                        text = "Simple step-by-step",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSecondary.copy(alpha = 0.88f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Planner Summary & Daily Study Goals
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        onClick = { onNavigate(AppRoute.Planner) },
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_exam_countdown_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ext.warningContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Event,
                                        contentDescription = null,
                                        tint = ext.onWarningContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "STUDY PLANNER",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                    Text(
                                        text = nextTask?.title ?: "No upcoming deadlines",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = nextTask?.due ?: "Tap to add exams, labs & assignments",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "$pendingTasks",
                                    style = MonoHeadlineMediumStyle,
                                    color = ext.warning
                                )
                                Text(
                                    text = "left",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }

                    // Daily Study Goals Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Daily Study Goals",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = "${uiState.completedGoalsCount} of ${uiState.goals.size} completed today",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(ext.primary95)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${uiState.goalsPercent}%",
                                        style = MonoLabelMediumStyle,
                                        color = colors.primary
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.surfaceContainerHigh)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedProgress)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(colors.primary)
                                )
                            }

                            if (uiState.goals.isEmpty()) {
                                Text(
                                    text = "No daily study goals yet. Add your first goal below.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    uiState.goals.forEach { goal ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.surfaceContainerLow)
                                                .clickable { viewModel.toggleGoal(goal.id) }
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                                .testTag("goal_${goal.id}"),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(
                                                checked = goal.completed,
                                                onCheckedChange = { viewModel.toggleGoal(goal.id) },
                                                colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                                            )
                                            Text(
                                                text = goal.title,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.onSurface,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = goal.durationLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (goal.completed) colors.primary else colors.onSurfaceVariant,
                                                modifier = Modifier.padding(end = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newGoalInput,
                                    onValueChange = { newGoalInput = it },
                                    placeholder = { Text("Add a study goal...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("home_goal_input")
                                )
                                Button(
                                    onClick = {
                                        if (newGoalInput.isNotBlank()) {
                                            viewModel.addGoal(newGoalInput)
                                            newGoalInput = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("home_add_goal_button")
                                ) {
                                    Text("Add", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // 3. My Subjects (Dynamic Grid + Add Subject)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "My Subjects",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface
                            )
                            Text(
                                text = "${uiState.subjects.size} subject${if (uiState.subjects.size == 1) "" else "s"} added",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = { showAddSubjectDialog = true },
                            shape = RoundedCornerShape(999.dp),
                            color = ext.primary95,
                            modifier = Modifier.testTag("home_add_subject_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Add Subject",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary
                                )
                            }
                        }
                    }

                    if (uiState.subjects.isEmpty()) {
                        Surface(
                            onClick = { showAddSubjectDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_empty_subjects_card")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(ext.primary95),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MenuBook,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = "No subjects added yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Add your subject names to organize notes, uploads & AI tutor chats.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        val subjects = uiState.subjects
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (rowIndex in 0 until subjects.size step 2) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val first = subjects[rowIndex]
                                    val firstNotes = uiState.vaultItems.count { it.subject == first.name }
                                    SubjectGridCard(
                                        subject = first,
                                        noteCount = firstNotes,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight(),
                                        onClick = { onOpenSubject(first.name) },
                                        onRemove = { viewModel.removeSubject(first.id) }
                                    )
                                    if (rowIndex + 1 < subjects.size) {
                                        val second = subjects[rowIndex + 1]
                                        val secondNotes = uiState.vaultItems.count { it.subject == second.name }
                                        SubjectGridCard(
                                            subject = second,
                                            noteCount = secondNotes,
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight(),
                                            onClick = { onOpenSubject(second.name) },
                                            onRemove = { viewModel.removeSubject(second.id) }
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Saved Bookmarks
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Saved Bookmarks",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onSurface
                        )
                        Text(
                            text = "Quick Revision",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                    }

                    if (uiState.bookmarks.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No saved bookmarks yet. Bookmark any AI explanation or note breakdown for quick revision.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(18.dp)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            uiState.bookmarks.forEach { bm ->
                                Surface(
                                    onClick = { onNavigate(AppRoute.Upload) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, colors.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = bm.subjectUnit,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (bm.usesSecondaryAccent) colors.secondary else colors.primary
                                            )
                                            Text(
                                                text = bm.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = bm.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        IconButton(
                                            onClick = { viewModel.toggleHomeBookmark(bm.id) },
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(ext.primary95)
                                                .testTag("bookmark_toggle_${bm.id}")
                                        ) {
                                            Icon(
                                                imageVector = if (bm.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = "Toggle bookmark",
                                                tint = colors.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    // Add Subject Dialog
    if (showAddSubjectDialog) {
        AddSubjectDialog(
            onDismiss = { showAddSubjectDialog = false },
            onAdd = { name, subtitle ->
                viewModel.addSubject(name, subtitle)
            }
        )
    }

    // Quick Ask AI Modal Sheet
    if (showAskModal) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var quickInput by remember { mutableStateOf("") }

        ModalBottomSheet(
            onDismissRequest = { showAskModal = false },
            sheetState = sheetState,
            containerColor = colors.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ext.secondary95),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = colors.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text("CampusMate AI Tutor", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            Text("Beginner-friendly doubt solver", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedButton(
                            onClick = {
                                showAskModal = false
                                onNavigate(AppRoute.AiChat)
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text("Full Chat", style = MaterialTheme.typography.labelSmall)
                        }
                        IconButton(onClick = { showAskModal = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close AI chat")
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceContainerLow)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(uiState.quickChatMessages, key = { it.id }) { msg ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (msg.isUser) ext.primary95 else colors.surfaceContainerLowest)
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = msg.senderLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (msg.isUser) colors.primary else colors.secondary
                            )
                            Text(
                                text = if (msg.text.isBlank() && msg.isStreaming) "Thinking..." else msg.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface
                            )
                        }
                    }
                }

                if (uiState.quickChatAiState is AiTaskState.Loading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = colors.secondary)
                        Text("CampusMate AI is writing...", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                } else if (uiState.quickChatAiState is AiTaskState.Error) {
                    Text(
                        text = uiState.quickChatAiState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = quickInput,
                        onValueChange = { quickInput = it },
                        placeholder = { Text("Ask any study doubt...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_ask_input")
                    )
                    Button(
                        onClick = {
                            if (quickInput.isNotBlank()) {
                                viewModel.sendQuickAskPrompt(quickInput)
                                quickInput = ""
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.secondary,
                            contentColor = colors.onSecondary
                        ),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("quick_ask_submit")
                    ) {
                        Text("Ask", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    // Free vs Pro Plan Quick Modal Sheet (Ask Owner — No Payment System)
    if (showPlanModal) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissPlanModal,
            sheetState = sheetState,
            containerColor = colors.surfaceContainerLowest
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Study Plans & Pro Access", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                        Text("Ask the owner to unlock Pro — no payment needed", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                    IconButton(onClick = onDismissPlanModal) {
                        Icon(Icons.Filled.Close, contentDescription = "Close plans")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Free Plan", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            Text("Included", style = MonoLabelMediumStyle, color = colors.primary)
                        }
                        Text(
                            "${uiState.adminState.freeLimit} note uploads/day · Step-by-step explanations · Basic formula sheets",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                viewModel.selectFreePlan()
                                onDismissPlanModal()
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                        ) {
                            Text(if (!uiState.isPro) "Current Plan" else "Switch to Free Plan")
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ext.secondary95,
                    border = BorderStroke(2.dp, colors.secondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("CampusMate Pro", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(colors.secondary)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = when {
                                        uiState.isPro -> "Active"
                                        uiState.hasPendingProRequest -> "Requested"
                                        else -> "Ask Owner"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSecondary
                                )
                            }
                        }
                        Text(
                            "Unlimited PDF & handwritten scans · Exam practice quizzes · Priority AI Tutor · Approved directly by the owner.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                onDismissPlanModal()
                                onNavigate(AppRoute.Plans)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.secondary,
                                contentColor = colors.onSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("home_ask_owner_pro_button")
                        ) {
                            Text(
                                text = if (uiState.isPro) "View Pro Access" else "Ask Owner for Pro Plan"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun AddSubjectDialog(
    onDismiss: () -> Unit,
    onAdd: (name: String, subtitle: String) -> Boolean
) {
    val colors = MaterialTheme.colorScheme
    var subjectName by remember { mutableStateOf("") }
    var subjectSubtitle by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Add New Subject",
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter the subject name you want to study and organize notes under.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = {
                        subjectName = it
                        errorMsg = null
                    },
                    label = { Text("Subject Name") },
                    placeholder = { Text("e.g. Data Structures") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_subject_name_input")
                )
                OutlinedTextField(
                    value = subjectSubtitle,
                    onValueChange = { subjectSubtitle = it },
                    label = { Text("Code or Description (optional)") },
                    placeholder = { Text("e.g. Sem 2 · Core") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_subject_subtitle_input")
                )
                errorMsg?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val trimmed = subjectName.trim()
                    if (trimmed.isBlank()) {
                        errorMsg = "Please enter a subject name."
                    } else if (!onAdd(trimmed, subjectSubtitle)) {
                        errorMsg = "This subject already exists."
                    } else {
                        onDismiss()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("dialog_subject_confirm_button")
            ) {
                Text("Add Subject")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun SubjectGridCard(
    subject: SubjectSummary,
    noteCount: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onRemove: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val badgeBg = if (subject.usesSecondaryAccent) ext.secondary95 else ext.primary95
    val accentTint = if (subject.usesSecondaryAccent) colors.secondary else colors.primary

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier.testTag("subject_card_${subject.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MenuBook,
                        contentDescription = null,
                        tint = accentTint,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("remove_subject_${subject.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Remove ${subject.name}",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Column {
                Text(
                    text = subject.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (noteCount > 0) "$noteCount note${if (noteCount == 1) "" else "s"}" else subject.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
