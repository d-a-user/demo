package com.example.blog.repository

import com.example.blog.model.Comment
import com.example.blog.model.UserActivityCount
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface CommentRepository : JpaRepository<Comment, Long> {
    fun findAllByPostId(postId: Long): List<Comment>
    fun findAllByUserId(userId: Long): List<Comment>

    @Query("SELECT c.user.id AS userId, COUNT(c) AS commentCount FROM Comment c WHERE c.createdAt >= :since GROUP BY c.user.id")
    fun countCommentsSince(@Param("since") since: LocalDateTime): List<UserActivityCount>
}