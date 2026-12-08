package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.validation.*
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class ValidationRulesTest : FunSpec({

    test("Required rechaza texto vacío o con solo espacios") {
        Required("Obligatorio").validate("   ") shouldBe "Obligatorio"
        Required("Obligatorio").validate("Hola").shouldBeNull()
    }

    test("las reglas no obligatorias aceptan un campo vacío") {
        EmailFormat().validate("").shouldBeNull()
        PhoneFormat().validate("").shouldBeNull()
        DateFormat().validate("").shouldBeNull()
    }

    test("EmailFormat valida la estructura del correo") {
        EmailFormat().validate("ana@demo.cl").shouldBeNull()
        EmailFormat().validate("ana@demo").shouldNotBeNull()
        EmailFormat().validate("sin-arroba.cl").shouldNotBeNull()
    }

    test("MinLength y MaxLength controlan el largo") {
        MinLength(3).validate("ab").shouldNotBeNull()
        MinLength(3).validate("abc").shouldBeNull()
        MaxLength(5).validate("123456").shouldNotBeNull()
        MaxLength(5).validate("12345").shouldBeNull()
    }

    test("PasswordStrength exige letras y números") {
        PasswordStrength().validate("abcdef").shouldNotBeNull()
        PasswordStrength().validate("123456").shouldNotBeNull()
        PasswordStrength().validate("abc123").shouldBeNull()
    }

    test("PhoneFormat acepta teléfonos chilenos y rechaza letras") {
        PhoneFormat().validate("+56 9 1234 5678").shouldBeNull()
        PhoneFormat().validate("912345678").shouldBeNull()
        PhoneFormat().validate("12ab").shouldNotBeNull()
    }

    test("IntegerRange valida números dentro del rango") {
        IntegerRange(0, 10).validate("5").shouldBeNull()
        IntegerRange(0, 10).validate("11").shouldNotBeNull()
        IntegerRange(0, 10).validate("-1").shouldNotBeNull()
        IntegerRange(0).validate("abc").shouldNotBeNull()
    }

    test("DateFormat acepta dd/mm/aaaa y rechaza fechas imposibles") {
        DateFormat().validate("15/03/2026").shouldBeNull()
        DateFormat().validate("31/02/2026").shouldNotBeNull()
        DateFormat().validate("2026-03-15").shouldNotBeNull()
    }

    test("IsoDateFormat acepta AAAA-MM-DD") {
        IsoDateFormat().validate("2026-03-15").shouldBeNull()
        IsoDateFormat().validate("2026-13-01").shouldNotBeNull()
        IsoDateFormat().validate("15/03/2026").shouldNotBeNull()
    }

    test("DigitsCode exige la cantidad exacta de dígitos") {
        DigitsCode(6).validate("123456").shouldBeNull()
        DigitsCode(6).validate("12345").shouldNotBeNull()
        DigitsCode(6).validate("12345a").shouldNotBeNull()
    }

    test("MatchesValue compara incluso cuando el campo está vacío") {
        MatchesValue("abc123").validate("abc123").shouldBeNull()
        MatchesValue("abc123").validate("").shouldNotBeNull()
    }

    test("Validator.check devuelve el primer error en orden") {
        Validator.check("", Required("Falta"), MinLength(3)) shouldBe "Falta"
        Validator.check("ab", Required("Falta"), MinLength(3, "Muy corto")) shouldBe "Muy corto"
        Validator.check("abcd", Required("Falta"), MinLength(3)).shouldBeNull()
    }

    test("ValidationResult solo construye el valor cuando no hay errores") {
        val ok = ValidationResult.of(mapOf("a" to null)) { 42 }
        ok.isValid shouldBe true
        ok.value shouldBe 42
        val bad = ValidationResult.of(mapOf("a" to "Error")) { 42 }
        bad.isValid shouldBe false
        bad.value.shouldBeNull()
        bad.errors shouldBe mapOf("a" to "Error")
    }
})
