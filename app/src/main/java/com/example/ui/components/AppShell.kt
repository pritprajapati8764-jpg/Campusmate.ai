package com.example.ui.components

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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderSpecial
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppRoute
import com.example.data.LogoIconChoice
import com.example.ui.CampusMateUiState
import com.example.ui.theme.LocalCampusMateColors
import com.example.ui.theme.MonoHeadlineMediumStyle

fun logoIconVector(choice: LogoIconChoice): ImageVector = when (choice) {
    LogoIconChoice.School -> Icons.Filled.School
    LogoIconChoice.Book -> Icons.Filled.AutoStories
    LogoIconChoice.Terminal -> Icons.Filled.Terminal
    LogoIconChoice.Brain -> Icons.Filled.Psychology
}

@Composable
fun CampusMateTopHeader(
    uiState: CampusMateUiState,
    subtitleOverride: String? = null,
    rightPillTextOverride: String? = null,
    showAvatar: Boolean = true,
    onMenuClick: () -> Unit,
    onPlanPillClick: () -> Unit,
    onAvatarClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Surface(
                        onClick = onMenuClick,
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("open_menu_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = "Open feature menu",
                                tint = colors.onSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ext.brandLogoBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = logoIconVector(uiState.themeSettings.logoIcon),
                            contentDescription = "CampusMate AI logo",
                            tint = ext.onBrandLogoBg,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "CampusMate AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = subtitleOverride ?: uiState.studentSession.branch,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = onPlanPillClick,
                        shape = RoundedCornerShape(999.dp),
                        color = ext.secondary95,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier.testTag("header_plan_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (rightPillTextOverride == null) {
                                Icon(
                                    imageVector = Icons.Filled.WorkspacePremium,
                                    contentDescription = null,
                                    tint = colors.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = rightPillTextOverride ?: uiState.plan,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.secondary,
                                maxLines = 1
                            )
                        }
                    }

                    if (showAvatar) {
                        val initial = uiState.studentSession.name.trim().firstOrNull()?.uppercaseChar()?.toString()
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ext.primary95)
                                .border(1.dp, colors.outlineVariant, CircleShape)
                                .clickable(onClick = onAvatarClick)
                                .testTag("header_avatar"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (initial != null) {
                                Text(
                                    text = initial,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "Student account",
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
        }
    }
}

@Composable
fun CampusMateBottomNav(
    currentRoute: String,
    onSelectRoute: (AppRoute) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current

    Surface(
        color = colors.surfaceContainerLowest,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(thickness = 1.dp, color = colors.outlineVariant)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BottomNavItem(
                    label = "Home",
                    selected = currentRoute == AppRoute.Home.route,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    activeBg = ext.primary95,
                    activeTint = colors.primary,
                    tag = "nav_home",
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectRoute(AppRoute.Home) }
                )
                BottomNavItem(
                    label = "Upload",
                    selected = currentRoute == AppRoute.Upload.route,
                    selectedIcon = Icons.Filled.UploadFile,
                    unselectedIcon = Icons.Outlined.UploadFile,
                    activeBg = ext.primary95,
                    activeTint = colors.primary,
                    tag = "nav_upload",
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectRoute(AppRoute.Upload) }
                )
                BottomNavItem(
                    label = "Ask AI",
                    selected = currentRoute == AppRoute.AiChat.route,
                    selectedIcon = Icons.Filled.ChatBubble,
                    unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                    activeBg = ext.primary95,
                    activeTint = colors.primary,
                    tag = "nav_ask_ai",
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectRoute(AppRoute.AiChat) }
                )
                BottomNavItem(
                    label = "Plans",
                    selected = currentRoute == AppRoute.Plans.route,
                    selectedIcon = Icons.Filled.WorkspacePremium,
                    unselectedIcon = Icons.Outlined.WorkspacePremium,
                    activeBg = ext.primary95,
                    activeTint = colors.primary,
                    tag = "nav_plans",
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectRoute(AppRoute.Plans) }
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    activeBg: Color,
    activeTint: Color,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) activeBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) activeTint else colors.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) activeTint else colors.onSurfaceVariant,
            maxLines = 1
        )
    }
}

@Composable
fun CampusMateDrawerContent(
    currentRoute: String,
    uiState: CampusMateUiState,
    onNavigate: (AppRoute) -> Unit,
    onClose: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current

    ModalDrawerSheet(
        drawerContainerColor = colors.surfaceContainerLowest,
        drawerContentColor = colors.onSurface,
        modifier = Modifier.widthIn(max = 300.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ext.brandLogoBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = logoIconVector(uiState.themeSettings.logoIcon),
                                contentDescription = null,
                                tint = ext.onBrandLogoBg,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "CampusMate AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                    }

                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceContainerLow)
                            .testTag("drawer_close_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close menu",
                            tint = colors.onSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    DrawerNavRow("Home Dashboard", Icons.Filled.Home, currentRoute == AppRoute.Home.route, false, "drawer_home") {
                        onNavigate(AppRoute.Home)
                    }
                    DrawerNavRow("Upload & AI Breakdown", Icons.Filled.UploadFile, currentRoute == AppRoute.Upload.route, false, "drawer_upload") {
                        onNavigate(AppRoute.Upload)
                    }
                    DrawerNavRow("AI Chat Explanation", Icons.Filled.ChatBubble, currentRoute == AppRoute.AiChat.route, true, "drawer_chat") {
                        onNavigate(AppRoute.AiChat)
                    }
                    DrawerNavRow("Subject Vault & PDFs", Icons.Filled.FolderSpecial, currentRoute == AppRoute.Vault.route, false, "drawer_vault") {
                        onNavigate(AppRoute.Vault)
                    }
                    DrawerNavRow("AI Study & Exam Hub", Icons.Filled.AutoAwesome, currentRoute == AppRoute.StudyHub.route, true, "drawer_hub") {
                        onNavigate(AppRoute.StudyHub)
                    }
                    DrawerNavRow("Planner & Focus Mode", Icons.Filled.CalendarMonth, currentRoute == AppRoute.Planner.route, false, "drawer_planner") {
                        onNavigate(AppRoute.Planner)
                    }
                    DrawerNavRow("Plans & Pro Pass", Icons.Filled.WorkspacePremium, currentRoute == AppRoute.Plans.route, true, "drawer_plans") {
                        onNavigate(AppRoute.Plans)
                    }
                    DrawerNavRow("Settings & Export", Icons.Filled.Settings, currentRoute == AppRoute.Settings.route, false, "drawer_settings") {
                        onNavigate(AppRoute.Settings)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                HorizontalDivider(
                    thickness = 1.dp,
                    color = colors.outlineVariant,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                DrawerFooterRow("Student Account", Icons.Filled.Person, "drawer_student_auth") {
                    onNavigate(AppRoute.StudentAuth)
                }
                DrawerFooterRow("Owner Console", Icons.Filled.AdminPanelSettings, "drawer_owner_console") {
                    onNavigate(if (uiState.ownerSession.signedIn) AppRoute.OwnerConsole else AppRoute.OwnerSignIn)
                }
            }
        }
    }
}

@Composable
private fun DrawerNavRow(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    useSecondary: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    val bg = when {
        selected && useSecondary -> ext.secondary95
        selected -> ext.primary95
        else -> Color.Transparent
    }
    val tint = when {
        selected && useSecondary -> colors.secondary
        selected -> colors.primary
        else -> colors.onSurface
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Text(text = title, style = MaterialTheme.typography.labelLarge, color = tint)
    }
}

@Composable
private fun DrawerFooterRow(
    title: String,
    icon: ImageVector,
    tag: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = colors.onSurfaceVariant, modifier = Modifier.size(18.dp))
        Text(text = title, style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
    }
}

@Composable
fun AppLockOverlay(
    expectedPin: String,
    allowCancel: Boolean,
    onUnlockSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val ext = LocalCampusMateColors.current
    var pinInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surface.copy(alpha = 0.96f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surfaceContainerLowest,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier.widthIn(max = 360.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(ext.primary95),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "App locked",
                        tint = colors.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "CampusMate Locked",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onSurface
                    )
                    Text(
                        text = "Enter your 4-digit PIN to unlock",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { next ->
                        if (next.length <= 4 && next.all { it.isDigit() }) {
                            pinInput = next
                            showError = false
                        }
                    },
                    placeholder = {
                        Text(
                            "••••",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    textStyle = MonoHeadlineMediumStyle.copy(
                        textAlign = TextAlign.Center,
                        color = colors.onSurface
                    ),
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier
                        .width(160.dp)
                        .testTag("unlock_pin_input")
                )

                if (showError) {
                    Text(
                        text = "Incorrect PIN. Try again.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.error
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (allowCancel) {
                        OutlinedButton(
                            onClick = onCancel,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("lock_cancel_button")
                        ) {
                            Text("Cancel", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Button(
                        onClick = {
                            if (pinInput == expectedPin) {
                                onUnlockSuccess()
                            } else {
                                showError = true
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("lock_unlock_button")
                    ) {
                        Text("Unlock", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
