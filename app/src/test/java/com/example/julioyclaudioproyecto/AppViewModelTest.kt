package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.validation.OpportunityForm
import com.example.julioyclaudioproyecto.validation.ResultForm
import com.example.julioyclaudioproyecto.viewmodel.AppViewModel
import com.example.julioyclaudioproyecto.viewmodel.Route
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.maps.shouldBeEmpty
import io.kotest.matchers.maps.shouldContainKey
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModelTest : FunSpec({

    val admin = User(1, "Admin", "admin@demo.cl", "RM", UserRole.Administrador)
    val supervisor = User(2, "Sofía", "supervisor@demo.cl", "RM", UserRole.Supervisor)
    val ejecutivo = User(3, "Ezequiel", "ejecutivo1@demo.cl", "RM", UserRole.Ejecutivo)
    val activaciones = User(5, "Ana", "activaciones@demo.cl", "RM", UserRole.Activaciones)
    val notAllowed = AppException.NotAllowed().message

    fun view(id: Int = 10, responsible: Int = 3, status: OpportunityStatus = OpportunityStatus.CONTACTO_REALIZADO) =
        OpportunityView(
            id, 1, responsible, "Feria", "FERIA", "Web", 0, "ALTA", 3, status.name, 0, "",
            "Feria 2026", 0, "Santiago", "RM", "Duoc", "Ezequiel"
        )

    val validForm = OpportunityForm(
        name = "Feria de empleo", organizationId = 1, eventName = "Feria 2026", startDate = "10/05/2026",
        commune = "Santiago", region = "RM", attendees = "100", cost = "0", responsibleId = 3
    )
    val validResult = ResultForm("12/05/2026", "100", "40", "30", "10", 4, "Buen flujo de público", "Llamar")

    lateinit var repo: AgenciaRepository
    lateinit var deleted: MutableList<String>

    fun newVm(user: User): AppViewModel {
        val vm = AppViewModel(repo, UnconfinedTestDispatcher()) { deleted += it }
        vm.start(user)
        return vm
    }

    beforeTest {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repo = mockk(relaxed = true)
        deleted = mutableListOf()
        every { repo.opportunities(any()) } returns listOf(view())
        every { repo.alerts(any(), any()) } returns AlertsData()
        every { repo.organizations() } returns emptyList()
        every { repo.allContacts() } returns emptyList()
        every { repo.users() } returns listOf(admin, supervisor, ejecutivo, activaciones)
        every { repo.allUsers() } returns listOf(admin, supervisor, ejecutivo, activaciones)
        every { repo.regions() } returns listOf("RM")
    }
    afterTest { Dispatchers.resetMain() }

    context("sesión y carga según rol") {
        test("el ejecutivo solo carga sus oportunidades") {
            val vm = newVm(ejecutivo)
            vm.section shouldBe AppSection.OPORTUNIDADES
            vm.opportunities.size shouldBe 1
            verify { repo.opportunities(match { it.responsibleId == 3 }) }
            verify { repo.alerts(any(), 3) }
            vm.allUsers shouldBe emptyList()
        }
        test("el administrador carga la lista completa de usuarios") {
            val vm = newVm(admin)
            vm.section shouldBe AppSection.USUARIOS
            vm.allUsers.size shouldBe 4
        }
        test("gestión de activaciones carga las activaciones") {
            val vm = newVm(activaciones)
            vm.section shouldBe AppSection.ACTIVACIONES
            vm.activations.size shouldBe 1
            verify { repo.opportunities(match { it.statusIn == AppViewModel.ACTIVATION_STATUSES }) }
        }
        test("si falla la base local se informa al usuario") {
            every { repo.organizations() } throws RuntimeException("db")
            val vm = newVm(supervisor)
            vm.message shouldBe "No se pudieron cargar los datos locales"
            vm.loading shouldBe false
        }
        test("updateFilter guarda el filtro y recarga") {
            val vm = newVm(supervisor)
            vm.updateFilter(OppFilter(text = "feria"))
            vm.filter.text shouldBe "feria"
            verify { repo.opportunities(match { it.text == "feria" }) }
        }
        test("syncUser y reset") {
            val vm = newVm(ejecutivo)
            vm.syncUser(ejecutivo.copy(name = "Eze"))
            vm.currentUser?.name shouldBe "Eze"
            vm.consumeMessage()
            vm.reset()
            vm.currentUser.shouldBeNull()
            vm.opportunities shouldBe emptyList()
        }
    }

    context("permisos") {
        test("canEdit depende del rol y del responsable") {
            newVm(ejecutivo).canEdit(view(responsible = 3)) shouldBe true
            newVm(ejecutivo).canEdit(view(responsible = 4)) shouldBe false
            newVm(supervisor).canEdit(view(responsible = 4)) shouldBe true
            newVm(activaciones).canEdit(view()) shouldBe false
        }
        test("gestión de activaciones no puede crear oportunidades") {
            val vm = newVm(activaciones)
            vm.openNew()
            vm.route shouldBe Route.Home
            vm.message shouldBe notAllowed
        }
        test("el ejecutivo no puede cambiar el estado") {
            val vm = newVm(ejecutivo)
            vm.changeStatus(10, OpportunityStatus.CONFIRMADA)
            vm.message shouldBe notAllowed
            verify(exactly = 0) { repo.updateStatus(any(), any(), any()) }
        }
        test("el supervisor cambia estado, prioridad y responsable") {
            val vm = newVm(supervisor)
            vm.changeStatus(10, OpportunityStatus.CONFIRMADA)
            vm.changePriority(10, Priority.BAJA)
            vm.assign(10, 4)
            verify { repo.updateStatus(10, "CONFIRMADA", 2) }
            verify { repo.updatePriority(10, "BAJA") }
            verify { repo.assign(10, 4) }
            vm.message shouldBe "Responsable asignado"
        }
    }

    context("oportunidades") {
        test("formulario inválido devuelve errores y no guarda") {
            val vm = newVm(ejecutivo)
            vm.saveOpportunity(OpportunityForm(), null).shouldContainKey("name")
            verify(exactly = 0) { repo.createOpportunity(any(), any()) }
        }
        test("crear oportunidad vuelve al inicio") {
            val vm = newVm(ejecutivo)
            vm.openNew()
            vm.route shouldBe Route.NewOpportunity
            vm.saveOpportunity(validForm, null).shouldBeEmpty()
            verify { repo.createOpportunity(any(), 3) }
            vm.route shouldBe Route.Home
            vm.message shouldBe "Oportunidad registrada"
        }
        test("editar oportunidad vuelve al detalle") {
            val vm = newVm(supervisor)
            vm.saveOpportunity(validForm, 10).shouldBeEmpty()
            verify { repo.updateOpportunity(10, any()) }
            vm.route shouldBe Route.Detail(10)
        }
        test("si el guardado falla se informa") {
            every { repo.createOpportunity(any(), any()) } throws RuntimeException()
            val vm = newVm(ejecutivo)
            vm.saveOpportunity(validForm, null)
            vm.message shouldBe "No se pudo guardar la oportunidad"
        }
        test("eliminar borra también las fotos") {
            every { repo.deleteOpportunity(10) } returns listOf("/a.jpg", "/b.jpg")
            val vm = newVm(admin)
            vm.deleteOpportunity(10)
            deleted shouldContainExactly listOf("/a.jpg", "/b.jpg")
            vm.message shouldBe "Oportunidad eliminada"
        }
        test("navegación al detalle y regreso") {
            val detail = mockk<OpportunityDetail>(relaxed = true)
            every { detail.view } returns view()
            every { repo.detail(10) } returns detail
            val vm = newVm(supervisor)
            vm.openDetail(10)
            vm.route shouldBe Route.Detail(10)
            vm.detail shouldBe detail
            vm.openEdit(10)
            vm.route shouldBe Route.EditOpportunity(10)
            vm.back()
            vm.route shouldBe Route.Detail(10)
            vm.back()
            vm.route shouldBe Route.Home
            vm.detail.shouldBeNull()
        }
        test("si no se puede abrir el detalle se informa") {
            every { repo.detail(10) } throws RuntimeException()
            val vm = newVm(supervisor)
            vm.openDetail(10)
            vm.message shouldBe "No se pudo abrir la oportunidad"
        }
    }

    context("gestiones") {
        test("gestión inválida devuelve errores") {
            val vm = newVm(ejecutivo)
            vm.addFollowUp(10, ActionType.LLAMADA, "", "", "", "").shouldContainKey("result")
        }
        test("enviar propuesta registra la gestión y sugiere el nuevo estado") {
            val detail = mockk<OpportunityDetail>(relaxed = true)
            every { detail.view } returns view(status = OpportunityStatus.CONTACTO_REALIZADO)
            every { repo.detail(10) } returns detail
            val vm = newVm(ejecutivo)
            vm.openDetail(10)
            vm.addFollowUp(10, ActionType.ENVIO_PROPUESTA, "Propuesta enviada por correo", "", "", "").shouldBeEmpty()
            verify { repo.addFollowUp(match { it.actionType == "ENVIO_PROPUESTA" && it.userId == 3 }) }
            verify { repo.updateStatus(10, "PROPUESTA_ENVIADA", 3) }
        }
        test("completar y eliminar gestiones") {
            val vm = newVm(ejecutivo)
            vm.completeNext(7, 10)
            vm.deleteFollowUp(7, 10)
            verify { repo.completeNext(7) }
            verify { repo.deleteFollowUp(7) }
        }
    }

    context("gestión de activaciones") {
        test("confirmar participación") {
            val vm = newVm(activaciones)
            vm.confirmParticipation(10)
            verify { repo.updateStatus(10, "CONFIRMADA", 5) }
            vm.message shouldBe "Participación confirmada"
        }
        test("condiciones vacías devuelven error") {
            val vm = newVm(activaciones)
            vm.updateConditions(10, "") shouldBe "Describe las condiciones acordadas"
            vm.updateConditions(10, "Stand 3x3") shouldBe null
            verify { repo.updateConditions(10, "Stand 3x3") }
        }
        test("registrar resultado marca la activación como realizada") {
            val vm = newVm(activaciones)
            vm.saveResult(10, ResultForm()).shouldContainKey("attendees")
            vm.saveResult(10, validResult).shouldBeEmpty()
            verify { repo.saveResult(match { it.opportunityId == 10 && it.attendees == 100 }) }
            verify { repo.updateStatus(10, "ACTIVACION_REALIZADA", 5) }
        }
        test("evidencias: agregar y eliminar con su archivo") {
            every { repo.deleteEvidence(3) } returns "/ev.jpg"
            val vm = newVm(activaciones)
            vm.addEvidence(10, "/ev.jpg", "Stand") shouldBe null
            verify { repo.addEvidence(10, "/ev.jpg", "Stand") }
            vm.deleteEvidence(3, 10)
            deleted shouldContainExactly listOf("/ev.jpg")
        }
        test("si el rol no puede, la foto tomada se borra") {
            val vm = newVm(ejecutivo)
            vm.addEvidence(10, "/x.jpg", "")
            deleted shouldContainExactly listOf("/x.jpg")
            verify(exactly = 0) { repo.addEvidence(any(), any(), any()) }
        }
        test("un error de negocio se muestra con su mensaje") {
            every { repo.updateStatus(any(), any(), any()) } throws AppException.NotAllowed()
            val vm = newVm(activaciones)
            vm.confirmParticipation(10)
            vm.message shouldBe notAllowed
        }
        test("un error inesperado al guardar") {
            every { repo.updateConditions(any(), any()) } throws RuntimeException()
            val vm = newVm(activaciones)
            vm.updateConditions(10, "Stand 3x3")
            vm.message shouldBe "No se pudo guardar. Intenta nuevamente."
        }
    }

    context("organizaciones y contactos") {
        test("crear y editar organización") {
            val vm = newVm(ejecutivo)
            vm.saveOrganization(null, "", "", "", "", "").shouldContainKey("name")
            vm.saveOrganization(null, "Duoc UC", "Educación", "", "Santiago", "RM").shouldBeEmpty()
            vm.saveOrganization(4, "Duoc UC", "Educación", "", "Santiago", "RM").shouldBeEmpty()
            verify { repo.insertOrganization("Duoc UC", "Educación", "", "Santiago", "RM") }
            verify { repo.updateOrganization(4, "Duoc UC", "Educación", "", "Santiago", "RM") }
        }
        test("no se elimina una organización con eventos") {
            every { repo.deleteOrganization(4) } throws AppException.OrganizationInUse()
            val vm = newVm(admin)
            vm.deleteOrganization(4)
            vm.message shouldBe "No se puede eliminar: la organización tiene eventos asociados"
        }
        test("el ejecutivo no puede eliminar organizaciones") {
            val vm = newVm(ejecutivo)
            vm.deleteOrganization(4)
            vm.deleteContact(4)
            verify(exactly = 0) { repo.deleteOrganization(any()) }
            verify(exactly = 0) { repo.deleteContact(any()) }
        }
        test("contactos") {
            val vm = newVm(admin)
            vm.saveContact(null, 1, "Juan Soto", "Jefe", "Marketing", "mal", "").shouldContainKey("email")
            vm.saveContact(null, 1, "Juan Soto", "Jefe", "Marketing", "juan@duoc.cl", "").shouldBeEmpty()
            vm.saveContact(8, 1, "Juan Soto", "Jefe", "Marketing", "juan@duoc.cl", "").shouldBeEmpty()
            vm.deleteContact(8)
            verify { repo.insertContact(1, "Juan Soto", "Jefe", "Marketing", "juan@duoc.cl", "") }
            verify { repo.updateContact(8, "Juan Soto", "Jefe", "Marketing", "juan@duoc.cl", "") }
            verify { repo.deleteContact(8) }
        }
    }

    context("usuarios (administrador)") {
        test("cambiar rol y activar usuarios") {
            val vm = newVm(admin)
            vm.changeRole(3, UserRole.Supervisor)
            vm.setUserActive(3, false)
            verify { repo.updateRole(3, UserRole.Supervisor) }
            verify { repo.setActive(3, false) }
            vm.message shouldBe "Usuario desactivado"
        }
        test("el administrador no puede cambiarse a sí mismo") {
            val vm = newVm(admin)
            vm.changeRole(1, UserRole.Ejecutivo)
            vm.message shouldBe "No puedes cambiar tu propio rol"
            vm.setUserActive(1, false)
            vm.message shouldBe "No puedes desactivar tu propia cuenta"
        }
        test("otro rol no puede gestionar usuarios") {
            val vm = newVm(supervisor)
            vm.changeRole(3, UserRole.Supervisor)
            vm.message shouldBe notAllowed
        }
    }
})
