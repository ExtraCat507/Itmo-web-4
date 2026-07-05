package com.example.services.database.users

import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.exceptions.ExposedSQLException
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction
import org.postgresql.util.PSQLException
import org.postgresql.util.PSQLState
import java.sql.SQLException

class UserRepository {
    suspend fun findUserByUsername(username: String): User? =
        suspendTransaction {
            UserDAO
                .find { (UserTable.username eq username) }
                .map (::userDaoToModel)
                .firstOrNull()
        }

    suspend fun createUser(username: String, passwordHash: String) =
        try {
            suspendTransaction {
                UserDAO.new {
                    this.username = username
                    this.passwordHash = passwordHash
                }
            }
        }
        catch (e : ExposedSQLException){
            val sqlException = e.cause as? SQLException

            if(sqlException?.sqlState == PSQLState.UNIQUE_VIOLATION.state){
                throw UserAlreadyExistsException(username)
            }
            throw e
        }

}