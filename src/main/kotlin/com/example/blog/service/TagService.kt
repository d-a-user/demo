package com.example.blog.service

import com.example.blog.model.Tag
import com.example.blog.model.TagPostCountProjection
import com.example.blog.repository.TagRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TagService(
    private val tagRepository: TagRepository
) {
    fun findById(id: Long): Tag =
        tagRepository.findById(id).orElseThrow { NoSuchElementException("Tag with id $id not found") }

    fun findByName(name: String): Tag? = tagRepository.findByName(name)

    fun findAll(): List<Tag> = tagRepository.findAll()

    fun getTagPostCounts(): List<TagPostCountProjection> {
        return tagRepository.findTagPostCounts()
    }

    @Transactional
    open fun create(name: String): Tag {
        if (tagRepository.findByName(name) != null) {
            throw IllegalArgumentException("Tag with name $name already exists")
        }
        return tagRepository.save(Tag(id = null, name = name))
    }

    @Transactional
    open fun delete(id: Long) {
        tagRepository.deleteById(id)
    }
}