package com.example

import com.example.httpmodels.Point

import com.example.models.LoginRequest
import com.example.models.LoginResponse
import com.example.models.RegisterRequest
import com.example.models.RegisterResponse
import com.example.services.AuthService
import com.example.services.DotService
import com.example.services.TokenService

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.http.content.*
import io.ktor.server.plugins.contentnegotiation.*

import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json


fun Application.configureRouting(tokenService: TokenService, authService: AuthService, dotService: DotService) {

    routing {
        staticResources("/","static")

        // genertes 2 tokens
        post("/auth/login"){
            val request = call.receive<LoginRequest>()

            val result = authService.login(request)
            when(result){
                is LoginResponse.Error ->
                    call.respond(HttpStatusCode.Unauthorized, hashMapOf("error" to result.message))
                is LoginResponse.Ok ->
                    call.respond(HttpStatusCode.OK, hashMapOf("username" to request.username,
                    "access" to result.access , "refresh" to result.refresh))
            }

        }

        post("/auth/register"){
            application.log.info("POST request on /auth/register")

            application.log.info("Handler sees ContentNegotiation: ${application.pluginOrNull(ContentNegotiation)}")
            application.log.info("Request Content-Type: ${call.request.contentType()}")
            application.log.info("Request headers: ${call.request.headers.names().associateWith { call.request.header(it) }}")


            //val request = call.receive<RegisterRequest>()
            val text = call.receiveText()
            application.log.info("Received raw body: '$text'")
            val request = Json.decodeFromString<RegisterRequest>(text)
            application.log.info("Succesfully transformed text to object : {}", request.toString())


            val result = authService.register(request)
            application.log.info("processed registration for user {}. Sending response", request.username)
            when(result){
                is RegisterResponse.Error ->
                    call.respond(HttpStatusCode.Conflict, hashMapOf("error" to result.message))
                is RegisterResponse.Ok ->
                    call.respond(HttpStatusCode.Created, hashMapOf("username" to request.username,
                        "access" to result.access , "refresh" to result.refresh))
            }
        }

        authenticate("auth-jwt-refresh") {
            // get access token via refresh token
            post("/auth/refresh"){
                // if refresh token is okay this will exec

                val principal = call.principal<JWTPrincipal>()!!
                val username = principal.payload.getClaim("username").asString()
                val accessToken = tokenService.generateAcessToken(username)
                call.respond(HttpStatusCode.OK, hashMapOf(
                    "username" to username,
                    "access" to accessToken))
            }

            // need to blacklist refresh
            post("/auth/logout"){
                val principal = call.principal<JWTPrincipal>()!!
                val username = principal.payload.getClaim("username").asString()
            }
        }

        authenticate("auth-jwt-access") {

            get("/points"){
                val points = dotService.getHead()
                call.respond(points)

            }


            get("/profile"){
                val principal = call.principal<JWTPrincipal>()!!
                val username = principal.payload.getClaim("username").asString()
                call.respond(mapOf("user" to username, "auth" to "ok"))
            }

            post("/check"){
                val point = call.receive<Point>()
                val result = dotService.processDot(point)


                val data = mapOf(
                    "x" to point.x.toString(),
                    "y" to point.y.toString(),
                    "r" to point.r.toString(),
                    "result" to  if(result) "1" else "0"
                )
                val response = Json.encodeToString(data)
                call.respond(response)
            }




        }
    }
}
