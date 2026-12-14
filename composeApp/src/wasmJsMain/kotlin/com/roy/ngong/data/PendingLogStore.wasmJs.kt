package com.roy.ngong.data

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json

/**
 * The web version keeps waiting entries in the browser's local storage (as JSON), so they
 * survive closing the tab. Clearing the browser's website data removes them.
 */
private object LocalStoragePendingLogStore : PendingLogStore {
    private const val KEY = "pending_logs"
    private val settings: Settings by lazy { Settings() }
    private val json = Json { ignoreUnknownKeys = true }

    private val state = MutableStateFlow(read())
    override val logs: Flow<List<ClassSessionLog>> = state.asStateFlow()

    private fun read(): List<ClassSessionLog> =
        runCatching { json.decodeFromString<List<ClassSessionLog>>(settings.getString(KEY, "[]")) }
            .getOrDefault(emptyList())
            .sortedByDescending { it.submittedAt }

    private fun write(list: List<ClassSessionLog>) {
        val sorted = list.sortedByDescending { it.submittedAt }
        settings.putString(KEY, json.encodeToString(sorted))
        state.value = sorted
    }

    override suspend fun save(log: ClassSessionLog) = write(state.value.filterNot { it.id == log.id } + log)
    override suspend fun delete(log: ClassSessionLog) = write(state.value.filterNot { it.id == log.id })
}

actual fun createPendingLogStore(): PendingLogStore = LocalStoragePendingLogStore
