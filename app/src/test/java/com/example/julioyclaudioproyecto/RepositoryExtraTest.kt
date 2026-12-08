package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.data.model.*
import com.example.julioyclaudioproyecto.local.AppDatabase
import com.example.julioyclaudioproyecto.local.dao.OpportunityDao
import com.example.julioyclaudioproyecto.local.dao.OrganizationDao
import com.example.julioyclaudioproyecto.local.entity.*
import com.example.julioyclaudioproyecto.remote.ApiService
import com.example.julioyclaudioproyecto.remote.OportunidadesApi
import com.example.julioyclaudioproyecto.remote.OrganizacionesApi
import com.example.julioyclaudioproyecto.repository.AgenciaRepository
import com.example.julioyclaudioproyecto.repository.PostRepository
import com.example.julioyclaudioproyecto.repository.RemoteOpportunityRepository
import com.example.julioyclaudioproyecto.repository.RemoteOrganizationRepository
import com.example.julioyclaudioproyecto.viewmodel.PostViewModel
import com.example.julioyclaudioproyecto.viewmodel.RemoteOpportunityViewModel
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import retrofit2.Response
import java.io.IOException
import java.util.concurrent.Callable

@OptIn(ExperimentalCoroutinesApi::class)
class RepositoryExtraTest : FunSpec({

    fun response(ok: Boolean, code: Int = 200): Response<Unit> = mockk {
        every { isSuccessful } returns ok
        every { code() } returns code
    }

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    context("AgenciaRepository: oportunidades y gestiones") {
        val db = mockk<AppDatabase>(relaxed = true)
        val opps = mockk<OpportunityDao>(relaxed = true)
        val orgs = mockk<OrganizationDao>(relaxed = true)
        every { db.opportunityDao() } returns opps
        every { db.organizationDao() } returns orgs
        every { db.runInTransaction(any<Runnable>()) } answers { firstArg<Runnable>().run() }
        every { db.runInTransaction(any<Callable<Any?>>()) } answers { firstArg<Callable<Any?>>().call() }
        val repo = AgenciaRepository(db)

        val n = NewOpportunity(
            1, "Feria", "FERIA", "Web", "ALTA", 4, 3, "", "Feria 2026", 100, 200, "9-18",
            "Santiago", "RM", "Estudiantes", 300, "", 0
        )
        val opp = OpportunityEntity(10, 20, 3, "Feria", "FERIA", "", 0, "ALTA", 3, "EN_ESPERA", 0, "")
        val view = OpportunityView(
            10, 20, 3, "Feria", "FERIA", "", 0, "ALTA", 3, "EN_ESPERA", 0, "", "Feria 2026", 100, "Santiago", "RM", "Duoc", "Eze"
        )
        val event = EventEntity(20, 1, "Feria 2026", "FERIA", 100, 200, commune = "Santiago", region = "RM")
        val org = OrganizationEntity(1, "Duoc", "Educación", "", "Santiago", "RM")

        test("crear oportunidad: evento, oportunidad e historial") {
            every { opps.insertEvent(any()) } returns 20L
            every { opps.insertOpportunity(any()) } returns 10L
            repo.createOpportunity(n, 3) shouldBe 10L
            verify { opps.insertEvent(match { it.name == "Feria 2026" && it.expectedAttendees == 300 }) }
            verify { opps.insertStatusChange(match { it.toStatus == "EVENTO_IDENTIFICADO" }) }
        }
        test("actualizar oportunidad mantiene el evento") {
            every { opps.opportunity(10) } returns opp
            repo.updateOpportunity(10, n)
            verify { opps.updateEvent(match { it.id == 20 }) }
            verify { opps.updateOpportunity(match { it.potential == 4 }) }
        }
        test("detalle reúne evento, organización, contactos, resultado y evidencias") {
            every { opps.view(10) } returns view
            every { opps.event(20) } returns event
            every { orgs.findById(1) } returns org
            every { orgs.contacts(1) } returns listOf(ContactEntity(1, 1, "Juan", "Jefe", "Marketing", "", ""))
            every { opps.followUps(10) } returns emptyList()
            every { opps.statusChanges(10) } returns emptyList()
            every { opps.result(10) } returns ActivationResultEntity(10, 0, 100, 10, 5, 2, 4, "Bien", "Llamar")
            every { opps.evidences(10) } returns listOf(EvidenceEntity(1, 10, "/a.jpg", "", 0))
            val d = repo.detail(10).shouldNotBeNull()
            d.organization.name shouldBe "Duoc"
            d.contacts.size shouldBe 1
            d.result!!.nextActions shouldBe "Llamar"
            d.evidences.size shouldBe 1
            every { opps.view(99) } returns null
            repo.detail(99).shouldBeNull()
        }
        test("gestión, resultado y cambios simples") {
            repo.addFollowUp(NewFollowUp(10, 3, "LLAMADA", "Ok", "", null, ""))
            verify { opps.insertFollowUp(match { it.outcome == "Ok" }) }
            verify { opps.touch(10, any()) }
            repo.saveResult(ActivationResult(10, 0, 100, 10, 5, 2, 4, "Bien", "Llamar"))
            verify { opps.saveResult(match { it.nextActions == "Llamar" }) }
            repo.updatePriority(10, "BAJA")
            repo.assign(10, 4)
            repo.completeNext(1)
            repo.deleteFollowUp(1)
            repo.regions()
            verify { opps.updatePriority(10, "BAJA", any()) }
            verify { opps.assign(10, 4, any()) }
            verify { opps.completeNext(1) }
            verify { opps.deleteFollowUp(1) }
        }
        test("si la oportunidad no existe no se hace nada") {
            every { opps.opportunity(99) } returns null
            repo.deleteOpportunity(99) shouldBe emptyList()
            repo.updateConditions(99, "x")
            repo.updateStatus(99, "CERRADA", 1)
            repo.updateOpportunity(99, n)
            verify(exactly = 0) { opps.updateConditions(any(), any()) }
        }
        test("organizaciones y contactos") {
            every { orgs.findById(1) } returns org
            repo.organization(1)?.name shouldBe "Duoc"
            repo.insertOrganization("A", "B", "C", "D", "E")
            repo.updateOrganization(1, "A", "B", "C", "D", "E")
            repo.contacts(1)
            repo.insertContact(1, "Juan", "Jefe", "Marketing", "", "")
            repo.updateContact(2, "Juan", "Jefe", "Marketing", "", "")
            repo.deleteContact(2)
            verify { orgs.insert(match { it.name == "A" }) }
            verify { orgs.update(match { it.id == 1 }) }
            verify { orgs.insertContact(match { it.organizationId == 1 }) }
            verify { orgs.updateContact(2, "Juan", "Jefe", "Marketing", "", "") }
            verify { orgs.deleteContact(2) }
        }
    }

    context("repositorios remotos (Retrofit)") {
        val item = RemoteOpportunity(1, "Feria", "Duoc", "FERIA", "NUEVA", "ALTA", "2026-05-10", "Stgo", "RM", "Eze", "")
        val org = RemoteOrganization(1, "Duoc", "Educación", "", "Santiago", "RM")

        test("oportunidades: CRUD") {
            val api = mockk<OportunidadesApi>()
            val repo = RemoteOpportunityRepository(api)
            coEvery { api.listar() } returns listOf(item)
            coEvery { api.crear(any()) } returns item
            coEvery { api.actualizar(1, any()) } returns item
            coEvery { api.eliminar(1) } returns response(true)
            coEvery { api.eliminar(2) } returns response(false, 404)
            repo.getAll() shouldBe listOf(item)
            repo.create(item) shouldBe item
            repo.update(item) shouldBe item
            repo.delete(1)
            shouldThrow<IllegalStateException> { repo.delete(2) }.message shouldBe "Error HTTP 404"
            shouldThrow<IllegalArgumentException> { repo.update(item.copy(id = null)) }
        }
        test("organizaciones: CRUD") {
            val api = mockk<OrganizacionesApi>()
            val repo = RemoteOrganizationRepository(api)
            coEvery { api.listar() } returns listOf(org)
            coEvery { api.crear(any()) } returns org
            coEvery { api.actualizar(1, any()) } returns org
            coEvery { api.eliminar(1) } returns response(true)
            coEvery { api.eliminar(2) } returns response(false, 500)
            repo.getAll() shouldBe listOf(org)
            repo.create(org) shouldBe org
            repo.update(org) shouldBe org
            repo.delete(1)
            shouldThrow<IllegalStateException> { repo.delete(2) }
            shouldThrow<IllegalArgumentException> { repo.update(org.copy(id = null)) }
        }
        test("posts (API externa): CRUD") {
            val api = mockk<ApiService>()
            val repo = PostRepository(api)
            val post = Post(1, 5, "T", "B")
            coEvery { api.createPost(any()) } returns post
            coEvery { api.updatePost(5, any()) } returns post
            coEvery { api.deletePost(5) } returns response(true)
            coEvery { api.deletePost(6) } returns response(false, 404)
            repo.createPost(post) shouldBe post
            repo.updatePost(post) shouldBe post
            repo.deletePost(5)
            shouldThrow<IllegalStateException> { repo.deletePost(6) }
        }
    }

    context("ViewModels remotos") {
        val item = RemoteOpportunity(1, "Feria", "Duoc", "FERIA", "NUEVA", "ALTA", "2026-05-10", "Stgo", "RM", "Eze", "")

        test("RemoteOpportunityViewModel: carga, guarda y elimina") {
            val repo = mockk<RemoteOpportunityRepository>(relaxed = true)
            coEvery { repo.getAll() } returns listOf(item)
            val vm = RemoteOpportunityViewModel(repo)
            vm.load()
            vm.items shouldBe listOf(item)
            vm.save(item.copy(id = null))
            vm.save(item)
            coVerify { repo.create(any()) }
            coVerify { repo.update(item) }
            vm.delete(1)
            vm.items shouldBe emptyList()
        }
        test("RemoteOpportunityViewModel: errores de red") {
            val repo = mockk<RemoteOpportunityRepository>()
            coEvery { repo.getAll() } throws IOException()
            coEvery { repo.create(any()) } throws IOException()
            coEvery { repo.delete(any()) } throws IllegalStateException("Error HTTP 500")
            val vm = RemoteOpportunityViewModel(repo)
            vm.load()
            vm.error!! shouldContain "No se pudieron cargar las oportunidades"
            vm.save(item.copy(id = null))
            vm.error!! shouldContain "No se pudo guardar"
            vm.delete(1)
            vm.error shouldBe "No se pudo eliminar la oportunidad: Error HTTP 500"
            vm.clearError()
            vm.error.shouldBeNull()
        }
        test("PostViewModel: crear y actualizar") {
            val repo = mockk<PostRepository>()
            val p = Post(1, 5, "T", "B")
            coEvery { repo.getPosts() } returns listOf(p)
            coEvery { repo.createPost(any()) } returns p.copy(id = 101)
            coEvery { repo.updatePost(any()) } returns p.copy(title = "Nuevo")
            val vm = PostViewModel(repo)
            vm.fetchPosts()
            vm.createPost("T", "B")
            vm.postList.first().id shouldBe 101
            vm.updatePost(p.copy(title = "Nuevo"))
            vm.postList.last().title shouldBe "Nuevo"
        }
        test("PostViewModel: errores") {
            val repo = mockk<PostRepository>()
            coEvery { repo.createPost(any()) } throws IOException()
            coEvery { repo.updatePost(any()) } throws IOException()
            coEvery { repo.deletePost(any()) } throws IOException()
            val vm = PostViewModel(repo)
            vm.createPost("T", "B")
            vm.error!! shouldContain "Error al crear el post"
            vm.updatePost(Post(1, 5, "T", "B"))
            vm.error!! shouldContain "Error al actualizar el post"
            vm.deletePost(5)
            vm.error!! shouldContain "Error al eliminar el post"
        }
    }
})
