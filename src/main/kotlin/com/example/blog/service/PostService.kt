package com.example.blog.service

import com.example.blog.model.Post
import com.example.blog.repository.PostRepository
import com.example.blog.repository.TagRepository
import com.example.blog.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class PostService(
    private val postRepository: PostRepository,
    private val userRepository: UserRepository,
    private val tagRepository: TagRepository
) {

    fun findById(id: Long): Post =
        postRepository.findById(id).orElseThrow { NoSuchElementException("Post with id $id not found") }

    fun searchPosts(query: String): List<Post> {
        return postRepository.searchByTitleOrContent(query)
    }

    @Transactional
    open fun createPost(authorId: Long, editorId: Long, title: String?, content: String?, tagIds: Set<Long>): Post {
        val author = userRepository.findById(authorId).orElseThrow { IllegalArgumentException("Author not found") }
        val editor = userRepository.findById(editorId).orElseThrow { IllegalArgumentException("Editor not found") }
        val tags = tagRepository.findAllById(tagIds).toSet()
        val post = Post(
            id = null,
            author = author,
            editor = editor,
            title = title,
            content = content,
            tags = tags
        )
        return postRepository.save(post)
    }

    @Transactional
    open fun updatePost(id: Long, title: String?, content: String?, tagIds: Set<Long>?): Post {
        val post = findById(id)
        val updatedTags = tagIds?.let { tagRepository.findAllById(it).toSet() } ?: post.tags
        val updatedPost = post.copy(
            title = title ?: post.title,
            content = content ?: post.content,
            tags = updatedTags
        )
        return postRepository.save(updatedPost)
    }

    @Transactional
    open fun deletePostSoft(id: Long) {
        val post = findById(id)
        postRepository.delete(post)
    }
}