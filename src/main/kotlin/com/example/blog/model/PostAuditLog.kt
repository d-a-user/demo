package com.example.blog.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.ForeignKey
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.LocalDateTime

@Entity
@Table(name = "post_audit_log")
class PostAuditLog(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long?,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false, foreignKey = ForeignKey(name = "fk_audit_posts"))
    val post: Post,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false, foreignKey = ForeignKey(name = "fk_audit_author_id"))
    val authorId: User? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "editor_id", nullable = false, foreignKey = ForeignKey(name = "fk_audit_editor_id"))
    val editorId: User? = null,

    @Column(name = "title", length = 255)
    val title: String? = null,

    @Column(columnDefinition = "text")
    val content: String? = null,

    @Column(name = "change_type", length = 50)
    val changeType: String? = null,

    @Column(name = "created_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP", updatable = false)
    val createdAt: LocalDateTime? = null,

    @Column(name = "updated_at", columnDefinition = "timestamp default CURRENT_TIMESTAMP", updatable = false)
    val updatedAt: LocalDateTime? = null
)