package com.example.blog.service

import com.example.blog.TestcontainersConfiguration
import com.example.blog.model.User
import com.example.blog.repository.CommentRepository
import com.example.blog.repository.LikeRepository
import com.example.blog.repository.PostRepository
import com.example.blog.repository.UserRepository
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Import
import org.springframework.transaction.annotation.Transactional

@SpringBootTest
@Import(TestcontainersConfiguration::class)
@Transactional
class UserServiceIntegrationTest @Autowired constructor(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    private val likeRepository: LikeRepository,
    private val commentRepository: CommentRepository,
    private val userService: UserService
) {

    lateinit var user1: User
    lateinit var user2: User

    @BeforeEach
    fun setup() {
        user1 = userRepository.save(User(
            id = null,
            email = "user1@example.com",
            username = "user1"
        ))

        user2 = userRepository.save(User(
            id = null,
            email = "user2@example.com",
            username = "user2"
        ))
    }

    @Test
    fun `findById returns user when user exists`() {
        val savedUser = userRepository.save(
            User(
                id = null,
                email = "test@example.com",
                username = "testuser"
            )
        )

        val user = userService.findById(savedUser.id!!)

        assertEquals(savedUser.id, user.id)
        assertEquals("testuser", user.username)
        assertEquals("test@example.com", user.email)
    }

    @Test
    fun `findById throws NoSuchElementException when user does not exist`() {
        val nonExistentId = 9999L

        val exception = assertThrows<NoSuchElementException> {
            userService.findById(nonExistentId)
        }

        assertEquals("User with id $nonExistentId not found", exception.message)
    }


    @Test
    fun `findByEmail возвращает юзера по email`() {
        val user = userService.findByEmail("user1@example.com")!!
        assertEquals(user1.id, user.id)
        assertEquals("user1@example.com", user.email)
        assertEquals("user1", user.username)
    }

    @Test
    fun `findByEmail выбрасывает NoSuchElementException если пользователь не найден`() {
        val exception = assertThrows<NoSuchElementException> {
            userService.findByEmail("nonexistent@example.com")
        }
        assertTrue(exception.message?.contains("nonexistent@example.com") == true)
    }

    @Test
    fun `findByUsername возвращает юзера по username`() {
        val user = userService.findByUsername("user1")!!
        assertEquals(user1.id, user.id)
    }

    @Test
    fun `findByUsername выбрасывает NoSuchElementException если пользователь не найден`() {
        val ex = assertThrows<NoSuchElementException> {
            userService.findByUsername("nonexistent")
        }
        assertTrue(ex.message?.contains("nonexistent") == true)
    }

    @Test
    fun `create сохраняет нового пользователя`() {
        val newUser = User(id = null, email = "newuser@example.com", username = "newuser")
        val saved = userService.create(newUser)

        assertNotNull(saved.id)
        assertEquals("newuser@example.com", saved.email)
        assertEquals("newuser", saved.username)

        val found = userRepository.findById(saved.id!!)
        assertTrue(found.isPresent)
    }

    @Test
    fun `update изменяет email и username пользователя`() {
        val updatedInfo = User(id = null, email = "updated@example.com", username = "updatedUser")
        val updatedUser = userService.update(user1.id!!, updatedInfo)

        assertEquals(user1.id, updatedUser.id)
        assertEquals("updated@example.com", updatedUser.email)
        assertEquals("updatedUser", updatedUser.username)

        val fromDb = userRepository.findById(user1.id!!).get()
        assertEquals("updated@example.com", fromDb.email)
        assertEquals("updatedUser", fromDb.username)
    }

    @Test
    fun `delete удаляет пользователя`() {
        userService.delete(user1.id!!)

        val found = userRepository.findById(user1.id!!)
        assertFalse(found.isPresent)
    }

}