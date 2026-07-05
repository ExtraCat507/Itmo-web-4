package com.example.services.database.results

import kotlinx.serialization.Serializable
import org.jetbrains.exposed.v1.core.dao.id.EntityID
import org.jetbrains.exposed.v1.core.dao.id.IntIdTable
import org.jetbrains.exposed.v1.core.doubleLiteral
import org.jetbrains.exposed.v1.core.doubleParam
import org.jetbrains.exposed.v1.dao.IntEntity
import org.jetbrains.exposed.v1.dao.IntEntityClass

@Serializable
data class CheckResult(
    val id: Int? = null,
    val x: Float,
    val y: Float,
    val r: Float,
    val result: Boolean
)


object CheckResultsTable : IntIdTable("check_results") {
    // defined as float in Kotlin, maps to FLOAT/REAL in SQL
    val x = float("x")
    val y = float("y")
    val r = float("r")
    val result = bool("result")
}

class CheckResultDAO(id: EntityID<Int>) : IntEntity(id) {
    companion object : IntEntityClass<CheckResultDAO>(CheckResultsTable)

    var x by CheckResultsTable.x
    var y by CheckResultsTable.y
    var r by CheckResultsTable.r
    var result by CheckResultsTable.result
}

fun checkResultDaoToModel(dao: CheckResultDAO) = CheckResult(
    id = dao.id.value,
    x = dao.x,
    y = dao.y,
    r = dao.r,
    result = dao.result
)
