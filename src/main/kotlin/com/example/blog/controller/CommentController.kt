package com.example.blog.controller

import com.example.blog.extensions.AddCommentRequest
import com.example.blog.extensions.AddCommentResponse
import com.example.blog.extensions.CommentCreateDto
import com.example.blog.extensions.CommentUpdateDto
import com.example.blog.model.Comment
import com.example.blog.service.CommentService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/comments")
class CommentController(
    private val commentService: CommentService
) {
    @GetMapping("/{id}")
    fun getComment(@PathVariable id: Long): ResponseEntity<Comment> =
        try {
            ResponseEntity.ok(commentService.findById(id))
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }

    @GetMapping("/post/{postId}")
    fun getCommentsByPost(@PathVariable postId: Long): ResponseEntity<List<Comment>> =
        ResponseEntity.ok(commentService.findAllByPost(postId))

    @GetMapping("/user/{userId}")
    fun getCommentsByUser(@PathVariable userId: Long): ResponseEntity<List<Comment>> =
        ResponseEntity.ok(commentService.findAllByUser(userId))

    @PostMapping("/add")
    fun addComment(@RequestBody req: AddCommentRequest): ResponseEntity<AddCommentResponse> {
        val comment = commentService.addComment(req.token, req.postId, req.text)
        val response = AddCommentResponse(
            id = comment.id!!,
            text = comment.text!!,
            username = comment.user.username,
            createdAt = comment.createdAt!!
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(response)
    }

    @PutMapping("/{id}")
    fun updateComment(@PathVariable id: Long, @RequestBody dto: CommentUpdateDto): ResponseEntity<Comment> =
        try {
            ResponseEntity.ok(commentService.updateComment(id, dto.text))
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }

    @DeleteMapping("/{id}")
    fun deleteComment(@PathVariable id: Long): ResponseEntity<Void> =
        try {
            commentService.delete(id)
            ResponseEntity.noContent().build()
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }
}