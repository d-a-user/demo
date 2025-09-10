package com.example.blog.service

import com.example.blog.TestcontainersConfiguration
import com.example.blog.model.Like
import com.example.blog.model.Post
import com.example.blog.model.User
import com.example.blog.repository.LikeRepository
import com.example.blog.repository.PostRepository
import com.example.blog.repository.UserRepository
import org.springframework.transaction.annotation.Transactional
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import java.time.LocalDateTime

@SpringBootTest
@Import(TestcontainersConfiguration::class)
@Transactional
class LikeServiceIntegrationTest @Autowired constructor(
    private val likeRepository: LikeRepository,
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    private val likeService: LikeService
) {

    lateinit var savedUser: User
    lateinit var savedPost: Post
    lateinit var savedLike: Like

    @BeforeEach
    fun setup() {
        savedUser = userRepository.save(User(id = null, email = "test@example.com", username = "testuser"))
        savedPost = postRepository.save(
            Post(
                id = null,
                author = savedUser,
                editor = savedUser,
                title = "Test post",
                content = "Test content",
            )
        )
        savedLike = likeRepository.save(
            Like(
                id = null,
                user = savedUser,
                post = savedPost,
                createdAt = LocalDateTime.now()
            )
        )
    }

    @Test
    fun `findById should return Like when exists`() {
        val like = likeService.findById(savedLike.id!!)
        assertNotNull(like)
        assertEquals(savedLike.id, like.id)
        assertEquals(savedUser.id, like.user.id)
        assertEquals(savedPost.id, like.post.id)
    }

    @Test
    fun `findById should throw exception when Like does not exist`() {
        val nonExistentId = -1L
        val ex = assertThrows<NoSuchElementException> {
            likeService.findById(nonExistentId)
        }
        assertEquals("Like with id $nonExistentId not found", ex.message)
    }

    @Test
    fun `findByUserAndPost should return null when Like does not exist`() {
        likeRepository.deleteAll()
        val result = likeService.findByUserAndPost(savedUser.id!!, savedPost.id!!)
        assertNull(result)
    }

    @Test
    fun `test findAllByPost should return list of likes for post`() {
        val likes = likeService.findAllByPost(savedPost.id!!)
        assertEquals(1, likes.size)
        assertEquals(savedPost.id, likes[0].post.id)
    }

    @Test
    fun `test addLike should add new like`() {
        val like = likeService.addLike(savedUser.id!!, savedPost.id!!)
        assertNotNull(like.id)
        assertEquals(savedUser.id, like.user.id)
        assertEquals(savedPost.id, like.post.id)

        // Попытка поставить лайк два раза не создаст новый, а вернет существующий
        val secondLike = likeService.addLike(savedUser.id!!, savedPost.id!!)
        assertEquals(like.id, secondLike.id)
    }

    @Test
    fun `test removeLike should remove existing like`() {
        likeService.removeLike(savedUser.id!!, savedPost.id!!)
        val foundLike = likeRepository.findById(savedLike.id!!)
        assertTrue(foundLike.isEmpty)
    }

    @Test
    fun `test removeLike should throw if like not found`() {
        likeRepository.deleteById(savedLike.id!!)
        assertThrows<NoSuchElementException> {
            likeService.removeLike(savedUser.id!!, savedPost.id!!)
        }
    }
}