package com.example
import com.example.services.AuthService
import com.example.services.DotService
import com.example.services.TokenService
import com.example.services.database.results.DotRepository
import com.example.services.database.users.UserRepository
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.application.*



fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    install(ContentNegotiation) {
        json()
    }

    val userRepository = UserRepository()
    val resultRepository = DotRepository()

    val tokenService = TokenService(environment.config)
    val authService = AuthService(userRepository,tokenService,log)
    val dotService = DotService(resultRepository,log)

    configureDatabase(environment.config)
    configureSecurity()
    configureHTTP()
    configureRouting(tokenService, authService, dotService)
}