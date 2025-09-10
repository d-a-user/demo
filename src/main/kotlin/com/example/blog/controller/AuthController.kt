package com.example.blog.controller

import com.example.blog.extensions.LoginRequest
import com.example.blog.extensions.LoginResponse
import com.example.blog.extensions.RegisterRequest
import com.example.blog.extensions.RegisterResponse
import com.example.blog.service.AuthService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/auth")
class AuthController(
    private val authService: AuthService
) {
    @PostMapping("/register")
    fun register(@RequestBody req: RegisterRequest): ResponseEntity<RegisterResponse> =
        try {
            val token = authService.register(req.email, req.username)
            ResponseEntity.ok(RegisterResponse(token))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.badRequest().build()
        }

    @PostMapping("/login")
    fun login(@RequestBody req: LoginRequest): ResponseEntity<LoginResponse> =
        try {
            val user = authService.loginWithToken(req.token)
            ResponseEntity.ok(LoginResponse(username = user.username, email = user.email))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.UNAUTHORIZED).build()
        }

}