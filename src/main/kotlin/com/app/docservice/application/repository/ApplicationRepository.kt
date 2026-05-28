package com.app.docservice.application.repository

import com.app.docservice.application.model.Application
import com.app.docservice.database.schema.ApplicationsTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SortOrder
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.Instant
import java.util.UUID

class ApplicationRepository {
    fun save(application: Application): Application = transaction {
        ApplicationsTable.insert {
            it[id] = application.id
            it[userId] = application.userId
            it[fullName] = application.fullName
            it[email] = application.email
            it[phone] = application.phone
            it[submissionReason] = application.submissionReason
            it[additionalInfo] = application.additionalInfo
            it[status] = application.status
            it[rejectionReason] = application.rejectionReason
            it[reviewedBy] = application.reviewedBy
            it[createdAt] = application.createdAt
            it[updatedAt] = application.updatedAt
            it[reviewedAt] = application.reviewedAt
        }
        application
    }

    fun update(application: Application): Application = transaction {
        ApplicationsTable.update({ ApplicationsTable.id eq application.id }) {
            it[fullName] = application.fullName
            it[email] = application.email
            it[phone] = application.phone
            it[submissionReason] = application.submissionReason
            it[additionalInfo] = application.additionalInfo
            it[status] = application.status
            it[rejectionReason] = application.rejectionReason
            it[reviewedBy] = application.reviewedBy
            it[updatedAt] = application.updatedAt
            it[reviewedAt] = application.reviewedAt
        }
        application
    }

    fun findById(id: UUID): Application? = transaction {
        ApplicationsTable.select { ApplicationsTable.id eq id }
            .map(::rowToApplication)
            .singleOrNull()
    }

    fun findByUserId(
        userId: UUID,
        page: Int,
        size: Int,
        status: String? = null
    ): Pair<List<Application>, Long> = transaction {
        val query = if (status != null) {
            ApplicationsTable.select {
                (ApplicationsTable.userId eq userId) and (ApplicationsTable.status eq status)
            }
        } else {
            ApplicationsTable.select { ApplicationsTable.userId eq userId }
        }

        val total = query.count()
        val items = query
            .orderBy(ApplicationsTable.createdAt to SortOrder.DESC)
            .limit(size, offset = (page * size).toLong())
            .map(::rowToApplication)

        items to total
    }

    fun findAll(
        page: Int,
        size: Int,
        status: String? = null
    ): Pair<List<Application>, Long> = transaction {
        val query = if (status != null) {
            ApplicationsTable.select { ApplicationsTable.status eq status }
        } else {
            ApplicationsTable.selectAll()
        }

        val total = query.count()
        val items = query
            .orderBy(ApplicationsTable.createdAt to SortOrder.DESC)
            .limit(size, offset = (page * size).toLong())
            .map(::rowToApplication)

        items to total
    }

    fun delete(id: UUID): Unit = transaction {
        ApplicationsTable.deleteWhere { ApplicationsTable.id eq id }
    }

    private fun rowToApplication(row: ResultRow) = Application(
        id = row[ApplicationsTable.id],
        userId = row[ApplicationsTable.userId],
        fullName = row[ApplicationsTable.fullName],
        email = row[ApplicationsTable.email],
        phone = row[ApplicationsTable.phone],
        submissionReason = row[ApplicationsTable.submissionReason],
        additionalInfo = row[ApplicationsTable.additionalInfo],
        status = row[ApplicationsTable.status],
        rejectionReason = row[ApplicationsTable.rejectionReason],
        reviewedBy = row[ApplicationsTable.reviewedBy],
        createdAt = row[ApplicationsTable.createdAt],
        updatedAt = row[ApplicationsTable.updatedAt],
        reviewedAt = row[ApplicationsTable.reviewedAt]
    )
}
