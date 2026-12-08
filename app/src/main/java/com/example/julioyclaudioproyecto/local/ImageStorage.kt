package com.example.julioyclaudioproyecto.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.IOException

/**
 * Guarda las fotos (cámara o galería) en el almacenamiento interno privado de la app.
 * Otras apps no pueden leerlas y se borran si se desinstala la app.
 */
class ImageStorage(private val context: Context) {

    private fun folder(name: String): File = File(context.filesDir, name).apply { mkdirs() }

    /** Crea un archivo vacío y su Uri para que la cámara escriba la foto ahí. */
    fun newCameraFile(folderName: String): Pair<File, Uri> {
        val file = File(folder(folderName), "foto_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return file to uri
    }

    /** Copia una imagen elegida en la galería al almacenamiento interno. */
    @Throws(IOException::class)
    fun copyFromGallery(uri: Uri, folderName: String): File {
        val file = File(folder(folderName), "galeria_${System.currentTimeMillis()}.jpg")
        val input = context.contentResolver.openInputStream(uri) ?: throw IOException("No se pudo leer la imagen")
        input.use { inp -> file.outputStream().use { out -> inp.copyTo(out) } }
        return file
    }

    companion object {
        const val PROFILE = "perfil"
        const val EVIDENCES = "evidencias"

        /** Lee la imagen reducida al tamaño pedido para no gastar memoria. */
        fun loadBitmap(path: String, maxSize: Int = 1024): Bitmap? {
            val file = File(path)
            if (!file.exists() || file.length() == 0L) return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            var sample = 1
            while (bounds.outWidth / sample > maxSize || bounds.outHeight / sample > maxSize) sample *= 2
            return BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample })
        }
    }
}
