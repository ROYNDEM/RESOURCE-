package com.roy.ngong.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.roy.ngong.data.ChurchOptions
import com.roy.ngong.data.ClassSessionLog
import com.roy.ngong.navigation.AppDestinations
import com.roy.ngong.platform.rememberFileSharer
import com.roy.ngong.ui.components.BrandTopBar
import com.roy.ngong.ui.components.EmptyState
import com.roy.ngong.ui.components.PrimaryButton
import com.roy.ngong.ui.components.SectionLabel
import com.roy.ngong.ui.components.StatTile
import com.roy.ngong.ui.resource.viewmodel.ResourceViewModel
import com.roy.ngong.util.AppDates
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------------------------
// Dashboard
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    resourceViewModel: ResourceViewModel,
    onLogout: () -> Unit,
    isDarkMode: Boolean = false,
    onThemeToggle: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null
) {
    val nickname by authViewModel.nickname.collectAsState()
    val displayName = nickname.ifBlank { authViewModel.currentUser?.email?.substringBefore("@") ?: "Admin" }
    var settingsExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { resourceViewModel.startListeningForLogs() }
    val dateTotals by resourceViewModel.dateTotals.collectAsState()
    val logsByDate by resourceViewModel.logsByDate.collectAsState()

    val sortedDates = dateTotals.keys.sortedDescending()
    val latestDate = sortedDates.firstOrNull()
    val lastFour = sortedDates.take(4).mapNotNull { dateTotals[it] }
    val average = if (lastFour.isNotEmpty()) lastFour.sum() / lastFour.size else 0

    Scaffold(
        topBar = {
            BrandTopBar(
                title = "Admin",
                actions = {
                    Box {
                        IconButton(onClick = { settingsExpanded = true }) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings")
                        }
                        DropdownMenu(expanded = settingsExpanded, onDismissRequest = { settingsExpanded = false }) {
                            DropdownMenuItem(
                                text = { Text("Profile") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                onClick = { settingsExpanded = false; onProfileClick?.invoke() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (isDarkMode) "Light Mode" else "Dark Mode") },
                                leadingIcon = {
                                    Icon(if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode, contentDescription = null)
                                },
                                onClick = { settingsExpanded = false; onThemeToggle?.invoke() }
                            )
                            DropdownMenuItem(
                                text = { Text("Logout") },
                                leadingIcon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                                onClick = { settingsExpanded = false; onLogout() }
                            )
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column {
                Text("Welcome, $displayName", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Here's how Sunday school is going.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile(
                    value = latestDate?.let { (dateTotals[it] ?: 0).toString() } ?: "–",
                    label = latestDate?.let { "Children · " + (AppDates.parseIsoOrNull(it)?.let(AppDates::formatDayMonth) ?: it) } ?: "No reports yet",
                    icon = Icons.Default.Groups,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = latestDate?.let { (logsByDate[it]?.size ?: 0).toString() } ?: "–",
                    label = "Class reports",
                    icon = Icons.Default.School,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    value = if (lastFour.isNotEmpty()) average.toString() else "–",
                    label = "4-week average",
                    icon = Icons.Default.TrendingUp,
                    modifier = Modifier.weight(1f)
                )
            }

            AttendanceTrendCard(
                points = sortedDates.take(8).reversed().map { date ->
                    (AppDates.parseIsoOrNull(date)?.let(AppDates::formatDayMonth) ?: date) to (dateTotals[date] ?: 0)
                }
            )

            SectionLabel("Tools")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AdminToolTile("Attendance reports", Icons.Default.BarChart, MaterialTheme.colorScheme.primary, Modifier.weight(1f)) {
                    navController.navigate(AppDestinations.ADMIN_REPORTS_LIST_ROUTE)
                }
                AdminToolTile("Verse & announcements", Icons.Default.Edit, Color(0xFF1565C0), Modifier.weight(1f)) {
                    navController.navigate(AppDestinations.ADMIN_MANAGE_CONTROLS_ROUTE)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AdminToolTile("Sunday inventory", Icons.Default.Inventory, Color(0xFFEF6C00), Modifier.weight(1f)) {
                    navController.navigate(AppDestinations.ADMIN_INVENTORY_ROUTE)
                }
                AdminToolTile("New calendar event", Icons.AutoMirrored.Filled.NoteAdd, Color(0xFF2E7D32), Modifier.weight(1f)) {
                    navController.navigate(AppDestinations.addEditEventRoute("new_event"))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Simple bar chart of the last few Sundays' totals. */
@Composable
private fun AttendanceTrendCard(points: List<Pair<String, Int>>) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Attendance trend", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("Children per reporting day", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
            Spacer(Modifier.height(12.dp))
            if (points.isEmpty()) {
                Text("No reports yet.", style = MaterialTheme.typography.bodyMedium)
                return@Column
            }
            val max = (points.maxOf { it.second }).coerceAtLeast(1)
            Row(
                modifier = Modifier.fillMaxWidth().height(150.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                points.forEachIndexed { index, (label, value) ->
                    val isLatest = index == points.lastIndex
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Text("$value", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(2.dp))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .fillMaxHeight(fraction = (value.toFloat() / max).coerceIn(0.04f, 1f) * 0.78f)
                                .background(
                                    if (isLatest) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp)
                                )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminToolTile(title: String, icon: ImageVector, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier.height(112.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Box(
                Modifier.size(40.dp).background(tint.copy(alpha = 0.12f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) { Icon(icon, contentDescription = null, tint = tint) }
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 2)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Verse of the day & announcements
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminManageControlsScreen(
    appDataViewModel: AppDataViewModel,
    onNavigateBack: () -> Unit
) {
    val generalData by appDataViewModel.generalData.collectAsState()
    var verseText by remember(generalData.verseOfTheDay) { mutableStateOf(generalData.verseOfTheDay) }
    var announcementText by remember(generalData.announcement) { mutableStateOf(generalData.announcement) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val hasChanges = verseText != generalData.verseOfTheDay || announcementText != generalData.announcement

    Scaffold(
        topBar = { BrandTopBar(title = "Verse & Announcements", onBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "These appear on everyone's home screen as soon as you save.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
            )
            OutlinedTextField(
                value = verseText,
                onValueChange = { verseText = it },
                label = { Text("Verse of the Day") },
                supportingText = { Text("Include the reference, e.g. \"John 3:16\"") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp)
            )
            OutlinedTextField(
                value = announcementText,
                onValueChange = { announcementText = it },
                label = { Text("Announcement") },
                supportingText = { Text("Leave empty to hide the Announcements card") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().heightIn(min = 150.dp)
            )
            PrimaryButton(
                text = "Save changes",
                enabled = hasChanges,
                onClick = {
                    appDataViewModel.updateGeneralData(verseText.trim(), announcementText.trim())
                    scope.launch { snackbarHostState.showSnackbar("Saved. Everyone will see the update.") }
                }
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Reports
// ---------------------------------------------------------------------------------------------

/** CSV of the given logs (one row per class report). */
private fun logsToCsv(logs: List<ClassSessionLog>): String {
    fun cell(text: String) = if (text.any { it == ',' || it == '"' || it == '\n' }) "\"" + text.replace("\"", "\"\"") + "\"" else text
    val header = "Date,Service,Class,Teachers,Helpers,Children,Submitted By"
    val rows = logs
        .sortedWith(compareBy<ClassSessionLog>({ it.sessionDate }, { it.serviceName }, { ChurchOptions.classOrder(it.className) }))
        .map { log ->
            listOf(
                log.sessionDate?.let(AppDates::instantToIso) ?: "",
                log.serviceName,
                log.className,
                log.teacherNames.joinToString("; "),
                log.teacherHelpers.joinToString("; "),
                log.attendeeCount.toString(),
                log.submittedBy
            ).joinToString(",") { cell(it) }
        }
    return (listOf(header) + rows).joinToString("\n")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportsListScreen(
    navController: NavController,
    resourceViewModel: ResourceViewModel,
    onNavigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isRefreshing by remember { mutableStateOf(false) }
    val fileSharer = rememberFileSharer()

    val onRefresh = {
        scope.launch {
            isRefreshing = true
            resourceViewModel.startListeningForLogs()
            delay(1000)
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        resourceViewModel.startListeningForLogs()
    }

    val dateTotals by resourceViewModel.dateTotals.collectAsState()
    val logsByDate by resourceViewModel.logsByDate.collectAsState()
    val loaded by resourceViewModel.logsLoaded.collectAsState()
    val sortedDates = dateTotals.keys.sortedDescending()
    val maxTotal = (dateTotals.values.maxOrNull() ?: 1).coerceAtLeast(1)

    Scaffold(
        topBar = {
            BrandTopBar(
                title = "Attendance Reports",
                onBack = onNavigateBack,
                actions = {
                    if (logsByDate.isNotEmpty()) {
                        IconButton(onClick = {
                            fileSharer.shareFile("attendance_all.csv", logsToCsv(logsByDate.values.flatten()))
                        }) { Icon(Icons.Default.Share, contentDescription = "Export all as CSV") }
                    }
                    IconButton(onClick = { onRefresh() }) { Icon(Icons.Default.Refresh, contentDescription = "Refresh") }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { onRefresh() },
            modifier = Modifier.padding(paddingValues).fillMaxSize()
        ) {
            when {
                !loaded -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Loading reports...")
                    }
                }
                sortedDates.isEmpty() -> EmptyState(
                    icon = Icons.Default.BarChart,
                    title = "No reports yet",
                    message = "When teachers submit their class entries, the totals for each day appear here."
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(sortedDates, key = { it }) { dateString ->
                        val total = dateTotals[dateString] ?: 0
                        ReportDateCard(
                            dateString = dateString,
                            totalAttendees = total,
                            classCount = logsByDate[dateString]?.size ?: 0,
                            fraction = total.toFloat() / maxTotal,
                            onClick = {
                                resourceViewModel.loadReportForDate(dateString)
                                navController.navigate(AppDestinations.reportDetailRoute(dateString))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ReportDateCard(dateString: String, totalAttendees: Int, classCount: Int, fraction: Float, onClick: () -> Unit) {
    val displayDate = remember(dateString) {
        AppDates.parseIsoOrNull(dateString)?.let { AppDates.formatFull(it) } ?: dateString
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(displayDate, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "$classCount class reports",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
                )
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fraction.coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$totalAttendees", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                Text("children", style = MaterialTheme.typography.labelSmall)
            }
            Spacer(Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = "View details", modifier = Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportDetailScreen(
    resourceViewModel: ResourceViewModel,
    date: String,
    onNavigateBack: () -> Unit
) {
    val logsByDate by resourceViewModel.logsByDate.collectAsState()
    LaunchedEffect(date) {
        resourceViewModel.startListeningForLogs()
        resourceViewModel.loadReportForDate(date)
    }
    // Read straight from the live map so the screen also works when opened directly.
    val logsForDate = logsByDate[date] ?: emptyList()
    val grandTotal = logsForDate.sumOf { it.attendeeCount }
    val groupedLogs = logsForDate.groupBy { it.serviceName }.toList().sortedBy { it.first }.toMap()
    val fileSharer = rememberFileSharer()

    val displayDate = remember(date) {
        AppDates.parseIsoOrNull(date)?.let { AppDates.formatLong(it) } ?: date
    }

    Scaffold(
        topBar = {
            BrandTopBar(
                title = displayDate,
                onBack = onNavigateBack,
                actions = {
                    if (logsForDate.isNotEmpty()) {
                        IconButton(onClick = { fileSharer.shareFile("attendance_$date.csv", logsToCsv(logsForDate)) }) {
                            Icon(Icons.Default.Share, contentDescription = "Export as CSV")
                        }
                    }
                }
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                GrandTotalCard(
                    total = grandTotal,
                    perService = groupedLogs.mapValues { (_, logs) -> logs.sumOf { it.attendeeCount } }
                )
            }

            groupedLogs.forEach { (serviceName, logsInService) ->
                val serviceTotal = logsInService.sumOf { it.attendeeCount }
                val compilers = logsInService.map { it.submittedBy }.filter { it.isNotBlank() }.distinct().joinToString(", ")

                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(serviceName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                Text("$serviceTotal", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                            if (compilers.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    buildAnnotatedString {
                                        withStyle(style = SpanStyle(fontWeight = FontWeight.Bold)) { append("Compiled by: ") }
                                        append(compilers)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(Modifier.height(12.dp))

                            logsInService.sortedBy { ChurchOptions.classOrder(it.className) }.forEach { log ->
                                ReportLogItem(log)
                                HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                            }

                            // Classes with no report yet for this service.
                            val reported = logsInService.map { it.className.trim().lowercase() }.toSet()
                            val missing = ChurchOptions.classes.filter { it.lowercase() !in reported }
                            if (missing.isEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF2E7D32), modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Every class has reported", style = MaterialTheme.typography.bodySmall, color = Color(0xFF2E7D32))
                                }
                            } else {
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(Icons.Default.WarningAmber, contentDescription = null, tint = Color(0xFFEF6C00), modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Not reported: " + missing.joinToString(", "),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GrandTotalCard(total: Int, perService: Map<String, Int> = emptyMap()) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(modifier = Modifier.padding(20.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Total children", style = MaterialTheme.typography.titleMedium, color = Color.White.copy(alpha = 0.9f))
            Text(total.toString(), style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.ExtraBold, color = Color.White)
            if (perService.size > 1) {
                Spacer(Modifier.height(4.dp))
                Text(
                    perService.entries.joinToString("  ·  ") { "${it.key}: ${it.value}" },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun ReportLogItem(log: ClassSessionLog) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(log.className, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
            val teachers = log.teacherNames.joinToString()
            val helpers = log.teacherHelpers.joinToString()
            if (teachers.isNotBlank()) {
                Text("Teacher(s): $teachers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (helpers.isNotBlank()) {
                Text("Helper(s): $helpers", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("${log.attendeeCount}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
