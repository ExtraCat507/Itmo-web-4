package com.example

import com.example.services.database.results.CheckResultsTable
import com.example.services.database.users.UserTable
import io.ktor.server.application.*
import io.ktor.server.config.*
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

fun Application.configureDatabase(config: ApplicationConfig){

    val url = config.property("ktor.database.url").getString()
    val user = config.property("ktor.database.user").getString()
    val password = config.property("ktor.database.password").getString()

    Database.connect(
        url = url,
        user = user,
        password = password
    )

    createTables()
}



fun createTables() {
    transaction {
        SchemaUtils.create(UserTable)
        SchemaUtils.create(CheckResultsTable)
    }
}