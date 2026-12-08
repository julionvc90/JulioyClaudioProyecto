package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.validation.*
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.maps.shouldContainKeys
import io.kotest.matchers.maps.shouldNotContainKey
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class FormValidatorsTest : FunSpec({

    context("AuthValidator") {
        test("login sin datos marca correo y contraseña") {
            AuthValidator.login("", "").shouldContainKeys("email", "password")
        }
        test("login correcto no tiene errores") {
            AuthValidator.login("admin@demo.cl", "demo123").shouldBeEmpty()
        }
        test("registro detecta contraseñas distintas y teléfono inválido") {
            val e = AuthValidator.register("Ana Pérez", "ana@demo.cl", "abc123", "abc124", "Santiago", "xx")
            e.shouldContainKeys("confirm", "phone")
            e.shouldNotContainKey("email")
        }
        test("registro válido") {
            AuthValidator.register("Ana Pérez", "ana@demo.cl", "abc123", "abc123", "Santiago", "+56 9 1234 5678")
                .shouldBeEmpty()
        }
        test("recuperación exige un correo válido") {
            AuthValidator.recoveryEmail("malo").shouldContainKey("email")
            AuthValidator.recoveryEmail("ana@demo.cl").shouldBeEmpty()
        }
        test("restablecer exige código de 6 dígitos") {
            AuthValidator.resetPassword("123", "abc123", "abc123").shouldContainKey("code")
            AuthValidator.resetPassword("123456", "abc123", "abc123").shouldBeEmpty()
        }
        test("perfil valida nombre y zona") {
            AuthValidator.profile("", "ana@demo.cl", "", "").shouldContainKeys("name", "zone")
            AuthValidator.profile("Ana", "ana@demo.cl", "Maipú", "").shouldBeEmpty()
        }
        test("la nueva contraseña debe ser distinta a la actual") {
            AuthValidator.changePassword("abc123", "abc123", "abc123")["password"] shouldBe
                "La nueva contraseña debe ser distinta a la actual"
            AuthValidator.changePassword("abc123", "nueva99", "nueva99").shouldBeEmpty()
        }
    }

    context("OpportunityValidator") {
        val ok = OpportunityForm(
            name = "Feria de empleo", organizationId = 1, type = "FERIA", eventName = "Feria 2026",
            startDate = "10/05/2026", endDate = "11/05/2026", commune = "Santiago", region = "RM",
            attendees = "300", cost = "1000", priority = "ALTA", responsibleId = 3
        )
        test("formulario válido construye la oportunidad") {
            val r = OpportunityValidator.validate(ok)
            r.isValid shouldBe true
            r.value!!.name shouldBe "Feria de empleo"
            r.value!!.expectedAttendees shouldBe 300
        }
        test("fecha de término anterior al inicio") {
            OpportunityValidator.validate(ok.copy(endDate = "01/05/2026")).errors.shouldContainKey("endDate")
        }
        test("faltan organización y responsable") {
            OpportunityValidator.validate(ok.copy(organizationId = null, responsibleId = null)).errors
                .shouldContainKeys("organization", "responsible")
        }
        test("asistentes no numéricos") {
            OpportunityValidator.validate(ok.copy(attendees = "muchos")).errors.shouldContainKey("attendees")
        }
        test("sin fecha de término usa la de inicio") {
            val r = OpportunityValidator.validate(ok.copy(endDate = ""))
            r.value!!.endDate shouldBe r.value!!.startDate
        }
        test("validación del formulario remoto") {
            OpportunityValidator.remote("", "", "10/05/2026").shouldContainKeys("name", "organization", "date")
            OpportunityValidator.remote("Feria", "Duoc", "2026-05-10").shouldBeEmpty()
        }
    }

    context("OrganizationValidator") {
        test("organización incompleta") {
            OrganizationValidator.organization("", "", "", "").shouldContainKeys("name", "type", "commune", "region")
        }
        test("organización válida") {
            OrganizationValidator.organization("Duoc UC", "Educación", "Santiago", "RM").shouldBeEmpty()
        }
        test("contacto con correo inválido") {
            OrganizationValidator.contact("Juan Soto", "Marketing", "juan@", "").shouldContainKey("email")
        }
        test("contacto válido") {
            OrganizationValidator.contact("Juan Soto", "Marketing", "juan@duoc.cl", "+56 9 8765 4321").shouldBeEmpty()
        }
    }

    context("ActivationValidator") {
        val form = ResultForm("12/05/2026", "100", "40", "30", "10", 4, "Buen flujo de público", "Llamar interesados")
        test("resultado válido") {
            val r = ActivationValidator.result(7, form)
            r.isValid shouldBe true
            r.value!!.opportunityId shouldBe 7
            r.value!!.nextActions shouldBe "Llamar interesados"
        }
        test("ninguna cifra puede superar a los asistentes") {
            ActivationValidator.result(7, form.copy(signups = "500")).errors["signups"] shouldBe
                "Los inscripciones no pueden superar a los asistentes"
        }
        test("campos obligatorios del resultado") {
            ActivationValidator.result(7, ResultForm()).errors
                .shouldContainKeys("date", "attendees", "contacts", "interested", "signups", "lessons")
        }
        test("condiciones") {
            ActivationValidator.conditions("").shouldNotBeNull()
            ActivationValidator.conditions("Stand de 3x3, montaje 8:00").shouldBeNull()
        }
        test("gestión con próxima acción exige fecha") {
            ActivationValidator.followUp("Llamada ok", "Enviar propuesta", "").shouldContainKey("nextDate")
            ActivationValidator.followUp("", "", "").shouldContainKey("result")
            ActivationValidator.followUp("Llamada ok", "Enviar propuesta", "20/05/2026").shouldBeEmpty()
        }
        test("descripción de evidencia") {
            ActivationValidator.evidenceDescription("a".repeat(121)).shouldNotBeNull()
            ActivationValidator.evidenceDescription("Stand").shouldBeNull()
        }
    }
})
