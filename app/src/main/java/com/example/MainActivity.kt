package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.data.AppRoute
import com.example.ui.CampusMateViewModel
import com.example.ui.components.AppLockOverlay
import com.example.ui.components.CampusMateBottomNav
import com.example.ui.components.CampusMateDrawerContent
import com.example.ui.components.CampusMateTopHeader
import com.example.ui.screens.AiChatScreen
import com.example.ui.screens.AppSettingsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.OwnerAdminConsoleScreen
import com.example.ui.screens.OwnerSignInScreen
import com.example.ui.screens.PlansProScreen
import com.example.ui.screens.StudentAuthScreen
import com.example.ui.screens.StudyHubScreen
import com.example.ui.screens.StudyPlannerScreen
import com.example.ui.screens.SubjectVaultScreen
import com.example.ui.screens.UploadBreakdownScreen
import com.example.ui.theme.CampusMateTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run synchronously before ViewModel creation or any Firebase.ai calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            CampusMateRootApp()
        }
    }
}

@Composable
private fun CampusMateRootApp(
    viewModel: CampusMateViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoute.Home.route

    var showHomePlanModal by remember { mutableStateOf(false) }
    var isLockPreviewMode by remember { mutableStateOf(false) }

    val showShellChrome = currentRoute !in setOf(
        AppRoute.StudentAuth.route,
        AppRoute.OwnerSignIn.route,
        AppRoute.OwnerConsole.route
    )

    fun navigateTo(route: AppRoute) {
        if (currentRoute == route.route) return
        navController.navigate(route.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CampusMateTheme(themeSettings = uiState.themeSettings) {
        Box(modifier = Modifier.fillMaxSize()) {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = showShellChrome,
                drawerContent = {
                    CampusMateDrawerContent(
                        currentRoute = currentRoute,
                        uiState = uiState,
                        onNavigate = { target ->
                            scope.launch { drawerState.close() }
                            navigateTo(target)
                        },
                        onClose = { scope.launch { drawerState.close() } }
                    )
                }
            ) {
                Scaffold(
                    topBar = {
                        if (showShellChrome) {
                            val isSettings = currentRoute == AppRoute.Settings.route
                            CampusMateTopHeader(
                                uiState = uiState,
                                subtitleOverride = if (isSettings) "Settings & Export" else null,
                                rightPillTextOverride = if (isSettings) "User & Admin" else null,
                                showAvatar = !isSettings,
                                onMenuClick = { scope.launch { drawerState.open() } },
                                onPlanPillClick = {
                                    when (currentRoute) {
                                        AppRoute.Home.route -> showHomePlanModal = true
                                        AppRoute.Settings.route -> navigateTo(AppRoute.StudentAuth)
                                        else -> navigateTo(AppRoute.Plans)
                                    }
                                },
                                onAvatarClick = { navigateTo(AppRoute.StudentAuth) }
                            )
                        }
                    },
                    bottomBar = {
                        if (showShellChrome) {
                            CampusMateBottomNav(
                                currentRoute = currentRoute,
                                onSelectRoute = { navigateTo(it) }
                            )
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = AppRoute.Home.route,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(AppRoute.Home.route) {
                            HomeDashboardScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                showPlanModal = showHomePlanModal,
                                onDismissPlanModal = { showHomePlanModal = false },
                                onNavigate = { navigateTo(it) },
                                onOpenSubject = { subjectName ->
                                    viewModel.selectChatSubject(subjectName)
                                    navigateTo(AppRoute.Vault)
                                }
                            )
                        }

                        composable(AppRoute.Upload.route) {
                            UploadBreakdownScreen(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                        }

                        composable(AppRoute.AiChat.route) {
                            AiChatScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onNavigate = { navigateTo(it) }
                            )
                        }

                        composable(AppRoute.Vault.route) {
                            SubjectVaultScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onNavigate = { navigateTo(it) }
                            )
                        }

                        composable(AppRoute.StudyHub.route) {
                            StudyHubScreen(
                                uiState = uiState,
                                viewModel = viewModel,
                                onNavigate = { navigateTo(it) },
                                onReviseTopic = { subject, topic ->
                                    viewModel.selectChatSubject(subject)
                                    viewModel.sendChatMessage("Give me a beginner-friendly 2-minute revision and worked example for $topic in $subject.")
                                    navigateTo(AppRoute.AiChat)
                                }
                            )
                        }

                        composable(AppRoute.Planner.route) {
                            StudyPlannerScreen(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                        }

                        composable(AppRoute.Plans.route) {
                            PlansProScreen(
                                uiState = uiState,
                                onSelectFreePlan = { viewModel.selectFreePlan() },
                                onRequestProFromOwner = { name, note ->
                                    viewModel.requestProFromOwner(name, note)
                                },
                                onRedeemOwnerCode = { viewModel.redeemOwnerCode(it) }
                            )
                        }

                        composable(AppRoute.Settings.route) {
                            AppSettingsScreen(
                                uiState = uiState,
                                onSetDarkMode = { viewModel.setDarkMode(it) },
                                onSetThemeVibe = { viewModel.setThemeVibe(it) },
                                onSetCustomColors = { bg, surf, acc ->
                                    viewModel.setCustomColors(bg, surf, acc)
                                },
                                onResetThemeColors = { viewModel.resetThemeColors() },
                                onSetBrandAccent = { viewModel.setBrandAccent(it) },
                                onSetLogoIcon = { viewModel.setLogoIcon(it) },
                                onSetAppLockEnabled = { viewModel.setAppLockEnabled(it) },
                                onSaveAppPin = { viewModel.saveAppPin(it) },
                                onRemoveAppLock = { viewModel.removeAppLock() },
                                onTestLockScreen = {
                                    isLockPreviewMode = true
                                    viewModel.setLockOverlayVisible(true)
                                }
                            )
                        }

                        composable(AppRoute.StudentAuth.route) {
                            StudentAuthScreen(
                                uiState = uiState,
                                onContinueToDashboard = { navigateTo(AppRoute.Home) },
                                onSignIn = { viewModel.signInStudent(it) },
                                onSignUp = { name, branch, email ->
                                    viewModel.signUpStudent(name, branch, email)
                                },
                                onSignOut = { viewModel.signOutStudent() }
                            )
                        }

                        composable(AppRoute.OwnerSignIn.route) {
                            OwnerSignInScreen(
                                uiState = uiState,
                                onSignInOwner = { viewModel.signInOwner(it) },
                                onSignOutOwner = { viewModel.signOutOwner() },
                                onOpenOwnerConsole = { navigateTo(AppRoute.OwnerConsole) },
                                onNavigateStudentSignIn = { navigateTo(AppRoute.StudentAuth) }
                            )
                        }

                        composable(AppRoute.OwnerConsole.route) {
                            OwnerAdminConsoleScreen(
                                uiState = uiState,
                                onReturnToStudentApp = { navigateTo(AppRoute.Home) },
                                onGenerateRandomCode = { viewModel.generateRandomOwnerCode() },
                                onAddCustomCode = { viewModel.addCustomOwnerCode(it) },
                                onToggleCodeActive = { viewModel.toggleOwnerCodeActive(it) },
                                onApproveProRequest = { viewModel.approveProRequest(it) },
                                onDeclineProRequest = { viewModel.declineProRequest(it) },
                                onToggleStudentPro = { viewModel.toggleStudentPro(it) },
                                onToggleStudentFeature = { id, key ->
                                    viewModel.toggleStudentFeature(id, key)
                                },
                                onResetStudentPassword = { viewModel.resetStudentPassword(it) },
                                onAdjustFreeLimit = { viewModel.adjustFreeUploadLimit(it) },
                                onSetOcrEnabled = { viewModel.setOcrEnabled(it) },
                                onSetBeginnerMode = { viewModel.setBeginnerMode(it) }
                            )
                        }
                    }
                }
            }

            if (uiState.isAppLockedOverlayVisible) {
                AppLockOverlay(
                    expectedPin = uiState.appLockSettings.pin.ifBlank { "1234" },
                    allowCancel = isLockPreviewMode,
                    onUnlockSuccess = {
                        isLockPreviewMode = false
                        viewModel.setLockOverlayVisible(false)
                    },
                    onCancel = {
                        isLockPreviewMode = false
                        viewModel.setLockOverlayVisible(false)
                    }
                )
            }
        }
    }
}
