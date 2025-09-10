package com.example.blog.repository

import com.example.blog.model.Tag
import com.example.blog.model.TagPostCountProjection
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.stereotype.Repository

@Repository
interface TagRepository : JpaRepository<Tag, Long> {
    fun findByName(name: String): Tag?

    @Query("""
        SELECT t.name AS tagName, COUNT(p.id) AS postCount 
        FROM Tag t 
        LEFT JOIN t.posts p 
        GROUP BY t.name
        ORDER BY t.name
    """)
    fun findTagPostCounts(): List<TagPostCountProjection>
}