package com.example.blog.model

interface TagPostCountProjection {
    val tagName: String
    val postCount: Long
}