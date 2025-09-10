package com.example.blog.service

import com.example.blog.model.PostAuditLog
import com.example.blog.repository.PostAuditLogRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PostAuditLogService(
    private val postAuditLogRepository: PostAuditLogRepository
) {
    fun findAllByPost(postId: Long): List<PostAuditLog> =
        postAuditLogRepository.findAllByPostId(postId)
}