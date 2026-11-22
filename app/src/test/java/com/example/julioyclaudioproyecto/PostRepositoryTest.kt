package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.data.model.Post
import com.example.julioyclaudioproyecto.remote.ApiService
import com.example.julioyclaudioproyecto.repository.PostRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk

class PostRepositoryTest : FunSpec({

    val api = mockk<ApiService>()
    val repo = PostRepository(api)
    val post = Post(userId = 1, id = 7, title = "Título", body = "Contenido")

    test("getPosts devuelve la lista entregada por la API") {
        coEvery { api.getPosts() } returns listOf(post)

        repo.getPosts() shouldBe listOf(post)
    }
})
