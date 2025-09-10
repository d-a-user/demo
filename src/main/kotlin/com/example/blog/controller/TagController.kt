package com.example.blog.controller

import com.example.blog.extensions.TagCreateDto
import com.example.blog.extensions.TagPostCountDto
import com.example.blog.model.Tag
import com.example.blog.service.TagService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/tags")
class TagController(
    private val tagService: TagService
) {
    @GetMapping("/{id}")
    fun getTag(@PathVariable id: Long): ResponseEntity<Tag> =
        try {
            ResponseEntity.ok(tagService.findById(id))
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }

    @GetMapping
    fun getAllTags(): ResponseEntity<List<Tag>> = ResponseEntity.ok(tagService.findAll())

    @GetMapping("/post-counts")
    fun getTagPostCounts(): ResponseEntity<List<TagPostCountDto>> {
        val response =  tagService.getTagPostCounts().map {
            TagPostCountDto(tag = it.tagName, postCount = it.postCount)
        }
        return ResponseEntity.ok(response)
    }

    @PostMapping
    fun createTag(@RequestBody dto: TagCreateDto): ResponseEntity<Tag> =
        try {
            ResponseEntity.status(HttpStatus.CREATED).body(tagService.create(dto.name))
        } catch (e: IllegalArgumentException) {
            ResponseEntity.status(HttpStatus.CONFLICT).build()
        }

    @DeleteMapping("/{id}")
    fun deleteTag(@PathVariable id: Long): ResponseEntity<Void> =
        try {
            tagService.delete(id)
            ResponseEntity.noContent().build()
        } catch (e: NoSuchElementException) {
            ResponseEntity.notFound().build()
        }
}