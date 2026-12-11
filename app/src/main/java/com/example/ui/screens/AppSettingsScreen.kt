package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BrandAccent
import com.example.data.DefaultSeedData
import com.example.data.LogoIconChoice
import com.example.data.ThemeVibe
import com.example.ui.CampusMateUiState
import com.example.ui.components.logoIconVector
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoLabelMediumStyle
import com.example.ui.theme.MonoMediumStyle
import com.example.ui.theme.parseHexColor
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

private val BgColorSwatches = listOf("#F8FAFC", "#FDF7FA", "#F3FAF6", "#EFF3F8", "#FFFBEB")
private val CardColorSwatches = listOf("#FFFFFF", "#F8FAFC", "#F3F3FE", "#FFFDF7", "#F0FDF4")
private val AccentColorSwatches = listOf("#2563EB", "#9D4EDD", "#0D9488", "#1E3A8A", "#B45309")

@Composable
fun AppSettingsScreen(
    uiState: CampusMateUiState,
    onSetDarkMode: (Boolean) -> Unit,
    onSetThemeVibe: (ThemeVibe) -> Unit,
    onSetCustomColors: (String, String, String) -> Unit,
    onResetThemeColors: () -> Unit,
    onSetBrandAccent: (BrandAccent) -> Unit,
    onSetLogoIcon: (LogoIconChoice) -> Unit,
    onSetAppLockEnabled: (Boolean) -> Unit,
    onSaveAppPin: (String) -> Boolean,
    onRemoveAppLock: () -> Unit,
    onTestLockScreen: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val theme = uiState.themeSettings
    val appLock = uiState.appLockSettings
    val clipboard = LocalClipboardManager.current

    var pinDraft by rememberSaveable { mutableStateOf("") }
    var pinFeedback by remember { mutableStateOf<String?>(null) }

    var activeSwatchPicker by remember { mutableStateOf<String?>(null) }
    var selectedDataset by rememberSaveable { mutableStateOf("students") }
    var selectedFormat by rememberSaveable { mutableStateOf("csv") }
    var datasetDropdownOpen by remember { mutableStateOf(false) }
    var formatDropdownOpen by remember { mutableStateOf(false) }
    var copiedBanner by remember { mutableStateOf(false) }

    LaunchedEffect(copiedBanner) {
        if (copiedBanner) {
            delay(2000)
            copiedBanner = false
        }
    }

    val pinStatusText = pinFeedback ?: when {
        appLock.pin.isNotBlank() -> "Active PIN: ${"*".repeat(appLock.pin.length)}"
        else -> "App Lock removed (no PIN active)"
    }

    val exportPreviewText = remember(uiState.adminState.students, uiState.vaultItems, uiState.tasks, selectedDataset, selectedFormat) {
        buildExportOutput(uiState, selectedDataset, selectedFormat)
    }

    fun submitPin() {
        val ok = onSaveAppPin(pinDraft.trim())
        if (ok) {
            pinDraft = ""
            pinFeedback = "Custom 4-digit PIN saved!"
        } else {
            pinFeedback = "Please enter exactly 4 digits."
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
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "App Settings",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.onSurface
                )
                Text(
                    text = "Customize theme, logo color, PIN lock, and Excel export.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            // 1. Appearance & Theme
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Appearance & Theme",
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
                        // Light / Dark Mode
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "App Theme Mode",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Switch between Light and Dark study mode",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = ext.primary95
                            ) {
                                Text(
                                    text = if (theme.isDarkMode) "Dark" else "Light",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemeModeButton(
                                label = "Light Mode",
                                icon = Icons.Filled.LightMode,
                                selected = !theme.isDarkMode,
                                tag = "theme_light_button",
                                modifier = Modifier.weight(1f),
                                onClick = { onSetDarkMode(false) }
                            )
                            ThemeModeButton(
                                label = "Dark Mode",
                                icon = Icons.Filled.DarkMode,
                                selected = theme.isDarkMode,
                                tag = "theme_dark_button",
                                modifier = Modifier.weight(1f),
                                onClick = { onSetDarkMode(true) }
                            )
                        }

                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                        // Full-App Theme Vibe
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Full-App Theme Vibe",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = theme.vibe.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VibeButton(
                                    label = "Default",
                                    icon = Icons.Filled.RestartAlt,
                                    selected = theme.vibe == ThemeVibe.Default,
                                    tag = "vibe_default",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSetThemeVibe(ThemeVibe.Default) }
                                )
                                VibeButton(
                                    label = "Aesthetic",
                                    icon = Icons.Filled.Palette,
                                    selected = theme.vibe == ThemeVibe.Aesthetic,
                                    tag = "vibe_aesthetic",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSetThemeVibe(ThemeVibe.Aesthetic) }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VibeButton(
                                    label = "Casual",
                                    icon = Icons.Filled.Coffee,
                                    selected = theme.vibe == ThemeVibe.Casual,
                                    tag = "vibe_casual",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSetThemeVibe(ThemeVibe.Casual) }
                                )
                                VibeButton(
                                    label = "Professional",
                                    icon = Icons.Filled.Work,
                                    selected = theme.vibe == ThemeVibe.Professional,
                                    tag = "vibe_professional",
                                    modifier = Modifier.weight(1f),
                                    onClick = { onSetThemeVibe(ThemeVibe.Professional) }
                                )
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                        // Custom Full-App Colors
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Custom App Colors",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Reset",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable {
                                            activeSwatchPicker = null
                                            onResetThemeColors()
                                        }
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                        .testTag("reset_custom_colors")
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CustomColorTile(
                                    label = "Background",
                                    colorHex = theme.customBgHex,
                                    selected = activeSwatchPicker == "bg",
                                    tag = "color_tile_bg",
                                    modifier = Modifier.weight(1f),
                                    onClick = { activeSwatchPicker = if (activeSwatchPicker == "bg") null else "bg" }
                                )
                                CustomColorTile(
                                    label = "Card",
                                    colorHex = theme.customSurfaceHex,
                                    selected = activeSwatchPicker == "card",
                                    tag = "color_tile_card",
                                    modifier = Modifier.weight(1f),
                                    onClick = { activeSwatchPicker = if (activeSwatchPicker == "card") null else "card" }
                                )
                                CustomColorTile(
                                    label = "Accent/Logo",
                                    colorHex = theme.customAccentHex,
                                    selected = activeSwatchPicker == "accent",
                                    tag = "color_tile_accent",
                                    modifier = Modifier.weight(1f),
                                    onClick = { activeSwatchPicker = if (activeSwatchPicker == "accent") null else "accent" }
                                )
                            }

                            if (activeSwatchPicker != null) {
                                val swatches = when (activeSwatchPicker) {
                                    "bg" -> BgColorSwatches
                                    "card" -> CardColorSwatches
                                    else -> AccentColorSwatches
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.surfaceContainerLow)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    swatches.forEach { hex ->
                                        val swatchColor = parseHexColor(hex, colors.primary)
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(swatchColor)
                                                .border(1.5.dp, colors.outlineVariant, CircleShape)
                                                .clickable {
                                                    when (activeSwatchPicker) {
                                                        "bg" -> onSetCustomColors(hex, theme.customSurfaceHex, theme.customAccentHex)
                                                        "card" -> onSetCustomColors(theme.customBgHex, hex, theme.customAccentHex)
                                                        "accent" -> onSetCustomColors(theme.customBgHex, theme.customSurfaceHex, hex)
                                                    }
                                                }
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                        // Accent & Logo Color
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Accent & Logo Color",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = theme.accent.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                AccentSwatchButton("Blue", colors.primary, colors.onPrimary, theme.accent == BrandAccent.Primary, "accent_blue", Modifier.weight(1f)) {
                                    onSetBrandAccent(BrandAccent.Primary)
                                }
                                AccentSwatchButton("Violet", colors.secondary, colors.onSecondary, theme.accent == BrandAccent.Secondary, "accent_violet", Modifier.weight(1f)) {
                                    onSetBrandAccent(BrandAccent.Secondary)
                                }
                                AccentSwatchButton("Emerald", ext.success, ext.onSuccess, theme.accent == BrandAccent.Success, "accent_emerald", Modifier.weight(1f)) {
                                    onSetBrandAccent(BrandAccent.Success)
                                }
                                AccentSwatchButton("Amber", ext.warning, ext.onWarning, theme.accent == BrandAccent.Warning, "accent_amber", Modifier.weight(1f)) {
                                    onSetBrandAccent(BrandAccent.Warning)
                                }
                            }
                        }

                        HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)

                        // App Logo Icon Picker
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "App Logo Icon",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                LogoIconChoice.entries.forEach { choice ->
                                    val selected = theme.logoIcon == choice
                                    Surface(
                                        onClick = { onSetLogoIcon(choice) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) ext.primary95 else colors.surfaceContainerLow,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) colors.primary else colors.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("logo_icon_${choice.id}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = logoIconVector(choice),
                                                contentDescription = choice.label,
                                                tint = if (selected) colors.primary else colors.onSurface,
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

            // 2. App Lock & Privacy
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "App Lock & Privacy",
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
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    pinFeedback = null
                                    onSetAppLockEnabled(!appLock.enabled)
                                },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Enable 4-Digit App Lock",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Require your PIN when opening CampusMate AI",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Checkbox(
                                checked = appLock.enabled,
                                onCheckedChange = { checked ->
                                    pinFeedback = null
                                    onSetAppLockEnabled(checked)
                                },
                                colors = CheckboxDefaults.colors(checkedColor = colors.primary),
                                modifier = Modifier.testTag("applock_checkbox")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = pinDraft,
                                onValueChange = { next ->
                                    if (next.length <= 4 && next.all { it.isDigit() }) {
                                        pinDraft = next
                                    }
                                },
                                placeholder = {
                                    Text(
                                        text = "Set 4-digit PIN (e.g. 2026)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                },
                                textStyle = MonoMediumStyle.copy(color = colors.onSurface),
                                singleLine = true,
                                visualTransformation = PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.NumberPassword,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(onDone = { submitPin() }),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = colors.surfaceContainerLow,
                                    unfocusedContainerColor = colors.surfaceContainerLow,
                                    focusedBorderColor = colors.primary,
                                    unfocusedBorderColor = colors.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("applock_pin_input")
                            )

                            Button(
                                onClick = { submitPin() },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = colors.primary,
                                    contentColor = colors.onPrimary
                                ),
                                modifier = Modifier
                                    .height(52.dp)
                                    .testTag("save_pin_button")
                            ) {
                                Text("Save PIN", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = pinStatusText,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurfaceVariant
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    onClick = {
                                        if (appLock.pin.length != 4) {
                                            pinFeedback = "Set a 4-digit PIN first to test lock screen."
                                        } else {
                                            onTestLockScreen()
                                        }
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = ext.secondary95,
                                    modifier = Modifier.testTag("test_lock_button")
                                ) {
                                    Text(
                                        text = "Test Lock Screen",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.secondary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }

                                Surface(
                                    onClick = {
                                        pinDraft = ""
                                        pinFeedback = "App Lock removed (no PIN active)"
                                        onRemoveAppLock()
                                    },
                                    shape = RoundedCornerShape(999.dp),
                                    color = colors.error,
                                    modifier = Modifier.testTag("remove_lock_button")
                                ) {
                                    Text(
                                        text = "Remove App Lock",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onError,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Export Data (Excel / CSV / JSON)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Export Data (Excel / CSV)",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = ext.successContainer
                    ) {
                        Text(
                            text = "Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.onSuccessContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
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
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Dataset Picker
                            Box(modifier = Modifier.weight(1f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Dataset",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                    Surface(
                                        onClick = { datasetDropdownOpen = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.surfaceContainerLow,
                                        border = BorderStroke(1.dp, colors.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("export_dataset_picker")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = datasetLabel(selectedDataset),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = Icons.Filled.ArrowDropDown,
                                                contentDescription = "Choose dataset",
                                                tint = colors.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                DropdownMenu(
                                    expanded = datasetDropdownOpen,
                                    onDismissRequest = { datasetDropdownOpen = false }
                                ) {
                                    listOf(
                                        "students" to "Student Accounts & Pro",
                                        "study" to "Study Notes & Progress",
                                        "tasks" to "Tasks & Exam Dates"
                                    ).forEach { (key, title) ->
                                        DropdownMenuItem(
                                            text = { Text(title, style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedDataset = key
                                                datasetDropdownOpen = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Format Picker
                            Box(modifier = Modifier.weight(1f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Format",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                    Surface(
                                        onClick = { formatDropdownOpen = true },
                                        shape = RoundedCornerShape(12.dp),
                                        color = colors.surfaceContainerLow,
                                        border = BorderStroke(1.dp, colors.outlineVariant),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("export_format_picker")
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(horizontal = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = formatLabel(selectedFormat),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Icon(
                                                imageVector = Icons.Filled.ArrowDropDown,
                                                contentDescription = "Choose export format",
                                                tint = colors.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                DropdownMenu(
                                    expanded = formatDropdownOpen,
                                    onDismissRequest = { formatDropdownOpen = false }
                                ) {
                                    listOf(
                                        "csv" to "Excel (CSV)",
                                        "tsv" to "Excel Paste (TSV)",
                                        "json" to "JSON"
                                    ).forEach { (key, title) ->
                                        DropdownMenuItem(
                                            text = { Text(title, style = MaterialTheme.typography.bodySmall) },
                                            onClick = {
                                                selectedFormat = key
                                                formatDropdownOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Live Mono Export Preview
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.surfaceContainerLow)
                                .border(1.dp, colors.outlineVariant, RoundedCornerShape(12.dp))
                                .horizontalScroll(rememberScrollState())
                                .padding(12.dp)
                        ) {
                            Text(
                                text = exportPreviewText,
                                style = MonoLabelMediumStyle,
                                color = colors.onSurface
                            )
                        }

                        Button(
                            onClick = {
                                clipboard.setText(AnnotatedString(exportPreviewText))
                                copiedBanner = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.secondary,
                                contentColor = colors.onSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("copy_export_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.size(8.dp))
                            Text(
                                text = if (copiedBanner) "Copied! Paste in Excel" else "Copy Data for Excel",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ThemeModeButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primary else colors.surfaceContainerLow,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
            .height(48.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.onPrimary else colors.onSurface,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.onPrimary else colors.onSurface
            )
        }
    }
}

@Composable
private fun VibeButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) ext.primary95 else colors.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant
        ),
        modifier = modifier
            .height(44.dp)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.primary else colors.onSurface,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) colors.primary else colors.onSurface
            )
        }
    }
}

@Composable
private fun CustomColorTile(
    label: String,
    colorHex: String,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val previewColor = parseHexColor(colorHex, colors.primary)
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant
        ),
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(previewColor)
                    .border(1.dp, colors.outlineVariant, RoundedCornerShape(8.dp))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AccentSwatchButton(
    label: String,
    bg: Color,
    fg: Color,
    selected: Boolean,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = if (selected) BorderStroke(2.dp, colors.onSurface) else null,
        modifier = modifier
            .height(44.dp)
            .testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = fg)
        }
    }
}

private fun datasetLabel(key: String): String = when (key) {
    "students" -> "Student Accounts & Pro"
    "study" -> "Study Notes & Progress"
    else -> "Tasks & Exam Dates"
}

private fun formatLabel(key: String): String = when (key) {
    "csv" -> "Excel (CSV)"
    "tsv" -> "Excel Paste (TSV)"
    else -> "JSON"
}

private fun buildExportOutput(uiState: CampusMateUiState, dataset: String, format: String): String {
    val rows: List<List<String>> = when (dataset) {
        "students" -> {
            val header = listOf("User ID", "Name", "Email", "Plan")
            val body = uiState.adminState.students.map { st ->
                val planLabel = when {
                    st.pro -> "All Pro"
                    st.allowedFeatures.isNotEmpty() -> {
                        val labels = st.allowedFeatures.mapNotNull { key ->
                            DefaultSeedData.proFeatures.firstOrNull { it.first == key }?.second
                        }
                        "Free (${labels.joinToString("/")})"
                    }
                    else -> "Free"
                }
                listOf(st.id, st.name, st.email, planLabel)
            }
            listOf(header) + body
        }
        "study" -> {
            val header = listOf("Subject", "Type", "Title", "Meta")
            val body = uiState.vaultItems.take(5).map { item ->
                listOf(item.subject, item.type, item.title, item.meta)
            }
            listOf(header) + body
        }
        else -> {
            val header = listOf("Task", "Due Date", "Status", "Reminder")
            val body = uiState.tasks.map { t ->
                listOf(t.title, t.due, if (t.done) "Done" else "Pending", if (t.reminder) "On" else "Off")
            }
            listOf(header) + body
        }
    }

    return when (format) {
        "csv" -> rows.joinToString("\n") { row ->
            row.joinToString(",") { cell -> "\"${cell.replace("\"", "\"\"")}\"" }
        }
        "tsv" -> rows.joinToString("\n") { row -> row.joinToString("\t") }
        else -> {
            val headers = rows.firstOrNull().orEmpty()
            val arr = JSONArray()
            rows.drop(1).forEach { r ->
                val obj = JSONObject()
                headers.forEachIndexed { idx, h -> obj.put(h, r.getOrElse(idx) { "" }) }
                arr.put(obj)
            }
            arr.toString(2)
        }
    }
}
