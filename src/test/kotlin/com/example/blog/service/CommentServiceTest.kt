package com.example.blog.service

import com.example.blog.TestcontainersConfiguration
import com.example.blog.model.Comment
import com.example.blog.model.Post
import com.example.blog.model.User
import com.example.blog.repository.CommentRepository
import com.example.blog.repository.PostRepository
import com.example.blog.repository.UserRepository
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@SpringBootTest
@Transactional
@Import(TestcontainersConfiguration::class)
class CommentServiceTest @Autowired constructor(
    private val commentRepository: CommentRepository,
    private val postRepository: PostRepository,
    private val userRepository: UserRepository,
    private val commentService: CommentService,
    private val jdbcTemplate: JdbcTemplate
){

    @MockitoSpyBean
    lateinit var authService: AuthService
    lateinit var savedPost: Post
    lateinit var savedUser: User
    lateinit var comment1: Comment
    lateinit var comment2: Comment

    @BeforeEach
    fun setup() {
        savedUser = userRepository.save(User(id = null, email = "test@example.com", username = "testuser"))
        savedPost = postRepository.save(
            Post(
                id = null,
            author = savedUser,
            editor = savedUser,
            title = "Test post",
            content = "Test content"
        )
        )

        comment1 = commentRepository.save(Comment(
            id = null,
            post = savedPost,
            user = savedUser,
            text = "First comment",
            createdAt = LocalDateTime.now()
        ))

        comment2 = commentRepository.save(Comment(
            id = null,
            post = savedPost,
            user = savedUser,
            text = "Second comment",
            createdAt = LocalDateTime.now()
        ))
    }

//    @AfterEach
//    fun cleanup() {
//        jdbcTemplate.execute("TRUNCATE TABLE comments RESTART IDENTITY CASCADE")
//        jdbcTemplate.execute("TRUNCATE TABLE posts RESTART IDENTITY CASCADE")
//        jdbcTemplate.execute("TRUNCATE TABLE users RESTART IDENTITY CASCADE")
//    }

    @Test
    fun `findById should return comment when id exists`() {
        val comment = commentService.findById(comment1.id!!)
        assertEquals(comment.text, comment.text)
    }

    @Test
    fun `findById should throw exception when id does not exist`() {
        val nonExistentId = 9999L
        val exception = assertThrows<NoSuchElementException> {
            commentService.findById(nonExistentId)
        }
        assertEquals("Comment with id $nonExistentId not found", exception.message)
    }

    @Test
    fun `findAllByPost should return all comments linked to post`() {
        val comments = commentService.findAllByPost(savedPost.id!!)
        assertEquals(2, comments.size)
        assertTrue(comments.any { it.text == "First comment" })
        assertTrue(comments.any { it.text == "Second comment" })
    }

    @Test
    fun `findAllByUser should return all comments linked to user`() {
        val comments = commentService.findAllByUser(savedUser.id!!)
        assertEquals(2, comments.size)
        assertTrue(comments.any { it.text == "First comment" })
        assertTrue(comments.any { it.text == "Second comment" })
    }

    @Test
    fun `addComment should save comment and link it to user and post`() {
        val commentText = "This is a test comment."
        val testToken = "valid-token"
        Mockito.doReturn(savedUser).`when`(authService).loginWithToken(testToken)
        val savedComment = commentService.addComment(testToken, savedPost.id!!, commentText)

        assertNotNull(savedComment.id)
        assertEquals(commentText, savedComment.text)
        assertEquals(savedUser.id, savedComment.user.id)
        assertEquals(savedPost.id, savedComment.post.id)

        val fromDb = commentService.findById(savedComment.id!!)
        assertEquals(commentText, fromDb.text)
        assertEquals(savedUser.id, fromDb.user.id)
        assertEquals(savedPost.id, fromDb.post.id)
    }

    @Test
    fun `addComment should throw exception if post not found`() {
        val invalidPostId = 99999L
        val commentText = "Comment text"
        val testToken = "valid-token"
        Mockito.doReturn(savedUser).`when`(authService).loginWithToken(testToken)

        val exception = assertThrows<IllegalArgumentException> {
            commentService.addComment(testToken, invalidPostId, commentText)
        }

        assertEquals("Post not found", exception.message)
    }


    @Test
    fun `updateComment should update the text of existing comment`() {
        val newText = "Updated text"
        val updatedComment = commentService.updateComment(comment1.id!!, newText)
        assertEquals(newText, updatedComment.text)
    }


    @Test
    fun `delete should remove comment by id`() {
        assertTrue(commentRepository.existsById(comment1.id!!))
        commentService.delete(comment1.id!!)
        val existsAfterDelete = commentRepository.existsById(comment1.id!!)
        assertFalse(existsAfterDelete)
    }
}