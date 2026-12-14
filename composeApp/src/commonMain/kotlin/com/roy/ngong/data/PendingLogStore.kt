package com.roy.ngong.data

import kotlinx.coroutines.flow.Flow

/**
 * Where entries wait on this device until they're submitted.
 * - Android / iPhone: the Room database (same file as before, see mobileMain).
 * - Web: the browser's local storage (see wasmJsMain).
 */
interface PendingLogStore {
    /** All waiting entries, newest first; updates whenever they change. */
    val logs: Flow<List<ClassSessionLog>>
    suspend fun save(log: ClassSessionLog)
    suspend fun delete(log: ClassSessionLog)
}

expect fun createPendingLogStore(): PendingLogStore
