package com.roy.ngong

import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import androidx.savedstate.read
import com.roy.ngong.navigation.AppDestinations
import com.roy.ngong.platform.AppSettings
import com.roy.ngong.platform.ThemeMode
import com.roy.ngong.resources.Res
import com.roy.ngong.resources.citam_logo
import com.roy.ngong.ui.SplashScreen
import com.roy.ngong.ui.admin.AdminDashboardScreen
import com.roy.ngong.ui.admin.AdminInventoryScreen
import com.roy.ngong.ui.admin.AdminManageControlsScreen
import com.roy.ngong.ui.admin.AdminReportDetailScreen
import com.roy.ngong.ui.admin.AdminReportsListScreen
import com.roy.ngong.ui.admin.AppDataViewModel
import com.roy.ngong.ui.admin.AuthViewModel
import com.roy.ngong.ui.auth.LoginScreen
import com.roy.ngong.ui.auth.SignUpScreen
import com.roy.ngong.ui.calendar.AddEditEventScreen
import com.roy.ngong.ui.calendar.CalendarScreen
import com.roy.ngong.ui.calendar.CalendarViewModel
import com.roy.ngong.ui.edit.ResourceEditScreen
import com.roy.ngong.ui.home.HomeScreen
import com.roy.ngong.ui.pending.PendingSubmissionsViewModel
import com.roy.ngong.ui.resource.ResourceEntryScreen
import com.roy.ngong.ui.resource.viewmodel.ResourceViewModel
import com.roy.ngong.ui.theme.NGONGTheme
import org.jetbrains.compose.resources.painterResource

/** One tab of the bottom navigation bar. */
private data class BottomTab(val route: String, val selectedOn: String, val label: String, val icon: ImageVector)

/**
 * The whole app, shared by Android (MainActivity) and iOS (MainViewController).
 *
 * @param onGoogleSignInClick starts the platform's Google Sign-In, which then calls
 * AuthViewModel.signInWithGoogle(idToken). Null hides the Google button (iOS for now).
 */
@Composable
fun App(onGoogleSignInClick: (() -> Unit)? = null) {
    // Appearance: follows the phone's setting unless the user picked Light or Dark.
    val themeMode by AppSettings.themeMode.collectAsState()
    val isDarkMode = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val onThemeToggle = { AppSettings.setThemeMode(if (isDarkMode) ThemeMode.LIGHT else ThemeMode.DARK) }
    val snackbarHostState = remember { SnackbarHostState() }

    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel { AuthViewModel() }
    val pendingViewModel: PendingSubmissionsViewModel = viewModel { PendingSubmissionsViewModel() }
    val isAdmin by authViewModel.isAdmin.collectAsState()
    val pendingLogs by pendingViewModel.pendingLogs.collectAsState(initial = emptyList())

    val tabs = buildList {
        add(BottomTab(AppDestinations.HOME_SCREEN_ROUTE, AppDestinations.HOME_SCREEN_ROUTE, "Home", Icons.Default.Home))
        add(BottomTab(AppDestinations.CALENDAR_ROUTE, AppDestinations.CALENDAR_ROUTE, "Calendar", Icons.Default.CalendarMonth))
        add(BottomTab(AppDestinations.RESOURCE_EDIT_ROUTE, AppDestinations.RESOURCE_EDIT_ROUTE, "Entries", Icons.AutoMirrored.Filled.Assignment))
        if (isAdmin) add(BottomTab("admin_flow", AppDestinations.ADMIN_DASHBOARD_ROUTE, "Admin", Icons.Default.AdminPanelSettings))
        add(BottomTab(AppDestinations.PROFILE_ROUTE, AppDestinations.PROFILE_ROUTE, "Profile", Icons.Default.Person))
    }
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val showBottomBar = tabs.any { it.selectedOn == currentRoute }

    NGONGTheme(darkTheme = isDarkMode) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar {
                        tabs.forEach { tab ->
                            NavigationBarItem(
                                selected = currentRoute == tab.selectedOn,
                                onClick = {
                                    if (currentRoute != tab.selectedOn) {
                                        navController.navigate(tab.route) {
                                            popUpTo(AppDestinations.HOME_SCREEN_ROUTE) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    if (tab.route == AppDestinations.RESOURCE_EDIT_ROUTE && pendingLogs.isNotEmpty()) {
                                        BadgedBox(badge = { Badge { Text(pendingLogs.size.toString()) } }) {
                                            Icon(tab.icon, contentDescription = tab.label)
                                        }
                                    } else {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                )
                            )
                        }
                    }
                }
            },
            // Each screen draws its own top bar and handles the status bar itself; letting this
            // outer Scaffold pad for it too caused the empty band at the top of every screen.
            contentWindowInsets = WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
            AppNavigator(
                modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
                navController = navController,
                authViewModel = authViewModel,
                pendingViewModel = pendingViewModel,
                isDarkMode = isDarkMode,
                themeMode = themeMode,
                onThemeToggle = onThemeToggle,
                snackbarHostState = snackbarHostState,
                onGoogleSignInClick = onGoogleSignInClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigator(
    modifier: Modifier = Modifier,
    navController: NavHostController,
    authViewModel: AuthViewModel,
    pendingViewModel: PendingSubmissionsViewModel,
    isDarkMode: Boolean,
    themeMode: ThemeMode,
    onThemeToggle: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onGoogleSignInClick: (() -> Unit)?
) {
    // --- VIEW MODELS ---
    val resourceViewModel: ResourceViewModel = viewModel { ResourceViewModel() }
    val appDataViewModel: AppDataViewModel = viewModel { AppDataViewModel() }
    val calendarViewModel: CalendarViewModel = viewModel { CalendarViewModel() }

    val userRole by authViewModel.userRole.collectAsState()

    val logout: () -> Unit = {
        authViewModel.logout()
        navController.navigate(AppDestinations.LOGIN_ROUTE) {
            popUpTo(0)
        }
    }

    NavHost(
        navController = navController,
        startDestination = AppDestinations.SPLASH_ROUTE,
        modifier = modifier
    ) {
        composable(AppDestinations.SIGN_UP_ROUTE) {
            SignUpScreen(navController = navController)
        }

        composable(AppDestinations.SPLASH_ROUTE) {
            SplashScreen(navController = navController)
        }

        composable(AppDestinations.LOGIN_ROUTE) {
            LoginScreen(
                navController = navController,
                onGoogleSignInClick = onGoogleSignInClick,
                authViewModel = authViewModel
            )
        }

        composable(AppDestinations.HOME_SCREEN_ROUTE) {
            HomeScreen(
                navController = navController,
                appDataViewModel = appDataViewModel,
                authViewModel = authViewModel,
                pendingViewModel = pendingViewModel,
                calendarViewModel = calendarViewModel,
                resourceViewModel = resourceViewModel,
                onLogout = logout,
                onProfileClick = { navController.navigate(AppDestinations.PROFILE_ROUTE) },
                onNavigateToPending = { navController.navigate(AppDestinations.RESOURCE_EDIT_ROUTE) },
                onNavigateToEntry = { navController.navigate(AppDestinations.RESOURCE_ENTRY_ROUTE) },
                onNavigateToDVBSResourceEntry = { id: String? ->
                    navController.navigate(AppDestinations.dvbsResourceEntryRoute(id))
                },
                onNavigateToDVBSRegistrationEntry = { id: String? ->
                    navController.navigate(AppDestinations.dvbsRegistrationEntryRoute(id))
                },
                isDarkMode = isDarkMode,
                onThemeToggle = onThemeToggle
            )
        }

        composable(AppDestinations.PROFILE_ROUTE) {
            ProfileScreen(
                authViewModel = authViewModel,
                themeMode = themeMode,
                onThemeModeChange = { AppSettings.setThemeMode(it) },
                onLogout = logout
            )
        }

        composable(AppDestinations.RESOURCE_ENTRY_ROUTE) {
            ResourceEntryScreen(
                pendingViewModel = pendingViewModel,
                authViewModel = authViewModel,
                snackbarHostState = snackbarHostState,
                onNavigateBack = { navController.popBackStack() },
                onOpenPending = {
                    navController.navigate(AppDestinations.RESOURCE_EDIT_ROUTE) {
                        popUpTo(AppDestinations.HOME_SCREEN_ROUTE)
                    }
                }
            )
        }

        /* 
        composable(
            route = "dvbs_resource_entry?id={id}",
            arguments = listOf(navArgument("id") { nullable = true; defaultValue = null })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.read { getStringOrNull("id") }
            val dvbsViewModel: com.roy.ngong.ui.dvbs.DVBSViewModel = viewModel { com.roy.ngong.ui.dvbs.DVBSViewModel() }
            com.roy.ngong.ui.dvbs.DVBSEntryScreen(
                dvbsViewModel = dvbsViewModel,
                onNavigateBack = { navController.popBackStack() },
                isDarkMode = isDarkMode,
                resourceId = id
            )
        }

        composable(
            route = "dvbs_registration_entry?id={id}",
            arguments = listOf(navArgument("id") { nullable = true; defaultValue = null })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.read { getStringOrNull("id") }
            val dvbsViewModel: com.roy.ngong.ui.dvbs.DVBSViewModel = viewModel { com.roy.ngong.ui.dvbs.DVBSViewModel() }
            com.roy.ngong.ui.dvbs.DVBSRegistrationEntryScreen(
                dvbsViewModel = dvbsViewModel,
                onNavigateBack = { navController.popBackStack() },
                isDarkMode = isDarkMode,
                registrationId = id
            )
        }

        composable(AppDestinations.DVBS_ADMIN_RESOURCES_ROUTE) {
            val dvbsViewModel: com.roy.ngong.ui.dvbs.DVBSViewModel = viewModel { com.roy.ngong.ui.dvbs.DVBSViewModel() }
            val primaryColor = Color(0xFFC62828)
            
            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Image(
                                painter = painterResource(Res.drawable.citam_logo),
                                contentDescription = "Logo",
                                modifier = Modifier.size(60.dp),
                                colorFilter = ColorFilter.tint(Color.White)
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = primaryColor
                        )
                    )
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    com.roy.ngong.ui.dvbs.DVBSAdminResourceScreen(
                        dvbsViewModel = dvbsViewModel,
                        isDarkMode = isDarkMode,
                        onNavigateToEntry = { id -> 
                            navController.navigate(AppDestinations.dvbsResourceEntryRoute(id)) 
                        }
                    )
                }
            }
        }

        composable(AppDestinations.DVBS_ADMIN_REGISTRATIONS_ROUTE) {
            val dvbsViewModel: com.roy.ngong.ui.dvbs.DVBSViewModel = viewModel { com.roy.ngong.ui.dvbs.DVBSViewModel() }
            val primaryColor = Color(0xFFC62828)

            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Image(
                                painter = painterResource(Res.drawable.citam_logo),
                                contentDescription = "Logo",
                                modifier = Modifier.size(60.dp),
                                colorFilter = ColorFilter.tint(Color.White)
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = primaryColor
                        )
                    )
                }
            ) { padding ->
                Box(modifier = Modifier.padding(padding)) {
                    com.roy.ngong.ui.dvbs.DVBSAdminRegistrationScreen(
                        dvbsViewModel = dvbsViewModel,
                        isDarkMode = isDarkMode,
                        onNavigateToEntry = { id ->
                            navController.navigate(AppDestinations.dvbsRegistrationEntryRoute(id)) 
                        }
                    )
                }
            }
        } 
        */

        composable(route = AppDestinations.RESOURCE_EDIT_ROUTE) {
            ResourceEditScreen(
                pendingViewModel = pendingViewModel,
                resourceViewModel = resourceViewModel,
                snackbarHostState = snackbarHostState,
                onAddEntry = { navController.navigate(AppDestinations.RESOURCE_ENTRY_ROUTE) }
            )
        }
        composable(AppDestinations.CALENDAR_ROUTE) {
            CalendarScreen(
                navController = navController,
                calendarViewModel = calendarViewModel,
                authViewModel = authViewModel
            )
        }

        composable(route = AppDestinations.ADMIN_ADD_ENTRY_ROUTE) {
            // Use the correct, existing screen and ViewModel
            AddEditEventScreen(
                navController = navController,
                // Pass "new_event" to indicate a new event is being created from the admin dashboard
                dateString = "new_event",
                calendarViewModel = calendarViewModel // Use the existing ViewModel instance
            )
        }

        composable(
            route = AppDestinations.ADD_EDIT_EVENT_ROUTE,
            arguments = listOf(navArgument("dateString") { type = NavType.StringType })
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.read { getStringOrNull("dateString") }
            if (date != null) {
                AddEditEventScreen(
                    navController = navController,
                    dateString = date,
                    calendarViewModel = calendarViewModel // Pass the ViewModel
                )
            } else {
                navController.popBackStack() // Go back if date is missing
            }
        }

        // --- Admin Navigation Graph ---
        adminNavGraph(
            navController = navController,
            resourceViewModel = resourceViewModel,
            appDataViewModel = appDataViewModel,
            authViewModel = authViewModel,
            isDarkMode = isDarkMode,
            onThemeToggle = onThemeToggle,
            onLogout = logout
        )
    }
}

fun NavGraphBuilder.adminNavGraph(
    navController: NavHostController,
    resourceViewModel: ResourceViewModel,
    appDataViewModel: AppDataViewModel,
    authViewModel: AuthViewModel,
    isDarkMode: Boolean,
    onThemeToggle: () -> Unit,
    onLogout: () -> Unit
) {
    // The start destination for the admin flow is ALWAYS the dashboard.
    navigation(startDestination = AppDestinations.ADMIN_DASHBOARD_ROUTE, route = "admin_flow") {

        composable(AppDestinations.ADMIN_DASHBOARD_ROUTE) {
            AdminDashboardScreen(
                navController = navController,
                authViewModel = authViewModel,
                resourceViewModel = resourceViewModel,
                onLogout = onLogout,
                isDarkMode = isDarkMode,
                onThemeToggle = onThemeToggle,
                onProfileClick = { navController.navigate(AppDestinations.PROFILE_ROUTE) }
            )
        }
        composable(AppDestinations.ADMIN_MANAGE_CONTROLS_ROUTE) {
            AdminManageControlsScreen(
                appDataViewModel = appDataViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppDestinations.ADMIN_REPORTS_LIST_ROUTE) {
            AdminReportsListScreen(
                navController = navController,
                resourceViewModel = resourceViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(AppDestinations.ADMIN_INVENTORY_ROUTE) {
            AdminInventoryScreen(
                resourceViewModel = resourceViewModel,
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = AppDestinations.ADMIN_REPORTS_DETAIL_ROUTE,
            arguments = listOf(navArgument("date") { type = NavType.StringType })
        ) { backStackEntry ->
            val date = backStackEntry.arguments?.read { getStringOrNull("date") }
            if (date != null) {
                AdminReportDetailScreen(
                    resourceViewModel = resourceViewModel,
                    date = date,
                    onNavigateBack = { navController.popBackStack() }
                )
            } else {
                navController.popBackStack()
            }
        }
    }
}
