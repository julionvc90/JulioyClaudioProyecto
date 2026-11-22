package com.example.julioyclaudioproyecto.ui.screens.remote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.julioyclaudioproyecto.data.model.Post
import com.example.julioyclaudioproyecto.viewmodel.PostViewModel
import com.example.julioyclaudioproyecto.ui.screens.common.AppTextField
import com.example.julioyclaudioproyecto.ui.screens.common.ConfirmDialog

@Composable
fun PostScreen(vm: PostViewModel) {
    var editing by remember { mutableStateOf<Post?>(null) }
    var creating by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<Post?>(null) }

    LaunchedEffect(Unit) { vm.fetchPosts() }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Posts (API externa)", style = MaterialTheme.typography.titleMedium)
            Row {
                TextButton(onClick = { vm.fetchPosts() }) { Text("Recargar") }
                Button(onClick = { creating = true }) { Text("Nuevo") }
            }
        }

        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Box(Modifier.fillMaxSize()) {
            if (vm.loading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(vm.postList) { _, post ->
                        Card(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Título", style = MaterialTheme.typography.labelSmall)
                                Text(post.title, style = MaterialTheme.typography.titleSmall)
                                Text(post.body, style = MaterialTheme.typography.bodySmall)
                                Row {
                                    TextButton(onClick = { editing = post }) { Text("Editar") }
                                    TextButton(onClick = { deleting = post }) {
                                        Text("Eliminar", color = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (creating) {
        PostDialog(
            title = "Nuevo post",
            initial = null,
            onDismiss = { creating = false },
            onSave = { t, b ->
                vm.createPost(t, b)
                creating = false
            }
        )
    }

    editing?.let { post ->
        PostDialog(
            title = "Editar post",
            initial = post,
            onDismiss = { editing = null },
            onSave = { t, b ->
                vm.updatePost(post.copy(title = t, body = b))
                editing = null
            }
        )
    }

    deleting?.let { post ->
        ConfirmDialog(
            title = "Eliminar post",
            text = "¿Eliminar el post \"${post.title}\"?",
            onDismiss = { deleting = null },
            onConfirm = {
                vm.deletePost(post.id)
                deleting = null
            }
        )
    }
}

@Composable
private fun PostDialog(title: String, initial: Post?, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var t by remember { mutableStateOf(initial?.title ?: "") }
    var b by remember { mutableStateOf(initial?.body ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppTextField("Título", t, { t = it })
                AppTextField("Contenido", b, { b = it }, singleLine = false)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(t.trim(), b.trim()) }, enabled = t.isNotBlank()) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
