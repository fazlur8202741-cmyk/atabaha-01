package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.components.PinLockScreen
import com.example.ui.components.RecordDetailDialog
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ImportScreen
import com.example.ui.screens.PrivacySettingsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.AtabahaVoterTheme
import com.example.ui.theme.NavyPrimary

object AppRoutes {
    const val DASHBOARD = "dashboard"
    const val SEARCH = "search"
    const val IMPORT = "import"
    const val BOOKMARKS = "bookmarks"
    const val HISTORY = "history"
    const val PRIVACY = "privacy"
}

private data class NavDestinationItem(
    val route: String,
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomNavItems = listOf(
    NavDestinationItem(AppRoutes.DASHBOARD, "ড্যাশবোর্ড", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    NavDestinationItem(AppRoutes.SEARCH, "অনুসন্ধান", Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
    NavDestinationItem(AppRoutes.IMPORT, "আমদানি", Icons.Filled.FileUpload, Icons.Outlined.FileUpload, "nav_import"),
    NavDestinationItem(AppRoutes.BOOKMARKS, "সংরক্ষিত", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "nav_bookmarks"),
    NavDestinationItem(AppRoutes.HISTORY, "ইতিহাস", Icons.Filled.History, Icons.Outlined.History, "nav_history")
)

private val railNavItems = bottomNavItems + NavDestinationItem(
    AppRoutes.PRIVACY, "গোপনীয়তা", Icons.Filled.Shield, Icons.Outlined.Shield, "nav_privacy"
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AtabahaVoterTheme {
                AtabahaVoterApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AtabahaVoterApp(
    viewModel: MainViewModel = viewModel()
) {
    val isLocked by viewModel.isAppLocked.collectAsStateWithLifecycle()
    if (isLocked) {
        PinLockScreen(onVerifyPin = viewModel::unlockAppWithPin)
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: AppRoutes.DASHBOARD

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val searchCriteria by viewModel.searchCriteria.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()
    val distinctVillages by viewModel.distinctVillages.collectAsStateWithLifecycle()
    val distinctWards by viewModel.distinctWards.collectAsStateWithLifecycle()
    val securitySettings by viewModel.securitySettings.collectAsStateWithLifecycle()
    val hasAuthorizedSensitiveSession by viewModel.hasAuthorizedSensitiveSession.collectAsStateWithLifecycle()
    val importState by viewModel.importState.collectAsStateWithLifecycle()
    val importLogs by viewModel.importLogs.collectAsStateWithLifecycle()
    val filteredBookmarks by viewModel.filteredBookmarks.collectAsStateWithLifecycle()
    val bookmarkQuery by viewModel.bookmarkQuery.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var selectedVoterId by remember { mutableStateOf<Long?>(null) }
    val selectedVoterFlow = remember(selectedVoterId) {
        selectedVoterId?.let { viewModel.observeVoterById(it) }
    }
    val selectedVoter = selectedVoterFlow?.collectAsStateWithLifecycle(initialValue = null)?.value

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    fun navigateToRoute(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val screenTitle = when (currentRoute) {
        AppRoutes.DASHBOARD -> "আতাবহ ২নং ওয়ার্ড"
        AppRoutes.SEARCH -> "ভোটার অনুসন্ধান"
        AppRoutes.IMPORT -> "ডেটা আমদানি"
        AppRoutes.BOOKMARKS -> "সংরক্ষিত বুকমার্ক"
        AppRoutes.HISTORY -> "অনুসন্ধান ইতিহাস"
        AppRoutes.PRIVACY -> "গোপনীয়তা ও সেটিংস"
        else -> "আতাবহ ২নং ওয়ার্ড"
    }

    if (selectedVoter != null) {
        RecordDetailDialog(
            voter = selectedVoter,
            settings = securitySettings,
            hasAuthorizedSensitiveSession = hasAuthorizedSensitiveSession,
            onAuthorizeWithPin = viewModel::authorizeSensitiveViewWithPin,
            onAuthorizeDirect = viewModel::authorizeSensitiveViewWithoutPin,
            onRevokeAuthorization = viewModel::revokeSensitiveViewSession,
            onToggleBookmark = { viewModel.toggleBookmark(selectedVoter) },
            onDismiss = { selectedVoterId = null }
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavigationRail) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    railNavItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateToRoute(item.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.labelBn
                                )
                            },
                            label = { Text(item.labelBn, maxLines = 1) },
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    TopAppBar(
                        title = {
                            Text(
                                text = screenTitle,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        navigationIcon = {
                            if (currentRoute == AppRoutes.PRIVACY) {
                                IconButton(
                                    onClick = { navController.popBackStack() },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "পিছনে যান"
                                    )
                                }
                            }
                        },
                        actions = {
                            if (!useNavigationRail) {
                                IconButton(
                                    onClick = { navigateToRoute(AppRoutes.PRIVACY) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("topbar_privacy_button")
                                ) {
                                    Icon(
                                        imageVector = if (currentRoute == AppRoutes.PRIVACY) Icons.Filled.Shield else Icons.Outlined.Shield,
                                        contentDescription = "গোপনীয়তা ও সেটিংস"
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = NavyPrimary,
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White,
                            actionIconContentColor = Color.White
                        )
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                        ) {
                            bottomNavItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToRoute(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = item.labelBn
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = item.labelBn,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = AppRoutes.DASHBOARD,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    composable(AppRoutes.DASHBOARD) {
                        DashboardScreen(
                            state = dashboardState,
                            onNavigateToSearch = { navigateToRoute(AppRoutes.SEARCH) },
                            onNavigateToImport = { navigateToRoute(AppRoutes.IMPORT) },
                            onNavigateToPrivacy = { navigateToRoute(AppRoutes.PRIVACY) },
                            onLoadSampleData = viewModel::loadSyntheticSampleData,
                            onRemoveSampleData = viewModel::removeSyntheticSampleData
                        )
                    }

                    composable(AppRoutes.SEARCH) {
                        SearchScreen(
                            criteria = searchCriteria,
                            results = searchResults,
                            totalRecordsInDb = dashboardState.totalRecords,
                            distinctVillages = distinctVillages,
                            distinctWards = distinctWards,
                            sortOrder = sortOrder,
                            securitySettings = securitySettings,
                            onUpdateCriteria = viewModel::updateSearchCriteria,
                            onResetCriteria = viewModel::resetSearchCriteria,
                            onCommitSearchToHistory = viewModel::commitSearchToHistory,
                            onSetSortOrder = viewModel::setSortOrder,
                            onSelectVoter = { selectedVoterId = it.id },
                            onToggleBookmark = viewModel::toggleBookmark,
                            onNavigateToImport = { navigateToRoute(AppRoutes.IMPORT) }
                        )
                    }

                    composable(AppRoutes.IMPORT) {
                        ImportScreen(
                            importState = importState,
                            importLogs = importLogs,
                            onStartImportUri = viewModel::startImportFromUri,
                            onUpdateMapping = viewModel::updateColumnMapping,
                            onUpdateDuplicatePolicy = viewModel::updateDuplicatePolicy,
                            onUpdateSourceLabel = viewModel::updateSourceLabel,
                            onConfirmSave = viewModel::confirmAndSaveImport,
                            onResetImport = viewModel::resetImportState,
                            onLoadSampleData = viewModel::loadSyntheticSampleData,
                            onNavigateToSearch = { navigateToRoute(AppRoutes.SEARCH) }
                        )
                    }

                    composable(AppRoutes.BOOKMARKS) {
                        BookmarksScreen(
                            bookmarks = filteredBookmarks,
                            query = bookmarkQuery,
                            securitySettings = securitySettings,
                            onQueryChange = viewModel::updateBookmarkQuery,
                            onSelectVoter = { selectedVoterId = it.id },
                            onToggleBookmark = viewModel::toggleBookmark
                        )
                    }

                    composable(AppRoutes.HISTORY) {
                        HistoryScreen(
                            historyItems = searchHistory,
                            onSelectHistoryItem = { item ->
                                viewModel.applyHistoryItem(item)
                                navigateToRoute(AppRoutes.SEARCH)
                            },
                            onDeleteHistoryItem = viewModel::deleteHistoryItem,
                            onClearAllHistory = viewModel::clearSearchHistory
                        )
                    }

                    composable(AppRoutes.PRIVACY) {
                        PrivacySettingsScreen(
                            settings = securitySettings,
                            totalRecords = dashboardState.totalRecords,
                            syntheticCount = dashboardState.syntheticCount,
                            onEnablePin = viewModel::enableAppLockWithPin,
                            onDisablePin = viewModel::disableAppLock,
                            onSetRestrictSensitive = viewModel::setRestrictSensitiveFields,
                            onSetAllowDob = viewModel::setAllowDobDisplay,
                            onSetAllowVoterNumber = viewModel::setAllowVoterNumberDisplay,
                            onExportBackup = viewModel::exportBackup,
                            onRemoveSyntheticSamples = viewModel::removeSyntheticSampleData,
                            onDeleteAllVoters = viewModel::deleteAllVoterData,
                            onClearHistory = viewModel::clearSearchHistory,
                            onWipeEverything = viewModel::wipeEverythingSecurely
                        )
                    }
                }
            }
        }
    }
}
