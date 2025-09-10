package com.example.blog.model

import com.example.blog.extensions.PostTagId
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table

@Entity
@Table(name = "posts_tags")
@IdClass(PostTagId::class)
class PostTag(
    @Id
    @Column(name = "post_id")
    val postId: Long,

    @Id
    @Column(name = "tag_id")
    val tagId: Long,

    @ManyToOne
    @JoinColumn(name = "post_id", insertable = false, updatable = false)
    val post: Post,

    @ManyToOne
    @JoinColumn(name = "tag_id", insertable = false, updatable = false)
    val tag: Tag
)