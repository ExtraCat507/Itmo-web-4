package com.example

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import com.example.services.TokenService

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Application.configureSecurity() {
    val config = environment.config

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



    //val service = TokenService()

    authentication {
        jwt("auth-jwt-access") {
            realm = "ktor-auth"
            verifier(
                JWT
                    .require(Algorithm.HMAC256(accessSecret))
                    .withIssuer(accessIssuer)
                    .withAudience(accessAudience)
                    .build()
            )
            validate { credential ->
                if (credential.payload.getClaim("username").asString().isNotEmpty())
                    JWTPrincipal(credential.payload)
                else null
            }

            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "expired_or_wrong_token")
                )
            }
        }

        jwt("auth-jwt-refresh"){
            realm = "ktor-refresh"
            verifier(
                JWT
                    .require(Algorithm.HMAC256(refreshSecret))
                    .withIssuer(refreshIssuer)
                    .withAudience(refreshAudience)
                    .build()
            )
            validate { credential ->
                if (credential.payload.getClaim("username").asString().isNotEmpty())
                    JWTPrincipal(credential.payload)
                else null
            }

            challenge { _, _ ->
                call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "expired_or_wrong_refresh_token")
                )
            }
        }

    }
}
