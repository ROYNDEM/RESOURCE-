package com.roy.ngong.ui.pending

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.roy.ngong.data.ClassSessionLog
import com.roy.ngong.data.PendingLogStore
import com.roy.ngong.data.createPendingLogStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * Entries saved on this device and waiting to be submitted.
 * Storage differs per platform (Room on phones, browser storage on the web); see PendingLogStore.
 */
class PendingSubmissionsViewModel(
    private val store: PendingLogStore = createPendingLogStore()
) : ViewModel() {

    // Updates automatically whenever an entry is saved, changed or removed.
    val pendingLogs: Flow<List<ClassSessionLog>> = store.logs

    /** Saves (or replaces) an entry on this device. */
    fun saveLogLocally(log: ClassSessionLog) = viewModelScope.launch {
        store.save(log)
    }

    /** Removes an entry from this device. */
    fun deleteLog(log: ClassSessionLog) = viewModelScope.launch {
        store.delete(log)
    }
}
