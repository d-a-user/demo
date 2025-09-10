package com.example.blog.service

import com.example.blog.model.LoginToken
import com.example.blog.model.User
import com.example.blog.repository.LoginTokenRepository
import com.example.blog.repository.UserRepository
import org.springframework.stereotype.Service
import java.time.LocalDateTime
import java.util.UUID

@Service
class AuthService(
    private val userRepository: UserRepository,
    private val loginTokenRepository: LoginTokenRepository
) {

    fun register(email: String, username: String): String {
        if (userRepository.existsByUsername(username)) {
            throw IllegalArgumentException("Username already taken")
        }
        if (userRepository.findByEmail(email).isPresent) {
            throw IllegalArgumentException("Email already registered")
        }

        val user = userRepository.save(User(id = null, email = email, username = username))
        return generateToken(user)
    }

    fun generateToken(user: User): String {
        // Очистим старые токены
        loginTokenRepository.deleteAllByExpiresAtBefore(LocalDateTime.now())

        val token = UUID.randomUUID().toString()
        val loginToken = LoginToken(
            id = null,
            token = token,
            user = user,
            expiresAt = LocalDateTime.now().plusMinutes(15)
        )
        loginTokenRepository.save(loginToken)
        return token
    }

    fun loginWithToken(token: String): User {
        val loginToken = loginTokenRepository.findByToken(token)
            .orElseThrow { IllegalArgumentException("Invalid token") }

        if (loginToken.expiresAt.isBefore(LocalDateTime.now())) {
            throw IllegalArgumentException("Token expired")
        }
        // При успешном входе сразу удаляем токен (одноразовый)
        loginTokenRepository.delete(loginToken)

        return loginToken.user
    }
}