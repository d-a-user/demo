package com.example.blog.repository

import com.example.blog.model.LoginToken
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.time.LocalDateTime
import java.util.Optional

@Repository
interface LoginTokenRepository : JpaRepository<LoginToken, Long> {
    fun findByToken(token: String): Optional<LoginToken>
    fun deleteAllByExpiresAtBefore(time: LocalDateTime)
}