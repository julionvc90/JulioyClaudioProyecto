package com.example.julioyclaudioproyecto.validation

/** Validaciones de login, registro, recuperación de contraseña y perfil. */
object AuthValidator {

    private fun email(v: String) = Validator.check(v, Required("Ingresa tu correo"), EmailFormat())

    private fun newPassword(v: String) =
        Validator.check(v, Required("Ingresa una contraseña"), MinLength(6), PasswordStrength())

    fun login(email: String, password: String): Map<String, String> = clean(
        "email" to email(email),
        "password" to Validator.check(password, Required("Ingresa tu contraseña"))
    )

    fun register(
        name: String, email: String, password: String, confirm: String, zone: String, phone: String
    ): Map<String, String> = clean(
        "name" to Validator.check(name, Required("Ingresa tu nombre"), MinLength(3), MaxLength(60)),
        "email" to email(email),
        "password" to newPassword(password),
        "confirm" to Validator.check(confirm, MatchesValue(password)),
        "zone" to Validator.check(zone, Required("Indica tu zona o comuna de trabajo")),
        "phone" to Validator.check(phone, PhoneFormat())
    )

    fun recoveryEmail(email: String): Map<String, String> = clean("email" to email(email))

    fun resetPassword(code: String, password: String, confirm: String): Map<String, String> = clean(
        "code" to Validator.check(code, Required("Ingresa el código"), DigitsCode(6)),
        "password" to newPassword(password),
        "confirm" to Validator.check(confirm, MatchesValue(password))
    )

    fun profile(name: String, email: String, zone: String, phone: String): Map<String, String> = clean(
        "name" to Validator.check(name, Required("Ingresa tu nombre"), MinLength(3), MaxLength(60)),
        "email" to email(email),
        "zone" to Validator.check(zone, Required("Indica tu zona")),
        "phone" to Validator.check(phone, PhoneFormat())
    )

    fun changePassword(current: String, password: String, confirm: String): Map<String, String> = clean(
        "current" to Validator.check(current, Required("Ingresa tu contraseña actual")),
        "password" to (newPassword(password)
            ?: if (password == current) "La nueva contraseña debe ser distinta a la actual" else null),
        "confirm" to Validator.check(confirm, MatchesValue(password))
    )

    internal fun clean(vararg pairs: Pair<String, String?>): Map<String, String> =
        pairs.filter { it.second != null }.associate { it.first to it.second!! }
}
