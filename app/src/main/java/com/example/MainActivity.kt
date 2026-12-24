package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.domain.PrayerType
import com.example.domain.ThemeMode
import com.example.ui.screens.AppGuardScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MonthlyActivationSheet
import com.example.ui.screens.MonthlyCalendarScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MiqatTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SyncUiState

private const val ROUTE_HOME = "home"
private const val ROUTE_CALENDAR = "calendar"
private const val ROUTE_GUARD = "guard"
private const val ROUTE_SETTINGS = "settings"

private data class NavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val NAV_TABS = listOf(
    NavTab(ROUTE_HOME, "الرئيسية", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTab(ROUTE_CALENDAR, "المواقيت", Icons.Rounded.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
    NavTab(ROUTE_GUARD, "الحماية", Icons.Rounded.Shield, Icons.Outlined.Shield, "nav_guard"),
    NavTab(ROUTE_SETTINGS, "الإعدادات", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            MiqatTheme(darkTheme = darkTheme) {
                MiqatAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshRuntimeStatus()
    }
}

@Composable
private fun MiqatAppRoot(viewModel: MainViewModel) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val snapshot by viewModel.homeSnapshot.collectAsStateWithLifecycle()
    val activationStatus by viewModel.activationStatus.collectAsStateWithLifecycle()
    val monthSchedule by viewModel.monthSchedule.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val appsLoading by viewModel.appsLoading.collectAsStateWithLifecycle()
    val permissionHealth by viewModel.permissionHealth.collectAsStateWithLifecycle()
    val isOnline by viewModel.isOnline.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showActivationSheet by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    LaunchedEffect(syncState) {
        if (syncState is SyncUiState.Success) {
            showActivationSheet = false
            snackbarHostState.showSnackbar((syncState as SyncUiState.Success).message)
            viewModel.clearSyncState()
        }
    }

    fun openLockOverlay(prayerType: PrayerType, isPreview: Boolean) {
        val intent = Intent(context, LockOverlayActivity::class.java).apply {
            putExtra(LockOverlayActivity.EXTRA_PRAYER_KEY, prayerType.key)
            putExtra(LockOverlayActivity.EXTRA_DATE_KEY, settings.activeLock.dateKey)
            putExtra(LockOverlayActivity.EXTRA_IS_PREVIEW, isPreview)
        }
        context.startActivity(intent)
    }

    val guardedCount = remember(installedApps) { installedApps.count { it.isGuarded } }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        NAV_TABS.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }

                NavHost(
                    navController = navController,
                    startDestination = ROUTE_HOME,
                    modifier = Modifier.weight(1f)
                ) {
                    composable(ROUTE_HOME) {
                        HomeScreen(
                            snapshot = snapshot,
                            activationStatus = activationStatus,
                            settings = settings,
                            permissionHealth = permissionHealth,
                            guardedAppsCount = guardedCount,
                            onOpenActivationSheet = {
                                viewModel.refreshRuntimeStatus()
                                showActivationSheet = true
                            },
                            onOpenGuardTab = {
                                navController.navigate(ROUTE_GUARD) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onLaunchLockScreen = {
                                openLockOverlay(settings.activeLock.prayerType, settings.activeLock.isManualPreview)
                            },
                            onPreviewQuizLock = {
                                viewModel.triggerPreviewLock { prayerType ->
                                    openLockOverlay(prayerType, true)
                                }
                            }
                        )
                    }

                    composable(ROUTE_CALENDAR) {
                        MonthlyCalendarScreen(
                            days = monthSchedule,
                            activationStatus = activationStatus,
                            onOpenActivationSheet = {
                                viewModel.refreshRuntimeStatus()
                                showActivationSheet = true
                            }
                        )
                    }

                    composable(ROUTE_GUARD) {
                        AppGuardScreen(
                            settings = settings,
                            permissionHealth = permissionHealth,
                            installedApps = installedApps,
                            appsLoading = appsLoading,
                            onToggleGuard = { viewModel.setGuardEnabled(it) },
                            onToggleStrictMode = { viewModel.setStrictMode(it) },
                            onGracePeriodChange = { viewModel.setGracePeriodMinutes(it) },
                            onQuestionsCountChange = { viewModel.setQuestionsPerPrayer(it) },
                            onToggleApp = { app, guarded -> viewModel.toggleAppGuarded(app, guarded) },
                            onSetAllApps = { viewModel.setAllAppsGuarded(it) },
                            onRefreshPermissions = { viewModel.refreshRuntimeStatus() },
                            onPreviewLock = {
                                viewModel.triggerPreviewLock { prayerType ->
                                    openLockOverlay(prayerType, true)
                                }
                            }
                        )
                    }

                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            settings = settings,
                            activationStatus = activationStatus,
                            onOpenActivationSheet = {
                                viewModel.refreshRuntimeStatus()
                                showActivationSheet = true
                            },
                            onThemeModeChange = { viewModel.setThemeMode(it) },
                            onPreviewQuizLock = {
                                viewModel.triggerPreviewLock { prayerType ->
                                    openLockOverlay(prayerType, true)
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showActivationSheet) {
        MonthlyActivationSheet(
            initialCityQuery = settings.cityQuery,
            initialCountryQuery = settings.countryQuery,
            initialCityArabic = settings.cityArabicLabel,
            initialMethod = settings.calculationMethod,
            isOnline = isOnline,
            syncState = syncState,
            onDismiss = { showActivationSheet = false },
            onSyncByCity = { city, country, label, method ->
                viewModel.syncMonthlyByCity(city, country, label, method)
            },
            onSyncByCoordinates = { lat, lon, label, method ->
                viewModel.syncMonthlyByCoordinates(lat, lon, label, method)
            },
            onClearSyncState = { viewModel.clearSyncState() }
        )
    }
}
