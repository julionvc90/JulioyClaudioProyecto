package com.example.julioyclaudioproyecto.validation

/** Validaciones de organizaciones y contactos (locales y del microservicio). */
object OrganizationValidator {

    fun organization(name: String, type: String, commune: String, region: String): Map<String, String> =
        AuthValidator.clean(
            "name" to Validator.check(name, Required("Ingresa el nombre"), MinLength(3), MaxLength(80)),
            "type" to Validator.check(type, Required("Selecciona el tipo")),
            "commune" to Validator.check(commune, Required("Ingresa la comuna")),
            "region" to Validator.check(region, Required("Ingresa la región")),
            )

    fun contact(name: String, area: String, email: String, phone: String): Map<String, String> =
        AuthValidator.clean(
            "name" to Validator.check(name, Required("Ingresa el nombre del contacto"), MinLength(3)),
            "area" to Validator.check(area, Required("Selecciona el área")),
            "email" to Validator.check(email, EmailFormat()),
            "phone" to Validator.check(phone, PhoneFormat())
        )
}
