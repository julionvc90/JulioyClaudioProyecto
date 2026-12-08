package com.example.julioyclaudioproyecto.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julioyclaudioproyecto.data.model.Post
import com.example.julioyclaudioproyecto.repository.PostRepository
import com.example.julioyclaudioproyecto.remote.RemoteErrors
import kotlinx.coroutines.launch

open class PostViewModel(private val repo: PostRepository = PostRepository()) : ViewModel() {

    open var postList by mutableStateOf<List<Post>>(emptyList())
        protected set
    open var loading by mutableStateOf(false)
        protected set
    open var error by mutableStateOf<String?>(null)
        protected set

    open fun fetchPosts() {
        viewModelScope.launch {
            loading = true
            error = null
            try {
                postList = repo.getPosts()
            } catch (e: Exception) {
                error = RemoteErrors.describe(e, "Error al cargar los posts")
            } finally {
                loading = false
            }
        }
    }

    fun createPost(title: String, body: String) {
        viewModelScope.launch {
            error = null
            try {
                val created = repo.createPost(Post(userId = 1, id = 0, title = title, body = body))
                postList = listOf(created) + postList
            } catch (e: Exception) {
                error = RemoteErrors.describe(e, "Error al crear el post")
            }
        }
    }

    fun updatePost(post: Post) {
        viewModelScope.launch {
            error = null
            try {
                val updated = repo.updatePost(post)
                postList = postList.map { if (it.id == post.id) updated else it }
            } catch (e: Exception) {
                error = RemoteErrors.describe(e, "Error al actualizar el post")
            }
        }
    }

    fun deletePost(id: Int) {
        viewModelScope.launch {
            error = null
            try {
                repo.deletePost(id)
                postList = postList.filter { it.id != id }
            } catch (e: Exception) {
                error = RemoteErrors.describe(e, "Error al eliminar el post")
            }
        }
    }
}
