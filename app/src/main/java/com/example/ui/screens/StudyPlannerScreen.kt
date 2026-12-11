package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsNone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.CampusMateUiState
import com.example.ui.CampusMateViewModel
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoDisplayMobileStyle
import com.example.ui.theme.MonoLabelMediumStyle
import java.util.Locale

@Composable
fun StudyPlannerScreen(
    uiState: CampusMateUiState,
    viewModel: CampusMateViewModel
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var newTaskInput by remember { mutableStateOf("") }
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    var newSlotTitle by remember { mutableStateOf("") }
    var newSlotTime by remember { mutableStateOf("") }
    var newHabitInput by remember { mutableStateOf("") }

    val tabs = listOf("Tasks & Lab", "Timetable", "Focus & Habits")
    val weekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri")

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header + Mode Tabs
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column {
                        Text("Planner & Focus", style = MaterialTheme.typography.headlineLarge, color = colors.onSurface)
                        Text("Smart timetable, assignments, habits & Pomodoro focus", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }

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
                            tabs.forEachIndexed { idx, label ->
                                val active = selectedTab == idx
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) colors.primary else colors.surfaceContainerLow)
                                        .clickable { selectedTab = idx }
                                        .padding(vertical = 10.dp)
                                        .testTag("planner_tab_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) colors.onPrimary else colors.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                when (selectedTab) {
                    0 -> {
                        // Tasks & Lab
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = newTaskInput,
                                    onValueChange = { newTaskInput = it },
                                    placeholder = { Text("Add assignment, tutorial, or reminder...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("planner_task_input")
                                )
                                Button(
                                    onClick = {
                                        if (newTaskInput.isNotBlank()) {
                                            viewModel.addTask(newTaskInput)
                                            newTaskInput = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                                    modifier = Modifier
                                        .height(52.dp)
                                        .testTag("planner_add_task_button")
                                ) {
                                    Text("Add", style = MaterialTheme.typography.labelLarge)
                                }
                            }

                            if (uiState.tasks.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = colors.surfaceContainerLowest,
                                    border = BorderStroke(1.dp, colors.outlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "No tasks or lab deadlines yet. Add your first task above.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(20.dp)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    uiState.tasks.forEach { task ->
                                        Surface(
                                            onClick = { viewModel.toggleTask(task.id) },
                                            shape = RoundedCornerShape(16.dp),
                                            color = colors.surfaceContainerLowest,
                                            border = BorderStroke(1.dp, colors.outlineVariant),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Checkbox(
                                                        checked = task.done,
                                                        onCheckedChange = { viewModel.toggleTask(task.id) },
                                                        colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                                                    )
                                                    Column {
                                                        Text(
                                                            text = task.title,
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                                                            ),
                                                            color = colors.onSurface,
                                                            modifier = Modifier.alpha(if (task.done) 0.6f else 1f)
                                                        )
                                                        Text(
                                                            text = task.due,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = colors.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                                Icon(
                                                    imageVector = if (task.reminder) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsNone,
                                                    contentDescription = if (task.reminder) "Reminder enabled" else "No reminder",
                                                    tint = if (task.reminder) colors.secondary else colors.outline,
                                                    modifier = Modifier
                                                        .padding(end = 6.dp)
                                                        .size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Timetable
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Weekly Schedule", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(ext.secondary95)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text("Smart Timetable", style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    weekDays.forEachIndexed { idx, day ->
                                        val active = selectedDayIndex == idx
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (active) colors.primary else colors.surfaceContainerLow)
                                                .clickable { selectedDayIndex = idx }
                                                .padding(vertical = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = day,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (active) colors.onPrimary else colors.onSurface
                                            )
                                        }
                                    }
                                }

                                val slots = uiState.timetableSlots.filter { it.dayIndex == selectedDayIndex }
                                if (slots.isEmpty()) {
                                    Text(
                                        text = "No classes or study blocks scheduled for ${weekDays[selectedDayIndex]} yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp)
                                    )
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        slots.forEach { slot ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(if (slot.usesSecondaryAccent) ext.secondary95 else ext.primary95)
                                                    .padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(slot.title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                                    Text(slot.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                                                }
                                                Text(
                                                    text = slot.time,
                                                    style = MonoLabelMediumStyle,
                                                    color = if (slot.usesSecondaryAccent) colors.secondary else colors.primary
                                                )
                                            }
                                        }
                                    }
                                }

                                // Add Timetable Slot
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = newSlotTitle,
                                        onValueChange = { newSlotTitle = it },
                                        placeholder = { Text("Class or subject", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .testTag("timetable_slot_title_input")
                                    )
                                    OutlinedTextField(
                                        value = newSlotTime,
                                        onValueChange = { newSlotTime = it },
                                        placeholder = { Text("10:00 AM", maxLines = 1) },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("timetable_slot_time_input")
                                    )
                                }
                                Button(
                                    onClick = {
                                        if (newSlotTitle.isNotBlank()) {
                                            viewModel.addTimetableSlot(
                                                dayIndex = selectedDayIndex,
                                                title = newSlotTitle,
                                                subtitle = weekDays[selectedDayIndex],
                                                time = newSlotTime.ifBlank { "09:00 AM" }
                                            )
                                            newSlotTitle = ""
                                            newSlotTime = ""
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("timetable_add_slot_button")
                                ) {
                                    Text("Add to ${weekDays[selectedDayIndex]}", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }

                    else -> {
                        // Focus & Habits
                        val mins = uiState.focusSecondsLeft / 60
                        val secs = uiState.focusSecondsLeft % 60
                        val timerText = String.format(Locale.US, "%02d:%02d", mins, secs)
                        val toggleLabel = when {
                            uiState.focusCompleted -> "Completed!"
                            uiState.focusTimerRunning -> "Pause Focus"
                            uiState.focusSecondsLeft < 25 * 60 -> "Resume Focus"
                            else -> "Start Focus"
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surfaceContainerLowest,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(ext.primary95)
                                            .padding(horizontal = 12.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = "DISTRACTION-FREE FOCUS MODE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.primary
                                        )
                                    }

                                    Text(
                                        text = timerText,
                                        style = MonoDisplayMobileStyle,
                                        color = colors.onSurface
                                    )

                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { viewModel.toggleFocusTimer() },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("focus_toggle_button")
                                        ) {
                                            Text(toggleLabel, style = MaterialTheme.typography.labelLarge)
                                        }
                                        OutlinedButton(
                                            onClick = { viewModel.resetFocusTimer() },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, colors.outlineVariant),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("focus_reset_button")
                                        ) {
                                            Text("Reset", style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surfaceContainerLowest,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("Daily Study Habits", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)

                                    if (uiState.habits.isEmpty()) {
                                        Text(
                                            text = "No study habits added yet. Create your first daily habit below.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    } else {
                                        uiState.habits.forEach { habit ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(colors.surfaceContainerLow)
                                                    .clickable { viewModel.toggleHabit(habit.id) }
                                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = habit.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.onSurface,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Checkbox(
                                                    checked = habit.completed,
                                                    onCheckedChange = { viewModel.toggleHabit(habit.id) },
                                                    colors = CheckboxDefaults.colors(checkedColor = colors.primary)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = newHabitInput,
                                            onValueChange = { newHabitInput = it },
                                            placeholder = { Text("Add a daily habit...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("planner_habit_input")
                                        )
                                        Button(
                                            onClick = {
                                                if (newHabitInput.isNotBlank()) {
                                                    viewModel.addHabit(newHabitInput)
                                                    newHabitInput = ""
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .height(52.dp)
                                                .testTag("planner_add_habit_button")
                                        ) {
                                            Text("Add", style = MaterialTheme.typography.labelLarge)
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
}
