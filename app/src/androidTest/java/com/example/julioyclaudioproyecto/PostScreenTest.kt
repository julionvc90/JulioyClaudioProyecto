package com.example.julioyclaudioproyecto

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.julioyclaudioproyecto.data.model.Post
import com.example.julioyclaudioproyecto.ui.screens.remote.PostScreen
import com.example.julioyclaudioproyecto.viewmodel.PostViewModel
import org.junit.Rule
import org.junit.Test

class FakePostViewModel(posts: List<Post>) : PostViewModel() {
    override var postList: List<Post> by mutableStateOf(posts)
        protected set
    override var loading: Boolean by mutableStateOf(false)
        protected set
    override var error: String? by mutableStateOf(null)
        protected set

    override fun fetchPosts() {}
}

class PostScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun muestraElTituloDeLosPosts() {
        val vm = FakePostViewModel(
            listOf(
                Post(userId = 1, id = 1, title = "Primer post de prueba", body = "Contenido uno"),
                Post(userId = 1, id = 2, title = "Segundo post de prueba", body = "Contenido dos")
            )
        )

        composeRule.setContent { PostScreen(vm) }

        composeRule.onNodeWithText("Primer post de prueba").assertIsDisplayed()
        composeRule.onNodeWithText("Segundo post de prueba").assertIsDisplayed()
    }
}
