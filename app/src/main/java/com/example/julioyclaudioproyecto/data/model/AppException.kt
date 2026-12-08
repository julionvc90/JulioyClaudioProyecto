package com.example.julioyclaudioproyecto.data.model

/** Errores de negocio propios. Cada subclase lleva el mensaje que se muestra al usuario. */
sealed class AppException(message: String) : Exception(message) {
    class InvalidCredentials : AppException("Correo o contraseña incorrectos")
    class InactiveUser : AppException("Tu cuenta está desactivada. Contacta al administrador")
    class EmailAlreadyRegistered : AppException("Ese correo ya está registrado")
    class UserNotFound : AppException("No existe una cuenta con ese correo")
    class InvalidResetCode : AppException("El código de recuperación no es correcto")
    class WrongCurrentPassword : AppException("La contraseña actual no es correcta")
    class OrganizationInUse : AppException("No se puede eliminar: la organización tiene eventos asociados")
    class NotAllowed : AppException("Tu rol no tiene permiso para esta acción")
}
