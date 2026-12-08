package com.example.julioyclaudioproyecto.validation

import com.example.julioyclaudioproyecto.data.model.Dates

/**
 * Regla de validación de un campo (clase base abstracta).
 * Cada subclase implementa isValid a su manera (polimorfismo) y trae su propio mensaje.
 * Las reglas, salvo Required, no se aplican a campos vacíos: así sirven también para campos opcionales.
 */
abstract class ValidationRule(val message: String) {
    protected open val checksBlank: Boolean = false

    protected abstract fun isValid(value: String): Boolean

    /** Devuelve el mensaje de error o null si el valor es válido. */
    fun validate(value: String): String? = when {
        value.isBlank() && !checksBlank -> null
        isValid(value.trim()) -> null
        else -> message
    }
}

class Required(message: String = "Este campo es obligatorio") : ValidationRule(message) {
    override val checksBlank = true
    override fun isValid(value: String) = value.isNotBlank()
}

class EmailFormat(message: String = "Ingresa un correo válido (ej. nombre@dominio.cl)") : ValidationRule(message) {
    private val regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    override fun isValid(value: String) = regex.matches(value)
}

class MinLength(private val min: Int, message: String = "Debe tener al menos $min caracteres") : ValidationRule(message) {
    override fun isValid(value: String) = value.length >= min
}

class MaxLength(private val max: Int, message: String = "Máximo $max caracteres") : ValidationRule(message) {
    override fun isValid(value: String) = value.length <= max
}

class PasswordStrength(
    message: String = "Debe combinar letras y números"
) : ValidationRule(message) {
    override fun isValid(value: String) = value.any { it.isLetter() } && value.any { it.isDigit() }
}

class PhoneFormat(message: String = "Teléfono inválido (8 a 12 dígitos, puede iniciar con +)") : ValidationRule(message) {
    private val regex = Regex("^\\+?[0-9 ]{8,15}$")
    override fun isValid(value: String) = regex.matches(value) && value.count { it.isDigit() } in 8..12
}

class IntegerRange(
    private val min: Int,
    private val max: Int = Int.MAX_VALUE,
    message: String = if (max == Int.MAX_VALUE) "Ingresa un número entero mayor o igual a $min"
    else "Ingresa un número entre $min y $max"
) : ValidationRule(message) {
    override fun isValid(value: String) = value.toIntOrNull()?.let { it in min..max } ?: false
}

class DateFormat(message: String = "Fecha inválida, usa dd/mm/aaaa") : ValidationRule(message) {
    override fun isValid(value: String) = Dates.parse(value) != null
}

/** Fecha en formato del microservicio (AAAA-MM-DD). */
class IsoDateFormat(message: String = "Fecha inválida, usa AAAA-MM-DD") : ValidationRule(message) {
    private val regex = Regex("\\d{4}-(0[1-9]|1[0-2])-(0[1-9]|[12]\\d|3[01])")
    override fun isValid(value: String) = regex.matches(value)
}

class DigitsCode(private val length: Int, message: String = "El código tiene $length dígitos") : ValidationRule(message) {
    override fun isValid(value: String) = value.length == length && value.all { it.isDigit() }
}

/** Compara contra otro valor, por ejemplo "confirmar contraseña". */
class MatchesValue(private val other: String, message: String = "Las contraseñas no coinciden") : ValidationRule(message) {
    override val checksBlank = true
    override fun isValid(value: String) = value == other
}

/** Aplica las reglas en orden y devuelve el primer error encontrado. */
object Validator {
    fun check(value: String, vararg rules: ValidationRule): String? =
        rules.firstNotNullOfOrNull { it.validate(value) }
}
