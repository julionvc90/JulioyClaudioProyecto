package com.example.julioyclaudioproyecto.remote

import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

/**
 * Traduce las excepciones de red a mensajes entendibles para el usuario.
 * Se usa en los ViewModels remotos dentro de sus bloques try-catch.
 */
object RemoteErrors {

    fun describe(e: Throwable, action: String): String = when (e) {
        is SocketTimeoutException -> "$action: el servidor tardó demasiado en responder."
        is IOException -> "$action: sin conexión con el servidor. Revisa que el microservicio esté encendido."
        is HttpException -> when (e.code()) {
            400 -> "$action: datos inválidos (HTTP 400)."
            404 -> "$action: el registro no existe (HTTP 404)."
            in 500..599 -> "$action: error interno del servidor (HTTP ${e.code()})."
            else -> "$action: error HTTP ${e.code()}."
        }
        is IllegalArgumentException, is IllegalStateException -> "$action: ${e.message}"
        else -> "$action: ${e.message ?: "error inesperado"}"
    }
}
