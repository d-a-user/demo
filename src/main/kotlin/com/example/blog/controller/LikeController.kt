package com.example.blog.controller

import com.example.blog.extensions.LikeCreateDto
import com.example.blog.model.Like
import com.example.blog.service.LikeService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/likes")
class LikeController(
    private val likeService: LikeService
) {
    @GetMapping("/{id}")
    fun getLike(@PathVariable id: Long): ResponseEntity<Like> =
        try {
            ResponseEntity.ok(likeService.findById(id))
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }

    @GetMapping
    fun getLikesByPost(@RequestParam postId: Long): ResponseEntity<List<Like>> =
        ResponseEntity.ok(likeService.findAllByPost(postId))

    @PostMapping
    fun addLike(@RequestBody dto: LikeCreateDto): ResponseEntity<Like> =
        ResponseEntity.status(HttpStatus.CREATED).body(likeService.addLike(dto.userId, dto.postId))

    @DeleteMapping
    fun removeLike(@RequestParam userId: Long, @RequestParam postId: Long): ResponseEntity<Void> =
        try {
            likeService.removeLike(userId, postId)
            ResponseEntity.noContent().build()
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }
}