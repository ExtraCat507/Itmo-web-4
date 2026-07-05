package com.example.services

import at.favre.lib.crypto.bcrypt.BCrypt
import com.example.services.database.users.UserAlreadyExistsException
import com.example.models.LoginRequest
import com.example.models.LoginResponse
import com.example.models.RegisterResponse
import com.example.models.RegisterRequest
import com.example.services.database.results.CheckResultsTable
import com.example.services.database.users.UserRepository
import com.example.services.database.users.UserTable
import io.ktor.util.logging.*
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.transaction

class AuthService(
    private val userRepository: UserRepository,
    private val tokenService: TokenService,
    private val log: Logger
) {

    suspend fun login(loginRequest: LoginRequest): LoginResponse {
        val username = loginRequest.username
        val password = loginRequest.password.toCharArray()
        val user = userRepository.findUserByUsername(username)
            ?: return LoginResponse.Error("User not found")

        val verifier = BCrypt.verifyer()

        if(!verifier.verify(password,user.passwordHash).validFormat)
            return LoginResponse.Error("Wrong password format")

        if (!verifier.verify(password, user.passwordHash).verified)
            return LoginResponse.Error("Wrong password")

        return LoginResponse.Ok(
            access = tokenService.generateAcessToken(username),
            refresh = tokenService.generateRefreshToken(username)
        )
    }

    suspend fun register(registerRequest: RegisterRequest) : RegisterResponse{
        val username = registerRequest.username
        val password = registerRequest.password.toCharArray()

        val hasher = BCrypt.withDefaults()
        val passwordHash = hasher.hashToString(10, password)
        println("AuthService got registration request for user $username)")
        log.info("AuthService got registration request for user {}",username)
        try {
            userRepository.createUser(username, passwordHash)
        }catch (e : UserAlreadyExistsException){
            log.info("User {} already exists", username)
            return RegisterResponse.Error(message = e.message.toString())
        }
        catch (e : Exception){
            log.info("Unique exception: {}", e.message.toString())
            return RegisterResponse.Error(message = "Something went wrong. Don't try this. Go.")
        }
        log.info("Successful registration")

        return RegisterResponse.Ok(
            access = tokenService.generateAcessToken(username),
            refresh = tokenService.generateRefreshToken(username)
        )

    }

}

