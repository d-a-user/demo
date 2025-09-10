package com.example.blog.service

import com.example.blog.extensions.UserActivityDto
import com.example.blog.model.User
import com.example.blog.repository.CommentRepository
import com.example.blog.repository.LikeRepository
import com.example.blog.repository.PostRepository
import com.example.blog.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class UserService(
    private val postRepository: PostRepository,
    private val likeRepository: LikeRepository,
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository
) {
    fun findById(id: Long): User =
        userRepository.findById(id).orElseThrow { NoSuchElementException("User with id $id not found") }

    fun findByEmail(email: String): User? = userRepository.findByEmail(email)
        .orElseThrow{ NoSuchElementException("User with id $email not found") }

    fun findByUsername(username: String): User? = userRepository.findByUsername(username)
        .orElseThrow{ NoSuchElementException("User with id $username not found") }

    @Transactional
    fun create(user: User): User =
        userRepository.save(user)

    @Transactional
    fun update(id: Long, updatedUser: User): User {
        val existingUser = findById(id)
        val newUser = existingUser.copy(
            email = updatedUser.email,
            username = updatedUser.username
        )
        return userRepository.save(newUser)
    }

    @Transactional
    fun delete(id: Long) {
        userRepository.deleteById(id)
    }

    @Transactional
    fun getTopActiveUsersLast10Days(topN: Int = 10): List<UserActivityDto> {
        val since = LocalDateTime.now().minusDays(10)

        val postCounts = postRepository.countPostsByAuthorOrEditorSince(since).associateBy { it.userId }
        val likeCounts = likeRepository.countLikesSince(since).associateBy { it.userId }
        val commentCounts = commentRepository.countCommentsSince(since).associateBy { it.userId }

        val userIds = (postCounts.keys + likeCounts.keys + commentCounts.keys).toSet()

        val users = userRepository.findAllById(userIds).associateBy { it.id }

        return userIds.map { id ->
            val user = users[id] ?: error("User $id not found")

            val posts = postCounts[id]?.count ?: 0
            val likes = likeCounts[id]?.count ?: 0
            val comments = commentCounts[id]?.count ?: 0
            val total = posts + likes + comments

            UserActivityDto(id, user.email, user.username, posts, likes, comments, total)
        }.sortedByDescending { it.totalActivity }
            .take(topN)
    }
}