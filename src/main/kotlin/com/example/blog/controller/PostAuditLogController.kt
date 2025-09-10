package com.example.blog.controller

import com.example.blog.model.PostAuditLog
import com.example.blog.service.PostAuditLogService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/private")
class PostAuditLogController(
    private val postAuditLogService: PostAuditLogService
) {
    @GetMapping("/audit-info/{postId}")
    fun getLogsByPost(@PathVariable postId: Long): ResponseEntity<List<PostAuditLog>> =
        ResponseEntity.ok(postAuditLogService.findAllByPost(postId))
}