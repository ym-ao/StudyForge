package com.studyforge.app.data

import androidx.room.withTransaction

/**
 * Database-backed Study Log access. Pages use a deterministic (occurredAt,id) keyset;
 * export pins a high-water mark so concurrent new failures cannot shift or duplicate rows.
 */
data class StudyLogPageSnapshot(
    val rows: List<StudyFailureLogEntity>,
    val totalCount: Int,
    val unreadCount: Int,
    val openCount: Int,
    val resolvedCount: Int,
    val upperBound: StudyLogCursor?
)

class StudyLogRepository(private val dao: StudyDao, private val database: StudyDatabase? = null) {
    suspend fun loadPage(
        filter: StudyLogQuery,
        cursor: StudyLogCursor? = null,
        limit: Int = DEFAULT_PAGE_SIZE,
        upperBound: StudyLogCursor? = null
    ): List<StudyFailureLogEntity> = dao.loadStudyFailureLogPage(
        StudyLogQuerySql.page(filter, cursor, limit, upperBound)
    )

    suspend fun count(filter: StudyLogQuery): Int = dao.countStudyFailureLogs(StudyLogQuerySql.count(filter))

    /** Captures count, high-water tuple and first page from one consistent Room read snapshot. */
    suspend fun loadInitialSnapshot(filter: StudyLogQuery, limit: Int = DEFAULT_PAGE_SIZE): StudyLogPageSnapshot {
        suspend fun readSnapshot(): StudyLogPageSnapshot {
            val highWater = dao.getStudyFailureLogHighWaterMark()
            val count = count(filter)
            val unread = count(filter.copy(unreadOnly = true))
            val open = count(filter.copy(resolution = "open"))
            val resolved = count(filter.copy(resolution = "resolved"))
            val rows = loadPage(filter, null, limit, highWater)
            return StudyLogPageSnapshot(rows, count, unread, open, resolved, highWater)
        }
        val owner = database
        return if (owner == null) readSnapshot() else owner.withTransaction { readSnapshot() }
    }

    suspend fun markMatchingRead(filter: StudyLogQuery, read: Boolean): Int =
        executeBulkUpdate(StudyLogQuerySql.bulkUpdate(filter, "isRead", read))

    suspend fun markMatchingResolved(filter: StudyLogQuery, resolved: Boolean): Int =
        executeBulkUpdate(
            if (resolved) StudyLogQuerySql.bulkResolve(filter)
            else StudyLogQuerySql.bulkUpdate(filter, "isResolved", false)
        )

    /**
     * Room's @RawQuery result adapter is intended for row projections. Execute mutation
     * statements through SQLiteStatement so callers receive SQLite's affected-row count
     * rather than a cursor-derived zero. Keep the complete bound query and transaction.
     */
    private suspend fun executeBulkUpdate(query: androidx.sqlite.db.SupportSQLiteQuery): Int {
        val owner = database
        if (owner == null) return dao.updateStudyFailureLogs(query)
        return owner.withTransaction {
            val statement = owner.openHelper.writableDatabase.compileStatement(query.sql)
            try {
                query.bindTo(statement)
                statement.executeUpdateDelete()
            } finally {
                statement.close()
            }
        }
    }

    suspend fun loadIncident(questionId: String, category: String): List<StudyFailureLogEntity> =
        dao.getStudyFailureIncidentHistory(questionId, category)

    /**
     * Complete matching export in bounded chunks. The consumer can append/write each chunk
     * without retaining the complete history in memory. A high-water tuple excludes ordinary
     * later-timestamp inserts from the export snapshot; backdated concurrent inserts are handled
     * by the caller's transaction/snapshot policy during UI integration.
     */
    suspend fun forEachExportPage(
        filter: StudyLogQuery,
        pageSize: Int = DEFAULT_PAGE_SIZE,
        consume: suspend (List<StudyFailureLogEntity>) -> Unit
    ) {
        suspend fun readSnapshot() {
            val stableFilter = filter
            val boundedPageSize = pageSize.coerceIn(1, 500)
            val highWater = dao.getStudyFailureLogHighWaterMark() ?: return
            var cursor: StudyLogCursor? = null
            while (true) {
                val page = loadPage(stableFilter, cursor, boundedPageSize, highWater)
                if (page.isEmpty()) break
                consume(page)
                val last = page.last()
                cursor = StudyLogCursor(last.occurredAt, last.id)
                if (page.size < boundedPageSize) break
            }
        }
        // A Room read transaction pins one SQLite snapshot for the entire export. The high-water
        // tuple still bounds the keyset, while the transaction also excludes backdated concurrent
        // inserts and state changes from leaking into later chunks.
        val owner = database
        if (owner == null) readSnapshot() else owner.withTransaction { readSnapshot() }
    }

    companion object { const val DEFAULT_PAGE_SIZE = 50 }
}
