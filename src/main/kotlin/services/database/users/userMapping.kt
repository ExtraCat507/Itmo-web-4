package com.example.services.database.users


import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

class User(
    val username: String,
    val passwordHash: CharArray
)


object UserTable : IntIdTable("users") {
    val username = varchar("username", 50).uniqueIndex()
    val passwordHash = varchar("passwordHash", 128)
}

class UserDAO(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<UserDAO>(UserTable)

    var username by UserTable.username
    var passwordHash by UserTable.passwordHash
}


fun userDaoToModel(dao: UserDAO) = User(
    dao.username,
    dao.passwordHash.toCharArray()
)

