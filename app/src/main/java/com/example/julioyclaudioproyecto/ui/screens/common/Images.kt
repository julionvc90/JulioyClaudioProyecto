package com.example.julioyclaudioproyecto.ui.screens.common

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.julioyclaudioproyecto.local.ImageStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

/** Carga la imagen en segundo plano para no bloquear la interfaz. */
@Composable
fun rememberImageBitmap(path: String?, maxSize: Int = 512): ImageBitmap? {
    val bitmap by produceState<ImageBitmap?>(initialValue = null, path) {
        value = if (path == null) null else withContext(Dispatchers.IO) {
            ImageStorage.loadBitmap(path, maxSize)?.asImageBitmap()
        }
    }
    return bitmap
}

/** Foto de perfil circular con borde; si no hay foto muestra un ícono. */
@Composable
fun ProfileAvatar(path: String?, size: Dp = 96.dp) {
    val image = rememberImageBitmap(path)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(BorderStroke(3.dp, MaterialTheme.colorScheme.primary), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        // Transición suave cuando la foto cambia.
        AnimatedContent(targetState = image, transitionSpec = { fadeIn() togetherWith fadeOut() }, label = "avatar") { img ->
            if (img != null) {
                Image(img, contentDescription = "Foto de perfil", contentScale = ContentScale.Crop, modifier = Modifier.size(size))
            } else {
                Icon(
                    Icons.Filled.Person, contentDescription = "Sin foto",
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(size / 2)
                )
            }
        }
    }
}

/** Miniatura cuadrada con esquinas redondeadas para las evidencias. */
@Composable
fun EvidenceImage(path: String, size: Dp = 110.dp) {
    val image = rememberImageBitmap(path, maxSize = 400)
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (image != null) {
            Image(image, contentDescription = "Evidencia", contentScale = ContentScale.Crop, modifier = Modifier.size(size))
        } else {
            Icon(Icons.Filled.AccountBox, contentDescription = null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

/**
 * Botones para obtener una foto desde la cámara o la galería (recursos nativos).
 * - Cámara: pide el permiso CAMERA en tiempo de ejecución y guarda la foto en un archivo interno.
 * - Galería: usa el selector de fotos del sistema (no requiere permisos) y copia la imagen a la app.
 * Entrega la ruta del archivo guardado en onPhotoSaved.
 */
@Composable
fun PhotoSourceButtons(
    folder: String,
    onPhotoSaved: (String) -> Unit,
    onError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val storage = remember { ImageStorage(context) }
    var pendingPath by rememberSaveable { mutableStateOf<String?>(null) }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { saved ->
        val file = pendingPath?.let { File(it) }
        if (saved && file != null && file.length() > 0) onPhotoSaved(file.absolutePath)
        else file?.delete()
        pendingPath = null
    }

    fun openCamera() {
        try {
            val (file, uri) = storage.newCameraFile(folder)
            pendingPath = file.absolutePath
            takePicture.launch(uri)
        } catch (e: ActivityNotFoundException) {
            onError("No hay una app de cámara disponible en este dispositivo")
        } catch (e: IllegalArgumentException) {
            onError("No se pudo preparar el archivo para la foto")
        }
    }

    val requestPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) openCamera()
        else onError("Permiso de cámara denegado. Puedes elegir una foto de la galería")
    }

    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            try {
                onPhotoSaved(storage.copyFromGallery(uri, folder).absolutePath)
            } catch (e: IOException) {
                onError("No se pudo copiar la imagen seleccionada")
            } catch (e: SecurityException) {
                onError("No hay permiso para leer esa imagen")
            }
        }
    }

    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                if (granted) openCamera() else requestPermission.launch(Manifest.permission.CAMERA)
            },
            modifier = Modifier.weight(1f)
        ) { Text("📷  Cámara") }
        Spacer(Modifier.width(0.dp))
        OutlinedButton(
            onClick = {
                pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            modifier = Modifier.weight(1f)
        ) { Text("🖼  Galería") }
    }
}
