package com.example.blog.extensions

import java.time.LocalDateTime

data class LikeCreateDto(
    val userId: Long,
    val postId: Long
)

data class PostCreateDto(
    val authorId: Long,
    val editorId: Long,
    val title: String?,
    val content: String?,
    val tagIds: Set<Long>? = null
)

data class PostUpdateDto(
    val title: String?,
    val content: String?,
    val tagIds: Set<Long>? = null
)

data class TagCreateDto(val name: String)

data class CommentCreateDto(
    val postId: Long,
    val userId: Long,
    val text: String
)

data class CommentUpdateDto(val text: String)

data class PostTagId(
    val postId: Long?,
    val tagId: Long?
)

data class RegisterRequest(
    val email: String,
    val username: String
)

data class RegisterResponse(val token: String)

data class LoginRequest(val token: String)

data class LoginResponse(
    val username: String,
    val email: String
)

data class AddCommentRequest(
    val token: String,
    val postId: Long,
    val text: String
)

data class AddCommentResponse(
    val id: Long,
    val text: String,
    val username: String,
    val createdAt: LocalDateTime
)

data class TagPostCountDto(
    val tag: String,
    val postCount: Long
)

data class UserActivityDto(
    val userId: Long,
    val email: String,
    val name: String,
    val postCount: Long,
    val likeCount: Long,
    val commentCount: Long,
    val totalActivity: Long
)