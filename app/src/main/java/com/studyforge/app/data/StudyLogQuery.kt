package com.studyforge.app.data

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery

/** Database-side Study Log filters. Null bounds/categories mean no restriction. */
data class StudyLogQuery(
    val resolution: String = "all", // all | open | resolved
    val unreadOnly: Boolean = false,
    val category: String? = null,
    val startInclusive: Long? = null,
    val endExclusive: Long? = null,
    val search: String = "",
    val oldestFirst: Boolean = false
)

data class StudyLogCursor(val occurredAt: Long, val id: String)

data class StudyLogAggregate(
    val total: Int,
    val unread: Int,
    val resolved: Int,
    val unresolved: Int
)

data class StudyLogCategoryCount(val category: String, val count: Int)

data class StudyLogRecurringCount(
    val questionId: String,
    val questionPrompt: String,
    val failureCount: Int,
    val latestOccurrence: Long
)

data class StudyLogIncidentSummary(
    val questionId: String,
    val failureCategory: String,
    val questionPrompt: String,
    val failureCount: Int,
    val firstOccurredAt: Long,
    val lastOccurredAt: Long,
    val unresolvedCount: Int,
    val resolvedCount: Int
)

data class StudyLogTrendDay(val dayIndex: Long, val count: Int)
data class StudyLogCategoryTrendDay(val category: String, val dayIndex: Long, val count: Int)

/** Builds bound-parameter SQL; user-entered search text is never interpolated into SQL. */
object StudyLogQuerySql {
    private data class Where(val sql: String, val args: MutableList<Any?>)

    private fun where(filter: StudyLogQuery, cursor: StudyLogCursor? = null, upperBound: StudyLogCursor? = null): Where {
        require(filter.resolution in setOf("all", "open", "resolved")) { "Unsupported Study Log resolution filter" }
        val clauses = mutableListOf<String>()
        val args = mutableListOf<Any?>()
        when (filter.resolution) {
            "open" -> clauses += "isResolved = 0"
            "resolved" -> clauses += "isResolved = 1"
        }
        if (filter.unreadOnly) clauses += "isRead = 0"
        filter.category?.let { clauses += "failureCategory = ?"; args += it }
        filter.startInclusive?.let { clauses += "occurredAt >= ?"; args += it }
        filter.endExclusive?.let { clauses += "occurredAt < ?"; args += it }
        val term = filter.search.trim()
        if (term.isNotEmpty()) {
            val pattern = "%${term.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_")}%"
            clauses += "(questionId LIKE ? ESCAPE '\\' COLLATE NOCASE OR questionPrompt LIKE ? ESCAPE '\\' COLLATE NOCASE OR questionType LIKE ? ESCAPE '\\' COLLATE NOCASE OR subject LIKE ? ESCAPE '\\' COLLATE NOCASE OR chapter LIKE ? ESCAPE '\\' COLLATE NOCASE OR failureCategory LIKE ? ESCAPE '\\' COLLATE NOCASE OR message LIKE ? ESCAPE '\\' COLLATE NOCASE)"
            repeat(7) { args += pattern }
        }
        cursor?.let {
            clauses += if (filter.oldestFirst) {
                "(occurredAt > ? OR (occurredAt = ? AND id > ?))"
            } else {
                "(occurredAt < ? OR (occurredAt = ? AND id < ?))"
            }
            args += it.occurredAt
            args += it.occurredAt
            args += it.id
        }
        upperBound?.let {
            clauses += "(occurredAt < ? OR (occurredAt = ? AND id <= ?))"
            args += it.occurredAt
            args += it.occurredAt
            args += it.id
        }
        return Where(if (clauses.isEmpty()) "" else clauses.joinToString(" AND ", prefix = " WHERE "), args)
    }

    fun page(filter: StudyLogQuery, cursor: StudyLogCursor?, limit: Int, upperBound: StudyLogCursor? = null): SupportSQLiteQuery {
        val boundedLimit = limit.coerceIn(1, 500)
        val where = where(filter, cursor, upperBound)
        val direction = if (filter.oldestFirst) "ASC" else "DESC"
        return SimpleSQLiteQuery(
            "SELECT * FROM study_failure_logs${where.sql} ORDER BY occurredAt $direction, id $direction LIMIT ?",
            (where.args + boundedLimit).toTypedArray()
        )
    }

    fun count(filter: StudyLogQuery): SupportSQLiteQuery {
        val where = where(filter)
        return SimpleSQLiteQuery("SELECT COUNT(*) FROM study_failure_logs${where.sql}", where.args.toTypedArray())
    }

    fun bulkUpdate(filter: StudyLogQuery, column: String, value: Boolean): SupportSQLiteQuery {
        require(column in setOf("isRead", "isResolved")) { "Unsupported Study Log bulk-update field" }
        val where = where(filter)
        return SimpleSQLiteQuery(
            "UPDATE study_failure_logs SET $column = ?${where.sql}",
            (listOf(if (value) 1 else 0) + where.args).toTypedArray()
        )
    }

    /** Resolve and mark read in one statement so the filter is evaluated against the pre-update rows. */
    fun bulkResolve(filter: StudyLogQuery): SupportSQLiteQuery {
        val where = where(filter)
        return SimpleSQLiteQuery("UPDATE study_failure_logs SET isResolved = 1, isRead = 1${where.sql}", where.args.toTypedArray())
    }
}
