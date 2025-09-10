package com.example.blog.service

import com.example.blog.model.Like
import com.example.blog.repository.LikeRepository
import com.example.blog.repository.PostRepository
import com.example.blog.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class LikeService(
    private val likeRepository: LikeRepository,
    private val userRepository: UserRepository,
    private val postRepository: PostRepository
) {
    fun findById(id: Long): Like =
        likeRepository.findById(id).orElseThrow { NoSuchElementException("Like with id $id not found") }

    fun findByUserAndPost(userId: Long, postId: Long): Like? =
        likeRepository.findByUserIdAndPostId(userId, postId)

    fun findAllByPost(postId: Long): List<Like> =
        likeRepository.findAllByPostId(postId)

    @Transactional
    fun addLike(userId: Long, postId: Long): Like {
        userRepository.findById(userId).orElseThrow { IllegalArgumentException("User not found") }
        postRepository.findById(postId).orElseThrow { IllegalArgumentException("Post not found") }
        val existingLike = likeRepository.findByUserIdAndPostId(userId, postId)
        if (existingLike != null) return existingLike
        val like = Like(
            id = null,
            user = userRepository.getReferenceById(userId),
            post = postRepository.getReferenceById(postId)
        )
        return likeRepository.save(like)
    }

    @Transactional
    fun removeLike(userId: Long, postId: Long) {
        val like = findByUserAndPost(userId, postId)
            ?: throw NoSuchElementException("Like not found for user $userId and post $postId")
        likeRepository.delete(like)
    }
}