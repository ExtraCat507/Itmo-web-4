package com.example.services

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.config.*
import java.util.*

class TokenService (private val config: ApplicationConfig){

    // ---------- ACCESS TOKEN ----------
    val accessSecret = config.property("ktor.security.jwt.access.secret").getString()
    val accessIssuer = config.property("ktor.security.jwt.access.issuer").getString()
    val accessAudience = config.property("ktor.security.jwt.access.audience").getString()
    val accessRealm = config.property("ktor.security.jwt.access.realm").getString()
    val accessTtl = config.property("ktor.security.jwt.access.ttl").getString().toLong()

    // ---------- REFRESH TOKEN ----------
    val refreshSecret = config.property("ktor.security.jwt.refresh.secret").getString()
    val refreshIssuer = config.property("ktor.security.jwt.refresh.issuer").getString()
    val refreshAudience = config.property("ktor.security.jwt.refresh.audience").getString()
    val refreshRealm = config.property("ktor.security.jwt.refresh.realm").getString()
    val refreshTtl = config.property("ktor.security.jwt.refresh.ttl").getString().toLong()

    fun generateAcessToken(username : String) : String{
        return JWT.create()
            .withAudience(accessAudience)
            .withIssuer(accessIssuer)
            .withClaim("username", username)
            .withExpiresAt(Date(System.currentTimeMillis() + accessTtl))
            .sign(Algorithm.HMAC256(accessSecret))
    }

    fun generateRefreshToken(username: String) : String{
        return JWT.create()
            .withAudience(refreshAudience)
            .withIssuer(refreshIssuer)
            .withClaim("username", username)
            .withExpiresAt(Date(System.currentTimeMillis() + refreshTtl))
            .sign(Algorithm.HMAC256(refreshSecret))
    }



}