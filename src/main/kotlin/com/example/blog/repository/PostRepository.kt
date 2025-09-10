package com.example.blog.repository

import com.example.blog.model.Post
import com.example.blog.model.UserActivityCount
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface PostRepository : JpaRepository<Post, Long> {
    fun findByAuthorId(authorId: Long): List<Post>

    @Query(
        value = """
    SELECT * FROM posts 
    WHERE content_tsv @@ to_tsquery('russian', :query)
       OR title_tsv @@ to_tsquery('russian', :query)
    """, nativeQuery = true)
    fun searchByTitleOrContent(@Param("query") tsQuery: String): List<Post>

    @Query(
        value = """
        SELECT user_id, SUM(post_count) AS post_count FROM (
            SELECT author_id AS user_id, COUNT(*) AS post_count FROM posts WHERE created_at >= :since GROUP BY author_id
            UNION ALL
            SELECT editor_id AS user_id, COUNT(*) AS post_count FROM posts WHERE created_at >= :since GROUP BY editor_id
        ) AS combined
        GROUP BY user_id
    """,
        nativeQuery = true
    )
    fun countPostsByAuthorOrEditorSince(@Param("since") since: LocalDateTime): List<UserActivityCount>
}