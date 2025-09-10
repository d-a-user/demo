package com.example.blog.service

import com.example.blog.extensions.PostTagId
import com.example.blog.model.PostTag
import com.example.blog.repository.PostTagRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PostTagService(
    private val postTagRepository: PostTagRepository
) {
    fun getAll(): List<PostTag> = postTagRepository.findAll()

    fun getById(postId: Long, tagId: Long): PostTag? =
        postTagRepository.findById(PostTagId(postId, tagId)).orElse(null)

    @Transactional
    fun save(postTag: PostTag): PostTag = postTagRepository.save(postTag)

    @Transactional
    fun delete(postId: Long, tagId: Long) {
        postTagRepository.deleteById(PostTagId(postId, tagId))
    }

    fun findByPostId(postId: Long): List<PostTag> = postTagRepository.findByPostId(postId)

    fun findByTagId(tagId: Long): List<PostTag> = postTagRepository.findByTagId(tagId)
}