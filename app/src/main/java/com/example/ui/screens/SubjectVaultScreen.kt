package com.example.ui.screens

import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AppRoute
import com.example.ui.CampusMateUiState
import com.example.ui.CampusMateViewModel
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoLabelMediumStyle

@Composable
fun SubjectVaultScreen(
    uiState: CampusMateUiState,
    viewModel: CampusMateViewModel,
    onNavigate: (AppRoute) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val context = LocalContext.current

    val availableSubjects = remember(uiState.subjectNames) {
        uiState.subjectNames.ifEmpty { listOf("General") }
    }

    var searchQuery by remember { mutableStateOf("") }
    var subjectFilter by remember { mutableStateOf("All") }
    var typeFilter by remember { mutableStateOf("All") }
    var showAddCard by remember { mutableStateOf(false) }
    var showAddSubjectDialog by remember { mutableStateOf(false) }

    var newSubject by remember { mutableStateOf(availableSubjects.first()) }
    var newCategory by remember { mutableStateOf("PDF Notes") }
    var newTitle by remember { mutableStateOf("") }
    var attachedFileLabel by remember { mutableStateOf("Attach PDF or photo (optional)") }
    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(availableSubjects) {
        if (newSubject !in availableSubjects) {
            newSubject = availableSubjects.first()
        }
        if (subjectFilter != "All" && subjectFilter !in uiState.subjectNames) {
            subjectFilter = "All"
        }
    }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val name = runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
            }.getOrNull() ?: "Attached_Note.pdf"
            attachedFileLabel = name
            if (newTitle.isBlank()) newTitle = name
        }
    }

    val filteredItems = remember(uiState.vaultItems, subjectFilter, typeFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        uiState.vaultItems.filter { item ->
            val matchSubj = subjectFilter == "All" || item.subject == subjectFilter
            val matchType = when (typeFilter) {
                "All" -> true
                "Bookmarked" -> item.bookmarked
                else -> item.type == typeFilter
            }
            val matchQuery = q.isBlank() ||
                item.title.lowercase().contains(q) ||
                item.subject.lowercase().contains(q)
            matchSubj && matchType && matchQuery
        }
    }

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header & Search
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Subject Vault", style = MaterialTheme.typography.headlineLarge, color = colors.onSurface)
                            Text("Add your subjects & store PDFs, notes and AI solutions", style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showAddCard = !showAddCard },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                            modifier = Modifier.testTag("vault_store_file_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Store File", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search saved notes, PDFs & topics...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = colors.onSurfaceVariant) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vault_search_input")
                    )
                }
            }

            // Collapsible Store File Drawer
            item {
                AnimatedVisibility(visible = showAddCard) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(2.dp, colors.primary),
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
                                Text("Save to Subject Vault", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                IconButton(
                                    onClick = { showAddCard = false },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(colors.surfaceContainerLow)
                                ) {
                                    Icon(Icons.Filled.Close, contentDescription = "Close form", modifier = Modifier.size(18.dp))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Subject Picker
                                Box(modifier = Modifier.weight(1f)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Subject", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                        Surface(
                                            onClick = { subjectMenuExpanded = true },
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.surfaceContainerLow,
                                            border = BorderStroke(1.dp, colors.outlineVariant),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = newSubject,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurface,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = subjectMenuExpanded,
                                        onDismissRequest = { subjectMenuExpanded = false }
                                    ) {
                                        availableSubjects.forEach { subj ->
                                            DropdownMenuItem(
                                                text = { Text(subj) },
                                                onClick = {
                                                    newSubject = subj
                                                    subjectMenuExpanded = false
                                                }
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = { Text("+ Add New Subject", color = colors.primary) },
                                            onClick = {
                                                subjectMenuExpanded = false
                                                showAddSubjectDialog = true
                                            }
                                        )
                                    }
                                }

                                // Category Picker
                                Box(modifier = Modifier.weight(1f)) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Category", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                                        Surface(
                                            onClick = { categoryMenuExpanded = true },
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.surfaceContainerLow,
                                            border = BorderStroke(1.dp, colors.outlineVariant),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = newCategory,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurface,
                                                modifier = Modifier.padding(12.dp)
                                            )
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = categoryMenuExpanded,
                                        onDismissRequest = { categoryMenuExpanded = false }
                                    ) {
                                        listOf("PDF Notes", "AI Solution", "Formulas", "Revision").forEach { cat ->
                                            DropdownMenuItem(
                                                text = { Text(cat) },
                                                onClick = {
                                                    newCategory = cat
                                                    categoryMenuExpanded = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = newTitle,
                                onValueChange = { newTitle = it },
                                label = { Text("Title or Topic") },
                                placeholder = { Text("e.g. Chapter 1 Lecture Notes.pdf") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("vault_new_title_input")
                            )

                            Surface(
                                onClick = { filePicker.launch(arrayOf("application/pdf", "image/*")) },
                                shape = RoundedCornerShape(12.dp),
                                color = ext.primary95,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.AttachFile, contentDescription = null, tint = colors.primary, modifier = Modifier.size(20.dp))
                                    Text(attachedFileLabel, style = MaterialTheme.typography.labelMedium, color = colors.primary)
                                }
                            }

                            Button(
                                onClick = {
                                    if (newTitle.isNotBlank()) {
                                        viewModel.addVaultItem(newSubject, newCategory, newTitle)
                                        newTitle = ""
                                        attachedFileLabel = "Attach PDF or photo (optional)"
                                        showAddCard = false
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("vault_save_item_button")
                            ) {
                                Text("Save to Subject", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // Subject & Content Type Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("MY SUBJECTS", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Surface(
                            onClick = { showAddSubjectDialog = true },
                            shape = RoundedCornerShape(999.dp),
                            color = ext.primary95,
                            modifier = Modifier.testTag("vault_add_subject_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                                Text("Add Subject", style = MaterialTheme.typography.labelSmall, color = colors.primary)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val allActive = subjectFilter == "All"
                        Surface(
                            onClick = { subjectFilter = "All" },
                            shape = RoundedCornerShape(999.dp),
                            color = if (allActive) colors.primary else colors.surfaceContainerLow,
                            border = if (allActive) null else BorderStroke(1.dp, colors.outlineVariant)
                        ) {
                            Text(
                                text = "All",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (allActive) colors.onPrimary else colors.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }

                        uiState.subjects.forEach { subj ->
                            val active = subjectFilter == subj.name
                            Surface(
                                onClick = { subjectFilter = subj.name },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) colors.primary else colors.surfaceContainerLow,
                                border = if (active) null else BorderStroke(1.dp, colors.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = subj.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) colors.onPrimary else colors.onSurface
                                    )
                                    IconButton(
                                        onClick = { viewModel.removeSubject(subj.id) },
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Remove ${subj.name}",
                                            tint = if (active) colors.onPrimary else colors.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text("CONTENT TYPE", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val typeOptions = listOf(
                            "All" to "All Types",
                            "PDF Notes" to "PDF Notes",
                            "AI Solution" to "AI Solutions",
                            "Formulas" to "Formulas",
                            "Bookmarked" to "Bookmarked"
                        )
                        typeOptions.forEach { (key, label) ->
                            val active = typeFilter == key
                            Surface(
                                onClick = { typeFilter = key },
                                shape = RoundedCornerShape(999.dp),
                                color = if (active) colors.secondary else colors.surfaceContainerLow,
                                border = if (active) null else BorderStroke(1.dp, colors.outlineVariant)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (active) colors.onSecondary else colors.onSurface,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Results Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Stored Items", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    Text(
                        text = "${filteredItems.size} item${if (filteredItems.size == 1) "" else "s"}",
                        style = MonoLabelMediumStyle,
                        color = colors.primary
                    )
                }
            }

            if (filteredItems.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerLowest,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No saved notes yet. Add a subject or tap Store File above to save your first note.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    val isAi = item.type == "AI Solution"
                    Surface(
                        onClick = { onNavigate(if (isAi) AppRoute.AiChat else AppRoute.Upload) },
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
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(if (isAi) ext.secondary95 else ext.primary95)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = item.type,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isAi) colors.secondary else colors.primary
                                        )
                                    }
                                    Text(
                                        text = item.subject,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                Text(item.title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                Text(item.meta, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { viewModel.toggleVaultBookmark(item.id) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(colors.surfaceContainerLow)
                                    .testTag("vault_bookmark_${item.id}")
                            ) {
                                Icon(
                                    imageVector = if (item.bookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "Toggle bookmark",
                                    tint = colors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }

    if (showAddSubjectDialog) {
        AddSubjectDialog(
            onDismiss = { showAddSubjectDialog = false },
            onAdd = { name, subtitle ->
                val added = viewModel.addSubject(name, subtitle)
                if (added) {
                    newSubject = name.trim()
                }
                added
            }
        )
    }
}
