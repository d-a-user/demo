package com.example.blog.repository

import com.example.blog.extensions.PostTagId
import com.example.blog.model.PostTag
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface PostTagRepository : JpaRepository<PostTag, PostTagId> {
    fun findByPostId(postId: Long): List<PostTag>
    fun findByTagId(tagId: Long): List<PostTag>
}