package com.example.blog.service

import com.example.blog.TestcontainersConfiguration
import com.example.blog.model.Post
import com.example.blog.model.Tag
import com.example.blog.model.User
import com.example.blog.repository.PostRepository
import com.example.blog.repository.TagRepository
import com.example.blog.repository.UserRepository
import org.springframework.transaction.annotation.Transactional
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertNotNull
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.assertThrows
import org.springframework.jdbc.core.JdbcTemplate

@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration::class)
class PostServiceIntegrationTest @Autowired constructor(
    private val postRepository: PostRepository,
    private val userRepository: UserRepository,
    private val tagRepository: TagRepository,
    private val postService: PostService,
    private val jdbcTemplate: JdbcTemplate
) {

    lateinit var savedUser: User
    lateinit var savedPost: Post
    lateinit var tag1: Tag
    lateinit var tag2: Tag

    @BeforeEach
    fun setup() {
        savedUser = User(id = null, email = "test@example.com", username = "testuser")
        userRepository.save(savedUser)

        val post = Post(
            id = null,
            author = savedUser,
            editor = savedUser,
            title = "Test post",
            content = "Test content",
        )
        savedPost = postRepository.save(post)

        tag1 = tagRepository.save(Tag(
            id = null,
            name = "First tag",
            posts = setOf(savedPost)
        ))

        tag2 = tagRepository.save(Tag(
            id = null,
            name = "Second tag",
            posts = setOf(savedPost)
        ))
    }

    @Test
    fun `findById returns post when exists`() {
        val post = postService.findById(savedPost.id!!)
        assertNotNull(post)
        assertEquals(savedPost.id, post.id)
        assertEquals("Test post", post.title)
        assertEquals(savedUser.id, post.author.id)
        assertEquals(savedUser.id, post.editor.id)
    }

    @Test
    fun `findById throws when post does not exist`() {
        val nonExistentId = savedPost.id!! + 1000
        val exception = assertThrows<NoSuchElementException> {
            postService.findById(nonExistentId)
        }
        assertTrue(exception.message!!.contains("Post with id $nonExistentId not found"))
    }

    @Test
    fun `searchPosts возвращает посты с совпадениями в title или content`() {
        val post1 = postService.createPost(savedUser.id!!, savedUser.id!!, "Kotlin is great", "Some content 1", emptySet())
        val post2 = postService.createPost(savedUser.id!!, savedUser.id!!, "Spring Boot guide", "Kotlin content here", emptySet())
        val post3 = postService.createPost(savedUser.id!!, savedUser.id!!, "Java basics", "No mention", emptySet())

        val results = postService.searchPosts("Kotlin")
        val ids = results.map { it.id }

        assertTrue(ids.contains(post1.id!!))
        assertTrue(ids.contains(post2.id!!))
        assertFalse(ids.contains(post3.id!!))
    }

    @Test
    fun `createPost сохраняет и возвращает пост с заданными параметрами`() {
        val post = postService.createPost(
            authorId = savedUser.id!!,
            editorId = savedUser.id!!,
            title = "Test title",
            content = "Test content",
            tagIds = setOf(tag1.id!!, tag2.id!!)
        )

        assertNotNull(post.id)
        assertEquals("Test title", post.title)
        assertEquals("Test content", post.content)
        assertEquals(savedUser.id, post.author.id)
        assertEquals(savedUser.id, post.editor.id)
        assertTrue(post.tags.containsAll(setOf(tag1, tag2)))

        val persistedPost = postRepository.findById(post.id!!).orElse(null)
        assertNotNull(persistedPost)
    }
}