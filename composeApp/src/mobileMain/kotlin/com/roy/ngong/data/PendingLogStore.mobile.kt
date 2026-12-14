package com.roy.ngong.data

import kotlinx.coroutines.flow.Flow

/** Android and iPhone keep waiting entries in the Room database, exactly as before. */
private class RoomPendingLogStore(private val dao: PendingLogDao) : PendingLogStore {
    override val logs: Flow<List<ClassSessionLog>> = dao.getAllPendingLogs()
    override suspend fun save(log: ClassSessionLog) = dao.insertOrUpdateLog(log)
    override suspend fun delete(log: ClassSessionLog) = dao.deleteLog(log)
}

actual fun createPendingLogStore(): PendingLogStore =
    RoomPendingLogStore(AppDatabase.getDatabase().pendingLogDao())
