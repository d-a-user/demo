package com.example.blog.controller

import com.example.blog.extensions.PostCreateDto
import com.example.blog.extensions.PostUpdateDto
import com.example.blog.model.Post
import com.example.blog.service.PostService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/posts")
class PostController(
    private val postService: PostService
) {
    @GetMapping("/{id}")
    fun getPost(@PathVariable id: Long): ResponseEntity<Post> =
        try {
            ResponseEntity.ok(postService.findById(id))
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }

    @GetMapping("/posts/search")
    fun searchPosts(@RequestParam query: String): ResponseEntity<List<Post>> {
        return ResponseEntity.ok(postService.searchPosts(query))
    }

    @PostMapping
    fun createPost(@RequestBody dto: PostCreateDto): ResponseEntity<Post> {
        val post = postService.createPost(
            authorId = dto.authorId,
            editorId = dto.editorId,
            title = dto.title,
            content = dto.content,
            tagIds = dto.tagIds ?: emptySet()
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(post)
    }

    @PutMapping("/{id}")
    fun updatePost(@PathVariable id: Long, @RequestBody dto: PostUpdateDto): ResponseEntity<Post> =
        try {
            ResponseEntity.ok(
                postService.updatePost(
                    id,
                    dto.title,
                    dto.content,
                    dto.tagIds
                )
            )
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }

    @DeleteMapping("/{id}")
    fun deletePost(@PathVariable id: Long): ResponseEntity<Void> =
        try {
            postService.deletePostSoft(id)
            ResponseEntity.noContent().build()
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }
}