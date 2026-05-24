package com.app.docservice.auth.repository

import com.app.docservice.auth.model.RefreshToken
import com.app.docservice.database.schema.RefreshTokensTable
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.SqlExpressionBuilder.greater
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.select
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import java.time.Instant
import java.util.UUID

class RefreshTokenRepository {
    fun save(token: RefreshToken): RefreshToken = transaction {
        RefreshTokensTable.insert {
            it[id] = token.id
            it[userId] = token.userId
            it[tokenHash] = token.tokenHash
            it[expiresAt] = token.expiresAt
            it[createdAt] = token.createdAt
            it[isRevoked] = token.isRevoked
        }
        token
    }

    fun findValidToken(userId: UUID, tokenHash: String): RefreshToken? = transaction {
        RefreshTokensTable.select {
            (RefreshTokensTable.userId eq userId) and
                (RefreshTokensTable.tokenHash eq tokenHash) and
                (RefreshTokensTable.isRevoked eq false) and
                (RefreshTokensTable.expiresAt greater Instant.now())
        }.map(::rowToToken).singleOrNull()
    }

    fun revoke(tokenId: UUID): Unit = transaction {
        RefreshTokensTable.update({ RefreshTokensTable.id eq tokenId }) {
            it[isRevoked] = true
        }
    }

    fun revokeAllForUser(userId: UUID): Unit = transaction {
        RefreshTokensTable.update({ RefreshTokensTable.userId eq userId }) {
            it[isRevoked] = true
        }
    }

    private fun rowToToken(row: ResultRow) = RefreshToken(
        id = row[RefreshTokensTable.id],
        userId = row[RefreshTokensTable.userId],
        tokenHash = row[RefreshTokensTable.tokenHash],
        expiresAt = row[RefreshTokensTable.expiresAt],
        isRevoked = row[RefreshTokensTable.isRevoked],
        createdAt = row[RefreshTokensTable.createdAt]
    )
}
