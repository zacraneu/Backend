package com.app.docservice.config

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.config.ApplicationConfig
import org.flywaydb.core.Flyway
import org.jetbrains.exposed.sql.Database

class DatabaseConfig(private val config: ApplicationConfig) {
    val url: String = System.getenv("DATABASE_URL")
        ?: config.property("database.url").getString()
    val user: String = System.getenv("DATABASE_USER")
        ?: config.property("database.user").getString()
    val password: String = System.getenv("DATABASE_PASSWORD")
        ?: config.property("database.password").getString()
    val driver: String = System.getenv("DATABASE_DRIVER")
        ?: config.propertyOrNull("database.driver")?.getString()
        ?: "org.postgresql.Driver"
    val maximumPoolSize: Int = System.getenv("DATABASE_MAX_POOL_SIZE")?.toIntOrNull()
        ?: config.propertyOrNull("database.maximumPoolSize")?.getString()?.toIntOrNull()
        ?: 20

    private lateinit var dataSource: HikariDataSource

    fun init() {
        val hikariConfig = HikariConfig().apply {
            jdbcUrl = url
            username = user
            password = this@DatabaseConfig.password
            driverClassName = driver
            maximumPoolSize = this@DatabaseConfig.maximumPoolSize
            isAutoCommit = false
            transactionIsolation = "TRANSACTION_REPEATABLE_READ"
            validate()
        }
        dataSource = HikariDataSource(hikariConfig)
        Database.connect(dataSource)
        runMigrations()
    }

    private fun runMigrations() {
        Flyway.configure()
            .dataSource(dataSource)
            .locations("classpath:db/migration")
            .load()
            .migrate()
    }

    fun close() {
        if (::dataSource.isInitialized) {
            dataSource.close()
        }
    }
}
