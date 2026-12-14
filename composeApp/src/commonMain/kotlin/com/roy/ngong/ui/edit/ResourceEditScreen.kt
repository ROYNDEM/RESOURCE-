package com.roy.ngong.ui.edit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roy.ngong.data.ClassSessionLog
import com.roy.ngong.ui.components.BrandTopBar
import com.roy.ngong.ui.components.EmptyState
import com.roy.ngong.ui.components.NumberStepperField
import com.roy.ngong.ui.pending.PendingSubmissionsViewModel
import com.roy.ngong.ui.resource.viewmodel.ResourceViewModel
import com.roy.ngong.util.AppDates
import kotlinx.coroutines.launch

/**
 * Entries saved on this phone, waiting to be checked and submitted to the database.
 * Submitting works exactly as before: save to Firestore, then remove from the phone.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResourceEditScreen(
    pendingViewModel: PendingSubmissionsViewModel,
    resourceViewModel: ResourceViewModel,
    snackbarHostState: SnackbarHostState,
    onAddEntry: () -> Unit,
    onNavigateBack: (() -> Unit)? = null
) {
    val pendingLogs by pendingViewModel.pendingLogs.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var currentlyExpandedId by remember { mutableStateOf<String?>(null) }
    var confirmSubmitAll by remember { mutableStateOf(false) }

    fun submit(log: ClassSessionLog) {
        resourceViewModel.saveResourceEntry(log)
        pendingViewModel.deleteLog(log)
    }

    Scaffold(
        topBar = { BrandTopBar(title = "Entries", onBack = onNavigateBack) },
        floatingActionButton = {
            if (pendingLogs.isNotEmpty()) {
                FloatingActionButton(
                    onClick = onAddEntry,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) { Icon(Icons.Default.Add, contentDescription = "New entry") }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        if (pendingLogs.isEmpty()) {
            EmptyState(
                icon = Icons.Default.DoneAll,
                title = "All caught up",
                message = "No entries are waiting. Entries you save appear here until you submit them.",
                actionLabel = "New entry",
                onAction = onAddEntry,
                modifier = Modifier.padding(paddingValues)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    SubmitAllCard(
                        count = pendingLogs.size,
                        totalChildren = pendingLogs.sumOf { it.attendeeCount },
                        onSubmitAll = { confirmSubmitAll = true }
                    )
                }
                items(pendingLogs, key = { it.id }) { log ->
                    PendingEntryCard(
                        log = log,
                        isExpanded = currentlyExpandedId == log.id,
                        onExpand = {
                            currentlyExpandedId = if (currentlyExpandedId == log.id) null else log.id
                        },
                        onUpdate = { updatedLog ->
                            pendingViewModel.saveLogLocally(updatedLog)
                            currentlyExpandedId = null
                            scope.launch { snackbarHostState.showSnackbar("Changes saved") }
                        },
                        onSubmit = { finalLog ->
                            submit(finalLog)
                            scope.launch { snackbarHostState.showSnackbar("${finalLog.className} submitted") }
                        },
                        onDelete = { logToDelete ->
                            pendingViewModel.deleteLog(logToDelete)
                            scope.launch {
                                val result = snackbarHostState.showSnackbar(
                                    message = "${logToDelete.className} deleted",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Long
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    pendingViewModel.saveLogLocally(logToDelete)
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    if (confirmSubmitAll) {
        AlertDialog(
            onDismissRequest = { confirmSubmitAll = false },
            icon = { Icon(Icons.Default.CloudUpload, contentDescription = null) },
            title = { Text("Submit all entries?") },
            text = { Text("${pendingLogs.size} entries will be sent to the database and removed from this phone.") },
            confirmButton = {
                TextButton(onClick = {
                    val toSubmit = pendingLogs.toList()
                    toSubmit.forEach { submit(it) }
                    confirmSubmitAll = false
                    scope.launch { snackbarHostState.showSnackbar("${toSubmit.size} entries submitted") }
                }) { Text("Submit all") }
            },
            dismissButton = { TextButton(onClick = { confirmSubmitAll = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SubmitAllCard(count: Int, totalChildren: Int, onSubmitAll: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    if (count == 1) "1 entry on this phone" else "$count entries on this phone",
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "$totalChildren children in total · not yet submitted",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            Button(onClick = onSubmitAll, shape = RoundedCornerShape(20.dp)) { Text("Submit all") }
        }
    }
}

@Composable
private fun PendingEntryCard(
    log: ClassSessionLog,
    isExpanded: Boolean,
    onExpand: () -> Unit,
    onUpdate: (ClassSessionLog) -> Unit,
    onSubmit: (ClassSessionLog) -> Unit,
    onDelete: (ClassSessionLog) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onExpand)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(log.className, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    val formattedDate = log.sessionDate?.let {
                        AppDates.formatShort(AppDates.instantToLocalDate(it))
                    } ?: "No date"
                    Text(
                        "${log.serviceName} · $formattedDate",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Attendee count pill
                Box(
                    Modifier
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        "${log.attendeeCount}",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse" else "Expand"
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                EditableLogContent(log = log, onUpdate = onUpdate, onSubmit = onSubmit, onDelete = onDelete)
            }
        }
    }
}

@Composable
private fun EditableLogContent(
    log: ClassSessionLog,
    onUpdate: (ClassSessionLog) -> Unit,
    onSubmit: (ClassSessionLog) -> Unit,
    onDelete: (ClassSessionLog) -> Unit
) {
    var teacherNames by remember(log.id) { mutableStateOf(log.teacherNames.joinToString(", ")) }
    var teacherHelpers by remember(log.id) { mutableStateOf(log.teacherHelpers.joinToString(", ")) }
    var attendeeCount by remember(log.id) { mutableStateOf<Int?>(log.attendeeCount) }
    var submittedBy by remember(log.id) { mutableStateOf(log.submittedBy) }
    var isSubmitting by remember { mutableStateOf(false) }

    fun buildUpdatedLog(): ClassSessionLog {
        return log.copy(
            teacherNames = teacherNames.split(',').map { it.trim() }.filter { it.isNotEmpty() },
            teacherHelpers = teacherHelpers.split(',').map { it.trim() }.filter { it.isNotEmpty() },
            attendeeCount = attendeeCount ?: 0,
            submittedBy = submittedBy
        )
    }

    Column(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(modifier = Modifier.padding(bottom = 6.dp))
        OutlinedTextField(
            value = teacherNames,
            onValueChange = { teacherNames = it },
            label = { Text("Teacher(s)") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = teacherHelpers,
            onValueChange = { teacherHelpers = it },
            label = { Text("Helper(s)") },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )
        NumberStepperField(
            label = "Children present",
            value = attendeeCount,
            onValueChange = { attendeeCount = it }
        )
        OutlinedTextField(
            value = submittedBy,
            onValueChange = { submittedBy = it },
            label = { Text("Submitted by") },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = { onDelete(log) },
                enabled = !isSubmitting,
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Delete") }
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = { onUpdate(buildUpdatedLog()) }, enabled = !isSubmitting) {
                Text("Save")
            }
            Button(
                onClick = {
                    isSubmitting = true
                    onSubmit(buildUpdatedLog())
                },
                enabled = !isSubmitting
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Submit")
                }
            }
        }
    }
}
