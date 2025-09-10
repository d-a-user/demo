package com.example.blog.repository

import com.example.blog.model.PostAuditLog
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PostAuditLogRepository  : JpaRepository<PostAuditLog, Long> {
    fun findAllByPostId(postId: Long): List<PostAuditLog>
}