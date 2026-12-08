package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.data.model.Post
import com.example.julioyclaudioproyecto.repository.PostRepository
import com.example.julioyclaudioproyecto.viewmodel.PostViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest : FunSpec({

    val first = Post(userId = 1, id = 1, title = "Primero", body = "A")
    val second = Post(userId = 1, id = 2, title = "Segundo", body = "B")

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    test("fetchPosts carga la lista y termina sin error") {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } returns listOf(first, second)
        val vm = PostViewModel(repo)

        vm.fetchPosts()

        vm.postList shouldBe listOf(first, second)
        vm.loading shouldBe false
        vm.error shouldBe null
    }

    test("fetchPosts informa el error cuando la API falla") {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } throws RuntimeException("Sin conexión")
        val vm = PostViewModel(repo)

        vm.fetchPosts()

        vm.postList shouldBe emptyList()
        vm.loading shouldBe false
        vm.error shouldBe "Error al cargar los posts: Sin conexión"
    }

    test("deletePost quita el post de la lista") {
        val repo = mockk<PostRepository>()
        coEvery { repo.getPosts() } returns listOf(first, second)
        coEvery { repo.deletePost(1) } returns Unit
        val vm = PostViewModel(repo)
        vm.fetchPosts()

        vm.deletePost(1)

        vm.postList shouldBe listOf(second)
    }
})
