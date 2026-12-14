package com.roy.ngong.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.roy.ngong.data.SundayResourceInventory
import com.roy.ngong.ui.components.BrandTopBar
import com.roy.ngong.ui.components.DatePickerField
import com.roy.ngong.ui.components.NumberStepperField
import com.roy.ngong.ui.components.PrimaryButton
import com.roy.ngong.ui.components.SectionLabel
import com.roy.ngong.ui.resource.viewmodel.ResourceViewModel
import com.roy.ngong.util.AppDates
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminInventoryScreen(
    resourceViewModel: ResourceViewModel,
    authViewModel: AuthViewModel,
    onNavigateBack: () -> Unit
) {
    var dateString by remember { mutableStateOf(AppDates.todayIso()) }
    var biscuitBoxes by remember { mutableStateOf<Int?>(null) }
    var printingReams by remember { mutableStateOf<Int?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val inventoryRecords by resourceViewModel.inventoryRecords.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        resourceViewModel.startListeningForInventory()
    }

    // Records for the date already picked (saving again replaces that day's record).
    val existingForDate = inventoryRecords.firstOrNull { it.date == dateString }

    Scaffold(
        topBar = { BrandTopBar(title = "Sunday Inventory", onBack = onNavigateBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Record Sunday supplies", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        DatePickerField(label = "Date", isoDate = dateString, onDateChange = { dateString = it })
                        if (existingForDate != null) {
                            Text(
                                "Already recorded for this date (${existingForDate.biscuitBoxes} boxes, ${existingForDate.printingReams} reams). Saving will replace it.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        NumberStepperField(label = "Biscuit boxes", value = biscuitBoxes, onValueChange = { biscuitBoxes = it })
                        NumberStepperField(label = "Printing reams", value = printingReams, onValueChange = { printingReams = it })

                        PrimaryButton(
                            text = if (isSaving) "Saving…" else "Save record",
                            enabled = biscuitBoxes != null && printingReams != null && !isSaving,
                            onClick = {
                                val record = SundayResourceInventory(
                                    date = dateString,
                                    biscuitBoxes = biscuitBoxes ?: 0,
                                    printingReams = printingReams ?: 0,
                                    recordedBy = authViewModel.currentUser?.email ?: "Unknown Admin"
                                )
                                isSaving = true
                                resourceViewModel.saveInventoryRecord(
                                    record,
                                    onSuccess = {
                                        isSaving = false
                                        biscuitBoxes = null
                                        printingReams = null
                                        scope.launch { snackbarHostState.showSnackbar("Inventory saved") }
                                    },
                                    onFailure = { e ->
                                        isSaving = false
                                        scope.launch { snackbarHostState.showSnackbar("Couldn't save: ${e.message}") }
                                    }
                                )
                            }
                        )
                    }
                }
            }

            if (inventoryRecords.isNotEmpty()) {
                item {
                    val recent = inventoryRecords.take(4)
                    Text(
                        "Last ${recent.size} records: ${recent.sumOf { it.biscuitBoxes }} biscuit boxes · ${recent.sumOf { it.printingReams }} reams",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
                item { SectionLabel("Previous records") }
                items(inventoryRecords, key = { it.date }) { record ->
                    InventoryRecordItem(record)
                }
            } else {
                item {
                    Row(Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Inventory, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("No records yet", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryRecordItem(record: SundayResourceInventory) {
    val displayDate = AppDates.parseIsoOrNull(record.date)?.let { AppDates.formatShort(it) } ?: record.date
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(displayDate, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "By ${record.recordedBy.substringBefore("@")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${record.biscuitBoxes} biscuit boxes", style = MaterialTheme.typography.bodyMedium)
                Text("${record.printingReams} printing reams", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
