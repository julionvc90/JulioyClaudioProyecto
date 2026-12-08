package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.local.AppDatabase
import com.example.julioyclaudioproyecto.local.PasswordHasher
import com.example.julioyclaudioproyecto.local.dao.OpportunityDao
import com.example.julioyclaudioproyecto.local.dao.OrganizationDao
import com.example.julioyclaudioproyecto.local.dao.UserDao
import com.example.julioyclaudioproyecto.local.entity.*
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import java.util.concurrent.Callable

class AgenciaRepositoryTest : FunSpec({

    lateinit var db: AppDatabase
    lateinit var userDao: UserDao
    lateinit var orgDao: OrganizationDao
    lateinit var oppDao: OpportunityDao
    lateinit var repo: AgenciaRepository

    val hash = PasswordHasher.hash("demo123")
    val anaEntity = UserEntity(1, "Ana", "ana@demo.cl", hash, "SUPERVISOR", "RM")
    val oppEntity = OpportunityEntity(10, 20, 3, "Feria", "FERIA", "", 0, "ALTA", 3, "EN_ESPERA", 0, "")

    beforeTest {
        db = mockk(relaxed = true)
        userDao = mockk(relaxed = true)
        orgDao = mockk(relaxed = true)
        oppDao = mockk(relaxed = true)
        every { db.userDao() } returns userDao
        every { db.organizationDao() } returns orgDao
        every { db.opportunityDao() } returns oppDao
        every { db.runInTransaction(any<Runnable>()) } answers { firstArg<Runnable>().run() }
        every { db.runInTransaction(any<Callable<Any?>>()) } answers { firstArg<Callable<Any?>>().call() }
        repo = AgenciaRepository(db)
    }

    context("usuarios") {
        test("login correcto convierte la entidad en modelo con su rol") {
            every { userDao.findByEmail("ana@demo.cl") } returns anaEntity
            val u = repo.login(" ana@demo.cl ", "demo123")
            u.role shouldBe UserRole.Supervisor
            u.name shouldBe "Ana"
        }
        test("login con clave incorrecta o correo inexistente") {
            every { userDao.findByEmail("ana@demo.cl") } returns anaEntity
            every { userDao.findByEmail("x@demo.cl") } returns null
            shouldThrow<AppException.InvalidCredentials> { repo.login("ana@demo.cl", "otra") }
            shouldThrow<AppException.InvalidCredentials> { repo.login("x@demo.cl", "demo123") }
        }
        test("login de usuario desactivado") {
            every { userDao.findByEmail("ana@demo.cl") } returns anaEntity.copy(active = false)
            shouldThrow<AppException.InactiveUser> { repo.login("ana@demo.cl", "demo123") }
        }
        test("registro guarda el hash y el rol por defecto") {
            val saved = slot<UserEntity>()
            every { userDao.findByEmail(any()) } returns null
            every { userDao.insert(capture(saved)) } returns 7L
            every { userDao.findById(7) } answers { saved.captured.copy(id = 7) }
            val u = repo.register("Nuevo", "NUEVO@demo.cl", "abc123", "RM", "")
            u.id shouldBe 7
            u.role shouldBe UserRole.Ejecutivo
            saved.captured.email shouldBe "nuevo@demo.cl"
            PasswordHasher.matches("abc123", saved.captured.passwordHash) shouldBe true
        }
        test("registro con correo repetido") {
            every { userDao.findByEmail("ana@demo.cl") } returns anaEntity
            shouldThrow<AppException.EmailAlreadyRegistered> { repo.register("Ana", "ana@demo.cl", "abc123", "RM", "") }
        }
        test("recuperar contraseña") {
            every { userDao.findByEmail("ana@demo.cl") } returns anaEntity
            every { userDao.findByEmail("x@demo.cl") } returns null
            repo.emailExists("ana@demo.cl") shouldBe true
            repo.resetPassword("ana@demo.cl", "nueva99")
            verify { userDao.updatePassword(1, PasswordHasher.hash("nueva99")) }
            shouldThrow<AppException.UserNotFound> { repo.resetPassword("x@demo.cl", "nueva99") }
        }
        test("getUser ignora usuarios desactivados") {
            every { userDao.findById(1) } returns anaEntity
            every { userDao.findById(2) } returns anaEntity.copy(id = 2, active = false)
            repo.getUser(1)?.id shouldBe 1
            repo.getUser(2).shouldBeNull()
        }
        test("perfil: no permite usar el correo de otra cuenta") {
            every { userDao.findById(1) } returns anaEntity
            every { userDao.findByEmail("otro@demo.cl") } returns anaEntity.copy(id = 2)
            shouldThrow<AppException.EmailAlreadyRegistered> { repo.updateProfile(1, "Ana", "otro@demo.cl", "RM", "") }
        }
        test("perfil actualizado") {
            every { userDao.findById(1) } returns anaEntity
            every { userDao.findByEmail("ana@demo.cl") } returns anaEntity
            repo.updateProfile(1, "Ana María", "ana@demo.cl", "RM", "")
            verify { userDao.update(match { it.name == "Ana María" }) }
        }
        test("cambiar contraseña valida la actual") {
            every { userDao.findById(1) } returns anaEntity
            shouldThrow<AppException.WrongCurrentPassword> { repo.changePassword(1, "mala", "nueva99") }
            repo.changePassword(1, "demo123", "nueva99")
            verify { userDao.updatePassword(1, PasswordHasher.hash("nueva99")) }
        }
        test("listas, foto, rol y estado") {
            every { userDao.activeUsers() } returns listOf(anaEntity)
            every { userDao.allUsers() } returns listOf(anaEntity, anaEntity.copy(id = 2, active = false))
            repo.users().size shouldBe 1
            repo.allUsers().size shouldBe 2
            repo.updatePhoto(1, "/p.jpg")
            repo.updateRole(1, UserRole.Activaciones)
            repo.setActive(1, false)
            verify { userDao.updatePhoto(1, "/p.jpg") }
            verify { userDao.updateRole(1, "ACTIVACIONES") }
            verify { userDao.setActive(1, false) }
        }
    }

    context("oportunidades") {
        test("el filtro de texto se arma con comodines") {
            repo.opportunities(OppFilter(text = " feria "))
            verify { oppDao.filter("%feria%", null, null, null, null, true, emptyList()) }
            repo.opportunities(OppFilter(statusIn = listOf("CONFIRMADA")))
            verify { oppDao.filter(null, null, null, null, null, false, listOf("CONFIRMADA")) }
        }
        test("cambiar estado deja historial") {
            every { oppDao.opportunity(10) } returns oppEntity
            repo.updateStatus(10, "CONFIRMADA", 5)
            verify { oppDao.updateStatus(10, "CONFIRMADA", any()) }
            verify { oppDao.insertStatusChange(match { it.fromStatus == "EN_ESPERA" && it.toStatus == "CONFIRMADA" }) }
        }
        test("cambiar al mismo estado no registra nada") {
            every { oppDao.opportunity(10) } returns oppEntity
            repo.updateStatus(10, "EN_ESPERA", 5)
            verify(exactly = 0) { oppDao.insertStatusChange(any()) }
        }
        test("eliminar devuelve las fotos y borra el evento huérfano") {
            every { oppDao.opportunity(10) } returns oppEntity
            every { oppDao.evidences(10) } returns listOf(EvidenceEntity(1, 10, "/a.jpg", "", 0))
            every { oppDao.countByEvent(20) } returns 0
            repo.deleteOpportunity(10) shouldContainExactly listOf("/a.jpg")
            verify { oppDao.deleteEvent(20) }
        }
        test("condiciones de la activación") {
            every { oppDao.opportunity(10) } returns oppEntity
            repo.updateConditions(10, " Stand 3x3 ")
            verify { oppDao.updateConditions(20, "Stand 3x3") }
        }
        test("evidencias") {
            every { oppDao.evidence(1) } returns EvidenceEntity(1, 10, "/a.jpg", "", 0)
            every { oppDao.evidence(2) } returns null
            repo.addEvidence(10, "/a.jpg", " Stand ")
            verify { oppDao.insertEvidence(match { it.description == "Stand" }) }
            repo.deleteEvidence(1) shouldBe "/a.jpg"
            repo.deleteEvidence(2).shouldBeNull()
        }
        test("alertas separan acciones vencidas y próximas") {
            val now = 1_000_000_000L
            val day = 86_400_000L
            every { oppDao.pendingActions(any(), null) } returns listOf(
                PendingAction(1, 10, "A", "Llamar", now - day),
                PendingAction(2, 10, "A", "Enviar", now + day),
                PendingAction(3, 10, "A", "Lejana", now + 30 * day)
            )
            val a = repo.alerts(now)
            a.overdue.map { it.followUpId } shouldBe listOf(1)
            a.dueSoon.map { it.followUpId } shouldBe listOf(2)
        }
    }

    context("organizaciones") {
        test("no se elimina si tiene eventos") {
            every { orgDao.countEvents(4) } returns 2
            shouldThrow<AppException.OrganizationInUse> { repo.deleteOrganization(4) }
            every { orgDao.countEvents(5) } returns 0
            repo.deleteOrganization(5)
            verify { orgDao.delete(5) }
        }
        test("organizaciones y contactos se convierten a modelos") {
            every { orgDao.all() } returns listOf(OrganizationEntity(1, "Duoc", "Educación", "", "Santiago", "RM"))
            every { orgDao.allContacts() } returns listOf(ContactEntity(1, 1, "Juan", "Jefe", "Marketing", "j@d.cl", ""))
            repo.organizations().first().name shouldBe "Duoc"
            repo.allContacts().first().organizationId shouldBe 1
        }
    }
})
