package com.roy.ngong.ui.resource

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roy.ngong.data.ChurchOptions
import com.roy.ngong.data.ClassSessionLog
import com.roy.ngong.platform.AppSettings
import com.roy.ngong.ui.admin.AuthViewModel
import com.roy.ngong.ui.components.BrandTopBar
import com.roy.ngong.ui.components.ChoiceChips
import com.roy.ngong.ui.components.DatePickerField
import com.roy.ngong.ui.components.NumberStepperField
import com.roy.ngong.ui.components.PrimaryButton
import com.roy.ngong.ui.components.SectionLabel
import com.roy.ngong.ui.pending.PendingSubmissionsViewModel
import com.roy.ngong.util.AppDates
import kotlinx.coroutines.launch
import kotlin.uuid.Uuid

/**
 * Form for one class session. Saves to the phone first ("pending"); the entry is sent
 * to the database from the Entries screen, exactly as before.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ResourceEntryScreen(
    modifier: Modifier = Modifier,
    pendingViewModel: PendingSubmissionsViewModel,
    authViewModel: AuthViewModel,
    snackbarHostState: SnackbarHostState,
    onNavigateBack: () -> Unit,
    onOpenPending: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val nickname by authViewModel.nickname.collectAsState()

    // Service and class start from the last ones used on this phone.
    var serviceName by rememberSaveable { mutableStateOf(AppSettings.lastService) }
    var className by rememberSaveable { mutableStateOf(AppSettings.lastClass) }
    var teacherNames by rememberSaveable { mutableStateOf("") }
    var teacherHelpers by rememberSaveable { mutableStateOf("") }
    var attendeeCount by rememberSaveable { mutableStateOf<Int?>(null) }
    var sessionDateString by rememberSaveable { mutableStateOf(AppDates.todayIso()) }
    var submittedBy by rememberSaveable { mutableStateOf("") }

    // Fill "Submitted By" from the profile name (once it's known), unless already typed.
    LaunchedEffect(nickname) {
        if (submittedBy.isBlank() && nickname.isNotBlank()) submittedBy = nickname
    }

    var recentTeachers by remember { mutableStateOf(AppSettings.recentTeachers) }
    var recentHelpers by remember { mutableStateOf(AppSettings.recentHelpers) }

    var serviceNameError by rememberSaveable { mutableStateOf<String?>(null) }
    var sessionDateError by rememberSaveable { mutableStateOf<String?>(null) }
    var classNameError by rememberSaveable { mutableStateOf<String?>(null) }
    var attendeeCountError by rememberSaveable { mutableStateOf<String?>(null) }
    var submittedByError by rememberSaveable { mutableStateOf<String?>(null) }

    fun splitNames(text: String) = text.split(',').map { it.trim() }.filter { it.isNotEmpty() }

    /** Adds [name] to a comma-separated list if it isn't there yet. */
    fun addName(current: String, name: String): String {
        val names = splitNames(current)
        return if (names.any { it.equals(name, ignoreCase = true) }) current else (names + name).joinToString(", ")
    }

    // After saving, keep service and date (often several classes per service) and clear the rest.
    fun clearForm() {
        className = ""
        teacherNames = ""
        teacherHelpers = ""
        attendeeCount = null
        serviceNameError = null
        sessionDateError = null
        classNameError = null
        attendeeCountError = null
        submittedByError = null
    }

    fun validateFields(): Boolean {
        serviceNameError = if (serviceName.isBlank()) "Pick a service" else null
        sessionDateError = if (AppDates.parseIsoOrNull(sessionDateString) == null) "Pick a date" else null
        classNameError = if (className.isBlank()) "Pick a class" else null
        attendeeCountError = if (attendeeCount == null) "Enter the number of attendees" else null
        submittedByError = if (submittedBy.isBlank()) "Enter your name" else null

        return serviceNameError == null &&
                sessionDateError == null &&
                classNameError == null &&
                attendeeCountError == null &&
                submittedByError == null
    }

    Scaffold(
        topBar = { BrandTopBar(title = "New Entry", onBack = onNavigateBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = modifier
                .padding(paddingValues)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FormCard {
                SectionLabel("Service")
                ChoiceChips(
                    options = ChurchOptions.services,
                    selected = serviceName,
                    onSelect = { serviceName = it; serviceNameError = null }
                )
                ErrorText(serviceNameError)

                Spacer(Modifier.height(6.dp))
                DatePickerField(
                    label = "Date",
                    isoDate = sessionDateString,
                    onDateChange = { sessionDateString = it; sessionDateError = null },
                    isError = sessionDateError != null
                )
                ErrorText(sessionDateError)
            }

            FormCard {
                SectionLabel("Class / group")
                ChoiceChips(
                    options = ChurchOptions.classes,
                    selected = className,
                    onSelect = { className = it; classNameError = null }
                )
                ErrorText(classNameError)
            }

            FormCard {
                SectionLabel("Teachers")
                OutlinedTextField(
                    value = teacherNames,
                    onValueChange = { teacherNames = it },
                    label = { Text("Teacher(s)") },
                    placeholder = { Text("e.g., Jane Doe, John Smith") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                RecentNames(recentTeachers, current = teacherNames) { teacherNames = addName(teacherNames, it) }

                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = teacherHelpers,
                    onValueChange = { teacherHelpers = it },
                    label = { Text("Helper(s)") },
                    placeholder = { Text("e.g., Helper One, Helper Two") },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                RecentNames(recentHelpers, current = teacherHelpers) { teacherHelpers = addName(teacherHelpers, it) }
            }

            FormCard {
                SectionLabel("Attendance")
                NumberStepperField(
                    label = "Children present",
                    value = attendeeCount,
                    onValueChange = { attendeeCount = it; attendeeCountError = null },
                    isError = attendeeCountError != null
                )
                ErrorText(attendeeCountError)

                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = submittedBy,
                    onValueChange = { submittedBy = it; submittedByError = null },
                    label = { Text("Submitted by") },
                    placeholder = { Text("Your name") },
                    singleLine = true,
                    isError = submittedByError != null,
                    shape = RoundedCornerShape(16.dp),
                    supportingText = if (nickname.isBlank()) {
                        { Text("Tip: set your name in Profile to fill this in automatically.") }
                    } else null,
                    modifier = Modifier.fillMaxWidth()
                )
                ErrorText(submittedByError)
            }

            Spacer(Modifier.height(4.dp))

            PrimaryButton(
                text = "Save for review",
                onClick = {
                    if (validateFields()) {
                        val teachers = splitNames(teacherNames)
                        val helpers = splitNames(teacherHelpers)
                        val newLogEntry = ClassSessionLog(
                            id = Uuid.random().toString(),
                            serviceName = serviceName,
                            sessionDate = AppDates.isoToInstantOrNull(sessionDateString),
                            className = className,
                            teacherNames = teachers,
                            teacherHelpers = helpers,
                            attendeeCount = attendeeCount ?: 0,
                            submittedBy = submittedBy.trim(),
                            submittedAt = AppDates.now()
                        )

                        pendingViewModel.saveLogLocally(newLogEntry)

                        // Remember choices to speed up the next entry.
                        AppSettings.lastService = serviceName
                        AppSettings.lastClass = className
                        AppSettings.rememberTeachers(teachers)
                        AppSettings.rememberHelpers(helpers)
                        recentTeachers = AppSettings.recentTeachers
                        recentHelpers = AppSettings.recentHelpers

                        val savedClass = className
                        clearForm()
                        scope.launch {
                            val result = snackbarHostState.showSnackbar(
                                message = "$savedClass saved for review",
                                actionLabel = "Review",
                                duration = SnackbarDuration.Short
                            )
                            if (result == SnackbarResult.ActionPerformed) onOpenPending()
                        }
                    }
                }
            )

            Text(
                "Entries are kept on this phone until you submit them from Entries, so you can save even without internet.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FormCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) {
        Text(
            text = message,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

/** Recently used names as tappable chips (names already in the field are hidden). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecentNames(names: List<String>, current: String, onPick: (String) -> Unit) {
    val already = current.split(',').map { it.trim().lowercase() }.toSet()
    val suggestions = names.filter { it.lowercase() !in already }.take(6)
    if (suggestions.isEmpty()) return
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        suggestions.forEach { name ->
            SuggestionChip(
                onClick = { onPick(name) },
                label = { Text(name) },
                icon = { Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(16.dp)) }
            )
        }
    }
}
