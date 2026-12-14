// In: ui/calendar/CalendarScreen.kt

package com.roy.ngong.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.kizitonwose.calendar.compose.HorizontalCalendar
import com.kizitonwose.calendar.compose.rememberCalendarState
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.daysOfWeek
import com.kizitonwose.calendar.core.minusMonths
import com.kizitonwose.calendar.core.now
import com.kizitonwose.calendar.core.plusMonths
import kotlinx.datetime.yearMonth
import com.roy.ngong.data.Event
import com.roy.ngong.navigation.AppDestinations
import com.roy.ngong.ui.admin.AuthViewModel
import com.roy.ngong.ui.components.BrandTopBar
import com.roy.ngong.ui.components.SectionLabel
import com.roy.ngong.util.AppDates
import kotlinx.coroutines.launch
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.YearMonth

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    navController: NavController,
    calendarViewModel: CalendarViewModel = viewModel { CalendarViewModel() },
    authViewModel: AuthViewModel = viewModel { AuthViewModel() }
) {
    val eventsByDate by calendarViewModel.events.collectAsState()
    val isAdmin by authViewModel.isAdmin.collectAsState(initial = false)
    var selectedDate by remember { mutableStateOf<LocalDate?>(AppDates.today()) }
    var eventToDelete by remember { mutableStateOf<Event?>(null) }

    val selectedDateEvents = remember(selectedDate, eventsByDate) {
        selectedDate?.let { eventsByDate[it.toString()] } ?: emptyList()
    }

    // The next few events from today on, across all dates.
    val today = remember { AppDates.today() }
    val upcoming = remember(eventsByDate) {
        eventsByDate.entries
            .mapNotNull { (date, events) -> AppDates.parseIsoOrNull(date)?.let { d -> events.map { d to it } } }
            .flatten()
            .filter { it.first >= today }
            .sortedBy { it.first }
            .take(6)
    }

    val currentMonth = remember { YearMonth.now() }
    val startMonth = remember { currentMonth.minusMonths(100) }
    val endMonth = remember { currentMonth.plusMonths(100) }
    val daysOfWeek = remember { daysOfWeek() }

    val coroutineScope = rememberCoroutineScope()
    val state = rememberCalendarState(
        startMonth = startMonth,
        endMonth = endMonth,
        firstVisibleMonth = currentMonth,
        firstDayOfWeek = daysOfWeek.first()
    )

    fun editRoute(date: LocalDate, event: Event) = AppDestinations.addEditEventRoute("$date~${event.id}")

    Scaffold(
        topBar = {
            BrandTopBar(
                title = "Calendar",
                actions = {
                    IconButton(onClick = {
                        selectedDate = today
                        coroutineScope.launch { state.animateScrollToMonth(currentMonth) }
                    }) { Icon(Icons.Default.Today, contentDescription = "Go to today") }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                ExtendedFloatingActionButton(
                    onClick = {
                        val date = selectedDate
                        // A day with no events opens the form on that day; otherwise start a fresh event.
                        val route = if (date != null && selectedDateEvents.isEmpty()) date.toString() else "new_event"
                        navController.navigate(AppDestinations.addEditEventRoute(route))
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Add event") }
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier.padding(paddingValues).fillMaxSize(),
            contentPadding = PaddingValues(bottom = 96.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                ) {
                    Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                        CalendarTitle(
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                            currentMonth = state.firstVisibleMonth.yearMonth,
                            goToPrevious = { coroutineScope.launch { state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.minusMonths(1)) } },
                            goToNext = { coroutineScope.launch { state.animateScrollToMonth(state.firstVisibleMonth.yearMonth.plusMonths(1)) } },
                        )
                        DaysOfWeekTitle(daysOfWeek = daysOfWeek)
                        HorizontalCalendar(
                            state = state,
                            dayContent = { day ->
                                Day(
                                    day = day,
                                    isSelected = selectedDate == day.date,
                                    isToday = day.date == today,
                                    hasEvent = eventsByDate.containsKey(day.date.toString())
                                ) { clickedDay ->
                                    selectedDate = if (selectedDate == clickedDay.date) null else clickedDay.date
                                }
                            }
                        )
                    }
                }
            }

            // Events on the selected day
            selectedDate?.let { date ->
                item {
                    SectionLabel(
                        text = AppDates.formatFull(date),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
                if (selectedDateEvents.isEmpty()) {
                    item {
                        Text(
                            "No events on this day.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    items(selectedDateEvents, key = { "sel-" + it.id }) { event ->
                        EventItem(
                            event = event,
                            dateLabel = null,
                            isAdmin = isAdmin,
                            onEdit = { navController.navigate(editRoute(date, event)) },
                            onDelete = { eventToDelete = event }
                        )
                    }
                }
            }

            // Upcoming events
            item {
                SectionLabel(
                    text = "Upcoming",
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
                )
            }
            if (upcoming.isEmpty()) {
                item {
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.EventAvailable, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("No upcoming events.", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            } else {
                items(upcoming, key = { "up-" + it.second.id }) { (date, event) ->
                    EventItem(
                        event = event,
                        dateLabel = AppDates.relativeDay(date) + " · " + AppDates.formatShort(date),
                        isAdmin = isAdmin,
                        onClick = {
                            selectedDate = date
                            coroutineScope.launch { state.animateScrollToMonth(date.yearMonth) }
                        },
                        onEdit = { navController.navigate(editRoute(date, event)) },
                        onDelete = { eventToDelete = event }
                    )
                }
            }
        }
    }

    eventToDelete?.let { event ->
        AlertDialog(
            onDismissRequest = { eventToDelete = null },
            title = { Text("Delete event?") },
            text = { Text("\"${event.title}\" will be removed from everyone's calendar.") },
            confirmButton = {
                TextButton(onClick = {
                    calendarViewModel.deleteEvent(event)
                    eventToDelete = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { eventToDelete = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun Day(day: CalendarDay, isSelected: Boolean, isToday: Boolean, hasEvent: Boolean, onClick: (CalendarDay) -> Unit) {
    val inMonth = day.position == DayPosition.MonthDate
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .padding(4.dp)
            .clip(CircleShape)
            .background(
                when {
                    isSelected -> MaterialTheme.colorScheme.primary
                    isToday && inMonth -> MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                    else -> Color.Transparent
                }
            )
            .clickable(enabled = inMonth, onClick = { onClick(day) }),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = day.date.day.toString(),
                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                color = when {
                    isSelected -> MaterialTheme.colorScheme.onPrimary
                    inMonth -> MaterialTheme.colorScheme.onSurface
                    else -> Color.Gray.copy(alpha = 0.6f)
                }
            )
            // Dot under days that have events.
            Box(
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            !hasEvent || !inMonth -> Color.Transparent
                            isSelected -> MaterialTheme.colorScheme.onPrimary
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
            )
        }
    }
}

@Composable
private fun DaysOfWeekTitle(daysOfWeek: List<DayOfWeek>) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        for (dayOfWeek in daysOfWeek) {
            Text(
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                text = AppDates.shortDayName(dayOfWeek),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun CalendarTitle(
    modifier: Modifier,
    currentMonth: YearMonth,
    goToPrevious: () -> Unit,
    goToNext: () -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = goToPrevious, modifier = Modifier.size(40.dp)) {
            Icon(imageVector = Icons.Default.ChevronLeft, contentDescription = "Previous Month")
        }
        Text(
            modifier = Modifier.weight(1f),
            text = AppDates.formatMonthYear(currentMonth),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        IconButton(onClick = goToNext, modifier = Modifier.size(40.dp)) {
            Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Next Month")
        }
    }
}

@Composable
fun EventItem(
    event: Event,
    dateLabel: String?,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onClick: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(width = 4.dp, height = 36.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (dateLabel != null) {
                    Text(dateLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
                Text(event.title, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (event.description.isNotBlank()) {
                    Text(
                        event.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isAdmin) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit event")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete event", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
