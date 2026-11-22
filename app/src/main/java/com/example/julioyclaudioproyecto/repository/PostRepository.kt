package com.example.julioyclaudioproyecto.repository

import com.example.julioyclaudioproyecto.data.model.Post
import com.example.julioyclaudioproyecto.remote.ApiService
import com.example.julioyclaudioproyecto.remote.RetrofitInstance

open class PostRepository(private val api: ApiService = RetrofitInstance.api) {

    open suspend fun getPosts(): List<Post> = api.getPosts()

    open suspend fun createPost(post: Post): Post = api.createPost(post)

    open suspend fun updatePost(post: Post): Post = api.updatePost(post.id, post)

    open suspend fun deletePost(id: Int) {
        val response = api.deletePost(id)
        if (!response.isSuccessful) throw IllegalStateException("Error HTTP ${response.code()}")
    }
}
