package com.example.blog.repository

import com.example.blog.model.Like
import com.example.blog.model.UserActivityCount
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface LikeRepository : JpaRepository<Like, Long> {
    fun findByUserIdAndPostId(userId: Long, postId: Long): Like?
    fun findAllByPostId(postId: Long): List<Like>

    @Query("SELECT l.user.id AS userId, COUNT(l) AS likeCount FROM Like l WHERE l.createdAt >= :since GROUP BY l.user.id")
    fun countLikesSince(@Param("since") since: LocalDateTime): List<UserActivityCount>
}