package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AiTaskState
import com.example.ui.CampusMateUiState
import com.example.ui.CampusMateViewModel
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoLabelMediumStyle
import com.example.ui.theme.MonoLabelSmallStyle
import com.example.ui.theme.MonoMediumStyle

@Composable
fun UploadBreakdownScreen(
    uiState: CampusMateUiState,
    viewModel: CampusMateViewModel
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedQuizOption by remember(uiState.activeBreakdown) { mutableIntStateOf(-1) }
    var quickTopicText by remember { mutableStateOf("") }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = resolveFileName(context, uri) ?: "Uploaded Study Note"
            viewModel.analyzeUploadedMedia(uri, fileName, uiState.selectedUploadSubject)
        }
    }

    val subjects = remember(uiState.subjectNames) {
        uiState.subjectNames.ifEmpty { listOf("General") }
    }
    val breakdown = uiState.activeBreakdown
    val tabs = listOf("Steps", "Formulas", "Revision", "Practice")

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
            // 1. Header & Upload Dropzone
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Upload & Learn",
                                style = MaterialTheme.typography.headlineLarge,
                                color = colors.onSurface
                            )
                            Text(
                                text = "PDF notes, textbook pages, handwritten notes & questions",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(ext.primary95)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = if (uiState.isPro) "Unlimited" else "${uiState.remainingUploads}/${uiState.adminState.freeLimit} left",
                                style = MonoLabelSmallStyle,
                                color = colors.primary
                            )
                        }
                    }

                    // Subject chip selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subjects.forEach { subj ->
                            val active = uiState.selectedUploadSubject == subj
                            Surface(
                                onClick = { viewModel.selectUploadSubject(subj) },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) colors.primary else colors.surfaceContainerLow,
                                border = if (active) null else BorderStroke(1.dp, colors.outlineVariant)
                            ) {
                                Text(
                                    text = subj,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) colors.onPrimary else colors.onSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Dashed Upload Dropzone
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surfaceContainerLowest)
                            .clickable {
                                documentPicker.launch(arrayOf("image/*", "application/pdf"))
                            }
                            .testTag("upload_dropzone")
                    ) {
                        val strokeColor = colors.primary
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawRoundRect(
                                color = strokeColor,
                                cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                                style = Stroke(
                                    width = 2.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                                )
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ext.primary95),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CloudUpload,
                                    contentDescription = "Upload PDF or photo",
                                    tint = colors.primary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = uiState.uploadedFileName?.let { "Uploaded: $it" }
                                    ?: "Tap to upload PDF or photo",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Supports handwritten pages, textbook snaps & question papers",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Instant Topic Breakdown Input (powered by Gemini)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = quickTopicText,
                            onValueChange = { quickTopicText = it },
                            placeholder = { Text("Or enter a topic to break down with AI...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("topic_breakdown_input")
                        )
                        Button(
                            onClick = {
                                if (quickTopicText.isNotBlank()) {
                                    viewModel.analyzeUploadedMedia(null, quickTopicText.trim(), uiState.selectedUploadSubject)
                                    quickTopicText = ""
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.secondary,
                                contentColor = colors.onSecondary
                            ),
                            modifier = Modifier
                                .height(52.dp)
                                .testTag("topic_breakdown_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Analyze", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    // AI Loading / Error Status
                    when (val aiState = uiState.breakdownAiState) {
                        is AiTaskState.Loading -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = ext.secondary95,
                                border = BorderStroke(1.dp, colors.secondary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.secondary
                                    )
                                    Text(
                                        text = "Generating beginner steps, formulas & practice quiz with AI...",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurface
                                    )
                                }
                            }
                        }
                        is AiTaskState.Error -> {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.errorContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = aiState.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onErrorContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        AiTaskState.Idle -> Unit
                    }

                    // Active Note Preview Card (only when a note has been analyzed)
                    if (breakdown != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = colors.surfaceContainerLowest,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (uiState.uploadedImageUri != null) {
                                    AsyncImage(
                                        model = uiState.uploadedImageUri,
                                        contentDescription = "Active note preview",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ext.secondary95),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Description,
                                            contentDescription = "Analyzed topic",
                                            tint = colors.secondary,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = breakdown.subjectTag,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.secondary
                                    )
                                    Text(
                                        text = breakdown.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = breakdown.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.toggleBreakdownBookmark() },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(ext.primary95)
                                        .testTag("upload_note_bookmark")
                                ) {
                                    Icon(
                                        imageVector = if (breakdown.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                        contentDescription = "Bookmark this note",
                                        tint = colors.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (breakdown == null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(ext.secondary95),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = colors.secondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Text(
                                text = "No note analyzed yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface
                            )
                            Text(
                                text = "Upload a PDF or photo above, or enter any topic to generate beginner steps, key formulas, a revision cheat sheet, and a practice quiz.",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                // 2. 4-Segment Breakdown Tabs
                item {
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
                                        .testTag("breakdown_tab_${label.lowercase()}"),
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

                // 3. Tab Panels
                item {
                    when (selectedTab) {
                        0 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                breakdown.steps.forEach { step ->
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
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(if (step.usesSecondaryBadge) ext.secondary95 else ext.primary95),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "${step.stepNumber}",
                                                        style = MonoLabelMediumStyle,
                                                        color = if (step.usesSecondaryBadge) colors.secondary else colors.primary
                                                    )
                                                }
                                                Text(
                                                    text = step.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = colors.onSurface
                                                )
                                            }
                                            Text(
                                                text = step.explanation,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                breakdown.formulas.forEach { f ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = colors.surfaceContainerLowest,
                                        border = BorderStroke(1.dp, colors.outlineVariant),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(16.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = f.tag,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (f.usesSecondaryTag) colors.secondary else colors.primary
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(colors.surfaceContainerLow)
                                                    .padding(12.dp)
                                            ) {
                                                Text(
                                                    text = f.expression,
                                                    style = MonoMediumStyle,
                                                    color = colors.onSurface
                                                )
                                            }
                                            Text(
                                                text = f.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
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
                                    Text(
                                        text = "2-Minute Exam Cheat Sheet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )
                                    breakdown.revisionPoints.forEach { point ->
                                        Row(
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.CheckCircle,
                                                contentDescription = null,
                                                tint = ext.success,
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(18.dp)
                                            )
                                            Text(
                                                text = point,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            val q = breakdown.practice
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
                                    Text(
                                        text = q.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.secondary
                                    )
                                    Text(
                                        text = q.question,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.onSurface
                                    )

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        for (row in 0 until q.options.size step 2) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                for (col in 0..1) {
                                                    val optIdx = row + col
                                                    if (optIdx < q.options.size) {
                                                        val isSelected = selectedQuizOption == optIdx
                                                        val isCorrect = optIdx == q.correctIndex
                                                        val bg = when {
                                                            isSelected && isCorrect -> ext.successContainer
                                                            isSelected && !isCorrect -> colors.errorContainer
                                                            else -> colors.surfaceContainerLow
                                                        }
                                                        val borderColor = when {
                                                            isSelected && isCorrect -> ext.success
                                                            isSelected && !isCorrect -> colors.error
                                                            else -> colors.outlineVariant
                                                        }
                                                        val textColor = when {
                                                            isSelected && isCorrect -> ext.onSuccessContainer
                                                            isSelected && !isCorrect -> colors.onErrorContainer
                                                            else -> colors.onSurface
                                                        }
                                                        Surface(
                                                            onClick = { selectedQuizOption = optIdx },
                                                            shape = RoundedCornerShape(12.dp),
                                                            color = bg,
                                                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(48.dp)
                                                                .testTag("quiz_option_$optIdx")
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Text(
                                                                    text = q.options[optIdx],
                                                                    style = MonoMediumStyle,
                                                                    color = textColor,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (selectedQuizOption >= 0) {
                                        val right = selectedQuizOption == q.correctIndex
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(if (right) ext.successContainer else colors.errorContainer)
                                                .padding(12.dp)
                                        ) {
                                            Text(
                                                text = if (right) q.correctFeedback else q.wrongFeedback,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (right) ext.onSuccessContainer else colors.onErrorContainer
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
}

private fun resolveFileName(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()
}
