package com.example.julioyclaudioproyecto.local

import java.security.MessageDigest

/** Convierte contraseñas en un hash SHA-256 para no guardarlas en texto plano. */
object PasswordHasher {
    fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    fun matches(password: String, hash: String): Boolean = hash(password) == hash
}
