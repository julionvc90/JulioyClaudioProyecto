package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.local.PasswordHasher
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldHaveLength

class RolesAndRulesTest : FunSpec({

    context("UserRole (herencia y polimorfismo)") {
        test("hay 4 roles y se recuperan por su código") {
            UserRole.all.size shouldBe 4
            UserRole.from("ADMIN") shouldBe UserRole.Administrador
            UserRole.from("SUPERVISOR") shouldBe UserRole.Supervisor
            UserRole.from("ACTIVACIONES") shouldBe UserRole.Activaciones
            UserRole.from("desconocido") shouldBe UserRole.default
        }
        test("el administrador tiene todos los permisos") {
            Permission.entries.forEach { UserRole.Administrador.can(it) shouldBe true }
        }
        test("el ejecutivo solo edita sus propias oportunidades") {
            UserRole.Ejecutivo.canEditOpportunity(responsibleId = 3, userId = 3) shouldBe true
            UserRole.Ejecutivo.canEditOpportunity(responsibleId = 4, userId = 3) shouldBe false
            UserRole.Ejecutivo.forcedResponsible(3) shouldBe 3
            UserRole.Ejecutivo.can(Permission.CAMBIAR_ESTADO) shouldBe false
            UserRole.Ejecutivo.can(Permission.CREAR_OPORTUNIDAD) shouldBe true
        }
        test("el supervisor ve todo y gestiona estados") {
            UserRole.Supervisor.can(Permission.CAMBIAR_ESTADO) shouldBe true
            UserRole.Supervisor.forcedResponsible(2).shouldBeNull()
            UserRole.Supervisor.can(Permission.GESTIONAR_USUARIOS) shouldBe false
        }
        test("gestión de activaciones coordina pero no edita") {
            UserRole.Activaciones.can(Permission.COORDINAR_ACTIVACION) shouldBe true
            UserRole.Activaciones.can(Permission.REGISTRAR_RESULTADO) shouldBe true
            UserRole.Activaciones.canEditOpportunity(5, 5) shouldBe false
            UserRole.Activaciones.sections shouldContain AppSection.ACTIVACIONES
            UserRole.Activaciones.sections shouldNotContain AppSection.USUARIOS
        }
        test("solo el administrador ve la sección de usuarios") {
            UserRole.all.filter { AppSection.USUARIOS in it.sections } shouldBe listOf(UserRole.Administrador)
        }
    }

    context("StatusRules") {
        test("primer contacto avanza el estado") {
            StatusRules.suggestAfterAction(ActionType.PRIMER_CONTACTO, OpportunityStatus.CONTACTO_PENDIENTE) shouldBe
                OpportunityStatus.CONTACTO_REALIZADO
            StatusRules.suggestAfterAction(ActionType.PRIMER_CONTACTO, OpportunityStatus.CONFIRMADA).shouldBeNull()
        }
        test("envío de propuesta") {
            StatusRules.suggestAfterAction(ActionType.ENVIO_PROPUESTA, OpportunityStatus.CONTACTO_REALIZADO) shouldBe
                OpportunityStatus.PROPUESTA_ENVIADA
            StatusRules.suggestAfterAction(ActionType.ENVIO_PROPUESTA, OpportunityStatus.CERRADA).shouldBeNull()
        }
        test("confirmación y cierre") {
            StatusRules.suggestAfterAction(ActionType.CONFIRMACION, OpportunityStatus.EN_ESPERA) shouldBe
                OpportunityStatus.CONFIRMADA
            StatusRules.suggestAfterAction(ActionType.CONFIRMACION, OpportunityStatus.CONFIRMADA).shouldBeNull()
            StatusRules.suggestAfterAction(ActionType.CIERRE, OpportunityStatus.EN_ESPERA) shouldBe OpportunityStatus.CERRADA
            StatusRules.suggestAfterAction(ActionType.CIERRE, OpportunityStatus.CERRADA).shouldBeNull()
            StatusRules.suggestAfterAction(ActionType.LLAMADA, OpportunityStatus.EN_ESPERA).shouldBeNull()
        }
        test("los enums se recuperan por nombre con valor por defecto") {
            OpportunityStatus.from("CONFIRMADA") shouldBe OpportunityStatus.CONFIRMADA
            OpportunityStatus.from("x") shouldBe OpportunityStatus.EVENTO_IDENTIFICADO
            ActionType.from("x") shouldBe ActionType.SEGUIMIENTO
        }
    }

    context("Dates") {
        test("format y parse son inversos") {
            val ms = Dates.parse("15/03/2026")!!
            Dates.format(ms) shouldBe "15/03/2026"
        }
        test("parse rechaza texto inválido") {
            Dates.parse("").shouldBeNull()
            Dates.parse("hola").shouldBeNull()
        }
        test("relative describe la distancia en días") {
            val now = Dates.parse("15/03/2026")!!
            val day = 86_400_000L
            Dates.relative(now, now) shouldBe "hoy"
            Dates.relative(now + day, now) shouldBe "mañana"
            Dates.relative(now - day, now) shouldBe "ayer"
            Dates.relative(now + 5 * day, now) shouldBe "en 5 días"
            Dates.relative(now - 3 * day, now) shouldBe "hace 3 días"
        }
    }

    context("PasswordHasher") {
        test("genera un hash SHA-256 de 64 caracteres y lo verifica") {
            val h = PasswordHasher.hash("demo123")
            h shouldHaveLength 64
            h shouldNotBe "demo123"
            PasswordHasher.matches("demo123", h) shouldBe true
            PasswordHasher.matches("otra", h) shouldBe false
        }
    }

    context("AppException") {
        test("cada excepción trae su mensaje para el usuario") {
            AppException.InvalidCredentials().message shouldBe "Correo o contraseña incorrectos"
            AppException.NotAllowed().message shouldBe "Tu rol no tiene permiso para esta acción"
        }
    }
})
