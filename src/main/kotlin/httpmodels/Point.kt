package com.example.httpmodels

import kotlinx.serialization.Serializable

@Serializable
data class Point(
    val x: Float,
    val y: Float,
    val r: Float
)