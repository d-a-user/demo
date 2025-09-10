package com.example.blog.service

import com.example.blog.model.Comment
import com.example.blog.repository.CommentRepository
import com.example.blog.repository.PostRepository
import com.example.blog.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class CommentService(
    private val authService: AuthService,
    private val commentRepository: CommentRepository,
    private val userRepository: UserRepository,
    private val postRepository: PostRepository
) {

    fun findById(id: Long): Comment =
        commentRepository.findById(id).orElseThrow { NoSuchElementException("Comment with id $id not found") }

    fun findAllByPost(postId: Long): List<Comment> = commentRepository.findAllByPostId(postId)

    fun findAllByUser(userId: Long): List<Comment> = commentRepository.findAllByUserId(userId)

    /**
     * Добавляет комментарий к посту, если токен валидный.
     *
     * @throws IllegalArgumentException если токен или пост invalid.
     */
    @Transactional
    fun addComment(token: String, postId: Long, text: String): Comment {
        val user = authService.loginWithToken(token)  // проверка токена и получение User

        val post = postRepository.findById(postId)
            .orElseThrow { IllegalArgumentException("Post not found") }

        val comment = Comment(id = null, post = post, user = user, text = text)
        return commentRepository.save(comment)
    }

    @Transactional
    fun updateComment(id: Long, newText: String): Comment {
        val comment = findById(id)
        val updatedComment = comment.copy(text = newText)
        return commentRepository.save(updatedComment)
    }

    @Transactional
    fun delete(id: Long) {
        commentRepository.deleteById(id)
    }
}