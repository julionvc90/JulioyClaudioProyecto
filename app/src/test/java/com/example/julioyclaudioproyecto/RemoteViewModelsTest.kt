package com.example.julioyclaudioproyecto

import com.example.julioyclaudioproyecto.data.model.RemoteOrganization
import com.example.julioyclaudioproyecto.remote.RemoteErrors
import com.example.julioyclaudioproyecto.repository.RemoteOrganizationRepository
import com.example.julioyclaudioproyecto.viewmodel.RemoteOrganizationViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

@OptIn(ExperimentalCoroutinesApi::class)
class RemoteViewModelsTest : FunSpec({

    val duoc = RemoteOrganization(1, "Duoc", "Educación", "", "Santiago", "RM")

    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    context("RemoteErrors") {
        test("sin conexión") {
            RemoteErrors.describe(IOException(), "Cargar") shouldContain "sin conexión"
        }
        test("tiempo de espera") {
            RemoteErrors.describe(SocketTimeoutException(), "Cargar") shouldContain "tardó demasiado"
        }
        test("errores HTTP") {
            fun http(code: Int) = mockk<HttpException>().also { io.mockk.every { it.code() } returns code }
            RemoteErrors.describe(http(404), "Cargar") shouldContain "no existe"
            RemoteErrors.describe(http(400), "Cargar") shouldContain "datos inválidos"
            RemoteErrors.describe(http(500), "Cargar") shouldContain "error interno"
            RemoteErrors.describe(http(409), "Cargar") shouldContain "HTTP 409"
        }
        test("otros errores") {
            RemoteErrors.describe(IllegalStateException("sin id"), "Guardar") shouldBe "Guardar: sin id"
            RemoteErrors.describe(RuntimeException(), "Guardar") shouldBe "Guardar: error inesperado"
        }
    }

    context("RemoteOrganizationViewModel") {
        test("load trae la lista") {
            val repo = mockk<RemoteOrganizationRepository>()
            coEvery { repo.getAll() } returns listOf(duoc)
            val vm = RemoteOrganizationViewModel(repo)
            vm.load()
            vm.items shouldBe listOf(duoc)
            vm.error.shouldBeNull()
        }
        test("load sin conexión informa el error") {
            val repo = mockk<RemoteOrganizationRepository>()
            coEvery { repo.getAll() } throws IOException()
            val vm = RemoteOrganizationViewModel(repo)
            vm.load()
            vm.error!! shouldContain "sin conexión"
            vm.loading shouldBe false
            vm.clearError()
            vm.error.shouldBeNull()
        }
        test("save crea o actualiza según el id") {
            val repo = mockk<RemoteOrganizationRepository>(relaxed = true)
            coEvery { repo.getAll() } returns listOf(duoc)
            val vm = RemoteOrganizationViewModel(repo)
            vm.save(duoc.copy(id = null))
            vm.save(duoc)
            coVerify { repo.create(any()) }
            coVerify { repo.update(duoc) }
        }
        test("delete quita el elemento") {
            val repo = mockk<RemoteOrganizationRepository>(relaxed = true)
            coEvery { repo.getAll() } returns listOf(duoc)
            val vm = RemoteOrganizationViewModel(repo)
            vm.load()
            vm.delete(1)
            vm.items shouldBe emptyList()
        }
    }
})
