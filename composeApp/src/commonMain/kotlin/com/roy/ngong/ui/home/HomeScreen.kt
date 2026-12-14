package com.roy.ngong.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import com.roy.ngong.platform.rememberShowMessage
import com.roy.ngong.platform.rememberTextSharer
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.roy.ngong.resources.Res
import com.roy.ngong.resources.citam_logo
import com.roy.ngong.navigation.AppDestinations
import com.roy.ngong.ui.admin.AppDataViewModel
import com.roy.ngong.ui.admin.AuthViewModel
import com.roy.ngong.ui.calendar.CalendarViewModel
import com.roy.ngong.ui.components.StatTile
import com.roy.ngong.ui.pending.PendingSubmissionsViewModel
import com.roy.ngong.ui.resource.viewmodel.ResourceViewModel
import com.roy.ngong.util.AppDates
// import com.roy.ngong.ui.dvbs.DVBSScreen
// import com.roy.ngong.ui.dvbs.DVBSViewModel
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    appDataViewModel: AppDataViewModel,
    authViewModel: AuthViewModel,
    pendingViewModel: PendingSubmissionsViewModel,
    calendarViewModel: CalendarViewModel,
    resourceViewModel: ResourceViewModel,
    onLogout: () -> Unit,
    onProfileClick: () -> Unit,
    isDarkMode: Boolean,
    onThemeToggle: () -> Unit,
    onNavigateToPending: () -> Unit,
    onNavigateToEntry: () -> Unit,
    onNavigateToDVBSResourceEntry: (String?) -> Unit = {},
    onNavigateToDVBSRegistrationEntry: (String?) -> Unit = {}
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val drawerBackground = MaterialTheme.colorScheme.background

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val showMessage = rememberShowMessage()
    val shareText = rememberTextSharer()
    @Suppress("DEPRECATION") val clipboard = LocalClipboardManager.current

    // Observe User Role and Admin Status from AuthViewModel
    val userRole by authViewModel.userRole.collectAsState()
    val isAdmin by authViewModel.isAdmin.collectAsState()
    val nickname by authViewModel.nickname.collectAsState()
    val pendingLogs by pendingViewModel.pendingLogs.collectAsState(initial = emptyList())
    val eventsByDate by calendarViewModel.events.collectAsState()
    val dateTotals by resourceViewModel.dateTotals.collectAsState()
    val logsByDate by resourceViewModel.logsByDate.collectAsState()

    // Only admins can read everyone's submitted logs, so only they get the Sunday summary.
    LaunchedEffect(isAdmin) {
        if (isAdmin) resourceViewModel.startListeningForLogs()
    }

    var isRefreshing by remember { mutableStateOf(false) }
    // val dvbsViewModel: DVBSViewModel = viewModel { DVBSViewModel() }

    val onRefresh = {
        scope.launch {
            isRefreshing = true
            // dvbsViewModel.startListening()
            if (isAdmin) resourceViewModel.startListeningForLogs()
            delay(1000)
            isRefreshing = false
        }
        Unit // Return Unit to satisfy type requirements
    }

    // Next upcoming event (today or later).
    val today = remember { AppDates.today() }
    val nextEvent = remember(eventsByDate) {
        eventsByDate.entries
            .mapNotNull { (date, events) -> AppDates.parseIsoOrNull(date)?.let { it to events } }
            .filter { it.first >= today }
            .minByOrNull { it.first }
            ?.let { (date, events) -> date to events.first() }
    }
    // Most recent date with submitted attendance (admins).
    val latestDate = dateTotals.keys.maxOrNull()

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            AppDrawerContent(
                primaryColor = primaryColor,
                drawerBackground = drawerBackground,
                isDarkMode = isDarkMode,
                userRole = userRole,
                isAdmin = isAdmin,
                onAdminClick = {
                    scope.launch { drawerState.close() }
                    if (isAdmin) {
                        navController.navigate("admin_flow")
                    } else {
                        showMessage("Access Denied: Admin role required.")
                    }
                },
                onDVBSRegistrationsClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(AppDestinations.DVBS_ADMIN_REGISTRATIONS_ROUTE)
                },
                onDVBSResourcesClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(AppDestinations.DVBS_ADMIN_RESOURCES_ROUTE)
                },
                onEntryClick = {
                    scope.launch { drawerState.close() }
                    onNavigateToEntry()
                },
                onPendingClick = {
                    scope.launch { drawerState.close() }
                    onNavigateToPending()
                },
                onCalendarClick = {
                    scope.launch { drawerState.close() }
                    navController.navigate(AppDestinations.CALENDAR_ROUTE)
                }
            )
        }
    ) {
        val data by appDataViewModel.generalData.collectAsState()
        // val pagerState = rememberPagerState(pageCount = { 2 })

        Scaffold(
            topBar = {
                Column {
                    HomeTopAppBar(
                        primaryColor = primaryColor,
                        isDarkMode = isDarkMode,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onProfileClick = onProfileClick,
                        onThemeToggle = onThemeToggle,
                        onLogoutClick = onLogout,
                        onRefreshClick = onRefresh
                    )
                    /* PagerIndicator(
                        pageCount = pagerState.pageCount,
                        currentPage = pagerState.currentPage,
                        selectedColor = primaryColor,
                        unselectedColor = if (isDarkMode) Color.White.copy(alpha = 0.3f) else Color.Black.copy(alpha = 0.2f)
                    ) */
                }
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = onNavigateToEntry,
                    containerColor = primaryColor,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("New entry") }
                )
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { paddingValues ->
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.padding(paddingValues)
            ) {
                // HorizontalPager(
                //    state = pagerState,
                //    modifier = Modifier.fillMaxSize()
                // ) { page ->
                //    when (page) {
                //        0 -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                GreetingCard(name = nickname)

                                if (pendingLogs.isNotEmpty()) {
                                    PendingBanner(count = pendingLogs.size, onReview = onNavigateToPending)
                                }

                                QuickActions(
                                    isAdmin = isAdmin,
                                    onNewEntry = onNavigateToEntry,
                                    onCalendar = { navController.navigate(AppDestinations.CALENDAR_ROUTE) },
                                    onEntries = onNavigateToPending,
                                    onReports = { navController.navigate(AppDestinations.ADMIN_REPORTS_LIST_ROUTE) }
                                )

                                if (isAdmin && latestDate != null) {
                                    val classesReported = logsByDate[latestDate]?.size ?: 0
                                    val dateLabel = AppDates.parseIsoOrNull(latestDate)?.let { AppDates.relativeDay(it) } ?: latestDate
                                    Text(
                                        "Latest attendance · $dateLabel",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.75f)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        StatTile(
                                            value = (dateTotals[latestDate] ?: 0).toString(),
                                            label = "Children attended",
                                            icon = Icons.Default.Groups,
                                            modifier = Modifier.weight(1f).clickable {
                                                resourceViewModel.loadReportForDate(latestDate)
                                                navController.navigate(AppDestinations.reportDetailRoute(latestDate))
                                            }
                                        )
                                        StatTile(
                                            value = classesReported.toString(),
                                            label = "Class reports",
                                            icon = Icons.Default.School,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                if (data.verseOfTheDay.isNotBlank()) {
                                    InfoCard(
                                        title = "Verse of the Day",
                                        content = data.verseOfTheDay,
                                        icon = Icons.Default.MenuBook,
                                        isDarkMode = isDarkMode,
                                        surfaceColor = MaterialTheme.colorScheme.surface,
                                        onCopy = {
                                            clipboard.setText(AnnotatedString(data.verseOfTheDay))
                                            showMessage("Verse copied")
                                        },
                                        onShare = { shareText(data.verseOfTheDay) }
                                    )
                                }

                                if (data.announcement.isNotBlank()) {
                                    InfoCard(
                                        title = "Announcements",
                                        content = data.announcement,
                                        icon = Icons.Default.Campaign,
                                        isDarkMode = isDarkMode,
                                        surfaceColor = MaterialTheme.colorScheme.surface
                                    )
                                }

                                NextEventCard(
                                    nextEvent = nextEvent?.let { (date, event) -> Triple(event.title, AppDates.relativeDay(date), AppDates.formatFull(date)) },
                                    onOpenCalendar = { navController.navigate(AppDestinations.CALENDAR_ROUTE) }
                                )

                                // Room for the floating "New entry" button so it doesn't cover the last card.
                                Spacer(modifier = Modifier.height(72.dp))

                                /* Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "← Swipe left for DVBS →",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isDarkMode) Color.White.copy(alpha = 0.5f)
                                        else Color.Black.copy(alpha = 0.5f)
                                    )
                                } */
                            }
                //        }
                //        1 -> {
                //            DVBSScreen(
                //                dvbsViewModel = dvbsViewModel,
                //                isDarkMode = isDarkMode,
                //                userRole = userRole,
                //                onNavigateToResourceEntry = onNavigateToDVBSResourceEntry,
                //                onNavigateToRegistrationEntry = onNavigateToDVBSRegistrationEntry
                //            )
                //        }
                //    }
                // }
            }
        }
    }
}

/** "Good morning, Rodney" over a red gradient, with today's date. */
@Composable
private fun GreetingCard(name: String) {
    val primary = MaterialTheme.colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.linearGradient(listOf(primary, Color(0xFF8E0000))),
                RoundedCornerShape(24.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Text(
                text = AppDates.greeting() + if (name.isNotBlank()) "," else "",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White.copy(alpha = 0.9f)
            )
            if (name.isNotBlank()) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = AppDates.formatFull(AppDates.today()),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

/** Reminder that entries are saved on the phone but not yet sent. */
@Composable
private fun PendingBanner(count: Int, onReview: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0)),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onReview)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CloudUpload, contentDescription = null, tint = Color(0xFFE65100))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (count == 1) "1 entry waiting" else "$count entries waiting",
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5D2E00)
                )
                Text(
                    "Saved on this phone. Review and submit them.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5D2E00).copy(alpha = 0.8f)
                )
            }
            TextButton(onClick = onReview) { Text("Review", color = Color(0xFFE65100), fontWeight = FontWeight.Bold) }
        }
    }
}

/** Row of shortcut buttons. */
@Composable
private fun QuickActions(
    isAdmin: Boolean,
    onNewEntry: () -> Unit,
    onCalendar: () -> Unit,
    onEntries: () -> Unit,
    onReports: () -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        QuickAction("New entry", Icons.AutoMirrored.Filled.NoteAdd, onNewEntry, Modifier.weight(1f))
        QuickAction("Calendar", Icons.Default.CalendarMonth, onCalendar, Modifier.weight(1f))
        if (isAdmin) {
            QuickAction("Reports", Icons.Default.BarChart, onReports, Modifier.weight(1f))
        } else {
            QuickAction("Entries", Icons.AutoMirrored.Filled.Assignment, onEntries, Modifier.weight(1f))
        }
    }
}

@Composable
private fun QuickAction(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
    ) {
        Column(
            Modifier.fillMaxWidth().padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                Modifier.size(40.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

/** The next calendar event, or a hint that nothing is scheduled. */
@Composable
private fun NextEventCard(nextEvent: Triple<String, String, String>?, onOpenCalendar: () -> Unit) {
    Card(
        onClick = onOpenCalendar,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Event, contentDescription = null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text("Next event", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                if (nextEvent != null) {
                    val (title, relative, full) = nextEvent
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text("$relative · $full", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                } else {
                    Text("Nothing scheduled yet", style = MaterialTheme.typography.titleMedium)
                    Text("Open the calendar to see past events", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null)
        }
    }
}

@Composable
private fun PagerIndicator(
    pageCount: Int,
    currentPage: Int,
    selectedColor: Color,
    unselectedColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(pageCount) { index ->
            val selected = currentPage == index
            val size by animateFloatAsState(targetValue = if (selected) 9f else 7f, label = "dotSize")
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(size.dp)
                    .background(
                        color = if (selected) selectedColor else unselectedColor,
                        shape = CircleShape
                    )
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopAppBar(
    primaryColor: Color,
    isDarkMode: Boolean,
    onMenuClick: () -> Unit,
    onProfileClick: () -> Unit,
    onThemeToggle: () -> Unit,
    onLogoutClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    var settingsExpanded by remember { mutableStateOf(false) }

    CenterAlignedTopAppBar(
        title = {
            // Fixed to the bar's height: newer Material 3 no longer caps the title
            // area, so fillMaxHeight() would stretch the bar down the whole screen.
            Box(
                modifier = Modifier.height(TopAppBarDefaults.TopAppBarExpandedHeight),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.citam_logo),
                    contentDescription = "Church Logo",
                    modifier = Modifier.size(80.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = primaryColor),
        navigationIcon = {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = Color.White
                )
            }
        },
        actions = {
            IconButton(onClick = onRefreshClick) {
                Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
            }
            Box {
                IconButton(onClick = { settingsExpanded = true }) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Settings",
                        tint = Color.White,
                    )
                }
                DropdownMenu(
                    expanded = settingsExpanded,
                    onDismissRequest = { settingsExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Profile") },
                        onClick = {
                            settingsExpanded = false
                            onProfileClick()
                        },
                        leadingIcon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") }
                    )
                    DropdownMenuItem(
                        text = { Text(if (isDarkMode) "Light Mode" else "Dark Mode") },
                        onClick = {
                            settingsExpanded = false
                            onThemeToggle()
                        },
                        leadingIcon = {
                            Icon(
                                if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Toggle Theme"
                            )
                        }
                    )
                    HorizontalDivider()
                    DropdownMenuItem(
                        text = { Text("Logout") },
                        onClick = {
                            settingsExpanded = false
                            onLogoutClick()
                        },
                        leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout") }
                    )
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppDrawerContent(
    primaryColor: Color,
    drawerBackground: Color,
    isDarkMode: Boolean,
    userRole: String,
    isAdmin: Boolean,
    onAdminClick: () -> Unit,
    onEntryClick: () -> Unit,
    onPendingClick: () -> Unit,
    onCalendarClick: () -> Unit,
    onDVBSRegistrationsClick: () -> Unit,
    onDVBSResourcesClick: () -> Unit
) {
    val contentColor = if (isDarkMode) Color.White else Color.Black
    val buttonSurface = if (isDarkMode) Color(0xFF2C2C2C) else Color.White
    val subButtonSurface = if (isDarkMode) Color(0xFF3A3A3A) else Color(0xFFF5F5F5)

    ModalDrawerSheet(
        drawerContainerColor = drawerBackground
    ) {
        Box(
            modifier = Modifier
                .padding(0.dp)
                .fillMaxWidth()
                .background(
                    color = primaryColor,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(Res.drawable.citam_logo),
                    contentDescription = "Church Logo",
                    modifier = Modifier.size(90.dp),
                    colorFilter = ColorFilter.tint(Color.White)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "CHRIST IS THE ANSWER MINISTRIES",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DrawerButton(
                text = "Add New Entry",
                icon = Icons.AutoMirrored.Filled.NoteAdd,
                surfaceColor = buttonSurface,
                contentColor = contentColor,
                onClick = onEntryClick
            )

            DrawerButton(
                text = "Event Calendar",
                icon = Icons.Default.CalendarMonth,
                surfaceColor = buttonSurface,
                contentColor = contentColor,
                onClick = onCalendarClick
            )

            DrawerButton(
                text = "Review Pending Entries",
                icon = Icons.Default.Edit,
                surfaceColor = buttonSurface,
                contentColor = contentColor,
                onClick = onPendingClick
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            // Only show DVBS management menu to Admins - DEACTIVATED FOR NOW
            /* if (isAdmin || userRole == "admin") {
                DVBSCollapsibleMenu(
                    buttonSurface = buttonSurface,
                    subButtonSurface = subButtonSurface,
                    contentColor = contentColor,
                    onDVBSRegistrationsClick = onDVBSRegistrationsClick,
                    onDVBSResourcesClick = onDVBSResourcesClick
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            } */

            // Only show Admin Dashboard to system admins
            if (isAdmin) {
                DrawerButton(
                    text = "Admin Dashboard",
                    icon = Icons.Default.AdminPanelSettings,
                    surfaceColor = buttonSurface,
                    contentColor = contentColor,
                    onClick = onAdminClick
                )
            }
        }
    }
}

@Composable
private fun DVBSCollapsibleMenu(
    buttonSurface: Color,
    subButtonSurface: Color,
    contentColor: Color,
    onDVBSRegistrationsClick: () -> Unit,
    onDVBSResourcesClick: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }
    val chevronRotation by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f, label = "chevronRotation")

    Column(modifier = Modifier.fillMaxWidth()) {
        Button(
            onClick = { isExpanded = !isExpanded },
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = buttonSurface, contentColor = contentColor),
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(Icons.Default.Event, contentDescription = "DVBS")
                Spacer(modifier = Modifier.width(16.dp))
                Text("DVBS", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = "Toggle",
                    modifier = Modifier.rotate(chevronRotation)
                )
            }
        }

        AnimatedVisibility(visible = isExpanded) {
            Column {
                Spacer(modifier = Modifier.height(8.dp))

                DVBSDrawerSubButton(
                    text = "Registrations",
                    icon = Icons.Default.Person,
                    surfaceColor = subButtonSurface,
                    contentColor = contentColor,
                    onClick = onDVBSRegistrationsClick
                )

                Spacer(modifier = Modifier.height(6.dp))

                DVBSDrawerSubButton(
                    text = "Resources",
                    icon = Icons.Default.Build,
                    surfaceColor = subButtonSurface,
                    contentColor = contentColor,
                    onClick = onDVBSResourcesClick
                )
            }
        }
    }
}

@Composable
private fun DVBSDrawerSubButton(
    text: String,
    icon: ImageVector,
    surfaceColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        colors = ButtonDefaults.buttonColors(containerColor = surfaceColor, contentColor = contentColor),
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp),
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = text, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Text(text, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun DrawerButton(
    text: String,
    icon: ImageVector,
    surfaceColor: Color,
    contentColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
        colors = ButtonDefaults.buttonColors(containerColor = surfaceColor, contentColor = contentColor),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = text)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium))
        }
    }
}

/**
 * Card that expands in place to reveal full content. Chevron rotates to signal state.
 * Optional Copy / Share buttons (used for the Verse of the Day).
 */
@Composable
private fun InfoCard(
    title: String,
    content: String,
    icon: ImageVector,
    isDarkMode: Boolean,
    surfaceColor: Color,
    onCopy: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val contentColor = MaterialTheme.colorScheme.onSurface
    val chevronRotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "infoCardChevron")

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = surfaceColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(44.dp).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = contentColor,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = contentColor,
                    modifier = Modifier.rotate(chevronRotation)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = content,
                style = MaterialTheme.typography.bodyLarge,
                color = contentColor.copy(alpha = 0.85f),
                maxLines = if (expanded) Int.MAX_VALUE else 3,
                overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis
            )

            AnimatedVisibility(visible = !expanded && content.length > 120) {
                Text(
                    text = "Tap to read more",
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            if (onCopy != null || onShare != null) {
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onCopy != null) {
                        AssistChip(
                            onClick = onCopy,
                            label = { Text("Copy") },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                    if (onShare != null) {
                        AssistChip(
                            onClick = onShare,
                            label = { Text("Share") },
                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp)) }
                        )
                    }
                }
            }
        }
    }
}
