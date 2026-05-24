package com.app.docservice.auth.repository

import com.app.docservice.auth.model.User
import com.app.docservice.database.schema.UsersTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.Instant
import java.util.UUID

class UserRepository {
    fun existsByEmail(email: String): Boolean = transaction {
        UsersTable.select { UsersTable.email eq email }.any()
    }

    fun findByEmail(email: String): User? = transaction {
        UsersTable.select { UsersTable.email eq email }
            .map(::rowToUser)
            .singleOrNull()
    }

    fun findById(id: UUID): User? = transaction {
        UsersTable.select { UsersTable.id eq id }
            .map(::rowToUser)
            .singleOrNull()
    }

    fun save(user: User): User = transaction {
        UsersTable.insert {
            it[id] = user.id
            it[email] = user.email
            it[passwordHash] = user.passwordHash
            it[fullName] = user.fullName
            it[phone] = user.phone
            it[role] = user.role
            it[isVerified] = user.isVerified
            it[registeredAt] = user.registeredAt
            it[updatedAt] = user.updatedAt
        }
        user
    }

    fun updatePhone(userId: UUID, phone: String): Unit = transaction {
        UsersTable.update({ UsersTable.id eq userId }) {
            it[UsersTable.phone] = phone
            it[updatedAt] = Instant.now()
        }
    }

    private fun rowToUser(row: ResultRow) = User(
        id = row[UsersTable.id],
        email = row[UsersTable.email],
        passwordHash = row[UsersTable.passwordHash],
        fullName = row[UsersTable.fullName],
        phone = row[UsersTable.phone],
        role = row[UsersTable.role],
        isVerified = row[UsersTable.isVerified],
        registeredAt = row[UsersTable.registeredAt],
        updatedAt = row[UsersTable.updatedAt]
    )
}
