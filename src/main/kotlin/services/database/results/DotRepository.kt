package com.example.services.database.results


import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.transactions.suspendTransaction

class DotRepository {
    suspend fun store(result: CheckResult): CheckResult =
        suspendTransaction {
            val dao = CheckResultDAO.new {
                this.x = result.x
                this.y = result.y
                this.r = result.r
                this.result = result.result
            }
            checkResultDaoToModel(dao)
        }

    suspend fun getByR(r: Float): List<CheckResult> =
        suspendTransaction {
            CheckResultDAO
                .find { CheckResultsTable.r eq r }
                .map(::checkResultDaoToModel)
        }


    suspend fun getHead(): List<CheckResult> =
        suspendTransaction {
            CheckResultDAO.all().limit(20)
                .map(::checkResultDaoToModel)
        }



}