package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Troubleshoot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AiTaskState
import com.example.data.AppRoute
import com.example.ui.CampusMateUiState
import com.example.ui.CampusMateViewModel
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoHeadlineMediumStyle
import com.example.ui.theme.MonoLabelSmallStyle
import com.example.ui.theme.MonoMediumStyle
import java.util.Locale

@Composable
fun StudyHubScreen(
    uiState: CampusMateUiState,
    viewModel: CampusMateViewModel,
    onNavigate: (AppRoute) -> Unit,
    onReviseTopic: (String, String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current

    val sgpa = ((uiState.expectedMarks / 10.0) + 0.5).coerceIn(4.0, 10.0)
    val formattedSgpa = String.format(Locale.US, "%.1f", sgpa)

    val xp = uiState.completedGoalsCount * 50 + uiState.vaultItems.size * 30 + uiState.subjects.size * 20
    val level = (xp / 200) + 1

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
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            // 1. Header + Achievement Banner
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Study & Exam Hub", style = MaterialTheme.typography.headlineLarge, color = colors.onSurface)
                            Text("AI prep tools, flashcards, CGPA predictor & vault", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            onClick = { onNavigate(AppRoute.Planner) },
                            shape = RoundedCornerShape(999.dp),
                            color = ext.primary95,
                            modifier = Modifier.testTag("hub_planner_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                Text("Planner", style = MaterialTheme.typography.labelMedium, color = colors.primary)
                            }
                        }
                    }

                    // Dynamic Study Progress Card
                    Surface(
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
                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = ext.onWarningContainer, modifier = Modifier.size(22.dp))
                                }
                                Column {
                                    Text("STUDY PROGRESS · LEVEL $level", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    Text("$xp XP earned", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                    Text(
                                        text = "${uiState.subjects.size} subject${if (uiState.subjects.size == 1) "" else "s"} · ${uiState.vaultItems.size} saved note${if (uiState.vaultItems.size == 1) "" else "s"}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(ext.successContainer)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text("${uiState.completedGoalsCount} goals", style = MonoLabelSmallStyle, color = ext.onSuccessContainer)
                            }
                        }
                    }
                }
            }

            // 2. Free Study Tools & Weak Topic Detector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Free Study Tools", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ext.successContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Included Free", style = MaterialTheme.typography.labelSmall, color = ext.success)
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FreeToolCard(
                            icon = Icons.Filled.Calculate,
                            title = "Step-by-Step Solver",
                            subtitle = "Break down any numerical",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onNavigate(AppRoute.Upload) }
                        )
                        FreeToolCard(
                            icon = Icons.Filled.FolderSpecial,
                            title = "College Doc Vault",
                            subtitle = "ID, hall ticket & PDFs",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = { onNavigate(AppRoute.Vault) }
                        )
                    }

                    // Weak Topic Detector Card (clean empty state)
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.Troubleshoot, contentDescription = null, tint = ext.warning, modifier = Modifier.size(20.dp))
                                    Text("Weak Topic Detector", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(colors.surfaceContainerLow)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("0 Topics", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                }
                            }

                            Text(
                                text = "No weak topics detected yet. Analyze your notes and take practice quizzes to highlight topics that need revision.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )

                            if (uiState.subjects.isNotEmpty()) {
                                val firstSubject = uiState.subjects.first().name
                                Surface(
                                    onClick = { onReviseTopic(firstSubject, "key fundamentals") },
                                    shape = RoundedCornerShape(999.dp),
                                    color = ext.primary95
                                ) {
                                    Text(
                                        text = "Quick revise $firstSubject",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.primary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. CampusMate Pro Tools
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("CampusMate Pro Tools", style = MaterialTheme.typography.titleLarge, color = colors.onSurface)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ext.secondary95)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (uiState.isPro) "Unlocked" else "Pro",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.secondary
                            )
                        }
                    }

                    // Auto Flashcard Generator
                    val card = uiState.currentFlashcard
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ext.secondary95,
                        border = BorderStroke(1.dp, colors.secondary),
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.Style, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(20.dp))
                                    Text("Auto Flashcard Generator", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                }
                                Surface(
                                    onClick = { viewModel.generateAiFlashcard(uiState.selectedChatSubject) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.secondary,
                                    modifier = Modifier.testTag("generate_flashcard_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (uiState.flashcardAiState is AiTaskState.Loading) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(12.dp),
                                                strokeWidth = 1.5.dp,
                                                color = colors.onSecondary
                                            )
                                        } else {
                                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = colors.onSecondary, modifier = Modifier.size(13.dp))
                                        }
                                        Text("New Card", style = MaterialTheme.typography.labelSmall, color = colors.onSecondary)
                                    }
                                }
                            }

                            Surface(
                                onClick = {
                                    if (card == null) {
                                        viewModel.generateAiFlashcard(uiState.selectedChatSubject)
                                    } else {
                                        viewModel.flipFlashcard()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = colors.surfaceContainerLowest,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("flashcard_flip_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (card == null) {
                                        Text(
                                            text = "AI FLASHCARD · TAP TO GENERATE",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.secondary
                                        )
                                        Text(
                                            text = "Tap 'New Card' to generate an exam flashcard for ${uiState.selectedChatSubject}.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurfaceVariant
                                        )
                                    } else {
                                        Text(
                                            text = if (uiState.flashcardFlipped) "ANSWER · TAP TO FLIP" else "QUESTION · TAP TO FLIP",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.secondary
                                        )
                                        Text(
                                            text = if (uiState.flashcardFlipped) card.answer else card.question,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurface
                                        )
                                    }
                                }
                            }

                            if (uiState.flashcardAiState is AiTaskState.Error) {
                                Text(
                                    text = uiState.flashcardAiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.error
                                )
                            }
                        }
                    }

                    // CGPA & Marks Predictor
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(20.dp))
                                    Text("CGPA & Marks Predictor", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(ext.secondary95)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text("Pro", style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.surfaceContainerLow)
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("PROJECTED SGPA", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    Text(formattedSgpa, style = MonoHeadlineMediumStyle, color = colors.primary)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("AVG SCORE", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                    Text("${uiState.expectedMarks}%", style = MonoMediumStyle, color = colors.onSurface)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    "Slide expected average marks across your subjects:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                                Slider(
                                    value = uiState.expectedMarks.toFloat(),
                                    onValueChange = { viewModel.updateExpectedMarks(it.toInt()) },
                                    valueRange = 45f..98f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = colors.secondary,
                                        activeTrackColor = colors.secondary
                                    ),
                                    modifier = Modifier.testTag("cgpa_marks_slider")
                                )
                            }
                        }
                    }

                    // 2x2 Pro Suite Grid
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProSuiteCard(
                                icon = Icons.Filled.Quiz,
                                title = "AI Mock Test",
                                subtitle = "Timed PYQ & MCQ sets",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = { onNavigate(AppRoute.Upload) }
                            )
                            ProSuiteCard(
                                icon = Icons.Filled.PictureAsPdf,
                                title = "PDF to Exam Prep",
                                subtitle = "Full unit crash pack",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = { onNavigate(AppRoute.Upload) }
                            )
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            ProSuiteCard(
                                icon = Icons.Filled.RecordVoiceOver,
                                title = "Talk to AI Teacher",
                                subtitle = "Voice doubt sessions",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = { onNavigate(AppRoute.AiChat) }
                            )
                            ProSuiteCard(
                                icon = Icons.Filled.Shield,
                                title = "Personal Exam Mode",
                                subtitle = "24h cram blueprint",
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                onClick = { onNavigate(AppRoute.Plans) }
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun FreeToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ext.primary95),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ProSuiteCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceContainerLowest,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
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
                Icon(icon, contentDescription = null, tint = colors.secondary, modifier = Modifier.size(22.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(ext.secondary95)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text("Pro", style = MaterialTheme.typography.labelSmall, color = colors.secondary)
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
            }
        }
    }
}
