package com.example.services

import com.example.httpmodels.Point
import com.example.services.database.results.CheckResult
import com.example.services.database.results.DotRepository
import io.ktor.util.logging.*

class DotService(
    private val dotRepository: DotRepository,
    private val log : Logger
) {
    fun isInArea(
        x:Float,
        y: Float,
        r: Float
    ): Boolean {
        // 1. Top-Right: Rectangle (Width = R, Height = R/2)
        if (x >= 0 && y >= 0) {
            return x <= r && y <= r / 2
        }

        // 2. Bottom-Right: Quarter Circle (Radius = R/2)
        if (x >= 0 && y <= 0) {
            return (x * x + y * y) <= (r / 2) * (r / 2)
        }

        // 3. Bottom-Left: Triangle (Vertices at -R and -R)
        if (x <= 0 && y <= 0) {
            // Line equation: y = -x - r  =>  y + x = -r
            // We check if the point is "above" the line (closer to origin)
            return y >= -x - r
        }

        // 4. Top-Left: Empty
        return false
    }

    suspend fun processDot(
        point: Point
    ): Boolean {

        val x = point.x
        val y = point.y
        val r = point.r

        val result = isInArea(x, y, r)
        try {
            dotRepository.store(
                CheckResult(x = x, y = y, r = r, result = result)
            )
        }catch (e : Exception){
            log.error(e.message)
        }
        return result
    }


    suspend fun getHead() : List<CheckResult>{
        return dotRepository.getHead();
    }


}