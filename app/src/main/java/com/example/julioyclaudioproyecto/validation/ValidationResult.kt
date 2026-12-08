package com.example.julioyclaudioproyecto.validation

/**
 * Resultado de validar un formulario: errores por campo y, si todo está bien, el objeto ya construido.
 */
data class ValidationResult<out T>(val errors: Map<String, String>, val value: T?) {
    val isValid: Boolean get() = errors.isEmpty() && value != null

    companion object {
        /** Arma el resultado: solo construye el valor si no hubo errores. */
        fun <T> of(errors: Map<String, String?>, build: () -> T): ValidationResult<T> {
            val clean = errors.filterValues { it != null }.mapValues { it.value!! }
            return ValidationResult(clean, if (clean.isEmpty()) build() else null)
        }
    }
}
