package com.roy.ngong

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navigation
import androidx.savedstate.read
import com.roy.ngong.navigation.AppDestinations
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

/**
 * The whole app, shared by Android (MainActivity) and iOS (MainViewController).
 *
 * @param onGoogleSignInClick starts the platform's Google Sign-In, which then calls
 * AuthViewModel.signInWithGoogle(idToken). Null hides the Google button (iOS for now).
 */
@Composable
fun App(onGoogleSignInClick: (() -> Unit)? = null) {
    var isDarkMode by remember { mutableStateOf(false) }
    val onThemeToggle = { isDarkMode = !isDarkMode }
    val snackbarHostState = remember { SnackbarHostState() }

    NGONGTheme(darkTheme = isDarkMode) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            AppNavigator(
                modifier = Modifier.padding(innerPadding),
                isDarkMode = isDarkMode,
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
    isDarkMode: Boolean,
    onThemeToggle: () -> Unit,
    snackbarHostState: SnackbarHostState,
    onGoogleSignInClick: (() -> Unit)?
) {
    val navController = rememberNavController()

    // --- VIEW MODELS ---
    val resourceViewModel: ResourceViewModel = viewModel()
    val appDataViewModel: AppDataViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()
    val pendingViewModel: PendingSubmissionsViewModel = viewModel()
    val calendarViewModel: CalendarViewModel = viewModel()
    
    val userRole by authViewModel.userRole.collectAsState()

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
                onLogout = {
                    authViewModel.logout()
                    navController.navigate(AppDestinations.LOGIN_ROUTE) {
                        popUpTo(0)
                    }
                },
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
            // You will need to create this ProfileScreen composable
            ProfileScreen(navController = navController)
        }

        composable(AppDestinations.RESOURCE_ENTRY_ROUTE) {
            ResourceEntryScreen(
                pendingViewModel = pendingViewModel,
                snackbarHostState = snackbarHostState,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        /* 
        composable(
            route = "dvbs_resource_entry?id={id}",
            arguments = listOf(navArgument("id") { nullable = true; defaultValue = null })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.read { getStringOrNull("id") }
            val dvbsViewModel: com.roy.ngong.ui.dvbs.DVBSViewModel = viewModel()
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
            val dvbsViewModel: com.roy.ngong.ui.dvbs.DVBSViewModel = viewModel()
            com.roy.ngong.ui.dvbs.DVBSRegistrationEntryScreen(
                dvbsViewModel = dvbsViewModel,
                onNavigateBack = { navController.popBackStack() },
                isDarkMode = isDarkMode,
                registrationId = id
            )
        }

        composable(AppDestinations.DVBS_ADMIN_RESOURCES_ROUTE) {
            val dvbsViewModel: com.roy.ngong.ui.dvbs.DVBSViewModel = viewModel()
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
            val dvbsViewModel: com.roy.ngong.ui.dvbs.DVBSViewModel = viewModel()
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
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(AppDestinations.CALENDAR_ROUTE) {
            CalendarScreen(
                navController = navController,
                calendarViewModel = calendarViewModel,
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
            // startDestination is no longer passed from here
            resourceViewModel = resourceViewModel,
            appDataViewModel = appDataViewModel,
            authViewModel = authViewModel,
            isDarkMode = isDarkMode,
            onThemeToggle = onThemeToggle
        )
    }
}

fun NavGraphBuilder.adminNavGraph(
    navController: NavHostController,
    // The startDestination is now fixed and doesn't need to be a parameter
    // startDestination: String,
    resourceViewModel: ResourceViewModel,
    appDataViewModel: AppDataViewModel,
    authViewModel: AuthViewModel,
    isDarkMode: Boolean,
    onThemeToggle: () -> Unit
) {
    // The start destination for the admin flow is now ALWAYS the dashboard.
    navigation(startDestination = AppDestinations.ADMIN_DASHBOARD_ROUTE, route = "admin_flow") {

        // --- DELETED ADMIN_LOGIN_ROUTE COMPOSABLE ---

        // --- DELETED ADMIN_SIGN_UP_ROUTE COMPOSABLE ---

        composable(AppDestinations.ADMIN_DASHBOARD_ROUTE) {
            AdminDashboardScreen(
                navController = navController,
                authViewModel = authViewModel,
                onLogout = {
                    authViewModel.logout()
                    // Navigate back to the single login screen
                    navController.navigate(AppDestinations.LOGIN_ROUTE) {
                        popUpTo(0) // Clear the entire back stack
                    }
                },
                isDarkMode = isDarkMode,
                onThemeToggle = onThemeToggle,
                onProfileClick = { /* Can be implemented later */ }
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
